package com.p2023115216demo.controller;

import com.p2023115216demo.entity.StorageLocation;
import com.p2023115216demo.service.StorageLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 库位管理控制器（简化版）
 */
@RestController
@RequestMapping("/api/storage-location")
@Tag(name = "库位管理接口", description = "库位管理相关接口")
public class StorageLocationController {

    @Autowired
    private StorageLocationService storageLocationService;

    /**
     * 获取所有库位
     */
    @GetMapping("/list")
    @Operation(summary = "获取库位列表")
    public Map<String, Object> getAllStorageLocations() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<StorageLocation> locationList = storageLocationService.list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", locationList);
            result.put("total", locationList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID获取库位
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取库位")
    public Map<String, Object> getStorageLocationById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            StorageLocation location = storageLocationService.getById(id);
            if (location != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", location);
            } else {
                result.put("success", false);
                result.put("message", "库位不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据仓库ID获取库位列表
     */
    @GetMapping("/warehouse/{warehouseId}")
    @Operation(summary = "根据仓库ID获取库位列表")
    public Map<String, Object> getStorageLocationsByWarehouseId(@PathVariable Integer warehouseId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<StorageLocation> locationList = storageLocationService.getByWarehouseId(warehouseId);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", locationList);
            result.put("total", locationList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增库位
     */
    @PostMapping("/add")
    @Operation(summary = "新增库位")
    public Map<String, Object> addStorageLocation(@RequestBody StorageLocation storageLocation) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = storageLocationService.addStorageLocation(storageLocation);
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
     * 修改库位
     */
    @PutMapping("/update")
    @Operation(summary = "修改库位")
    public Map<String, Object> updateStorageLocation(@RequestBody StorageLocation storageLocation) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = storageLocationService.updateStorageLocation(storageLocation);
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
     * 删除库位
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除库位")
    public Map<String, Object> deleteStorageLocation(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = storageLocationService.deleteStorageLocation(id);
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
     * 标记库位为占用
     */
    @PutMapping("/occupy/{id}")
    @Operation(summary = "标记库位为占用")
    public Map<String, Object> occupyStorageLocation(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = storageLocationService.occupyLocation(id);
            if (success) {
                result.put("success", true);
                result.put("message", "标记占用成功");
            } else {
                result.put("success", false);
                result.put("message", "标记占用失败，库位不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "标记占用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 标记库位为空闲
     */
    @PutMapping("/free/{id}")
    @Operation(summary = "标记库位为空闲")
    public Map<String, Object> freeStorageLocation(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = storageLocationService.freeLocation(id);
            if (success) {
                result.put("success", true);
                result.put("message", "标记空闲成功");
            } else {
                result.put("success", false);
                result.put("message", "标记空闲失败，库位不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "标记空闲失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索库位
     */
    @GetMapping("/search")
    @Operation(summary = "搜索库位")
    public Map<String, Object> searchStorageLocations(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<StorageLocation> locationList = storageLocationService.searchStorageLocations(keyword);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", locationList);
            result.put("total", locationList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据编码查询库位
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码查询库位")
    public Map<String, Object> getStorageLocationByCode(@PathVariable String code) {
        Map<String, Object> result = new HashMap<>();

        try {
            StorageLocation location = storageLocationService.getByCode(code);
            if (location != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", location);
            } else {
                result.put("success", false);
                result.put("message", "库位不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取空闲库位列表
     */
    @GetMapping("/available/{warehouseId}")
    @Operation(summary = "获取空闲库位列表")
    public Map<String, Object> getAvailableStorageLocations(@PathVariable Integer warehouseId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<StorageLocation> locationList = storageLocationService.getAvailableLocations(warehouseId);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", locationList);
            result.put("total", locationList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }
}