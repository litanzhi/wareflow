import request from '@/utils/request'

// 库位管理API（简化版）
export default {
    // 获取库位列表
    getStorageLocationList() {
        return request.get('/api/storage-location/list')
    },

    // 根据ID获取库位
    getStorageLocationById(id) {
        return request.get(`/api/storage-location/${id}`)
    },

    // 根据仓库ID获取库位列表
    getStorageLocationsByWarehouseId(warehouseId) {
        return request.get(`/api/storage-location/warehouse/${warehouseId}`)
    },

    // 新增库位
    addStorageLocation(data) {
        return request.post('/api/storage-location/add', data)
    },

    // 修改库位
    updateStorageLocation(data) {
        return request.put('/api/storage-location/update', data)
    },

    // 删除库位
    deleteStorageLocation(id) {
        return request.delete(`/api/storage-location/delete/${id}`)
    },

    // 标记库位为占用
    occupyStorageLocation(id) {
        return request.put(`/api/storage-location/occupy/${id}`)
    },

    // 标记库位为空闲
    freeStorageLocation(id) {
        return request.put(`/api/storage-location/free/${id}`)
    },

    // 搜索库位
    searchStorageLocation(keyword) {
        return request.get(`/api/storage-location/search?keyword=${keyword}`)
    },

    // 根据编码查询库位
    getStorageLocationByCode(code) {
        return request.get(`/api/storage-location/code/${code}`)
    },

    // 获取空闲库位列表
    getAvailableStorageLocations(warehouseId) {
        return request.get(`/api/storage-location/available/${warehouseId}`)
    }
}