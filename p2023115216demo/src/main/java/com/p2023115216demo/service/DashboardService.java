package com.p2023115216demo.service;

import java.util.Map;

/**
 * 控制台仪表板服务接口
 */
public interface DashboardService {

    /**
     * 获取控制台概览数据
     */
    Map<String, Object> getDashboardOverview();

    /**
     * 获取库存概览数据
     */
    Map<String, Object> getInventoryOverview();

    /**
     * 获取出入库统计趋势（近30天）
     */
    Map<String, Object> getInboundOutboundTrend(Integer days);

    /**
     * 获取仓库使用率统计
     */
    Map<String, Object> getWarehouseUsage();

    /**
     * 获取库存预警数据
     */
    Map<String, Object> getInventoryAlerts();

    /**
     * 获取快速统计卡片数据
     */
    Map<String, Object> getQuickStats();

    /**
     * 获取商品库存排行
     */
    Map<String, Object> getProductStockRank(Integer limit);

    /**
     * 获取今日待办任务
     */
    Map<String, Object> getTodayTasks();

    /**
     * 获取系统性能指标
     */
    Map<String, Object> getSystemMetrics();
}