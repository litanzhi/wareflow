package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.InventoryRecord;

import java.util.Map;

/**
 * 库存记录服务接口
 */
public interface InventoryRecordService extends IService<InventoryRecord> {

    /**搜索库存记录*/
    Map<String, Object> searchInventoryRecords(Map<String, Object> params, Integer page, Integer size);

    /**获取库存统计概览*/
    Map<String, Object> getInventoryRecordStats();

    /**更新库存数量（入库时调用）*/
    boolean updateStockOnInbound(Integer productId, Integer warehouseId, Integer quantity);

    /**更新库存数量（出库时调用）*/
    boolean updateStockOnOutbound(Integer productId, Integer warehouseId, Integer quantity);

    /**更新库存数量（盘点调整时调用）*/
    boolean updateStockOnAdjust(Integer productId, Integer warehouseId, Integer quantity);

    /**检查库存状态（更新预警状态）*/
    boolean checkAndUpdateStockStatus(Integer id);

    /**批量检查库存状态*/
    Map<String, Object> batchCheckStockStatus();

    /**获取库存明细（按商品）*/
    Map<String, Object> getProductStockDetail(Integer productId);
}