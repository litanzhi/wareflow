import request from '@/utils/request'

// 商品分类管理API
export default {
    // 获取启用分类树
    getActiveCategoryTree() {
        return request.get('/api/product-category/active-tree')
    },

    // 获取停用分类树
    getInactiveCategoryTree() {
        return request.get('/api/product-category/inactive-tree')
    },
    // 获取分类列表
    getCategoryList() {
        return request.get('/api/product-category/list')
    },

    // 根据ID获取分类
    getCategoryById(id) {
        return request.get(`/api/product-category/${id}`)
    },

    // 新增分类
    addCategory(data) {
        return request.post('/api/product-category/add', data)
    },

    // 修改分类
    updateCategory(data) {
        return request.put('/api/product-category/update', data)
    },

    // 删除分类
    deleteCategory(id) {
        return request.delete(`/api/product-category/delete/${id}`)
    },

    // 启用分类
    enableCategory(id) {
        return request.put(`/api/product-category/enable/${id}`)
    },

    // 停用分类
    disableCategory(id) {
        return request.put(`/api/product-category/disable/${id}`)
    },

    // 搜索分类
    searchCategory(keyword) {
        return request.get(`/api/product-category/search?keyword=${keyword}`)
    },

    // 获取启用的分类列表
    getActiveCategories() {
        return request.get('/api/product-category/active')
    },

    // 根据编码查询分类
    getCategoryByCode(code) {
        return request.get(`/api/product-category/code/${code}`)
    },

    // 获取分类统计信息
    getCategoryStats() {
        return request.get('/api/product-category/stats')
    },

    // 获取分类树形结构
    getCategoryTree() {
        return request.get('/api/product-category/tree')
    },

    // 根据父级ID获取子分类
    getChildrenByParentId(parentId) {
        return request.get(`/api/product-category/children/${parentId}`)
    },

    // 获取分类完整路径
    getCategoryPath(id) {
        return request.get(`/api/product-category/path/${id}`)
    },

    // 移动分类
    moveCategory(data) {
        return request.post('/api/product-category/move', data)
    },

    // 更新分类排序
    updateCategoryOrder(data) {
        return request.post('/api/product-category/update-order', data)
    },

    // 修改九：新增API - 获取一级分类（顶级分类）
    getLevelOneCategories() {
        return request.get('/api/product-category/level-one')
    }
}