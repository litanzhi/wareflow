package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.UserWarehouse;

import java.util.List;

public interface UserWarehouseService extends IService<UserWarehouse> {

    /**
     * 为用户分配仓库
     */
    boolean assignWarehouseToUser(Integer userId, Integer warehouseId, String accessLevel);

    /**
     * 移除用户的仓库权限
     */
    boolean removeWarehouseFromUser(Integer userId, Integer warehouseId);

    /**
     * 获取用户的所有仓库
     */
    List<UserWarehouse> getUserWarehouses(Integer userId);

    /**
     * 获取仓库的所有用户
     */
    List<UserWarehouse> getWarehouseUsers(Integer warehouseId);

    /**
     * 检查用户是否有仓库访问权限
     */
    boolean checkUserAccess(Integer userId, Integer warehouseId);

    /**
     * 批量分配仓库给用户
     */
    boolean batchAssignWarehouses(Integer userId, List<Integer> warehouseIds, String accessLevel);

    /**
     * 更新用户的仓库权限
     */
    boolean updateUserWarehouseAccess(Integer userId, Integer warehouseId, String accessLevel);
}