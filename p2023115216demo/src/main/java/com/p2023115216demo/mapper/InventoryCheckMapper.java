package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p2023115216demo.entity.InventoryCheck;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 盘点单Mapper接口
 */
@Mapper
public interface InventoryCheckMapper extends BaseMapper<InventoryCheck> {

    /**
     * 分页查询盘点单
     */
    Page<InventoryCheck> selectInventoryCheckPage(Page<InventoryCheck> page, @Param("params") Map<String, Object> params);
}