package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.OutboundOrder;
import com.p2023115216demo.entity.OutboundOrderDetail;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.mapper.OutboundOrderDetailMapper;
import com.p2023115216demo.mapper.OutboundOrderMapper;
import com.p2023115216demo.mapper.ProductMapper;
import com.p2023115216demo.service.OutboundOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OutboundOrderServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder>
        implements OutboundOrderService {

    @Autowired
    private OutboundOrderDetailMapper detailMapper;

    // 修改二：添加ProductMapper注入
    @Autowired
    private ProductMapper productMapper;

    // 修改：添加InventoryRecordService注入
    @Autowired
    private com.p2023115216demo.service.InventoryRecordService inventoryRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addOutboundOrder(OutboundOrder outboundOrder) {
        try {
            // 1. 生成出库单号
            String orderCode = generateOrderCode();
            outboundOrder.setOrderCode(orderCode);

            // 2. 设置创建时间
            outboundOrder.setCreateTime(new Date());
            outboundOrder.setUpdateTime(new Date());

            // 3. 计算总数量和总金额
            calculateTotal(outboundOrder);

            // 4. 保存主表
            boolean success = save(outboundOrder);
            if (!success) {
                return false;
            }

            // 5. 保存明细
            if (outboundOrder.getDetails() != null && !outboundOrder.getDetails().isEmpty()) {
                for (OutboundOrderDetail detail : outboundOrder.getDetails()) {
                    detail.setOrderId(outboundOrder.getId());
                    // 计算明细金额
                    if (detail.getQuantity() != null && detail.getPrice() != null) {
                        BigDecimal quantity = new BigDecimal(detail.getQuantity());
                        BigDecimal amount = detail.getPrice().multiply(quantity);
                        detail.setAmount(amount);
                    }
                    detailMapper.insert(detail);
                }
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("新增出库单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOutboundOrder(OutboundOrder outboundOrder) {
        try {
            // 1. 检查出库单是否存在
            OutboundOrder existing = getById(outboundOrder.getId());
            if (existing == null) {
                throw new RuntimeException("出库单不存在");
            }

            // 2. 已完成的出库单不能修改
            if (existing.getStatus() == 3) {
                throw new RuntimeException("已完成的出库单不能修改");
            }

            // 3. 计算总数量和总金额
            calculateTotal(outboundOrder);

            // 4. 设置更新时间
            outboundOrder.setUpdateTime(new Date());

            // 5. 更新主表
            boolean success = updateById(outboundOrder);
            if (!success) {
                return false;
            }

            // 6. 更新明细：先删除旧明细，再插入新明细
            if (outboundOrder.getDetails() != null) {
                // 删除旧明细
                LambdaQueryWrapper<OutboundOrderDetail> deleteWrapper = new LambdaQueryWrapper<>();
                deleteWrapper.eq(OutboundOrderDetail::getOrderId, outboundOrder.getId());
                detailMapper.delete(deleteWrapper);

                // 插入新明细
                for (OutboundOrderDetail detail : outboundOrder.getDetails()) {
                    detail.setOrderId(outboundOrder.getId());
                    // 计算明细金额
                    if (detail.getQuantity() != null && detail.getPrice() != null) {
                        BigDecimal quantity = new BigDecimal(detail.getQuantity());
                        BigDecimal amount = detail.getPrice().multiply(quantity);
                        detail.setAmount(amount);
                    }
                    detailMapper.insert(detail);
                }
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("修改出库单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOutboundOrder(Integer id) {
        try {
            // 1. 检查出库单是否存在
            OutboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("出库单不存在");
            }

            // 2. 已完成的出库单不能删除
            if (order.getStatus() == 3) {
                throw new RuntimeException("已完成的出库单不能删除");
            }

            // 3. 先删除明细
            LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrderDetail::getOrderId, id);
            detailMapper.delete(wrapper);

            // 4. 再删除主表
            return removeById(id);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("删除出库单失败: " + e.getMessage());
        }
    }

    @Override
    public OutboundOrder getOutboundOrderDetail(Integer id) {
        try {
            OutboundOrder order = getById(id);
            if (order != null) {
                // 查询明细
                LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(OutboundOrderDetail::getOrderId, id);
                List<OutboundOrderDetail> details = detailMapper.selectList(wrapper);
                order.setDetails(details);
            }
            return order;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取出库单详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmOutboundOrder(Integer id) {
        try {
            OutboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("出库单不存在");
            }

            // 只有待出库或出库中的状态才能确认
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                throw new RuntimeException("当前状态不能确认出库");
            }

            // 修改三：新增方法调用 - 出库确认时减少商品库存
            updateProductStockOnConfirm(id);

            order.setStatus(3); // 更新为已完成
            order.setUpdateTime(new Date());
            return updateById(order);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("确认出库失败: " + e.getMessage());
        }
    }

    /**
     * 修改四：新增方法 - 出库确认时减少商品库存
     * 这个方法会在确认出库时被调用，减少对应商品的库存数量
     */
    @Autowired
    private com.p2023115216demo.service.InventoryTransactionService inventoryTransactionService; // 修改：新增InventoryTransactionService注入
    private void updateProductStockOnConfirm(Integer orderId) {
        // 查询出库单
        OutboundOrder order = getById(orderId);

        // 查询出库单明细
        LambdaQueryWrapper<OutboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrderDetail::getOrderId, orderId);
        List<OutboundOrderDetail> details = detailMapper.selectList(wrapper);

        if (details != null && !details.isEmpty()) {
            for (OutboundOrderDetail detail : details) {
                // 查询商品信息
                Product product = productMapper.selectById(detail.getProductId());
                if (product != null) {
                    // 检查库存是否充足
                    int currentStock = product.getCurrentStock() != null ? product.getCurrentStock() : 0;
                    int outboundQuantity = detail.getQuantity();

                    if (currentStock < outboundQuantity) {
                        throw new RuntimeException("商品【" + product.getProductName() + "】库存不足，当前库存：" + currentStock + "，出库数量：" + outboundQuantity);
                    }

                    // 减少商品表库存
                    int newStock = currentStock - outboundQuantity;
                    product.setCurrentStock(newStock);
                    product.setUpdateTime(LocalDateTime.now());
                    productMapper.updateById(product);

                    // 修改：更新库存记录表
                    try {
                        inventoryRecordService.updateStockOnOutbound(
                                detail.getProductId(),
                                order.getWarehouseId(),
                                detail.getQuantity()
                        );
                        System.out.println("库存记录表更新：商品ID=" + product.getId() +
                                ", 仓库ID=" + order.getWarehouseId() +
                                ", 出库数量=" + detail.getQuantity());
                    } catch (Exception e) {
                        System.err.println("更新库存记录表失败: " + e.getMessage());
                    }

                    // 修改：新增 - 记录库存流水
                    try {
                        inventoryTransactionService.recordOutboundTransaction(
                                detail.getProductId(),
                                order.getWarehouseId(),
                                currentStock,  // 传递变动前的库存数量
                                detail.getQuantity(),
                                order.getOrderCode(),
                                "销售出库",
                                order.getCreateUser()  // 传递操作人
                        );
                        System.out.println("库存流水记录：商品ID=" + product.getId() +
                                ", 仓库ID=" + order.getWarehouseId() +
                                ", 变动前数量=" + currentStock +
                                ", 出库数量=" + detail.getQuantity() +
                                ", 单据号=" + order.getOrderCode());
                    } catch (Exception e) {
                        System.err.println("记录库存流水失败: " + e.getMessage());
                        // 这里可以记录日志，但不中断主要流程
                    }

                    // 日志记录
                    System.out.println("出库确认：商品ID=" + product.getId() +
                            ", 商品名称=" + product.getProductName() +
                            ", 出库数量=" + detail.getQuantity() +
                            ", 原库存=" + currentStock +
                            ", 新库存=" + newStock +
                            ", 仓库ID=" + product.getWarehouseId());
                } else {
                    throw new RuntimeException("商品不存在，ID：" + detail.getProductId());
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOutboundOrder(Integer id) {
        try {
            OutboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("出库单不存在");
            }

            // 只有待出库或出库中的状态才能取消
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                throw new RuntimeException("当前状态不能取消");
            }

            order.setStatus(4); // 更新为已取消
            order.setUpdateTime(new Date());
            return updateById(order);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("取消出库单失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> searchOutboundOrders(String keyword, Integer status, Integer orderType,
                                                    String startDate, String endDate, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            Page<OutboundOrder> pageParam = new Page<>(page, size);
            LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();

            // 关键词搜索
            if (keyword != null && !keyword.trim().isEmpty()) {
                wrapper.and(w -> w.like(OutboundOrder::getOrderCode, keyword)
                        .or().like(OutboundOrder::getWarehouseName, keyword)
                        .or().like(OutboundOrder::getShipperName, keyword));
            }

            // 状态筛选
            if (status != null) {
                wrapper.eq(OutboundOrder::getStatus, status);
            }

            // 出库类型筛选
            if (orderType != null) {
                wrapper.eq(OutboundOrder::getOrderType, orderType);
            }

            // 日期范围筛选
            if (startDate != null && endDate != null) {
                wrapper.ge(OutboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(OutboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 按创建时间倒序排列
            wrapper.orderByDesc(OutboundOrder::getCreateTime);

            // 执行分页查询
            Page<OutboundOrder> resultPage = page(pageParam, wrapper);

            result.put("success", true);
            result.put("data", resultPage.getRecords());
            result.put("total", resultPage.getTotal());
            result.put("current", resultPage.getCurrent());
            result.put("size", resultPage.getSize());
            result.put("pages", resultPage.getPages());

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "搜索出库单失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getOutboundStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 总出库单数
            long totalCount = count();

            // 2. 今日出库单数
            LambdaQueryWrapper<OutboundOrder> todayWrapper = new LambdaQueryWrapper<>();
            todayWrapper.eq(OutboundOrder::getStatus, 3); // 已完成
            List<OutboundOrder> todayOrders = list(todayWrapper);
            int todayCount = todayOrders.size();

            // 3. 计算今日总数量和总金额
            int todayQuantity = todayOrders.stream()
                    .mapToInt(OutboundOrder::getTotalQuantity)
                    .sum();

            BigDecimal todayAmount = todayOrders.stream()
                    .map(OutboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 待出库数量
            LambdaQueryWrapper<OutboundOrder> pendingWrapper = new LambdaQueryWrapper<>();
            pendingWrapper.eq(OutboundOrder::getStatus, 1); // 待出库
            long pendingCount = count(pendingWrapper);

            result.put("success", true);
            result.put("data", Map.of(
                    "totalCount", totalCount,
                    "todayCount", todayCount,
                    "todayQuantity", todayQuantity,
                    "todayAmount", todayAmount,
                    "pendingCount", pendingCount
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取统计概览失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getOutboundStatistics(String startDate, String endDate,
                                                     Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();

            // 只查询已完成的出库单
            wrapper.eq(OutboundOrder::getStatus, 3);

            // 仓库筛选
            if (warehouseId != null) {
                wrapper.eq(OutboundOrder::getWarehouseId, warehouseId);
            }

            // 货主筛选
            if (shipperId != null) {
                wrapper.eq(OutboundOrder::getShipperId, shipperId);
            }

            // 日期范围筛选
            if (startDate != null && endDate != null) {
                wrapper.ge(OutboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(OutboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 2. 查询数据
            List<OutboundOrder> orders = list(wrapper);

            // 3. 统计计算
            int orderCount = orders.size();
            int totalQuantity = orders.stream()
                    .mapToInt(OutboundOrder::getTotalQuantity)
                    .sum();

            BigDecimal totalAmount = orders.stream()
                    .map(OutboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 按出库类型统计
            Map<String, Object> typeStats = new HashMap<>();
            Map<Integer, Integer> typeCount = new HashMap<>();
            Map<Integer, Integer> typeQuantity = new HashMap<>();
            Map<Integer, BigDecimal> typeAmount = new HashMap<>();

            for (OutboundOrder order : orders) {
                Integer type = order.getOrderType();

                // 单数统计
                typeCount.put(type, typeCount.getOrDefault(type, 0) + 1);

                // 数量统计
                typeQuantity.put(type, typeQuantity.getOrDefault(type, 0) + order.getTotalQuantity());

                // 金额统计
                typeAmount.put(type, typeAmount.getOrDefault(type, BigDecimal.ZERO).add(order.getTotalAmount()));
            }

            typeStats.put("count", typeCount);
            typeStats.put("quantity", typeQuantity);
            typeStats.put("amount", typeAmount);

            result.put("success", true);
            result.put("data", Map.of(
                    "orderCount", orderCount,
                    "totalQuantity", totalQuantity,
                    "totalAmount", totalAmount,
                    "avgAmount", orderCount > 0 ? totalAmount.divide(new BigDecimal(orderCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO,
                    "typeStats", typeStats
            ));

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取统计报表失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getOutboundTypeDistribution(String startDate, String endDate,
                                                           Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrder::getStatus, 3); // 只统计已完成的

            // 日期筛选
            if (startDate != null && endDate != null) {
                wrapper.ge(OutboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(OutboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 仓库筛选
            if (warehouseId != null) {
                wrapper.eq(OutboundOrder::getWarehouseId, warehouseId);
            }

            // 货主筛选
            if (shipperId != null) {
                wrapper.eq(OutboundOrder::getShipperId, shipperId);
            }

            // 2. 查询数据
            List<OutboundOrder> orders = list(wrapper);

            // 3. 按出库类型统计
            Map<Integer, Map<String, Object>> typeMap = new HashMap<>();

            for (OutboundOrder order : orders) {
                Integer type = order.getOrderType();

                if (!typeMap.containsKey(type)) {
                    Map<String, Object> typeData = new HashMap<>();
                    typeData.put("orderCount", 0);
                    typeData.put("totalQuantity", 0);
                    typeData.put("totalAmount", BigDecimal.ZERO);
                    typeMap.put(type, typeData);
                }

                Map<String, Object> typeData = typeMap.get(type);
                typeData.put("orderCount", (Integer) typeData.get("orderCount") + 1);
                typeData.put("totalQuantity", (Integer) typeData.get("totalQuantity") + order.getTotalQuantity());
                typeData.put("totalAmount", ((BigDecimal) typeData.get("totalAmount")).add(order.getTotalAmount()));
            }

            // 4. 格式化返回数据
            List<Map<String, Object>> distributionData = new ArrayList<>();

            // 出库类型映射
            Map<Integer, String> typeNameMap = new HashMap<>();
            typeNameMap.put(1, "销售出库");
            typeNameMap.put(2, "退货出库");
            typeNameMap.put(3, "调拨出库");

            // 计算总数用于百分比
            int totalOrders = orders.size();
            int totalQuantity = orders.stream()
                    .mapToInt(OutboundOrder::getTotalQuantity)
                    .sum();
            BigDecimal totalAmount = orders.stream()
                    .map(OutboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            for (Map.Entry<Integer, Map<String, Object>> entry : typeMap.entrySet()) {
                Integer type = entry.getKey();
                Map<String, Object> typeData = entry.getValue();

                Map<String, Object> distribution = new HashMap<>();
                distribution.put("type", type);
                distribution.put("typeName", typeNameMap.getOrDefault(type, "其他出库"));
                distribution.put("orderCount", typeData.get("orderCount"));
                distribution.put("totalQuantity", typeData.get("totalQuantity"));
                distribution.put("totalAmount", typeData.get("totalAmount"));

                // 计算百分比
                if (totalOrders > 0) {
                    double orderPercent = ((Integer) typeData.get("orderCount") * 100.0) / totalOrders;
                    distribution.put("orderPercent", Math.round(orderPercent * 100.0) / 100.0);
                } else {
                    distribution.put("orderPercent", 0.0);
                }

                distributionData.add(distribution);
            }

            // 5. 按订单数排序（从高到低）
            distributionData.sort((a, b) -> {
                Integer countA = (Integer) a.get("orderCount");
                Integer countB = (Integer) b.get("orderCount");
                return countB.compareTo(countA);
            });

            result.put("success", true);
            result.put("data", distributionData);
            result.put("totalOrders", totalOrders);
            result.put("totalQuantity", totalQuantity);
            result.put("totalAmount", totalAmount);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取类型分布失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getOutboundProductRank(String startDate, String endDate, Integer limit,
                                                      Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<OutboundOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(OutboundOrder::getStatus, 3); // 已完成

            // 添加筛选条件
            if (startDate != null && endDate != null) {
                orderWrapper.ge(OutboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(OutboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            if (warehouseId != null) {
                orderWrapper.eq(OutboundOrder::getWarehouseId, warehouseId);
            }

            if (shipperId != null) {
                orderWrapper.eq(OutboundOrder::getShipperId, shipperId);
            }

            // 2. 查询出库单
            List<OutboundOrder> orders = list(orderWrapper);
            List<Integer> orderIds = orders.stream()
                    .map(OutboundOrder::getId)
                    .collect(Collectors.toList());

            // 3. 如果没有数据，返回空列表
            if (orderIds.isEmpty()) {
                result.put("success", true);
                result.put("data", new ArrayList<>());
                return result;
            }

            // 4. 查询出库明细，按商品统计
            LambdaQueryWrapper<OutboundOrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.in(OutboundOrderDetail::getOrderId, orderIds);
            List<OutboundOrderDetail> details = detailMapper.selectList(detailWrapper);

            // 5. 按商品分组统计
            Map<Integer, Map<String, Object>> productMap = new HashMap<>();

            for (OutboundOrderDetail detail : details) {
                Integer productId = detail.getProductId();
                String productName = detail.getProductName();

                if (!productMap.containsKey(productId)) {
                    Map<String, Object> productData = new HashMap<>();
                    productData.put("productId", productId);
                    productData.put("productName", productName);
                    productData.put("quantity", 0);
                    productData.put("amount", BigDecimal.ZERO);
                    productMap.put(productId, productData);
                }

                Map<String, Object> productData = productMap.get(productId);
                productData.put("quantity", (Integer) productData.get("quantity") + detail.getQuantity());
                productData.put("amount", ((BigDecimal) productData.get("amount")).add(detail.getAmount()));
            }

            // 6. 转换为列表并按数量排序
            List<Map<String, Object>> rankList = new ArrayList<>(productMap.values());
            rankList.sort((a, b) -> {
                Integer quantityA = (Integer) a.get("quantity");
                Integer quantityB = (Integer) b.get("quantity");
                return quantityB.compareTo(quantityA);
            });

            // 7. 限制返回条数
            if (limit != null && limit > 0 && rankList.size() > limit) {
                rankList = rankList.subList(0, limit);
            }

            // 8. 添加排名
            for (int i = 0; i < rankList.size(); i++) {
                rankList.get(i).put("rank", i + 1);
            }

            result.put("success", true);
            result.put("data", rankList);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取商品排行失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getOutboundShipperRank(String startDate, String endDate, Integer limit,
                                                      Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OutboundOrder::getStatus, 3); // 已完成

            // 添加筛选条件
            if (startDate != null && endDate != null) {
                wrapper.ge(OutboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(OutboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            if (warehouseId != null) {
                wrapper.eq(OutboundOrder::getWarehouseId, warehouseId);
            }

            if (shipperId != null) {
                wrapper.eq(OutboundOrder::getShipperId, shipperId);
            }

            // 2. 查询数据
            List<OutboundOrder> orders = list(wrapper);

            // 3. 按货主分组统计
            Map<Integer, Map<String, Object>> shipperMap = new HashMap<>();

            for (OutboundOrder order : orders) {
                Integer shipperIdValue = order.getShipperId();
                String shipperName = order.getShipperName();

                if (!shipperMap.containsKey(shipperIdValue)) {
                    Map<String, Object> shipperData = new HashMap<>();
                    shipperData.put("shipperId", shipperIdValue);
                    shipperData.put("shipperName", shipperName);
                    shipperData.put("orderCount", 0);
                    shipperData.put("quantity", 0);
                    shipperData.put("amount", BigDecimal.ZERO);
                    shipperMap.put(shipperIdValue, shipperData);
                }

                Map<String, Object> shipperData = shipperMap.get(shipperIdValue);
                shipperData.put("orderCount", (Integer) shipperData.get("orderCount") + 1);
                shipperData.put("quantity", (Integer) shipperData.get("quantity") + order.getTotalQuantity());
                shipperData.put("amount", ((BigDecimal) shipperData.get("amount")).add(order.getTotalAmount()));
            }

            // 4. 转换为列表并按金额排序
            List<Map<String, Object>> rankList = new ArrayList<>(shipperMap.values());
            rankList.sort((a, b) -> {
                BigDecimal amountA = (BigDecimal) a.get("amount");
                BigDecimal amountB = (BigDecimal) b.get("amount");
                return amountB.compareTo(amountA);
            });

            // 5. 限制返回条数
            if (limit != null && limit > 0 && rankList.size() > limit) {
                rankList = rankList.subList(0, limit);
            }

            // 6. 添加排名
            for (int i = 0; i < rankList.size(); i++) {
                rankList.get(i).put("rank", i + 1);
            }

            result.put("success", true);
            result.put("data", rankList);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取货主排行失败: " + e.getMessage());
        }

        return result;
    }

    // ========== 私有辅助方法 ==========

    /**
     * 生成出库单号
     */
    private String generateOrderCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStr = sdf.format(new Date());
        String randomStr = String.valueOf((int)(Math.random() * 900) + 100); // 3位随机数
        return "OUT" + timeStr + randomStr;
    }

    /**
     * 计算出库单总数量和总金额
     */
    private void calculateTotal(OutboundOrder outboundOrder) {
        if (outboundOrder.getDetails() != null && !outboundOrder.getDetails().isEmpty()) {
            int totalQuantity = 0;
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (OutboundOrderDetail detail : outboundOrder.getDetails()) {
                totalQuantity += detail.getQuantity() != null ? detail.getQuantity() : 0;
                if (detail.getAmount() != null) {
                    totalAmount = totalAmount.add(detail.getAmount());
                }
            }

            outboundOrder.setTotalQuantity(totalQuantity);
            outboundOrder.setTotalAmount(totalAmount);
        }
    }
}