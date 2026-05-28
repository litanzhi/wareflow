package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.Warehouse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WarehouseMapper extends BaseMapper<Warehouse> {

    /**
     * 根据仓库编码查询仓库
     */
    @Select("SELECT * FROM warehouse WHERE warehouse_code = #{warehouseCode}")
    Warehouse selectByCode(String warehouseCode);

    /**
     * 根据状态查询仓库列表
     */
    @Select("SELECT * FROM warehouse WHERE status = #{status} ORDER BY create_time DESC")
    List<Warehouse> selectByStatus(Integer status);
}