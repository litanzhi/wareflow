import request from '@/utils/request'

const inventoryRecordApi = {
    // 获取库存记录列表
    getInventoryRecordList(params) {
        return request({
            url: '/api/inventory-record/list',
            method: 'get',
            params
        })
    },

    // 获取库存统计概览
    getInventoryRecordStats() {
        return request({
            url: '/api/inventory-record/stats',
            method: 'get'
        })
    },

    // 获取商品库存明细
    getProductStockDetail(productId) {
        return request({
            url: `/api/inventory-record/product/${productId}`,
            method: 'get'
        })
    },

    // 检查单个库存状态
    checkStockStatus(id) {
        return request({
            url: `/api/inventory-record/check-status/${id}`,
            method: 'put'
        })
    },

    // 批量检查库存状态
    batchCheckStockStatus() {
        return request({
            url: '/api/inventory-record/batch-check',
            method: 'put'
        })
    },

    // 获取库存状态选项
    getStatusOptions() {
        return request({
            url: '/api/inventory-record/status-options',
            method: 'get'
        })
    },

    // 获取预警类型选项
    getWarningOptions() {
        return request({
            url: '/api/inventory-record/warning-options',
            method: 'get'
        })
    }
}

export default inventoryRecordApi