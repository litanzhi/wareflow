import request from '@/utils/request'

// 入库管理API
export default {
    // 获取入库单列表
    getInboundOrderList(params) {
        return request.get('/api/inbound-order/list', { params })
    },

    // 根据ID获取入库单
    getInboundOrderById(id) {
        return request.get(`/api/inbound-order/${id}`)
    },

    // 新增入库单
    addInboundOrder(data) {
        return request.post('/api/inbound-order/add', data)
    },

    // 修改入库单
    updateInboundOrder(data) {
        return request.put('/api/inbound-order/update', data)
    },

    // 删除入库单
    deleteInboundOrder(id) {
        return request.delete(`/api/inbound-order/delete/${id}`)
    },

    // 确认入库
    confirmInboundOrder(id) {
        return request.put(`/api/inbound-order/confirm/${id}`)
    },

    // 取消入库单
    cancelInboundOrder(id) {
        return request.put(`/api/inbound-order/cancel/${id}`)
    },

    // 获取入库统计概览
    getInboundStats() {
        return request.get('/api/inbound-order/stats')
    },

    // 获取入库统计报表
    getInboundStatistics(params) {
        return request.get('/api/inbound-order/statistics', { params })
    },

    // 获取入库类型分布统计（新增的方法）
    getInboundTypeDistribution(params) {
        return request.get('/api/inbound-order/statistics/type-distribution', { params })
    },

    // 获取入库商品排行
    getInboundProductRank(params) {
        return request.get('/api/inbound-order/statistics/product-rank', { params })
    },

    // 获取入库货主排行
    getInboundShipperRank(params) {
        return request.get('/api/inbound-order/statistics/shipper-rank', { params })
    }
}