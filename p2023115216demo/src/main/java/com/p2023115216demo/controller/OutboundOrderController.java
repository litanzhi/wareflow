package com.p2023115216demo.controller;

import com.p2023115216demo.entity.OutboundOrder;
import com.p2023115216demo.service.OutboundOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 出库管理控制器
 */
@RestController
@RequestMapping("/api/outbound-order")
@Tag(name = "出库管理接口", description = "出库单管理相关接口")
public class OutboundOrderController {

    @Autowired
    private OutboundOrderService outboundOrderService;

    /**
     * 获取出库单列表（分页搜索）
     */
    @GetMapping("/list")
    @Operation(summary = "获取出库单列表")
    public Map<String, Object> getOutboundOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        return outboundOrderService.searchOutboundOrders(keyword, status, orderType,
                startDate, endDate, page, size);
    }

    /**
     * 根据ID获取出库单详情（包含明细）
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取出库单详情")
    public Map<String, Object> getOutboundOrderById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            OutboundOrder order = outboundOrderService.getOutboundOrderDetail(id);
            if (order != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", order);
            } else {
                result.put("success", false);
                result.put("message", "出库单不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增出库单
     */
    @PostMapping("/add")
    @Operation(summary = "新增出库单")
    public Map<String, Object> addOutboundOrder(@RequestBody OutboundOrder outboundOrder) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 设置默认创建人（作业演示用，实际从登录信息获取）
            outboundOrder.setCreateUser("admin");

            boolean success = outboundOrderService.addOutboundOrder(outboundOrder);
            if (success) {
                result.put("success", true);
                result.put("message", "添加成功");
            } else {
                result.put("success", false);
                result.put("message", "添加失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 修改出库单
     */
    @PutMapping("/update")
    @Operation(summary = "修改出库单")
    public Map<String, Object> updateOutboundOrder(@RequestBody OutboundOrder outboundOrder) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = outboundOrderService.updateOutboundOrder(outboundOrder);
            if (success) {
                result.put("success", true);
                result.put("message", "修改成功");
            } else {
                result.put("success", false);
                result.put("message", "修改失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 删除出库单
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除出库单")
    public Map<String, Object> deleteOutboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = outboundOrderService.deleteOutboundOrder(id);
            if (success) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 确认出库（更新状态为已完成）
     */
    @PutMapping("/confirm/{id}")
    @Operation(summary = "确认出库")
    public Map<String, Object> confirmOutboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = outboundOrderService.confirmOutboundOrder(id);
            if (success) {
                result.put("success", true);
                result.put("message", "确认出库成功");
            } else {
                result.put("success", false);
                result.put("message", "确认出库失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "确认出库失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 取消出库单
     */
    @PutMapping("/cancel/{id}")
    @Operation(summary = "取消出库单")
    public Map<String, Object> cancelOutboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = outboundOrderService.cancelOutboundOrder(id);
            if (success) {
                result.put("success", true);
                result.put("message", "取消成功");
            } else {
                result.put("success", false);
                result.put("message", "取消失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "取消失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取出库统计概览
     */
    @GetMapping("/stats")
    @Operation(summary = "获取出库统计概览")
    public Map<String, Object> getOutboundStats() {
        return outboundOrderService.getOutboundStats();
    }

    /**
     * 获取出库统计报表
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取出库统计报表")
    public Map<String, Object> getOutboundStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId) {

        return outboundOrderService.getOutboundStatistics(startDate, endDate, warehouseId, shipperId);
    }

    /**
     * 获取出库类型分布统计
     */
    @GetMapping("/statistics/type-distribution")
    @Operation(summary = "获取出库类型分布统计")
    public Map<String, Object> getOutboundTypeDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId) {

        return outboundOrderService.getOutboundTypeDistribution(startDate, endDate, warehouseId, shipperId);
    }

    /**
     * 获取出库商品排行
     */
    @GetMapping("/statistics/product-rank")
    @Operation(summary = "获取出库商品排行")
    public Map<String, Object> getOutboundProductRank(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId) {

        return outboundOrderService.getOutboundProductRank(startDate, endDate, limit, warehouseId, shipperId);
    }

    /**
     * 获取出库货主排行
     */
    @GetMapping("/statistics/shipper-rank")
    @Operation(summary = "获取出库货主排行")
    public Map<String, Object> getOutboundShipperRank(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId) {

        return outboundOrderService.getOutboundShipperRank(startDate, endDate, limit, warehouseId, shipperId);
    }
}