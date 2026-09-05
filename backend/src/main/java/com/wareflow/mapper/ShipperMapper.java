package com.wareflow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wareflow.entity.Shipper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 货主Mapper接口
 */
@Mapper
public interface ShipperMapper extends BaseMapper<Shipper> {
    // 可以在这里添加自定义的SQL查询方法
}