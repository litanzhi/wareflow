package com.p2023115216demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.p2023115216demo.entity.ProductCategory;

import java.util.List;
import java.util.Map;

/**
 * 商品分类服务接口
 */
public interface ProductCategoryService extends IService<ProductCategory> {

    /**
     * 新增商品分类
     */
    boolean addCategory(ProductCategory category);

    /**
     * 更新商品分类
     */
    boolean updateCategory(ProductCategory category);

    /**
     * 删除商品分类
     */
    boolean deleteCategory(Integer id);

    /**
     * 根据编码查询分类
     */
    ProductCategory getByCode(String categoryCode);

    /**
     * 获取启用的一级分类列表
     */
    List<ProductCategory> getLevelOneCategories();

    /**
     * 根据父级ID获取子分类列表
     */
    List<ProductCategory> getChildrenByParentId(Integer parentId);

    /**
     * 获取分类树形结构
     */
    List<ProductCategory> getCategoryTree();

    /**
     * 获取完整分类路径
     */
    String getCategoryPath(Integer id);

    /**
     * 启用分类
     */
    boolean enableCategory(Integer id);

    /**
     * 停用分类
     */
    boolean disableCategory(Integer id);

    /**
     * 搜索分类
     */
    List<ProductCategory> searchCategories(String keyword);

    /**
     * 获取分类统计信息
     */
    Map<String, Object> getCategoryStats();

    /**
     * 移动分类（修改父级）
     */
    boolean moveCategory(Integer id, Integer newParentId);

    /**
     * 更新分类排序
     */
    boolean updateCategoryOrder(List<Map<String, Object>> orderList);
}