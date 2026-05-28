package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.InboundOrder;
import com.p2023115216demo.entity.InboundOrderDetail;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.mapper.InboundOrderDetailMapper;
import com.p2023115216demo.mapper.InboundOrderMapper;
import com.p2023115216demo.mapper.ProductMapper;
import com.p2023115216demo.service.InboundOrderService;
import com.p2023115216demo.service.InventoryRecordService;
import com.p2023115216demo.service.InventoryTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 入库单服务实现类
 */
@Service
public class InboundOrderServiceImpl extends ServiceImpl<InboundOrderMapper, InboundOrder>
        implements InboundOrderService {

    @Autowired
    private InboundOrderDetailMapper detailMapper;

    // 修改一：添加ProductMapper
    @Autowired
    private ProductMapper productMapper;

    /**
     * 新增入库单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addInboundOrder(InboundOrder inboundOrder) {
        try {
            // 1. 生成入库单号
            String orderCode = generateOrderCode();
            inboundOrder.setOrderCode(orderCode);

            // 2. 设置创建时间
            inboundOrder.setCreateTime(new Date());
            inboundOrder.setUpdateTime(new Date());

            // 3. 计算总数量和总金额
            calculateTotal(inboundOrder);

            // 4. 保存主表
            boolean success = save(inboundOrder);
            if (!success) {
                return false;
            }

            // 5. 保存明细
            if (inboundOrder.getDetails() != null && !inboundOrder.getDetails().isEmpty()) {
                for (InboundOrderDetail detail : inboundOrder.getDetails()) {
                    detail.setOrderId(inboundOrder.getId());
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
            throw new RuntimeException("新增入库单失败: " + e.getMessage());
        }
    }

    /**
     * 修改入库单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateInboundOrder(InboundOrder inboundOrder) {
        try {
            // 1. 检查入库单是否存在
            InboundOrder existing = getById(inboundOrder.getId());
            if (existing == null) {
                throw new RuntimeException("入库单不存在");
            }

            // 2. 已完成的入库单不能修改
            if (existing.getStatus() == 3) {
                throw new RuntimeException("已完成的入库单不能修改");
            }

            // 3. 计算总数量和总金额
            calculateTotal(inboundOrder);

            // 4. 设置更新时间
            inboundOrder.setUpdateTime(new Date());

            // 5. 更新主表
            boolean success = updateById(inboundOrder);
            if (!success) {
                return false;
            }

            // 6. 更新明细：先删除旧明细，再插入新明细
            if (inboundOrder.getDetails() != null) {
                // 删除旧明细
                LambdaQueryWrapper<InboundOrderDetail> deleteWrapper = new LambdaQueryWrapper<>();
                deleteWrapper.eq(InboundOrderDetail::getOrderId, inboundOrder.getId());
                detailMapper.delete(deleteWrapper);

                // 插入新明细
                for (InboundOrderDetail detail : inboundOrder.getDetails()) {
                    detail.setOrderId(inboundOrder.getId());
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
            throw new RuntimeException("修改入库单失败: " + e.getMessage());
        }
    }

    /**
     * 删除入库单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteInboundOrder(Integer id) {
        try {
            // 1. 检查入库单是否存在
            InboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("入库单不存在");
            }

            // 2. 已完成的入库单不能删除
            if (order.getStatus() == 3) {
                throw new RuntimeException("已完成的入库单不能删除");
            }

            // 3. 先删除明细
            LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrderDetail::getOrderId, id);
            detailMapper.delete(wrapper);

            // 4. 再删除主表
            return removeById(id);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("删除入库单失败: " + e.getMessage());
        }
    }

    /**
     * 获取入库单详情
     */
    @Override
    public InboundOrder getInboundOrderDetail(Integer id) {
        try {
            InboundOrder order = getById(id);
            if (order != null) {
                // 查询明细
                LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(InboundOrderDetail::getOrderId, id);
                List<InboundOrderDetail> details = detailMapper.selectList(wrapper);
                order.setDetails(details);
            }
            return order;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取入库单详情失败: " + e.getMessage());
        }
    }

    /**
     * 确认入库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmInboundOrder(Integer id) {
        try {
            InboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("入库单不存在");
            }

            // 只有待入库或入库中的状态才能确认
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                throw new RuntimeException("当前状态不能确认入库");
            }

            // 更新商品库存
            updateProductStockOnConfirm(id);

            order.setStatus(3); // 更新为已完成
            order.setUpdateTime(new Date());
            return updateById(order);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("确认入库失败: " + e.getMessage());
        }
    }

    /**
     * 修改三：新增方法 - 入库确认时更新商品库存
     */
    @Autowired
    private InventoryRecordService inventoryRecordService;
    @Autowired
    private InventoryTransactionService inventoryTransactionService;
    private void updateProductStockOnConfirm(Integer orderId) {
        // 查询入库单
        InboundOrder order = getById(orderId);

        // 查询入库单明细
        LambdaQueryWrapper<InboundOrderDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InboundOrderDetail::getOrderId, orderId);
        List<InboundOrderDetail> details = detailMapper.selectList(wrapper);

        if (details != null && !details.isEmpty()) {
            for (InboundOrderDetail detail : details) {
                // 更新商品库存
                Product product = productMapper.selectById(detail.getProductId());
                if (product != null) {
                    // 增加库存
                    int currentStock = product.getCurrentStock() != null ? product.getCurrentStock() : 0;
                    int newStock = currentStock + detail.getQuantity();
                    product.setCurrentStock(newStock);

                    // 如果商品没有warehouse_id，或者为0，设置为入库单的仓库
                    if (product.getWarehouseId() == null || product.getWarehouseId() == 0) {
                        product.setWarehouseId(order.getWarehouseId());
                        System.out.println("设置商品仓库ID：商品ID=" + product.getId() +
                                ", 商品名称=" + product.getProductName() +
                                ", 仓库ID=" + order.getWarehouseId());
                    }

                    product.setUpdateTime(LocalDateTime.now());
                    productMapper.updateById(product);

                    // 修改二：新增 - 同时更新库存记录表
                    try {
                        inventoryRecordService.updateStockOnInbound(
                                detail.getProductId(),
                                order.getWarehouseId(),
                                detail.getQuantity()
                        );
                        System.out.println("库存记录表更新：商品ID=" + product.getId() +
                                ", 仓库ID=" + order.getWarehouseId() +
                                ", 入库数量=" + detail.getQuantity());
                    } catch (Exception e) {
                        System.err.println("更新库存记录表失败: " + e.getMessage());
                        // 这里可以记录日志，但不中断主要流程
                    }

                    // 修改：新增 - 记录库存流水
                    try {
                        inventoryTransactionService.recordInboundTransaction(
                                detail.getProductId(),
                                order.getWarehouseId(),
                                currentStock,  // 传递变动前的库存数量
                                detail.getQuantity(),
                                order.getOrderCode(),
                                "采购入库",
                                order.getCreateUser()  // 传递操作人
                        );
                        System.out.println("库存流水记录：商品ID=" + product.getId() +
                                ", 仓库ID=" + order.getWarehouseId() +
                                ", 变动前数量=" + currentStock +
                                ", 入库数量=" + detail.getQuantity() +
                                ", 单据号=" + order.getOrderCode());
                    } catch (Exception e) {
                        System.err.println("记录库存流水失败: " + e.getMessage());
                        // 这里可以记录日志，但不中断主要流程
                    }

                    // 日志记录
                    System.out.println("入库确认：商品ID=" + product.getId() +
                            ", 商品名称=" + product.getProductName() +
                            ", 入库数量=" + detail.getQuantity() +
                            ", 原库存=" + currentStock +
                            ", 新库存=" + newStock +
                            ", 仓库ID=" + product.getWarehouseId());
                }
            }
        }
    }

    /**
     * 取消入库单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelInboundOrder(Integer id) {
        try {
            InboundOrder order = getById(id);
            if (order == null) {
                throw new RuntimeException("入库单不存在");
            }

            // 只有待入库或入库中的状态才能取消
            if (order.getStatus() != 1 && order.getStatus() != 2) {
                throw new RuntimeException("当前状态不能取消");
            }

            order.setStatus(4); // 更新为已取消
            order.setUpdateTime(new Date());
            return updateById(order);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("取消入库单失败: " + e.getMessage());
        }
    }

    /**
     * 搜索入库单
     */
    @Override
    public Map<String, Object> searchInboundOrders(String keyword, Integer status, Integer orderType,
                                                   String startDate, String endDate, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            Page<InboundOrder> pageParam = new Page<>(page, size);
            LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();

            // 关键词搜索
            if (keyword != null && !keyword.trim().isEmpty()) {
                wrapper.and(w -> w.like(InboundOrder::getOrderCode, keyword)
                        .or().like(InboundOrder::getWarehouseName, keyword)
                        .or().like(InboundOrder::getShipperName, keyword));
            }

            // 状态筛选
            if (status != null) {
                wrapper.eq(InboundOrder::getStatus, status);
            }

            // 入库类型筛选
            if (orderType != null) {
                wrapper.eq(InboundOrder::getOrderType, orderType);
            }

            // 日期范围筛选
            if (startDate != null && endDate != null) {
                wrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 按创建时间倒序排列
            wrapper.orderByDesc(InboundOrder::getCreateTime);

            // 执行分页查询
            Page<InboundOrder> resultPage = page(pageParam, wrapper);

            result.put("success", true);
            result.put("data", resultPage.getRecords());
            result.put("total", resultPage.getTotal());
            result.put("current", resultPage.getCurrent());
            result.put("size", resultPage.getSize());
            result.put("pages", resultPage.getPages());

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "搜索入库单失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取入库统计概览
     */
    @Override
    public Map<String, Object> getInboundStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 总入库单数
            long totalCount = count();

            // 2. 今日入库单数
            LambdaQueryWrapper<InboundOrder> todayWrapper = new LambdaQueryWrapper<>();
            todayWrapper.eq(InboundOrder::getStatus, 3); // 已完成
            // 这里简化：查询所有已完成的，实际应该按当天日期筛选
            List<InboundOrder> todayOrders = list(todayWrapper);
            int todayCount = todayOrders.size();

            // 3. 计算今日总数量和总金额
            int todayQuantity = todayOrders.stream()
                    .mapToInt(InboundOrder::getTotalQuantity)
                    .sum();

            BigDecimal todayAmount = todayOrders.stream()
                    .map(InboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 待入库数量
            LambdaQueryWrapper<InboundOrder> pendingWrapper = new LambdaQueryWrapper<>();
            pendingWrapper.eq(InboundOrder::getStatus, 1); // 待入库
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

    /**
     * 获取入库统计报表
     */
    @Override
    public Map<String, Object> getInboundStatistics(String startDate, String endDate,
                                                    Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();

            // 只查询已完成的入库单
            wrapper.eq(InboundOrder::getStatus, 3);

            // 仓库筛选
            if (warehouseId != null) {
                wrapper.eq(InboundOrder::getWarehouseId, warehouseId);
            }

            // 货主筛选
            if (shipperId != null) {
                wrapper.eq(InboundOrder::getShipperId, shipperId);
            }

            // 日期范围筛选
            if (startDate != null && endDate != null) {
                wrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 2. 查询数据
            List<InboundOrder> orders = list(wrapper);

            // 3. 统计计算
            int orderCount = orders.size();
            int totalQuantity = orders.stream()
                    .mapToInt(InboundOrder::getTotalQuantity)
                    .sum();

            BigDecimal totalAmount = orders.stream()
                    .map(InboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 4. 按入库类型统计
            Map<String, Object> typeStats = new HashMap<>();
            Map<Integer, Integer> typeCount = new HashMap<>();
            Map<Integer, Integer> typeQuantity = new HashMap<>();
            Map<Integer, BigDecimal> typeAmount = new HashMap<>();

            for (InboundOrder order : orders) {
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

    /**
     * 获取入库趋势数据
     */
    @Override
    public Map<String, Object> getInboundTrend(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrder::getStatus, 3); // 已完成

            if (startDate != null && endDate != null) {
                wrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 2. 查询数据
            List<InboundOrder> orders = list(wrapper);

            // 3. 按日期分组统计
            Map<String, Map<String, Object>> dateMap = new TreeMap<>();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (InboundOrder order : orders) {
                String date = sdf.format(order.getCreateTime());

                if (!dateMap.containsKey(date)) {
                    Map<String, Object> dayData = new HashMap<>();
                    dayData.put("date", date);
                    dayData.put("count", 0);
                    dayData.put("quantity", 0);
                    dayData.put("amount", BigDecimal.ZERO);
                    dateMap.put(date, dayData);
                }

                Map<String, Object> dayData = dateMap.get(date);
                dayData.put("count", (Integer) dayData.get("count") + 1);
                dayData.put("quantity", (Integer) dayData.get("quantity") + order.getTotalQuantity());
                dayData.put("amount", ((BigDecimal) dayData.get("amount")).add(order.getTotalAmount()));
            }

            // 4. 转换为列表格式
            List<Map<String, Object>> trendData = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : dateMap.entrySet()) {
                trendData.add(entry.getValue());
            }

            // 5. 如果数据为空，生成模拟数据（作业演示用）
            if (trendData.isEmpty()) {
                trendData = generateMockTrendData(startDate, endDate);
            }

            result.put("success", true);
            result.put("data", trendData);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取趋势数据失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取入库商品排行
     */
    @Override
    public Map<String, Object> getInboundProductRank(String startDate, String endDate, Integer limit,
                                                     Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建入库单查询条件
            LambdaQueryWrapper<InboundOrder> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(InboundOrder::getStatus, 3); // 已完成

            // 添加仓库筛选条件
            if (warehouseId != null) {
                orderWrapper.eq(InboundOrder::getWarehouseId, warehouseId);
            }

            // 添加货主筛选条件
            if (shipperId != null) {
                orderWrapper.eq(InboundOrder::getShipperId, shipperId);
            }

            if (startDate != null && endDate != null) {
                orderWrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 2. 查询入库单
            List<InboundOrder> orders = list(orderWrapper);
            List<Integer> orderIds = orders.stream()
                    .map(InboundOrder::getId)
                    .collect(Collectors.toList());

            // 3. 如果没有数据，返回空列表
            if (orderIds.isEmpty()) {
                result.put("success", true);
                result.put("data", new ArrayList<>());
                return result;
            }

            // 4. 查询入库明细，按商品统计
            LambdaQueryWrapper<InboundOrderDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.in(InboundOrderDetail::getOrderId, orderIds);
            List<InboundOrderDetail> details = detailMapper.selectList(detailWrapper);

            // 5. 按商品分组统计
            Map<Integer, Map<String, Object>> productMap = new HashMap<>();

            for (InboundOrderDetail detail : details) {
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

    /**
     * 获取入库货主排行
     */
    @Override
    public Map<String, Object> getInboundShipperRank(String startDate, String endDate, Integer limit,
                                                     Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 构建查询条件
            LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrder::getStatus, 3); // 已完成

            // 添加仓库筛选条件
            if (warehouseId != null) {
                wrapper.eq(InboundOrder::getWarehouseId, warehouseId);
            }

            // 添加货主筛选条件（如果要排除特定货主，这里可以调整）
            if (shipperId != null) {
                // 如果是查询特定货主排行，可以只查这个货主
                wrapper.eq(InboundOrder::getShipperId, shipperId);
            }

            if (startDate != null && endDate != null) {
                wrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 2. 查询数据
            List<InboundOrder> orders = list(wrapper);

            // 3. 按货主分组统计
            Map<Integer, Map<String, Object>> shipperMap = new HashMap<>();

            for (InboundOrder order : orders) {
                Integer shipperIdItem = order.getShipperId();
                String shipperName = order.getShipperName();

                if (!shipperMap.containsKey(shipperIdItem)) {
                    Map<String, Object> shipperData = new HashMap<>();
                    shipperData.put("shipperId", shipperIdItem);
                    shipperData.put("shipperName", shipperName);
                    shipperData.put("orderCount", 0);
                    shipperData.put("quantity", 0);
                    shipperData.put("amount", BigDecimal.ZERO);
                    shipperMap.put(shipperIdItem, shipperData);
                }

                Map<String, Object> shipperData = shipperMap.get(shipperIdItem);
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
     * 生成入库单号
     */
    private String generateOrderCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStr = sdf.format(new Date());
        String randomStr = String.valueOf((int)(Math.random() * 900) + 100); // 3位随机数
        return "IN" + timeStr + randomStr;
    }

    /**
     * 计算入库单总数量和总金额
     */
    private void calculateTotal(InboundOrder inboundOrder) {
        if (inboundOrder.getDetails() != null && !inboundOrder.getDetails().isEmpty()) {
            int totalQuantity = 0;
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (InboundOrderDetail detail : inboundOrder.getDetails()) {
                totalQuantity += detail.getQuantity() != null ? detail.getQuantity() : 0;
                if (detail.getAmount() != null) {
                    totalAmount = totalAmount.add(detail.getAmount());
                }
            }

            inboundOrder.setTotalQuantity(totalQuantity);
            inboundOrder.setTotalAmount(totalAmount);
        }
    }

    /**
     * 生成模拟趋势数据（作业演示用）
     */
    private List<Map<String, Object>> generateMockTrendData(String startDate, String endDate) {
        List<Map<String, Object>> mockData = new ArrayList<>();

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(start);

            while (!calendar.getTime().after(end)) {
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", sdf.format(calendar.getTime()));
                dayData.put("count", (int)(Math.random() * 5) + 1);
                dayData.put("quantity", (int)(Math.random() * 100) + 10);
                dayData.put("amount", new BigDecimal(Math.random() * 5000 + 1000).setScale(2, BigDecimal.ROUND_HALF_UP));

                mockData.add(dayData);
                calendar.add(Calendar.DATE, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return mockData;
    }

    @Override
    public Map<String, Object> getInboundTypeDistribution(String startDate, String endDate,
                                                          Integer warehouseId, Integer shipperId) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 构建查询条件
            LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(InboundOrder::getStatus, 3); // 只统计已完成的

            // 添加仓库筛选条件
            if (warehouseId != null) {
                wrapper.eq(InboundOrder::getWarehouseId, warehouseId);
            }

            // 添加货主筛选条件
            if (shipperId != null) {
                wrapper.eq(InboundOrder::getShipperId, shipperId);
            }

            if (startDate != null && endDate != null) {
                wrapper.ge(InboundOrder::getCreateTime, startDate + " 00:00:00")
                        .le(InboundOrder::getCreateTime, endDate + " 23:59:59");
            }

            // 查询数据
            List<InboundOrder> orders = list(wrapper);

            // 按入库类型统计
            Map<Integer, Map<String, Object>> typeMap = new HashMap<>();

            for (InboundOrder order : orders) {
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

            // 格式化返回数据
            List<Map<String, Object>> distributionData = new ArrayList<>();

            // 入库类型映射
            Map<Integer, String> typeNameMap = new HashMap<>();
            typeNameMap.put(1, "采购入库");
            typeNameMap.put(2, "退货入库");
            typeNameMap.put(3, "调拨入库");

            // 计算总数用于百分比
            int totalOrders = orders.size();
            int totalQuantity = orders.stream()
                    .mapToInt(InboundOrder::getTotalQuantity)
                    .sum();
            BigDecimal totalAmount = orders.stream()
                    .map(InboundOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            for (Map.Entry<Integer, Map<String, Object>> entry : typeMap.entrySet()) {
                Integer type = entry.getKey();
                Map<String, Object> typeData = entry.getValue();

                Map<String, Object> distribution = new HashMap<>();
                distribution.put("type", type);
                distribution.put("typeName", typeNameMap.getOrDefault(type, "其他入库"));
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

            // 按订单数排序（从高到低）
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
            result.put("success", false);
            result.put("message", "获取类型分布失败: " + e.getMessage());
        }

        return result;
    }
}