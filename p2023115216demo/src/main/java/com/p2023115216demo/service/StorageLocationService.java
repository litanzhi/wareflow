package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.StorageLocation;

import java.util.List;

/**
 * 库位服务接口（简化版）
 */
public interface StorageLocationService extends IService<StorageLocation> {

    /**
     * 新增库位
     */
    boolean addStorageLocation(StorageLocation storageLocation);

    /**
     * 修改库位
     */
    boolean updateStorageLocation(StorageLocation storageLocation);

    /**
     * 删除库位
     */
    boolean deleteStorageLocation(Integer id);

    /**
     * 根据仓库ID查询库位列表
     */
    List<StorageLocation> getByWarehouseId(Integer warehouseId);

    /**
     * 根据编码查询库位
     */
    StorageLocation getByCode(String locationCode);

    /**
     * 搜索库位
     */
    List<StorageLocation> searchStorageLocations(String keyword);

    /**
     * 标记库位为占用
     */
    boolean occupyLocation(Integer id);

    /**
     * 标记库位为空闲
     */
    boolean freeLocation(Integer id);

    /**
     * 获取仓库的空闲库位
     */
    List<StorageLocation> getAvailableLocations(Integer warehouseId);
}