package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p2023115216demo.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    // 只需要继承 BaseMapper，MyBatis-Plus 会提供所有基础方法

    Page<Product> selectProductPage(Page<Product> page, @Param("params") Map<String, Object> params);

    List<Product> selectProductList(@Param("params") Map<String, Object> params);
}