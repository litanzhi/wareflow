package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.StorageLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StorageLocationMapper extends BaseMapper<StorageLocation> {

    /**
     * 根据仓库ID查询库位列表
     */
    @Select("SELECT sl.*, w.warehouse_code, w.warehouse_name " +
            "FROM storage_location sl " +
            "LEFT JOIN warehouse w ON sl.warehouse_id = w.id " +
            "WHERE sl.warehouse_id = #{warehouseId} " +
            "ORDER BY sl.location_code")
    List<StorageLocation> selectByWarehouseId(Integer warehouseId);

    /**
     * 根据库位编码查询库位
     */
    @Select("SELECT sl.*, w.warehouse_code, w.warehouse_name " +
            "FROM storage_location sl " +
            "LEFT JOIN warehouse w ON sl.warehouse_id = w.id " +
            "WHERE sl.location_code = #{locationCode}")
    StorageLocation selectByLocationCode(String locationCode);
}