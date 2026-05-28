import request from '@/utils/request'

// 出库管理API
export default {
    // 获取出库单列表
    getOutboundOrderList(params) {
        return request.get('/api/outbound-order/list', { params })
    },

    // 根据ID获取出库单
    getOutboundOrderById(id) {
        return request.get(`/api/outbound-order/${id}`)
    },

    // 新增出库单
    addOutboundOrder(data) {
        return request.post('/api/outbound-order/add', data)
    },

    // 修改出库单
    updateOutboundOrder(data) {
        return request.put('/api/outbound-order/update', data)
    },

    // 删除出库单
    deleteOutboundOrder(id) {
        return request.delete(`/api/outbound-order/delete/${id}`)
    },

    // 确认出库
    confirmOutboundOrder(id) {
        return request.put(`/api/outbound-order/confirm/${id}`)
    },

    // 取消出库单
    cancelOutboundOrder(id) {
        return request.put(`/api/outbound-order/cancel/${id}`)
    },

    // 获取出库统计概览
    getOutboundStats() {
        return request.get('/api/outbound-order/stats')
    },

    // 获取出库统计报表
    getOutboundStatistics(params) {
        return request.get('/api/outbound-order/statistics', { params })
    },

    // 获取出库类型分布统计
    getOutboundTypeDistribution(params) {
        return request.get('/api/outbound-order/statistics/type-distribution', { params })
    },

    // 获取出库商品排行
    getOutboundProductRank(params) {
        return request.get('/api/outbound-order/statistics/product-rank', { params })
    },

    // 获取出库货主排行
    getOutboundShipperRank(params) {
        return request.get('/api/outbound-order/statistics/shipper-rank', { params })
    }
}