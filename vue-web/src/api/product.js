import request from '@/utils/request'

const productApi = {
    // 获取商品列表
    getProductList(params) {
        return request({
            url: '/api/product/list',
            method: 'get',
            params
        })
    },

    // 根据ID获取商品
    getProductById(id) {
        return request({
            url: `/api/product/${id}`,
            method: 'get'
        })
    },

    // 新增商品
    addProduct(data) {
        return request({
            url: '/api/product/add',
            method: 'post',
            data
        })
    },

    // 修改商品
    updateProduct(data) {
        return request({
            url: '/api/product/update',
            method: 'put',
            data
        })
    },

    // 删除商品
    deleteProduct(id) {
        return request({
            url: `/api/product/delete/${id}`,
            method: 'delete'
        })
    },

    // 启用商品
    enableProduct(id) {
        return request({
            url: `/api/product/enable/${id}`,
            method: 'put'
        })
    },

    // 停用商品
    disableProduct(id) {
        return request({
            url: `/api/product/disable/${id}`,
            method: 'put'
        })
    },

    // 搜索商品
    searchProduct(params) {
        return request({
            url: '/api/product/search',
            method: 'get',
            params
        })
    },

    // 获取商品统计
    getProductStats() {
        return request({
            url: '/api/product/stats',
            method: 'get'
        })
    },

    // 检查商品编码
    checkProductCode(productCode, excludeId) {
        return request({
            url: '/api/product/check-code',
            method: 'get',
            params: {
                productCode,
                excludeId
            }
        })
    },

    // 获取启用的商品
    getEnabledProducts() {
        return request({
            url: '/api/product/enabled',
            method: 'get'
        })
    },

    uploadImage(file) {
        const formData = new FormData()
        formData.append('file', file)
        return request({
            url: '/api/product/upload-image',
            method: 'post',
            data: formData,
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    }
}

export default productApi
