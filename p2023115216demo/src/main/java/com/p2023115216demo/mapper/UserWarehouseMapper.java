package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.UserWarehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserWarehouseMapper extends BaseMapper<UserWarehouse> {

    /**
     * 根据用户ID查询关联的仓库
     */
    @Select("SELECT uw.*, w.warehouse_name, w.warehouse_code " +
            "FROM user_warehouse uw " +
            "LEFT JOIN warehouse w ON uw.warehouse_id = w.id " +
            "WHERE uw.user_id = #{userId}")
    List<UserWarehouse> selectByUserId(Integer userId);

    /**
     * 根据仓库ID查询关联的用户
     */
    @Select("SELECT uw.*, u.username, u.real_name " +
            "FROM user_warehouse uw " +
            "LEFT JOIN user u ON uw.user_id = u.id " +
            "WHERE uw.warehouse_id = #{warehouseId}")
    List<UserWarehouse> selectByWarehouseId(Integer warehouseId);

    /**
     * 检查用户是否有某个仓库的访问权限
     */
    @Select("SELECT COUNT(*) FROM user_warehouse " +
            "WHERE user_id = #{userId} AND warehouse_id = #{warehouseId}")
    Integer checkUserWarehouseAccess(Integer userId, Integer warehouseId);

    /**
     * 删除用户的所有仓库关联
     */
    @Select("DELETE FROM user_warehouse WHERE user_id = #{userId}")
    void deleteByUserId(Integer userId);

    /**
     * 删除仓库的所有用户关联
     */
    @Select("DELETE FROM user_warehouse WHERE warehouse_id = #{warehouseId}")
    void deleteByWarehouseId(Integer warehouseId);
}