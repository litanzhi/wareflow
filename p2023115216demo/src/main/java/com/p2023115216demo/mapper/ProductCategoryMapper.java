package com.p2023115216demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.p2023115216demo.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类Mapper接口
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {

    /**
     * 根据父级ID查询子分类
     */
    List<ProductCategory> selectByParentId(@Param("parentId") Integer parentId);

    /**
     * 查询所有分类并构建树形结构
     */
    List<ProductCategory> selectAllWithTree();

    /**
     * 根据ID查询所有子分类ID
     */
    List<Integer> selectChildrenIds(@Param("id") Integer id);

    /**
     * 根据编码查询分类
     */
    ProductCategory selectByCode(@Param("categoryCode") String categoryCode);

    /**
     * 更新分类状态（包括子分类）
     */
    int updateStatusWithChildren(@Param("id") Integer id, @Param("status") Integer status);
}