package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.InboundOrder;

import java.util.Map;

/**
 * 入库单服务接口
 */
public interface InboundOrderService extends IService<InboundOrder> {

    /**
     * 新增入库单（包含明细）
     * @param inboundOrder 入库单数据
     * @return 是否成功
     */
    boolean addInboundOrder(InboundOrder inboundOrder);

    /**
     * 修改入库单
     * @param inboundOrder 入库单数据
     * @return 是否成功
     */
    boolean updateInboundOrder(InboundOrder inboundOrder);

    /**
     * 删除入库单
     * @param id 入库单ID
     * @return 是否成功
     */
    boolean deleteInboundOrder(Integer id);

    /**
     * 获取入库单详情（包含明细）
     * @param id 入库单ID
     * @return 入库单详情
     */
    InboundOrder getInboundOrderDetail(Integer id);

    /**
     * 确认入库（更新状态为已完成）
     * @param id 入库单ID
     * @return 是否成功
     */
    boolean confirmInboundOrder(Integer id);

    /**
     * 取消入库单
     * @param id 入库单ID
     * @return 是否成功
     */
    boolean cancelInboundOrder(Integer id);

    /**
     * 搜索入库单
     * @param keyword 关键词
     * @param status 状态
     * @param orderType 入库类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param page 页码
     * @param size 每页大小
     * @return 搜索结果
     */
    Map<String, Object> searchInboundOrders(String keyword, Integer status, Integer orderType,
                                            String startDate, String endDate, Integer page, Integer size);

    /**
     * 获取入库统计概览
     * @return 统计概览数据
     */
    Map<String, Object> getInboundStats();

    /**
     * 获取入库统计报表数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param warehouseId 仓库ID
     * @param shipperId 货主ID
     * @return 统计报表数据
     */
    Map<String, Object> getInboundStatistics(String startDate, String endDate,
                                             Integer warehouseId, Integer shipperId);

    /**
     * 获取入库趋势数据（按天统计）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据
     */
    Map<String, Object> getInboundTrend(String startDate, String endDate);

    /**
     * 获取入库商品排行
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param limit 限制条数
     * @param warehouseId 仓库ID筛选
     * @param shipperId 货主ID筛选
     * @return 商品排行数据
     */
    Map<String, Object> getInboundProductRank(String startDate, String endDate, Integer limit,
                                              Integer warehouseId, Integer shipperId);

    /**
     * 获取入库货主排行
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param limit 限制条数
     * @param warehouseId 仓库ID筛选
     * @param shipperId 货主ID筛选
     * @return 货主排行数据
     */
    Map<String, Object> getInboundShipperRank(String startDate, String endDate, Integer limit,
                                              Integer warehouseId, Integer shipperId);

    /**
     * 获取入库类型分布统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param warehouseId 仓库ID筛选
     * @param shipperId 货主ID筛选
     * @return 类型分布数据
     */
    Map<String, Object> getInboundTypeDistribution(String startDate, String endDate,
                                                   Integer warehouseId, Integer shipperId);
}