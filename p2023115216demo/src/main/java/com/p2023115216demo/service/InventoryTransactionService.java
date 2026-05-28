package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.InventoryTransaction;

import java.util.Map;

/**
 * 库存流水服务接口
 */
public interface InventoryTransactionService extends IService<InventoryTransaction> {

    /**搜索库存流水记录*/
    Map<String, Object> searchTransactions(Map<String, Object> params, Integer page, Integer size);

    /**获取商品库存流水明细*/
    Map<String, Object> getProductTransactions(Integer productId, Integer page, Integer size);

    /**记录库存流水*/
    boolean recordTransaction(InventoryTransaction transaction);

    /**记录入库流水*/
    boolean recordInboundTransaction(Integer productId, Integer warehouseId,
                                     Integer beforeQuantity, Integer changeQuantity, 
                                     String orderCode, String remark, String createUser);

    /**记录出库流水*/
    boolean recordOutboundTransaction(Integer productId, Integer warehouseId,
                                      Integer beforeQuantity, Integer changeQuantity, 
                                      String orderCode, String remark, String createUser);

    /**获取库存流水统计*/
    Map<String, Object> getTransactionStats(String startDate, String endDate);
}