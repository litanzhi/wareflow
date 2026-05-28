package com.p2023115216demo.controller;

import com.p2023115216demo.entity.InboundOrder;
import com.p2023115216demo.service.InboundOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 入库管理控制器
 */
@RestController
@RequestMapping("/api/inbound-order")
@Tag(name = "入库管理接口", description = "入库单管理相关接口")
public class InboundOrderController {

    @Autowired
    private InboundOrderService inboundOrderService;

    /**
     * 获取入库单列表（分页搜索）
     */
    @GetMapping("/list")
    @Operation(summary = "获取入库单列表")
    public Map<String, Object> getInboundOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        return inboundOrderService.searchInboundOrders(keyword, status, orderType,
                startDate, endDate, page, size);
    }

    /**
     * 根据ID获取入库单详情（包含明细）
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取入库单详情")
    public Map<String, Object> getInboundOrderById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            InboundOrder order = inboundOrderService.getInboundOrderDetail(id);
            if (order != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", order);
            } else {
                result.put("success", false);
                result.put("message", "入库单不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增入库单
     */
    @PostMapping("/add")
    @Operation(summary = "新增入库单")
    public Map<String, Object> addInboundOrder(@RequestBody InboundOrder inboundOrder) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 设置默认创建人（作业演示用，实际从登录信息获取）
            inboundOrder.setCreateUser("admin");

            boolean success = inboundOrderService.addInboundOrder(inboundOrder);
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
     * 修改入库单
     */
    @PutMapping("/update")
    @Operation(summary = "修改入库单")
    public Map<String, Object> updateInboundOrder(@RequestBody InboundOrder inboundOrder) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = inboundOrderService.updateInboundOrder(inboundOrder);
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
     * 删除入库单
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除入库单")
    public Map<String, Object> deleteInboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = inboundOrderService.deleteInboundOrder(id);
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
     * 确认入库（更新状态为已完成）
     */
    @PutMapping("/confirm/{id}")
    @Operation(summary = "确认入库")
    public Map<String, Object> confirmInboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = inboundOrderService.confirmInboundOrder(id);
            if (success) {
                result.put("success", true);
                result.put("message", "确认入库成功");
            } else {
                result.put("success", false);
                result.put("message", "确认入库失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "确认入库失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 取消入库单
     */
    @PutMapping("/cancel/{id}")
    @Operation(summary = "取消入库单")
    public Map<String, Object> cancelInboundOrder(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = inboundOrderService.cancelInboundOrder(id);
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
     * 获取入库统计概览
     */
    @GetMapping("/stats")
    @Operation(summary = "获取入库统计概览")
    public Map<String, Object> getInboundStats() {
        return inboundOrderService.getInboundStats();
    }

    /**
     * 获取入库统计报表
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取入库统计报表")
    public Map<String, Object> getInboundStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer shipperId) {

        return inboundOrderService.getInboundStatistics(startDate, endDate, warehouseId, shipperId);
    }

    /**
     * 获取入库类型分布统计
     * 修改：添加了warehouseId和shipperId参数，支持按仓库和货主筛选
     */
    @GetMapping("/statistics/type-distribution")
    @Operation(summary = "获取入库类型分布统计")
    public Map<String, Object> getInboundTypeDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer warehouseId,  // 新增参数：仓库ID筛选
            @RequestParam(required = false) Integer shipperId) {   // 新增参数：货主ID筛选

        return inboundOrderService.getInboundTypeDistribution(startDate, endDate, warehouseId, shipperId);
    }

    /**
     * 获取入库商品排行
     * 修改：添加了warehouseId和shipperId参数，支持按仓库和货主筛选
     */
    @GetMapping("/statistics/product-rank")
    @Operation(summary = "获取入库商品排行")
    public Map<String, Object> getInboundProductRank(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer warehouseId,  // 新增参数：仓库ID筛选
            @RequestParam(required = false) Integer shipperId) {   // 新增参数：货主ID筛选

        return inboundOrderService.getInboundProductRank(startDate, endDate, limit, warehouseId, shipperId);
    }

    /**
     * 获取入库货主排行
     * 修改：添加了warehouseId和shipperId参数，支持按仓库和货主筛选
     */
    @GetMapping("/statistics/shipper-rank")
    @Operation(summary = "获取入库货主排行")
    public Map<String, Object> getInboundShipperRank(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) Integer warehouseId,  // 新增参数：仓库ID筛选
            @RequestParam(required = false) Integer shipperId) {   // 新增参数：货主ID筛选

        return inboundOrderService.getInboundShipperRank(startDate, endDate, limit, warehouseId, shipperId);
    }

    /**
     * 获取入库趋势数据（按天统计）
     * 新增接口：用于展示入库数量/金额随时间的变化趋势
     */
    @GetMapping("/statistics/trend")
    @Operation(summary = "获取入库趋势数据")
    public Map<String, Object> getInboundTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        return inboundOrderService.getInboundTrend(startDate, endDate);
    }
}