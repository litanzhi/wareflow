package com.p2023115216demo.controller;

import com.p2023115216demo.entity.UserWarehouse;
import com.p2023115216demo.service.UserWarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户-仓库关联管理控制器
 */
@RestController
@RequestMapping("/api/user-warehouse")
@Tag(name = "用户-仓库关联管理接口", description = "用户和仓库关联管理相关接口")
public class UserWarehouseController {

    @Autowired
    private UserWarehouseService userWarehouseService;

    /**
     * 为用户分配仓库
     */
    @PostMapping("/assign")
    @Operation(summary = "为用户分配仓库")
    public Map<String, Object> assignWarehouseToUser(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer userId = (Integer) params.get("userId");
            Integer warehouseId = (Integer) params.get("warehouseId");
            String accessLevel = (String) params.get("accessLevel");

            if (userId == null || warehouseId == null || accessLevel == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }

            boolean success = userWarehouseService.assignWarehouseToUser(userId, warehouseId, accessLevel);
            if (success) {
                result.put("success", true);
                result.put("message", "分配成功");
            } else {
                result.put("success", false);
                result.put("message", "分配失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "分配失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 移除用户的仓库权限
     */
    @DeleteMapping("/remove")
    @Operation(summary = "移除用户的仓库权限")
    public Map<String, Object> removeWarehouseFromUser(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer userId = (Integer) params.get("userId");
            Integer warehouseId = (Integer) params.get("warehouseId");

            if (userId == null || warehouseId == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }

            boolean success = userWarehouseService.removeWarehouseFromUser(userId, warehouseId);
            if (success) {
                result.put("success", true);
                result.put("message", "移除成功");
            } else {
                result.put("success", false);
                result.put("message", "移除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "移除失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取用户的所有仓库
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户的所有仓库")
    public Map<String, Object> getUserWarehouses(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<UserWarehouse> userWarehouses = userWarehouseService.getUserWarehouses(userId);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", userWarehouses);
            result.put("total", userWarehouses.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取仓库的所有用户
     */
    @GetMapping("/warehouse/{warehouseId}")
    @Operation(summary = "获取仓库的所有用户")
    public Map<String, Object> getWarehouseUsers(@PathVariable Integer warehouseId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<UserWarehouse> warehouseUsers = userWarehouseService.getWarehouseUsers(warehouseId);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", warehouseUsers);
            result.put("total", warehouseUsers.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 检查用户是否有仓库访问权限
     */
    @GetMapping("/check-access")
    @Operation(summary = "检查用户是否有仓库访问权限")
    public Map<String, Object> checkUserAccess(@RequestParam Integer userId, @RequestParam Integer warehouseId) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean hasAccess = userWarehouseService.checkUserAccess(userId, warehouseId);

            result.put("success", true);
            result.put("message", "检查成功");
            result.put("hasAccess", hasAccess);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 批量分配仓库给用户
     */
    @PostMapping("/batch-assign")
    @Operation(summary = "批量分配仓库给用户")
    public Map<String, Object> batchAssignWarehouses(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer userId = (Integer) params.get("userId");
            @SuppressWarnings("unchecked")
            List<Integer> warehouseIds = (List<Integer>) params.get("warehouseIds");
            String accessLevel = (String) params.get("accessLevel");

            if (userId == null || warehouseIds == null || accessLevel == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }

            boolean success = userWarehouseService.batchAssignWarehouses(userId, warehouseIds, accessLevel);
            if (success) {
                result.put("success", true);
                result.put("message", "批量分配成功");
            } else {
                result.put("success", false);
                result.put("message", "批量分配失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量分配失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 更新用户的仓库权限
     */
    @PutMapping("/update-access")
    @Operation(summary = "更新用户的仓库权限")
    public Map<String, Object> updateUserWarehouseAccess(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer userId = (Integer) params.get("userId");
            Integer warehouseId = (Integer) params.get("warehouseId");
            String accessLevel = (String) params.get("accessLevel");

            if (userId == null || warehouseId == null || accessLevel == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }

            boolean success = userWarehouseService.updateUserWarehouseAccess(userId, warehouseId, accessLevel);
            if (success) {
                result.put("success", true);
                result.put("message", "更新成功");
            } else {
                result.put("success", false);
                result.put("message", "更新失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }

        return result;
    }
}