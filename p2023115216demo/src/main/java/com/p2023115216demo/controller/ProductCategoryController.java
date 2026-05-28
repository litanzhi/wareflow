package com.p2023115216demo.controller;

import com.p2023115216demo.entity.ProductCategory;
import com.p2023115216demo.service.ProductCategoryService;
import com.p2023115216demo.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 商品分类管理控制器
 */
@RestController
@RequestMapping("/api/product-category")
@Tag(name = "商品分类管理接口", description = "商品分类管理相关接口")
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    @Autowired
    private ProductService productService;

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树形结构")
    public Map<String, Object> getCategoryTree() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取分类树
            List<ProductCategory> categoryTree = productCategoryService.getCategoryTree();

            // 关键修复：移除复杂的去重逻辑，直接返回数据
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryTree);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 移除重复的分类（辅助方法）
     * 修改一：简化去重逻辑，只根据ID去重
     */
    private List<ProductCategory> removeDuplicateCategories(List<ProductCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return categories;
        }

        // 使用Map根据ID去重
        Map<Integer, ProductCategory> uniqueMap = new LinkedHashMap<>();

        // 使用栈进行深度优先遍历，确保不重复添加
        Stack<ProductCategory> stack = new Stack<>();

        // 将所有顶级分类入栈
        for (int i = categories.size() - 1; i >= 0; i--) {
            stack.push(categories.get(i));
        }

        while (!stack.isEmpty()) {
            ProductCategory category = stack.pop();

            // 如果已经存在，跳过
            if (uniqueMap.containsKey(category.getId())) {
                continue;
            }

            // 添加到唯一Map中
            uniqueMap.put(category.getId(), category);

            // 处理子分类
            if (category.getChildren() != null && !category.getChildren().isEmpty()) {
                // 将子分类逆序入栈，保持原有顺序
                for (int i = category.getChildren().size() - 1; i >= 0; i--) {
                    stack.push(category.getChildren().get(i));
                }
            }
        }

        // 重新构建树形结构
        List<ProductCategory> result = new ArrayList<>();

        // 只保留parentId为0或null的顶级分类
        for (ProductCategory category : uniqueMap.values()) {
            if (category.getParentId() == null || category.getParentId() == 0) {
                // 为该分类重新构建子分类
                ProductCategory processedCategory = rebuildCategoryTree(category, uniqueMap);
                result.add(processedCategory);
            }
        }

        return result;
    }

    /**
     * 重新构建分类树
     */
    private ProductCategory rebuildCategoryTree(ProductCategory parent, Map<Integer, ProductCategory> allCategories) {
        ProductCategory result = new ProductCategory();
        result.setId(parent.getId());
        result.setParentId(parent.getParentId());
        result.setCategoryCode(parent.getCategoryCode());
        result.setCategoryName(parent.getCategoryName());
        result.setLevel(parent.getLevel());
        result.setSortOrder(parent.getSortOrder());
        result.setStatus(parent.getStatus());
        result.setDescription(parent.getDescription());
        result.setCreateTime(parent.getCreateTime());
        result.setUpdateTime(parent.getUpdateTime());
        result.setProductCount(parent.getProductCount());

        // 查找子分类
        List<ProductCategory> children = new ArrayList<>();
        for (ProductCategory category : allCategories.values()) {
            if (category.getParentId() != null && category.getParentId().equals(parent.getId())) {
                // 递归构建子分类
                ProductCategory child = rebuildCategoryTree(category, allCategories);
                children.add(child);
            }
        }

        // 按sortOrder排序
        children.sort(Comparator.comparing(ProductCategory::getSortOrder));
        result.setChildren(children);

        return result;
    }

    // 其他方法保持不变...
    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    @Operation(summary = "获取分类列表")
    public Map<String, Object> getAllCategories() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<ProductCategory> categoryList = productCategoryService.list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryList);
            result.put("total", categoryList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID获取分类
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取分类")
    public Map<String, Object> getCategoryById(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            ProductCategory category = productCategoryService.getById(id);
            if (category != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", category);
            } else {
                result.put("success", false);
                result.put("message", "分类不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 新增分类
     */
    @PostMapping("/add")
    @Operation(summary = "新增分类")
    public Map<String, Object> addCategory(@RequestBody ProductCategory category) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.addCategory(category);
            if (success) {
                result.put("success", true);
                result.put("message", "添加成功");
            } else {
                result.put("success", false);
                result.put("message", "添加失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 修改分类
     */
    @PutMapping("/update")
    @Operation(summary = "修改分类")
    public Map<String, Object> updateCategory(@RequestBody ProductCategory category) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.updateCategory(category);
            if (success) {
                result.put("success", true);
                result.put("message", "修改成功");
            } else {
                result.put("success", false);
                result.put("message", "修改失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除分类")
    public Map<String, Object> deleteCategory(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.deleteCategory(id);
            if (success) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 启用分类
     */
    @PutMapping("/enable/{id}")
    @Operation(summary = "启用分类")
    public Map<String, Object> enableCategory(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.enableCategory(id);
            if (success) {
                result.put("success", true);
                result.put("message", "启用成功");
            } else {
                result.put("success", false);
                result.put("message", "启用失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "启用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 停用分类
     */
    @PutMapping("/disable/{id}")
    @Operation(summary = "停用分类")
    public Map<String, Object> disableCategory(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.disableCategory(id);
            if (success) {
                result.put("success", true);
                result.put("message", "停用成功");
            } else {
                result.put("success", false);
                result.put("message", "停用失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "停用失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 搜索分类
     */
    @GetMapping("/search")
    @Operation(summary = "搜索分类")
    public Map<String, Object> searchCategories(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<ProductCategory> categoryList = productCategoryService.searchCategories(keyword);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryList);
            result.put("total", categoryList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取启用的分类列表
     */
    @GetMapping("/active")
    @Operation(summary = "获取启用的分类列表")
    public Map<String, Object> getActiveCategories() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<ProductCategory> categoryList = productCategoryService.getLevelOneCategories();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryList);
            result.put("total", categoryList.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据编码查询分类
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码查询分类")
    public Map<String, Object> getCategoryByCode(@PathVariable String code) {
        Map<String, Object> result = new HashMap<>();

        try {
            ProductCategory category = productCategoryService.getByCode(code);
            if (category != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", category);
            } else {
                result.put("success", false);
                result.put("message", "分类不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取分类统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取分类统计信息")
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> stats = productCategoryService.getCategoryStats();
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", stats);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 根据父级ID获取子分类
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "根据父级ID获取子分类")
    public Map<String, Object> getChildrenByParentId(@PathVariable Integer parentId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<ProductCategory> children = productCategoryService.getChildrenByParentId(parentId);
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", children);
            result.put("total", children.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取分类完整路径
     */
    @GetMapping("/path/{id}")
    @Operation(summary = "获取分类完整路径")
    public Map<String, Object> getCategoryPath(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            String path = productCategoryService.getCategoryPath(id);
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", path);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 移动分类
     */
    @PostMapping("/move")
    @Operation(summary = "移动分类")
    public Map<String, Object> moveCategory(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        try {
            Integer id = (Integer) params.get("id");
            Integer newParentId = (Integer) params.get("newParentId");

            if (id == null || newParentId == null) {
                result.put("success", false);
                result.put("message", "参数不完整");
                return result;
            }

            boolean success = productCategoryService.moveCategory(id, newParentId);
            if (success) {
                result.put("success", true);
                result.put("message", "移动成功");
            } else {
                result.put("success", false);
                result.put("message", "移动失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "移动失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 更新分类排序
     */
    @PostMapping("/update-order")
    @Operation(summary = "更新分类排序")
    public Map<String, Object> updateCategoryOrder(@RequestBody List<Map<String, Object>> orderList) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean success = productCategoryService.updateCategoryOrder(orderList);
            if (success) {
                result.put("success", true);
                result.put("message", "排序更新成功");
            } else {
                result.put("success", false);
                result.put("message", "排序更新失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "排序更新失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取一级分类（顶级分类）
     */
    @GetMapping("/level-one")
    @Operation(summary = "获取一级分类")
    public Map<String, Object> getLevelOneCategories() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<ProductCategory> categories = productCategoryService.lambdaQuery()
                    .eq(ProductCategory::getParentId, 0)
                    .eq(ProductCategory::getStatus, 1)
                    .orderByAsc(ProductCategory::getSortOrder)
                    .list();

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categories);
            result.put("total", categories.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取启用分类树（父类为启用状态）
     */
    @GetMapping("/active-tree")
    @Operation(summary = "获取启用分类树")
    public Map<String, Object> getActiveCategoryTree() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 先获取所有启用的顶级分类（parentId=0, status=1）
            List<ProductCategory> activeTopCategories = productCategoryService.lambdaQuery()
                    .eq(ProductCategory::getParentId, 0)
                    .eq(ProductCategory::getStatus, 1)
                    .orderByAsc(ProductCategory::getSortOrder)
                    .list();

            // 构建树形结构（包括所有子类，无论子类状态）
            List<ProductCategory> categoryTree = buildActiveCategoryTree(activeTopCategories);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryTree);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 获取停用分类树（父类为停用状态）
     */
    @GetMapping("/inactive-tree")
    @Operation(summary = "获取停用分类树")
    public Map<String, Object> getInactiveCategoryTree() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 先获取所有停用的顶级分类（parentId=0, status=0）
            List<ProductCategory> inactiveTopCategories = productCategoryService.lambdaQuery()
                    .eq(ProductCategory::getParentId, 0)
                    .eq(ProductCategory::getStatus, 0)
                    .orderByAsc(ProductCategory::getSortOrder)
                    .list();

            // 构建树形结构（只包括停用的子类）
            List<ProductCategory> categoryTree = buildInactiveCategoryTree(inactiveTopCategories);

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", categoryTree);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 构建启用分类树
     */
    private List<ProductCategory> buildActiveCategoryTree(List<ProductCategory> parentCategories) {
        List<ProductCategory> tree = new ArrayList<>();

        for (ProductCategory parent : parentCategories) {
            ProductCategory node = new ProductCategory();
            BeanUtils.copyProperties(parent, node);

            // 统计该分类下的商品数量
            long productCount = productService.lambdaQuery()
                    .eq(com.p2023115216demo.entity.Product::getCategoryId, parent.getId())
                    .count();
            node.setProductCount((int) productCount);

            // 递归获取子类（不限制状态）
            List<ProductCategory> children = productCategoryService.lambdaQuery()
                    .eq(ProductCategory::getParentId, parent.getId())
                    .orderByAsc(ProductCategory::getSortOrder)
                    .list();

            if (!children.isEmpty()) {
                List<ProductCategory> childTree = buildActiveCategoryTree(children);
                node.setChildren(childTree);
            }

            tree.add(node);
        }

        return tree;
    }

    /**
     * 构建停用分类树
     */
    private List<ProductCategory> buildInactiveCategoryTree(List<ProductCategory> parentCategories) {
        List<ProductCategory> tree = new ArrayList<>();

        for (ProductCategory parent : parentCategories) {
            ProductCategory node = new ProductCategory();
            BeanUtils.copyProperties(parent, node);

            // 统计该分类下的商品数量
            long productCount = productService.lambdaQuery()
                    .eq(com.p2023115216demo.entity.Product::getCategoryId, parent.getId())
                    .count();
            node.setProductCount((int) productCount);

            // 递归获取子类（只获取停用的子类）
            List<ProductCategory> children = productCategoryService.lambdaQuery()
                    .eq(ProductCategory::getParentId, parent.getId())
                    .eq(ProductCategory::getStatus, 0)
                    .orderByAsc(ProductCategory::getSortOrder)
                    .list();

            if (!children.isEmpty()) {
                List<ProductCategory> childTree = buildInactiveCategoryTree(children);
                node.setChildren(childTree);
            }

            tree.add(node);
        }

        return tree;
    }
}