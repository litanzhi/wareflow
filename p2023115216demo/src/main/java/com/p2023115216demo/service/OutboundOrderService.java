package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.OutboundOrder;

import java.util.Map;

public interface OutboundOrderService extends IService<OutboundOrder> {

    // 新增出库单（包含明细）
    boolean addOutboundOrder(OutboundOrder outboundOrder);

    // 修改出库单
    boolean updateOutboundOrder(OutboundOrder outboundOrder);

    // 删除出库单
    boolean deleteOutboundOrder(Integer id);

    // 获取出库单详情（包含明细）
    OutboundOrder getOutboundOrderDetail(Integer id);

    // 确认出库（更新状态）
    boolean confirmOutboundOrder(Integer id);

    // 取消出库单
    boolean cancelOutboundOrder(Integer id);

    // 搜索出库单
    Map<String, Object> searchOutboundOrders(String keyword, Integer status, Integer orderType,
                                             String startDate, String endDate, Integer page, Integer size);

    // 获取出库统计概览
    Map<String, Object> getOutboundStats();

    // 获取出库统计报表
    Map<String, Object> getOutboundStatistics(String startDate, String endDate,
                                              Integer warehouseId, Integer shipperId);

    // 获取出库类型分布统计
    Map<String, Object> getOutboundTypeDistribution(String startDate, String endDate,
                                                    Integer warehouseId, Integer shipperId);

    // 获取出库商品排行
    Map<String, Object> getOutboundProductRank(String startDate, String endDate, Integer limit,
                                               Integer warehouseId, Integer shipperId);

    // 获取出库货主排行
    Map<String, Object> getOutboundShipperRank(String startDate, String endDate, Integer limit,
                                               Integer warehouseId, Integer shipperId);
}