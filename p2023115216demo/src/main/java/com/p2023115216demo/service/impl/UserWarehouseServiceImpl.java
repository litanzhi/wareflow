package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.UserWarehouse;
import com.p2023115216demo.mapper.UserWarehouseMapper;
import com.p2023115216demo.service.UserWarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserWarehouseServiceImpl extends ServiceImpl<UserWarehouseMapper, UserWarehouse> implements UserWarehouseService {

    @Autowired
    private UserWarehouseMapper userWarehouseMapper;

    @Override
    public boolean assignWarehouseToUser(Integer userId, Integer warehouseId, String accessLevel) {
        // 检查是否已存在关联
        QueryWrapper<UserWarehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("warehouse_id", warehouseId);
        UserWarehouse existing = this.getOne(queryWrapper);

        if (existing != null) {
            // 已存在，更新权限
            existing.setAccessLevel(accessLevel);
            return this.updateById(existing);
        } else {
            // 不存在，创建新关联
            UserWarehouse userWarehouse = new UserWarehouse();
            userWarehouse.setUserId(userId);
            userWarehouse.setWarehouseId(warehouseId);
            userWarehouse.setAccessLevel(accessLevel);
            return this.save(userWarehouse);
        }
    }

    @Override
    public boolean removeWarehouseFromUser(Integer userId, Integer warehouseId) {
        QueryWrapper<UserWarehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("warehouse_id", warehouseId);
        return this.remove(queryWrapper);
    }

    @Override
    public List<UserWarehouse> getUserWarehouses(Integer userId) {
        return userWarehouseMapper.selectByUserId(userId);
    }

    @Override
    public List<UserWarehouse> getWarehouseUsers(Integer warehouseId) {
        return userWarehouseMapper.selectByWarehouseId(warehouseId);
    }

    @Override
    public boolean checkUserAccess(Integer userId, Integer warehouseId) {
        Integer count = userWarehouseMapper.checkUserWarehouseAccess(userId, warehouseId);
        return count != null && count > 0;
    }

    @Override
    @Transactional
    public boolean batchAssignWarehouses(Integer userId, List<Integer> warehouseIds, String accessLevel) {
        // 先删除用户的所有仓库关联
        QueryWrapper<UserWarehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        this.remove(queryWrapper);

        // 批量添加新的仓库关联
        if (warehouseIds != null && !warehouseIds.isEmpty()) {
            for (Integer warehouseId : warehouseIds) {
                UserWarehouse userWarehouse = new UserWarehouse();
                userWarehouse.setUserId(userId);
                userWarehouse.setWarehouseId(warehouseId);
                userWarehouse.setAccessLevel(accessLevel);
                this.save(userWarehouse);
            }
        }
        return true;
    }

    @Override
    public boolean updateUserWarehouseAccess(Integer userId, Integer warehouseId, String accessLevel) {
        QueryWrapper<UserWarehouse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("warehouse_id", warehouseId);

        UserWarehouse userWarehouse = this.getOne(queryWrapper);
        if (userWarehouse != null) {
            userWarehouse.setAccessLevel(accessLevel);
            return this.updateById(userWarehouse);
        }
        return false;
    }
}