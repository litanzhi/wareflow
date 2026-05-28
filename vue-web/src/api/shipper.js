import request from '@/utils/request'

// 货主管理API
export default {
    // 获取货主列表
    getShipperList() {
        return request.get('/api/shipper/list')
    },

    // 根据ID获取货主
    getShipperById(id) {
        return request.get(`/api/shipper/${id}`)
    },

    // 新增货主
    addShipper(data) {
        return request.post('/api/shipper/add', data)
    },

    // 修改货主
    updateShipper(data) {
        return request.put('/api/shipper/update', data)
    },

    // 删除货主
    deleteShipper(id) {
        return request.delete(`/api/shipper/delete/${id}`)
    },

    // 启用货主
    enableShipper(id) {
        return request.put(`/api/shipper/enable/${id}`)
    },

    // 停用货主
    disableShipper(id) {
        return request.put(`/api/shipper/disable/${id}`)
    },

    // 搜索货主
    searchShipper(keyword) {
        return request.get(`/api/shipper/search?keyword=${keyword}`)
    },

    // 获取启用的货主列表
    getActiveShippers() {
        return request.get('/api/shipper/active')
    },

    // 根据编码查询货主
    getShipperByCode(code) {
        return request.get(`/api/shipper/code/${code}`)
    },

    // 获取货主统计信息
    getShipperStats() {
        return request.get('/api/shipper/stats')
    }
}