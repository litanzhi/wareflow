package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.StorageLocation;
import com.p2023115216demo.entity.Warehouse;
import com.p2023115216demo.mapper.StorageLocationMapper;
import com.p2023115216demo.service.StorageLocationService;
import com.p2023115216demo.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 库位服务实现类（简化版）
 */
@Service
public class StorageLocationServiceImpl extends ServiceImpl<StorageLocationMapper, StorageLocation>
        implements StorageLocationService {

    @Autowired
    private WarehouseService warehouseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addStorageLocation(StorageLocation storageLocation) {
        // 检查仓库是否存在
        Warehouse warehouse = warehouseService.getById(storageLocation.getWarehouseId());
        if (warehouse == null) {
            throw new RuntimeException("仓库不存在");
        }

        // 检查库位编码是否已存在（同一仓库内）
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StorageLocation::getWarehouseId, storageLocation.getWarehouseId())
                .eq(StorageLocation::getLocationCode, storageLocation.getLocationCode());
        if (count(wrapper) > 0) {
            throw new RuntimeException("该仓库下库位编码已存在");
        }

        // 设置仓库信息（冗余字段）
        storageLocation.setWarehouseCode(warehouse.getWarehouseCode());
        storageLocation.setWarehouseName(warehouse.getWarehouseName());

        // 设置默认值
        if (storageLocation.getMaxCapacity() == null) {
            storageLocation.setMaxCapacity(100);
        }
        if (storageLocation.getCurrentCapacity() == null) {
            storageLocation.setCurrentCapacity(0);
        }
        if (storageLocation.getLocationType() == null) {
            storageLocation.setLocationType(1);
        }
        if (storageLocation.getStatus() == null) {
            storageLocation.setStatus(1); // 空闲
        }

        // 设置创建时间
        storageLocation.setCreateTime(new Date());
        storageLocation.setUpdateTime(new Date());

        return save(storageLocation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStorageLocation(StorageLocation storageLocation) {
        // 检查库位是否存在
        StorageLocation existing = getById(storageLocation.getId());
        if (existing == null) {
            throw new RuntimeException("库位不存在");
        }

        // 如果修改了库位编码，检查新编码是否已存在（同一仓库内）
        if (!existing.getLocationCode().equals(storageLocation.getLocationCode())) {
            LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(StorageLocation::getWarehouseId, storageLocation.getWarehouseId())
                    .eq(StorageLocation::getLocationCode, storageLocation.getLocationCode())
                    .ne(StorageLocation::getId, storageLocation.getId());
            if (count(wrapper) > 0) {
                throw new RuntimeException("该仓库下库位编码已存在");
            }
        }

        // 更新仓库信息（冗余字段）
        if (!existing.getWarehouseId().equals(storageLocation.getWarehouseId())) {
            Warehouse warehouse = warehouseService.getById(storageLocation.getWarehouseId());
            if (warehouse == null) {
                throw new RuntimeException("仓库不存在");
            }
            storageLocation.setWarehouseCode(warehouse.getWarehouseCode());
            storageLocation.setWarehouseName(warehouse.getWarehouseName());
        }

        // 设置更新时间
        storageLocation.setUpdateTime(new Date());

        return updateById(storageLocation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStorageLocation(Integer id) {
        StorageLocation location = getById(id);
        if (location == null) {
            throw new RuntimeException("库位不存在");
        }

        // 检查库位状态（被占用的库位不能删除）
        if (location.getStatus() == 2) { // 占用状态
            throw new RuntimeException("库位已被占用，无法删除");
        }

        return removeById(id);
    }

    @Override
    public List<StorageLocation> getByWarehouseId(Integer warehouseId) {
        return baseMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public StorageLocation getByCode(String locationCode) {
        return baseMapper.selectByLocationCode(locationCode);
    }

    @Override
    public List<StorageLocation> searchStorageLocations(String keyword) {
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StorageLocation::getLocationCode, keyword)
                .or().like(StorageLocation::getLocationName, keyword)
                .or().like(StorageLocation::getWarehouseCode, keyword)
                .or().like(StorageLocation::getWarehouseName, keyword)
                .orderByDesc(StorageLocation::getUpdateTime);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean occupyLocation(Integer id) {
        StorageLocation location = getById(id);
        if (location == null) {
            return false;
        }
        location.setStatus(2); // 占用
        location.setUpdateTime(new Date());
        return updateById(location);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean freeLocation(Integer id) {
        StorageLocation location = getById(id);
        if (location == null) {
            return false;
        }
        location.setStatus(1); // 空闲
        location.setUpdateTime(new Date());
        return updateById(location);
    }

    @Override
    public List<StorageLocation> getAvailableLocations(Integer warehouseId) {
        LambdaQueryWrapper<StorageLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StorageLocation::getWarehouseId, warehouseId)
                .eq(StorageLocation::getStatus, 1) // 空闲状态
                .orderByAsc(StorageLocation::getLocationCode);
        return list(wrapper);
    }
}