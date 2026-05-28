package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.InventoryTransaction;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.entity.Warehouse;
import com.p2023115216demo.mapper.InventoryTransactionMapper;
import com.p2023115216demo.mapper.ProductMapper;
import com.p2023115216demo.mapper.WarehouseMapper;
import com.p2023115216demo.service.InventoryRecordService;
import com.p2023115216demo.service.InventoryTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存流水服务实现类
 */
@Service
public class InventoryTransactionServiceImpl extends ServiceImpl<InventoryTransactionMapper, InventoryTransaction>
        implements InventoryTransactionService {

    @Autowired
    private InventoryTransactionMapper transactionMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private WarehouseMapper warehouseMapper;
    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Override
    public Map<String, Object> searchTransactions(Map<String, Object> params, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            cleanDateParams(params);

            // 创建分页对象
            Page<InventoryTransaction> pageObj = new Page<>(page, size);
            Page<InventoryTransaction> transactionPage = transactionMapper.selectTransactionPage(pageObj, params);

            // 转换流水类型和订单类型为文字
            List<InventoryTransaction> records = transactionPage.getRecords();
            for (InventoryTransaction record : records) {
                record.setTransactionTypeName(getTransactionTypeName(record.getTransactionType()));
                record.setOrderTypeName(getOrderTypeName(record.getOrderType()));
            }

            result.put("success", true);
            result.put("data", records);
            result.put("total", transactionPage.getTotal());
            result.put("pages", transactionPage.getPages());
            result.put("current", transactionPage.getCurrent());
            result.put("size", transactionPage.getSize());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Map<String, Object> getProductTransactions(Integer productId, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("productId", productId);

            // 修改三：清理日期参数
            cleanDateParams(params);

            return searchTransactions(params, page, size);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取商品流水失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordTransaction(InventoryTransaction transaction) {
        try {
            // 生成流水号
            String transactionCode = generateTransactionCode();
            transaction.setTransactionCode(transactionCode);

            // 设置默认操作人（实际从登录信息获取）
            if (transaction.getCreateUser() == null) {
                transaction.setCreateUser("admin");
            }

            return this.save(transaction);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("记录库存流水失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordInboundTransaction(Integer productId, Integer warehouseId,
                                            Integer beforeQuantity, Integer changeQuantity, 
                                            String orderCode, String remark, String createUser) {
        try {
            // 获取商品信息
            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在，ID：" + productId);
            }
            
            // 获取仓库信息
            Warehouse warehouse = warehouseMapper.selectById(warehouseId);
            if (warehouse == null) {
                throw new RuntimeException("仓库不存在，ID：" + warehouseId);
            }
            
            // 计算变动后数量
            int afterQuantity = beforeQuantity + changeQuantity;
            
            // 创建库存流水实体
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setTransactionType(1);  // 1-入库流水
            transaction.setProductId(productId);
            transaction.setProductCode(product.getProductCode());  // 商品编码
            transaction.setProductName(product.getProductName());  // 商品名称
            transaction.setWarehouseId(warehouseId);
            transaction.setWarehouseName(warehouse.getWarehouseName());  // 仓库名称
            transaction.setBeforeQuantity(beforeQuantity);  // 变动前数量（从参数获取）
            transaction.setChangeQuantity(changeQuantity);  // 变动数量
            transaction.setAfterQuantity(afterQuantity);  // 变动后数量
            transaction.setOrderType(1);  // 1-入库单
            transaction.setOrderCode(orderCode);
            transaction.setRemark(remark);
            transaction.setCreateUser(createUser != null ? createUser : "system");  // 操作人

            return recordTransaction(transaction);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("记录入库流水失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordOutboundTransaction(Integer productId, Integer warehouseId,
                                            Integer beforeQuantity, Integer changeQuantity, 
                                            String orderCode, String remark, String createUser) {
        try {
            // 获取商品信息
            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在，ID：" + productId);
            }
            
            // 获取仓库信息
            Warehouse warehouse = warehouseMapper.selectById(warehouseId);
            if (warehouse == null) {
                throw new RuntimeException("仓库不存在，ID：" + warehouseId);
            }
            
            // 计算变动后数量（出库数量为负数）
            int afterQuantity = beforeQuantity - changeQuantity;
            
            // 创建库存流水实体
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setTransactionType(2);  // 2-出库流水
            transaction.setProductId(productId);
            transaction.setProductCode(product.getProductCode());  // 商品编码
            transaction.setProductName(product.getProductName());  // 商品名称
            transaction.setWarehouseId(warehouseId);
            transaction.setWarehouseName(warehouse.getWarehouseName());  // 仓库名称
            transaction.setBeforeQuantity(beforeQuantity);  // 变动前数量（从参数获取）
            transaction.setChangeQuantity(-changeQuantity);  // 出库为负数
            transaction.setAfterQuantity(afterQuantity);  // 变动后数量
            transaction.setOrderType(2);  // 2-出库单
            transaction.setOrderCode(orderCode);
            transaction.setRemark(remark);
            transaction.setCreateUser(createUser != null ? createUser : "system");  // 操作人

            return recordTransaction(transaction);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("记录出库流水失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTransactionStats(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> stats = new HashMap<>();

            // 构建查询条件
            QueryWrapper<InventoryTransaction> wrapper = new QueryWrapper<>();

            // 安全处理日期范围查询
            if (isValidDate(startDate) && isValidDate(endDate)) {
                wrapper.between("create_time", startDate + " 00:00:00", endDate + " 23:59:59");
            } else if (isValidDate(startDate)) {
                wrapper.ge("create_time", startDate + " 00:00:00");
            } else if (isValidDate(endDate)) {
                wrapper.le("create_time", endDate + " 23:59:59");
            }

            // 总流水记录数
            long totalCount = this.count(wrapper);
            stats.put("totalCount", totalCount);

            // 按类型统计
            Map<Integer, Long> typeCount = new HashMap<>();
            List<Map<String, Object>> typeList = this.listMaps(
                    wrapper.select("transaction_type", "count(*) as count")
                            .groupBy("transaction_type")
            );

            for (Map<String, Object> typeMap : typeList) {
                Integer type = (Integer) typeMap.get("transaction_type");
                Long count = (Long) typeMap.get("count");
                typeCount.put(type, count);
            }

            stats.put("typeCount", typeCount);

            // 入库总数量
            QueryWrapper<InventoryTransaction> inboundWrapper = new QueryWrapper<>();
            inboundWrapper.eq("transaction_type", 1);  // 入库

            if (isValidDate(startDate) && isValidDate(endDate)) {
                inboundWrapper.between("create_time", startDate + " 00:00:00", endDate + " 23:59:59");
            }

            List<InventoryTransaction> inboundList = this.list(inboundWrapper);
            int inboundQuantity = inboundList.stream()
                    .mapToInt(InventoryTransaction::getChangeQuantity)
                    .sum();
            stats.put("inboundQuantity", inboundQuantity);

            // 出库总数量
            QueryWrapper<InventoryTransaction> outboundWrapper = new QueryWrapper<>();
            outboundWrapper.eq("transaction_type", 2);  // 出库

            if (isValidDate(startDate) && isValidDate(endDate)) {
                outboundWrapper.between("create_time", startDate + " 00:00:00", endDate + " 23:59:59");
            }

            List<InventoryTransaction> outboundList = this.list(outboundWrapper);
            int outboundQuantity = outboundList.stream()
                    .mapToInt(InventoryTransaction::getChangeQuantity)
                    .map(Math::abs)  // 取绝对值
                    .sum();
            stats.put("outboundQuantity", outboundQuantity);

            result.put("success", true);
            result.put("data", stats);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取流水统计失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 生成流水号
     */
    private String generateTransactionCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
        String timeStr = sdf.format(new Date());
        return "TX" + timeStr;
    }

    /**
     * 获取流水类型名称
     */
    private String getTransactionTypeName(Integer type) {
        Map<Integer, String> typeMap = new HashMap<>();
        typeMap.put(1, "入库");
        typeMap.put(2, "出库");
        typeMap.put(3, "盘点调整");
        typeMap.put(4, "移库");
        typeMap.put(5, "报损");
        return typeMap.getOrDefault(type, "未知");
    }

    /**
     * 获取订单类型名称
     */
    private String getOrderTypeName(Integer type) {
        Map<Integer, String> typeMap = new HashMap<>();
        typeMap.put(1, "入库单");
        typeMap.put(2, "出库单");
        typeMap.put(3, "盘点单");
        return typeMap.getOrDefault(type, "其他");
    }

    /**
     * 清理日期参数 - 修改五：新增方法，确保不会传递空字符串
     */
    private void cleanDateParams(Map<String, Object> params) {
        // 检查并清理startDate
        if (params.containsKey("startDate")) {
            Object startDate = params.get("startDate");
            if (startDate == null || startDate.toString().trim().isEmpty()) {
                params.remove("startDate");
            }
        }

        // 检查并清理endDate
        if (params.containsKey("endDate")) {
            Object endDate = params.get("endDate");
            if (endDate == null || endDate.toString().trim().isEmpty()) {
                params.remove("endDate");
            }
        }
    }

    /**
     * 检查日期是否有效 - 修改六：新增方法
     */
    private boolean isValidDate(String date) {
        return date != null && !date.trim().isEmpty();
    }
}