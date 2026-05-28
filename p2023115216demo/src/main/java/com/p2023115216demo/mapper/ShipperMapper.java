package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.Shipper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 货主Mapper接口
 */
@Mapper
public interface ShipperMapper extends BaseMapper<Shipper> {
    // 可以在这里添加自定义的SQL查询方法
}