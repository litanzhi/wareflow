import request from '@/utils/request'

// 仓库管理API
export default {
    // 获取仓库列表
    getWarehouseList() {
        return request.get('/api/warehouse/list')
    },

    // 根据ID获取仓库
    getWarehouseById(id) {
        return request.get(`/api/warehouse/${id}`)
    },

    // 新增仓库
    addWarehouse(data) {
        return request.post('/api/warehouse/add', data)
    },

    // 修改仓库
    updateWarehouse(data) {
        return request.put('/api/warehouse/update', data)
    },

    // 删除仓库
    deleteWarehouse(id) {
        return request.delete(`/api/warehouse/delete/${id}`)
    },

    // 启用仓库
    enableWarehouse(id) {
        return request.put(`/api/warehouse/enable/${id}`)
    },

    // 停用仓库
    disableWarehouse(id) {
        return request.put(`/api/warehouse/disable/${id}`)
    },

    // 搜索仓库
    searchWarehouse(keyword) {
        return request.get(`/api/warehouse/search?keyword=${keyword}`)
    },

    // 获取启用的仓库列表
    getActiveWarehouses() {
        return request.get('/api/warehouse/active')
    },

    // 根据编码查询仓库
    getWarehouseByCode(code) {
        return request.get(`/api/warehouse/code/${code}`)
    }
}