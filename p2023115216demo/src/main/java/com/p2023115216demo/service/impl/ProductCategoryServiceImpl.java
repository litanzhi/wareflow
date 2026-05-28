package com.p2023115216demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.p2023115216demo.entity.Product;
import com.p2023115216demo.entity.ProductCategory;
import com.p2023115216demo.mapper.ProductCategoryMapper;
import com.p2023115216demo.service.ProductCategoryService;
import com.p2023115216demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 商品分类服务实现类
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory>
        implements ProductCategoryService {

    @Autowired
    private ProductService productService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCategory(ProductCategory category) {
        // 检查编码是否重复
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryCode, category.getCategoryCode());
        if (count(wrapper) > 0) {
            throw new RuntimeException("分类编码已存在");
        }

        // 设置分类级别
        if (category.getParentId() == 0) {
            category.setLevel(1);
        } else {
            ProductCategory parent = getById(category.getParentId());
            if (parent == null) {
                throw new RuntimeException("父级分类不存在");
            }
            category.setLevel(parent.getLevel() + 1);
        }

        // 设置默认状态
        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        // 设置默认排序
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }

        return save(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(ProductCategory category) {
        // 检查编码是否重复（排除自身）
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryCode, category.getCategoryCode())
                .ne(ProductCategory::getId, category.getId());
        if (count(wrapper) > 0) {
            throw new RuntimeException("分类编码已存在");
        }

        // 如果修改了父级ID，需要重新计算级别
        ProductCategory oldCategory = getById(category.getId());
        if (oldCategory != null && !oldCategory.getParentId().equals(category.getParentId())) {
            if (category.getParentId() == 0) {
                category.setLevel(1);
            } else {
                ProductCategory parent = getById(category.getParentId());
                if (parent == null) {
                    throw new RuntimeException("父级分类不存在");
                }
                category.setLevel(parent.getLevel() + 1);
            }
        }

        return updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Integer id) {
        // 检查是否有子分类
        List<ProductCategory> children = getChildrenByParentId(id);
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子分类，无法删除");
        }

        // 检查是否有关联商品
        // TODO: 这里需要检查商品表是否有引用该分类的商品

        return removeById(id);
    }

    @Override
    public ProductCategory getByCode(String categoryCode) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getCategoryCode, categoryCode);
        return getOne(wrapper);
    }

    @Override
    public List<ProductCategory> getLevelOneCategories() {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductCategory::getParentId, 0)
                .eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getSortOrder)
                .orderByDesc(ProductCategory::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<ProductCategory> getChildrenByParentId(Integer parentId) {
        return baseMapper.selectByParentId(parentId);
    }

    @Override
    public List<ProductCategory> getCategoryTree() {
        // 获取所有启用的分类
        List<ProductCategory> allCategories = baseMapper.selectAllWithTree();

        // 构建树形结构
        return buildCategoryTree(allCategories, 0);
    }

    /**
     * 构建分类树形结构
     */
    private List<ProductCategory> buildCategoryTree(List<ProductCategory> categories, Integer parentId) {
        List<ProductCategory> tree = new ArrayList<>();

        for (ProductCategory category : categories) {
            if (category.getParentId().equals(parentId)) {
                // 统计该分类下的商品数量
                long productCount = productService.lambdaQuery()
                        .eq(Product::getCategoryId, category.getId())
                        .count();
                category.setProductCount((int) productCount);
                
                // 递归构建子节点
                List<ProductCategory> children = buildCategoryTree(categories, category.getId());
                category.setChildren(children);
                tree.add(category);
            }
        }

        // 按排序号排序
        tree.sort(Comparator.comparing(ProductCategory::getSortOrder)
                .thenComparing(ProductCategory::getCreateTime, Comparator.reverseOrder()));

        return tree;
    }

    @Override
    public String getCategoryPath(Integer id) {
        ProductCategory category = getById(id);
        if (category == null) {
            return "";
        }

        List<String> pathNames = new ArrayList<>();
        pathNames.add(category.getCategoryName());

        // 递归获取父级分类名称
        while (category.getParentId() != 0) {
            category = getById(category.getParentId());
            if (category != null) {
                pathNames.add(category.getCategoryName());
            } else {
                break;
            }
        }

        // 反转列表，从顶级到当前
        Collections.reverse(pathNames);
        return String.join(" > ", pathNames);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableCategory(Integer id) {
        // 先启用当前分类
        ProductCategory category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        category.setStatus(1);
        updateById(category);

        // 递归启用所有子分类
        enableChildrenRecursive(id);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableCategory(Integer id) {
        // 先停用当前分类
        ProductCategory category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        category.setStatus(0);
        updateById(category);

        // 递归停用所有子分类
        disableChildrenRecursive(id);

        return true;
    }

    // 添加递归停用子类的方法
    private void disableChildrenRecursive(Integer parentId) {
        // 获取所有直接子类
        List<ProductCategory> children = lambdaQuery()
                .eq(ProductCategory::getParentId, parentId)
                .list();

        for (ProductCategory child : children) {
            // 停用子类
            child.setStatus(0);
            updateById(child);

            // 递归停用孙类
            disableChildrenRecursive(child.getId());
        }
    }

    // 添加递归启用子类的方法
    private void enableChildrenRecursive(Integer parentId) {
        // 获取所有直接子类
        List<ProductCategory> children = lambdaQuery()
                .eq(ProductCategory::getParentId, parentId)
                .list();

        for (ProductCategory child : children) {
            // 启用子类
            child.setStatus(1);
            updateById(child);

            // 递归启用孙类
            enableChildrenRecursive(child.getId());
        }
    }

    @Override
    public List<ProductCategory> searchCategories(String keyword) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(ProductCategory::getCategoryCode, keyword)
                .or()
                .like(ProductCategory::getCategoryName, keyword)
                .or()
                .like(ProductCategory::getDescription, keyword)
                .orderByDesc(ProductCategory::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总分类数
        long total = count();
        stats.put("total", total);

        // 启用的分类数
        LambdaQueryWrapper<ProductCategory> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(ProductCategory::getStatus, 1);
        long activeCount = count(activeWrapper);
        stats.put("activeCount", activeCount);

        // 停用的分类数
        long inactiveCount = total - activeCount;
        stats.put("inactiveCount", inactiveCount);

        // 各级分类统计
        LambdaQueryWrapper<ProductCategory> level1Wrapper = new LambdaQueryWrapper<>();
        level1Wrapper.eq(ProductCategory::getLevel, 1);
        stats.put("level1Count", count(level1Wrapper));

        LambdaQueryWrapper<ProductCategory> level2Wrapper = new LambdaQueryWrapper<>();
        level2Wrapper.eq(ProductCategory::getLevel, 2);
        stats.put("level2Count", count(level2Wrapper));

        LambdaQueryWrapper<ProductCategory> level3Wrapper = new LambdaQueryWrapper<>();
        level3Wrapper.eq(ProductCategory::getLevel, 3);
        stats.put("level3Count", count(level3Wrapper));

        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveCategory(Integer id, Integer newParentId) {
        ProductCategory category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        // 不能将分类移动到自己的子分类下
        if (newParentId != 0) {
            List<Integer> childrenIds = baseMapper.selectChildrenIds(id);
            if (childrenIds.contains(newParentId)) {
                throw new RuntimeException("不能将分类移动到自己的子分类下");
            }
        }

        // 更新父级ID
        category.setParentId(newParentId);

        // 重新计算级别
        if (newParentId == 0) {
            category.setLevel(1);
        } else {
            ProductCategory parent = getById(newParentId);
            if (parent == null) {
                throw new RuntimeException("父级分类不存在");
            }
            category.setLevel(parent.getLevel() + 1);
        }

        return updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategoryOrder(List<Map<String, Object>> orderList) {
        for (Map<String, Object> order : orderList) {
            Integer id = (Integer) order.get("id");
            Integer sortOrder = (Integer) order.get("sortOrder");

            ProductCategory category = getById(id);
            if (category != null) {
                category.setSortOrder(sortOrder);
                updateById(category);
            }
        }
        return true;
    }
}