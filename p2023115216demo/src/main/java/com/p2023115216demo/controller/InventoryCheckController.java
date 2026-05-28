package com.p2023115216demo.controller;

import com.p2023115216demo.entity.InventoryCheck;
import com.p2023115216demo.entity.InventoryCheckDetail;
import com.p2023115216demo.service.InventoryCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 盘点单管理控制器
 */
@RestController
@RequestMapping("/api/inventory-check")
@Tag(name = "盘点单管理接口", description = "盘点单管理相关接口")
public class InventoryCheckController {

    @Autowired
    private InventoryCheckService inventoryCheckService;

    /**获取盘点单列表*/
    @GetMapping("/list")
    @Operation(summary = "获取盘点单列表")
    public Map<String, Object> getInventoryCheckList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String checkCode,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer checkType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        Map<String, Object> params = new HashMap<>();
        if (checkCode != null) params.put("checkCode", checkCode);
        if (warehouseId != null) params.put("warehouseId", warehouseId);
        if (checkType != null) params.put("checkType", checkType);
        if (status != null) params.put("status", status);
        if (startDate != null) params.put("startDate", startDate);
        if (endDate != null) params.put("endDate", endDate);

        return inventoryCheckService.searchInventoryChecks(params, page, size);
    }

    /**
     * 根据ID获取盘点单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取盘点单详情")
    public Map<String, Object> getInventoryCheckById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            InventoryCheck inventoryCheck = inventoryCheckService.getInventoryCheckDetail(id);
            if (inventoryCheck != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", inventoryCheck);
            } else {
                result.put("success", false);
                result.put("message", "盘点单不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**创建盘点单*/
    @PostMapping("/add")
    @Operation(summary = "创建盘点单")
    public Map<String, Object> addInventoryCheck(@RequestBody InventoryCheck inventoryCheck) {
        return inventoryCheckService.createInventoryCheck(inventoryCheck);
    }

    /**录入盘点结果*/
    @PostMapping("/record-result")
    @Operation(summary = "录入盘点结果")
    public Map<String, Object> recordCheckResult(@RequestBody List<InventoryCheckDetail> details) {
        return inventoryCheckService.recordCheckResult(details);
    }

    /**完成盘点*/
    @PutMapping("/complete/{id}")
    @Operation(summary = "完成盘点")
    public Map<String, Object> completeInventoryCheck(@PathVariable Integer id) {
        return inventoryCheckService.completeInventoryCheck(id);
    }

    /**删除盘点单*/
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除盘点单")
    public Map<String, Object> deleteInventoryCheck(@PathVariable Integer id) {
        return inventoryCheckService.deleteInventoryCheck(id);
    }

    /**
     * 获取盘点统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取盘点统计信息")
    public Map<String, Object> getInventoryStats() {
        return inventoryCheckService.getInventoryStats();
    }

    /**
     * 获取盘点类型选项
     */
    @GetMapping("/check-types")
    @Operation(summary = "获取盘点类型选项")
    public Map<String, Object> getCheckTypes() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Map<String, Object>> types = List.of(
                    Map.of("value", 1, "label", "全盘"),
                    Map.of("value", 2, "label", "循环盘点")
            );

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", types);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取盘点状态选项
     */
    @GetMapping("/status-options")
    @Operation(summary = "获取盘点状态选项")
    public Map<String, Object> getStatusOptions() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Map<String, Object>> statusList = List.of(
                    Map.of("value", 1, "label", "待盘点"),
                    Map.of("value", 2, "label", "盘点中"),
                    Map.of("value", 3, "label", "已完成")
            );

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", statusList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }
}