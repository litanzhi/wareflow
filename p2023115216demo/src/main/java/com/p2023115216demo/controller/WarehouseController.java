package com.p2023115216demo.controller;

import com.p2023115216demo.entity.Warehouse;
import com.p2023115216demo.service.WarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仓库管理控制器
 */
@RestController
@RequestMapping("/api/warehouse")
@Tag(name = "仓库管理接口", description = "仓库管理相关接口")
public class WarehouseController {

    @Autowired
    private WarehouseService warehouseService;

    /**
     * 获取所有仓库
     */
    @GetMapping("/list")
    @Operation(summary = "获取仓库列表")
    public Map<String, Object> getAllWarehouses() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Warehouse> warehouseList = warehouseService.list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", warehouseList);
            result.put("total", warehouseList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID获取仓库
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取仓库")
    public Map<String, Object> getWarehouseById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            Warehouse warehouse = warehouseService.getById(id);
            if (warehouse != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", warehouse);
            } else {
                result.put("success", false);
                result.put("message", "仓库不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增仓库
     */
    @PostMapping("/add")
    @Operation(summary = "新增仓库")
    public Map<String, Object> addWarehouse(@RequestBody Warehouse warehouse) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = warehouseService.addWarehouse(warehouse);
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
     * 修改仓库
     */
    @PutMapping("/update")
    @Operation(summary = "修改仓库")
    public Map<String, Object> updateWarehouse(@RequestBody Warehouse warehouse) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = warehouseService.updateWarehouse(warehouse);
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
     * 删除仓库
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除仓库")
    public Map<String, Object> deleteWarehouse(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = warehouseService.deleteWarehouse(id);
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
     * 启用仓库
     */
    @PutMapping("/enable/{id}")
    @Operation(summary = "启用仓库")
    public Map<String, Object> enableWarehouse(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = warehouseService.enableWarehouse(id);
            if (success) {
                result.put("success", true);
                result.put("message", "启用成功");
            } else {
                result.put("success", false);
                result.put("message", "启用失败，仓库不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "启用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 停用仓库
     */
    @PutMapping("/disable/{id}")
    @Operation(summary = "停用仓库")
    public Map<String, Object> disableWarehouse(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = warehouseService.disableWarehouse(id);
            if (success) {
                result.put("success", true);
                result.put("message", "停用成功");
            } else {
                result.put("success", false);
                result.put("message", "停用失败，仓库不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "停用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索仓库
     */
    @GetMapping("/search")
    @Operation(summary = "搜索仓库")
    public Map<String, Object> searchWarehouses(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Warehouse> warehouseList = warehouseService.searchWarehouses(keyword);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", warehouseList);
            result.put("total", warehouseList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取启用的仓库列表
     */
    @GetMapping("/active")
    @Operation(summary = "获取启用的仓库列表")
    public Map<String, Object> getActiveWarehouses() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Warehouse> warehouseList = warehouseService.getActiveWarehouses();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", warehouseList);
            result.put("total", warehouseList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据编码查询仓库
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码查询仓库")
    public Map<String, Object> getWarehouseByCode(@PathVariable String code) {
        Map<String, Object> result = new HashMap<>();

        try {
            Warehouse warehouse = warehouseService.getByCode(code);
            if (warehouse != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", warehouse);
            } else {
                result.put("success", false);
                result.put("message", "仓库不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }
}