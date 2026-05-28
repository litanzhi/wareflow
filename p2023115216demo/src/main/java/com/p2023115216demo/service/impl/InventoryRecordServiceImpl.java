package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.InventoryRecord;
import com.p2023115216demo.mapper.InventoryRecordMapper;
import com.p2023115216demo.service.InventoryRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 库存记录服务实现类
 */
@Service
public class InventoryRecordServiceImpl extends ServiceImpl<InventoryRecordMapper, InventoryRecord>
        implements InventoryRecordService {

    @Autowired
    private InventoryRecordMapper inventoryRecordMapper;
    
    // 修改：添加ProductMapper注入
    @Autowired
    private com.p2023115216demo.mapper.ProductMapper productMapper;
    
    // 修改：添加WarehouseMapper和ShipperMapper注入
    @Autowired
    private com.p2023115216demo.mapper.WarehouseMapper warehouseMapper;
    @Autowired
    private com.p2023115216demo.mapper.ShipperMapper shipperMapper;

    @Override
    public Map<String, Object> searchInventoryRecords(Map<String, Object> params, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 创建分页对象
            Page<InventoryRecord> pageObj = new Page<>(page, size);
            Page<InventoryRecord> recordPage = inventoryRecordMapper.selectInventoryRecordPage(pageObj, params);

            result.put("success", true);
            result.put("data", recordPage.getRecords());
            result.put("total", recordPage.getTotal());
            result.put("pages", recordPage.getPages());
            result.put("current", recordPage.getCurrent());
            result.put("size", recordPage.getSize());

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Map<String, Object> getInventoryRecordStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> stats = inventoryRecordMapper.selectInventoryStats();

            // 补充其他统计信息
            QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
            long totalRecords = this.count(queryWrapper);
            stats.put("totalRecords", totalRecords);

            result.put("success", true);
            result.put("data", stats);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取统计失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStockOnInbound(Integer productId, Integer warehouseId, Integer quantity) {
        try {
            // 查询商品信息
            com.p2023115216demo.entity.Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在，ID：" + productId);
            }
            
            // 查询仓库信息
            com.p2023115216demo.entity.Warehouse warehouse = warehouseMapper.selectById(warehouseId);
            
            // 查询货主信息
            com.p2023115216demo.entity.Shipper shipper = shipperMapper.selectById(product.getShipperId());

            QueryWrapper<InventoryRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("product_id", productId);
            wrapper.eq("warehouse_id", warehouseId);

            InventoryRecord record = this.getOne(wrapper);

            if (record == null) {
                // 如果记录不存在，创建新记录
                record = new InventoryRecord();
                record.setProductId(productId);
                record.setProductCode(product.getProductCode()); // 设置商品编码
                record.setProductName(product.getProductName()); // 设置商品名称
                record.setWarehouseId(warehouseId);
                record.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : ""); // 设置仓库名称
                record.setShipperId(product.getShipperId()); // 设置货主ID
                record.setShipperName(shipper != null ? shipper.getShipperName() : ""); // 设置货主名称
                record.setCurrentStock(quantity);
                record.setInboundQuantity(quantity);
                // 修改：使用商品的库存参数，而不是默认值
                record.setMinStock(product.getMinStock());
                record.setMaxStock(product.getMaxStock());
                record.setSafetyStock(product.getSafetyStock());
                record.setLastInboundTime(new Date());
                record.setUpdateTime(new Date());
                
                // 检查并设置初始库存状态
                checkStockStatus(record);
                
                return this.save(record);
            } else {
                // 更新现有记录
                int newStock = record.getCurrentStock() + quantity;
                record.setCurrentStock(newStock);
                record.setInboundQuantity(record.getInboundQuantity() + quantity);
                record.setLastInboundTime(new Date());
                record.setUpdateTime(new Date());
                record.setProductCode(product.getProductCode()); // 更新商品编码
                record.setProductName(product.getProductName()); // 更新商品名称
                record.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : ""); // 更新仓库名称
                record.setShipperId(product.getShipperId()); // 更新货主ID
                record.setShipperName(shipper != null ? shipper.getShipperName() : ""); // 更新货主名称

                // 检查库存状态
                checkStockStatus(record);

                return this.updateById(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("入库更新库存失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStockOnOutbound(Integer productId, Integer warehouseId, Integer quantity) {
        try {
            // 修改：查询商品信息
            com.p2023115216demo.entity.Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在，ID：" + productId);
            }
            
            // 修改：查询仓库信息
            com.p2023115216demo.entity.Warehouse warehouse = warehouseMapper.selectById(warehouseId);
            
            // 修改：查询货主信息
            com.p2023115216demo.entity.Shipper shipper = shipperMapper.selectById(product.getShipperId());
            
            QueryWrapper<InventoryRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("product_id", productId);
            wrapper.eq("warehouse_id", warehouseId);

            InventoryRecord record = this.getOne(wrapper);

            if (record == null) {
                throw new RuntimeException("商品库存记录不存在");
            }

            // 检查库存是否充足
            if (record.getCurrentStock() < quantity) {
                throw new RuntimeException("库存不足，当前库存: " + record.getCurrentStock() + ", 需要出库: " + quantity);
            }

            // 更新库存
            int newStock = record.getCurrentStock() - quantity;
            record.setCurrentStock(newStock);
            record.setOutboundQuantity(record.getOutboundQuantity() + quantity);
            record.setLastOutboundTime(new Date());
            record.setUpdateTime(new Date());
            // 修改：更新商品信息
            record.setProductCode(product.getProductCode());
            record.setProductName(product.getProductName());
            record.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : ""); // 更新仓库名称
            record.setShipperId(product.getShipperId());
            record.setShipperName(shipper != null ? shipper.getShipperName() : ""); // 更新货主名称

            // 检查库存状态
            checkStockStatus(record);

            return this.updateById(record);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("出库更新库存失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStockOnAdjust(Integer productId, Integer warehouseId, Integer quantity) {
        try {
            // 修改：查询商品信息
            com.p2023115216demo.entity.Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new RuntimeException("商品不存在，ID：" + productId);
            }
            
            // 修改：查询仓库信息
            com.p2023115216demo.entity.Warehouse warehouse = warehouseMapper.selectById(warehouseId);
            
            // 修改：查询货主信息
            com.p2023115216demo.entity.Shipper shipper = shipperMapper.selectById(product.getShipperId());
            
            QueryWrapper<InventoryRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("product_id", productId);
            wrapper.eq("warehouse_id", warehouseId);

            InventoryRecord record = this.getOne(wrapper);

            if (record == null) {
                throw new RuntimeException("商品库存记录不存在");
            }

            // 更新库存（盘点调整可能是增加或减少）
            int newStock = record.getCurrentStock() + quantity;
            record.setCurrentStock(newStock);
            record.setAdjustQuantity(record.getAdjustQuantity() + Math.abs(quantity));
            record.setUpdateTime(new Date());
            // 修改：更新商品、仓库和货主信息
            record.setProductCode(product.getProductCode());
            record.setProductName(product.getProductName());
            record.setWarehouseName(warehouse != null ? warehouse.getWarehouseName() : "");
            record.setShipperId(product.getShipperId());
            record.setShipperName(shipper != null ? shipper.getShipperName() : "");

            // 检查库存状态
            checkStockStatus(record);

            return this.updateById(record);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("盘点调整库存失败: " + e.getMessage());
        }
    }

    @Override
    public boolean checkAndUpdateStockStatus(Integer id) {
        try {
            InventoryRecord record = this.getById(id);
            if (record == null) {
                throw new RuntimeException("库存记录不存在");
            }

            return checkStockStatus(record);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("检查库存状态失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> batchCheckStockStatus() {
        Map<String, Object> result = new HashMap<>();

        try {
            int updatedCount = 0;
            int lowStockCount = 0;
            int overStockCount = 0;

            // 查询所有库存记录
            QueryWrapper<InventoryRecord> wrapper = new QueryWrapper<>();
            wrapper.orderByAsc("id");

            // 这里简单处理，实际项目中应该分页处理大量数据
            for (InventoryRecord record : this.list(wrapper)) {
                if (checkStockStatus(record)) {
                    updatedCount++;

                    if (record.getStockStatus() == 2) {
                        lowStockCount++;
                    } else if (record.getStockStatus() == 3) {
                        overStockCount++;
                    }
                }
            }

            result.put("success", true);
            result.put("message", "批量检查完成");
            result.put("updatedCount", updatedCount);
            result.put("lowStockCount", lowStockCount);
            result.put("overStockCount", overStockCount);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量检查失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public Map<String, Object> getProductStockDetail(Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 根据记录ID查询，确保只返回一条记录
            InventoryRecord record = this.getById(id);

            if (record == null) {
                result.put("success", false);
                result.put("message", "该库存记录不存在");
                return result;
            }

            // 获取库存流水信息（这里简化，实际应该查询库存流水表）
            Map<String, Object> detail = new HashMap<>();
            detail.put("inventoryRecord", record);
            detail.put("recentInbound", record.getInboundQuantity());
            detail.put("recentOutbound", record.getOutboundQuantity());
            detail.put("recentAdjust", record.getAdjustQuantity());

            // 计算库存周转率（简化版）
            if (record.getInboundQuantity() + record.getOutboundQuantity() > 0) {
                double turnoverRate = (double) record.getOutboundQuantity() /
                        (record.getCurrentStock() + record.getOutboundQuantity());
                detail.put("turnoverRate", Math.round(turnoverRate * 100.0) / 100.0);
            } else {
                detail.put("turnoverRate", 0.0);
            }

            result.put("success", true);
            result.put("data", detail);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取库存详情失败: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 检查并更新库存状态
     */
    private boolean checkStockStatus(InventoryRecord record) {
        int oldStatus = record.getStockStatus();
        int newStatus = 1; // 默认正常

        if (record.getCurrentStock() < record.getMinStock()) {
            newStatus = 2; // 库存不足
        } else if (record.getCurrentStock() > record.getMaxStock()) {
            newStatus = 3; // 库存超量
        }

        // 设置新状态，无论是否变化
        record.setStockStatus(newStatus);
        record.setUpdateTime(new Date());
        
        // 对于已存在的记录，需要调用updateById更新
        if (record.getId() != null) {
            return this.updateById(record);
        }
        
        // 对于新记录，返回true表示状态已设置，不需要额外更新
        return true;
    }
}