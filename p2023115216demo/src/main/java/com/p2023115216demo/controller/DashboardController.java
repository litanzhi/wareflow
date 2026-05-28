package com.p2023115216demo.controller;

import com.p2023115216demo.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 控制台仪表板控制器
 */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "控制台接口", description = "系统控制台相关接口")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取控制台概览数据
     */
    @GetMapping("/overview")
    @Operation(summary = "获取控制台概览数据")
    public Map<String, Object> getDashboardOverview() {
        return dashboardService.getDashboardOverview();
    }

    /**
     * 获取库存概览数据
     */
    @GetMapping("/inventory-overview")
    @Operation(summary = "获取库存概览数据")
    public Map<String, Object> getInventoryOverview() {
        return dashboardService.getInventoryOverview();
    }

    /**
     * 获取出入库统计趋势
     */
    @GetMapping("/inbound-outbound-trend")
    @Operation(summary = "获取出入库统计趋势")
    public Map<String, Object> getInboundOutboundTrend(
            @RequestParam(required = false, defaultValue = "30") Integer days) {
        return dashboardService.getInboundOutboundTrend(days);
    }

    /**
     * 获取仓库使用率统计
     */
    @GetMapping("/warehouse-usage")
    @Operation(summary = "获取仓库使用率统计")
    public Map<String, Object> getWarehouseUsage() {
        return dashboardService.getWarehouseUsage();
    }

    /**
     * 获取库存预警数据
     */
    @GetMapping("/inventory-alerts")
    @Operation(summary = "获取库存预警数据")
    public Map<String, Object> getInventoryAlerts() {
        return dashboardService.getInventoryAlerts();
    }

    /**
     * 获取快速统计卡片数据
     */
    @GetMapping("/quick-stats")
    @Operation(summary = "获取快速统计卡片数据")
    public Map<String, Object> getQuickStats() {
        return dashboardService.getQuickStats();
    }

    /**
     * 获取商品库存排行
     */
    @GetMapping("/product-stock-rank")
    @Operation(summary = "获取商品库存排行")
    public Map<String, Object> getProductStockRank(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return dashboardService.getProductStockRank(limit);
    }

    /**
     * 获取今日待办任务
     */
    @GetMapping("/today-tasks")
    @Operation(summary = "获取今日待办任务")
    public Map<String, Object> getTodayTasks() {
        return dashboardService.getTodayTasks();
    }

    /**
     * 获取系统性能指标
     */
    @GetMapping("/system-metrics")
    @Operation(summary = "获取系统性能指标")
    public Map<String, Object> getSystemMetrics() {
        return dashboardService.getSystemMetrics();
    }

    /**
     * 获取所有控制台数据（一次性获取，用于页面初始化）
     */
    @GetMapping("/all-data")
    @Operation(summary = "获取所有控制台数据")
    public Map<String, Object> getAllDashboardData() {
        Map<String, Object> result = new java.util.HashMap<>();

        // 获取所有数据
        result.put("overview", dashboardService.getDashboardOverview());
        result.put("inventoryOverview", dashboardService.getInventoryOverview());
        result.put("quickStats", dashboardService.getQuickStats());
        result.put("inventoryAlerts", dashboardService.getInventoryAlerts());
        result.put("productStockRank", dashboardService.getProductStockRank(10));
        result.put("todayTasks", dashboardService.getTodayTasks());

        // 标记成功
        result.put("success", true);
        result.put("message", "获取所有控制台数据成功");

        return result;
    }
}