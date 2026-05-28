package com.p2023115216demo.controller;

import com.p2023115216demo.service.InventoryTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 库存流水管理控制器
 */
@RestController
@RequestMapping("/api/inventory-transaction")
@Tag(name = "库存流水管理接口", description = "库存流水记录管理相关接口")
public class InventoryTransactionController {

    @Autowired
    private InventoryTransactionService inventoryTransactionService;

    /**
     * 获取库存流水列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取库存流水列表")
    public Map<String, Object> getTransactionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer transactionType,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        Map<String, Object> params = new HashMap<>();
        if (productCode != null && !productCode.trim().isEmpty()) {
            params.put("productCode", productCode);
        }
        if (productName != null && !productName.trim().isEmpty()) {
            params.put("productName", productName);
        }
        if (warehouseId != null) {
            params.put("warehouseId", warehouseId);
        }
        if (transactionType != null) {
            params.put("transactionType", transactionType);
        }
        if (orderType != null) {
            params.put("orderType", orderType);
        }
        if (orderCode != null && !orderCode.trim().isEmpty()) {
            params.put("orderCode", orderCode);
        }

        // 修改七：安全处理日期参数
        if (startDate != null && !startDate.trim().isEmpty()) {
            params.put("startDate", startDate);
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            params.put("endDate", endDate);
        }

        return inventoryTransactionService.searchTransactions(params, page, size);
    }

    /**
     * 获取商品库存流水明细
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "获取商品库存流水明细")
    public Map<String, Object> getProductTransactions(
            @PathVariable Integer productId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        return inventoryTransactionService.getProductTransactions(productId, page, size);
    }

    /**
     * 获取库存流水统计
     */
    @GetMapping("/stats")
    @Operation(summary = "获取库存流水统计")
    public Map<String, Object> getTransactionStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        // 修改八：传递空字符串而不是null时也安全处理
        if (startDate != null && startDate.trim().isEmpty()) {
            startDate = null;
        }
        if (endDate != null && endDate.trim().isEmpty()) {
            endDate = null;
        }

        return inventoryTransactionService.getTransactionStats(startDate, endDate);
    }

    /**
     * 获取流水类型选项
     */
    @GetMapping("/transaction-types")
    @Operation(summary = "获取流水类型选项")
    public Map<String, Object> getTransactionTypes() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object>[] typeList = new Map[]{
                    Map.of("value", 1, "label", "入库", "color", "success"),
                    Map.of("value", 2, "label", "出库", "color", "warning"),
                    Map.of("value", 3, "label", "盘点调整", "color", "info"),
                    Map.of("value", 4, "label", "移库", "color", "primary"),
                    Map.of("value", 5, "label", "报损", "color", "danger")
            };

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", typeList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取订单类型选项
     */
    @GetMapping("/order-types")
    @Operation(summary = "获取订单类型选项")
    public Map<String, Object> getOrderTypes() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object>[] typeList = new Map[]{
                    Map.of("value", 1, "label", "入库单"),
                    Map.of("value", 2, "label", "出库单"),
                    Map.of("value", 3, "label", "盘点单")
            };

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", typeList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 测试记录流水
     */
    @PostMapping("/test-record")
    @Operation(summary = "测试记录流水")
    public Map<String, Object> testRecordTransaction(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer productId = (Integer) params.get("productId");
            Integer warehouseId = (Integer) params.get("warehouseId");
            Integer changeQuantity = (Integer) params.get("changeQuantity");
            Integer transactionType = (Integer) params.get("transactionType");
            String orderCode = (String) params.get("orderCode");
            String remark = (String) params.get("remark");
            
            // 获取变动前数量，默认为0
            Integer beforeQuantity = params.containsKey("beforeQuantity") ? 
                                    (Integer) params.get("beforeQuantity") : 0;

            // 获取操作人，默认为test_user
            String createUser = params.containsKey("createUser") ? 
                                (String) params.get("createUser") : "test_user";

            boolean success;
            if (transactionType == 1) {
                success = inventoryTransactionService.recordInboundTransaction(
                        productId, warehouseId, beforeQuantity, changeQuantity, orderCode, remark, createUser);
            } else if (transactionType == 2) {
                success = inventoryTransactionService.recordOutboundTransaction(
                        productId, warehouseId, beforeQuantity, changeQuantity, orderCode, remark, createUser);
            } else {
                result.put("success", false);
                result.put("message", "不支持的流水类型");
                return result;
            }

            result.put("success", success);
            result.put("message", success ? "记录成功" : "记录失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "记录失败: " + e.getMessage());
        }

        return result;
    }
}