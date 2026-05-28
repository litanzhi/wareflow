package com.p2023115216demo.controller;

import com.p2023115216demo.service.InventoryRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 库存记录管理控制器
 */
@RestController
@RequestMapping("/api/inventory-record")
@Tag(name = "库存记录管理接口", description = "库存记录管理相关接口")
public class InventoryRecordController {

    @Autowired
    private InventoryRecordService inventoryRecordService;

    /**
     * 获取库存记录列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取库存记录列表")
    public Map<String, Object> getInventoryRecordList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer stockStatus,
            @RequestParam(required = false) Integer warningType) {  // 1-低于最低库存，2-高于最高库存，3-低于安全库存

        Map<String, Object> params = new HashMap<>();
        if (keyword != null) params.put("keyword", keyword);
        if (warehouseId != null) params.put("warehouseId", warehouseId);
        if (shipperId != null) params.put("shipperId", shipperId);
        if (categoryId != null) params.put("categoryId", categoryId);
        if (stockStatus != null) params.put("stockStatus", stockStatus);
        if (warningType != null) params.put("warningType", warningType);

        return inventoryRecordService.searchInventoryRecords(params, page, size);
    }

    /**
     * 获取库存统计概览
     */
    @GetMapping("/stats")
    @Operation(summary = "获取库存统计概览")
    public Map<String, Object> getInventoryRecordStats() {
        return inventoryRecordService.getInventoryRecordStats();
    }

    /**
     * 获取商品库存明细
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "获取商品库存明细")
    public Map<String, Object> getProductStockDetail(@PathVariable Integer productId) {
        return inventoryRecordService.getProductStockDetail(productId);
    }

    /**
     * 检查单个库存状态
     */
    @PutMapping("/check-status/{id}")
    @Operation(summary = "检查并更新单个库存状态")
    public Map<String, Object> checkStockStatus(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = inventoryRecordService.checkAndUpdateStockStatus(id);
            result.put("success", success);
            result.put("message", success ? "检查完成，状态已更新" : "状态正常，无需更新");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 批量检查库存状态
     */
    @PutMapping("/batch-check")
    @Operation(summary = "批量检查库存状态")
    public Map<String, Object> batchCheckStockStatus() {
        return inventoryRecordService.batchCheckStockStatus();
    }

    /**
     * 获取库存状态选项
     */
    @GetMapping("/status-options")
    @Operation(summary = "获取库存状态选项")
    public Map<String, Object> getStatusOptions() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object>[] statusList = new Map[]{
                    Map.of("value", 1, "label", "正常", "color", "success"),
                    Map.of("value", 2, "label", "库存不足", "color", "danger"),
                    Map.of("value", 3, "label", "库存超量", "color", "warning")
            };

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", statusList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取预警类型选项
     */
    @GetMapping("/warning-options")
    @Operation(summary = "获取预警类型选项")
    public Map<String, Object> getWarningOptions() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object>[] warningList = new Map[]{
                    Map.of("value", 1, "label", "低于最低库存"),
                    Map.of("value", 2, "label", "高于最高库存"),
                    Map.of("value", 3, "label", "低于安全库存")
            };

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", warningList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }
}