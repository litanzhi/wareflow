package com.p2023115216demo.controller;

import com.p2023115216demo.entity.Shipper;
import com.p2023115216demo.service.ShipperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 货主管理控制器
 */
@RestController
@RequestMapping("/api/shipper")
@Tag(name = "货主管理接口", description = "货主管理相关接口")
public class ShipperController {

    @Autowired
    private ShipperService shipperService;

    /**
     * 获取所有货主
     */
    @GetMapping("/list")
    @Operation(summary = "获取货主列表")
    public Map<String, Object> getAllShippers() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Shipper> shipperList = shipperService.list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", shipperList);
            result.put("total", shipperList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID获取货主
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取货主")
    public Map<String, Object> getShipperById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            Shipper shipper = shipperService.getById(id);
            if (shipper != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", shipper);
            } else {
                result.put("success", false);
                result.put("message", "货主不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增货主
     */
    @PostMapping("/add")
    @Operation(summary = "新增货主")
    public Map<String, Object> addShipper(@RequestBody Shipper shipper) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = shipperService.addShipper(shipper);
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
     * 修改货主
     */
    @PutMapping("/update")
    @Operation(summary = "修改货主")
    public Map<String, Object> updateShipper(@RequestBody Shipper shipper) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = shipperService.updateShipper(shipper);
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
     * 删除货主
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除货主")
    public Map<String, Object> deleteShipper(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = shipperService.deleteShipper(id);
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
     * 启用货主
     */
    @PutMapping("/enable/{id}")
    @Operation(summary = "启用货主")
    public Map<String, Object> enableShipper(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = shipperService.enableShipper(id);
            if (success) {
                result.put("success", true);
                result.put("message", "启用成功");
            } else {
                result.put("success", false);
                result.put("message", "启用失败，货主不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "启用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 停用货主
     */
    @PutMapping("/disable/{id}")
    @Operation(summary = "停用货主")
    public Map<String, Object> disableShipper(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = shipperService.disableShipper(id);
            if (success) {
                result.put("success", true);
                result.put("message", "停用成功");
            } else {
                result.put("success", false);
                result.put("message", "停用失败，货主不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "停用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索货主
     */
    @GetMapping("/search")
    @Operation(summary = "搜索货主")
    public Map<String, Object> searchShippers(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Shipper> shipperList = shipperService.searchShippers(keyword);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", shipperList);
            result.put("total", shipperList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取启用的货主列表
     */
    @GetMapping("/active")
    @Operation(summary = "获取启用的货主列表")
    public Map<String, Object> getActiveShippers() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Shipper> shipperList = shipperService.getActiveShippers();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", shipperList);
            result.put("total", shipperList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据编码查询货主
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码查询货主")
    public Map<String, Object> getShipperByCode(@PathVariable String code) {
        Map<String, Object> result = new HashMap<>();

        try {
            Shipper shipper = shipperService.getByCode(code);
            if (shipper != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", shipper);
            } else {
                result.put("success", false);
                result.put("message", "货主不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取货主统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取货主统计信息")
    public Map<String, Object> getShipperStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> stats = shipperService.getShipperStats();
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", stats);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }
}