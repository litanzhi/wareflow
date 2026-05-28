import request from '@/utils/request'

const inventoryApi = {
    // 获取盘点单列表
    getInventoryList(params) {
        return request({
            url: '/api/inventory-check/list',
            method: 'get',
            params
        })
    },

    // 根据ID获取盘点单详情
    getInventoryById(id) {
        return request({
            url: `/api/inventory-check/${id}`,
            method: 'get'
        })
    },

    // 创建盘点单
    createInventory(data) {
        return request({
            url: '/api/inventory-check/add',
            method: 'post',
            data
        })
    },

    // 录入盘点结果
    recordInventoryResult(data) {
        return request({
            url: '/api/inventory-check/record-result',
            method: 'post',
            data
        })
    },

    // 完成盘点
    completeInventory(id) {
        return request({
            url: `/api/inventory-check/complete/${id}`,
            method: 'put'
        })
    },

    // 删除盘点单
    deleteInventory(id) {
        return request({
            url: `/api/inventory-check/delete/${id}`,
            method: 'delete'
        })
    },

    // 获取盘点统计
    getInventoryStats() {
        return request({
            url: '/api/inventory-check/stats',
            method: 'get'
        })
    },

    // 获取盘点类型选项
    getCheckTypes() {
        return request({
            url: '/api/inventory-check/check-types',
            method: 'get'
        })
    },

    // 获取状态选项
    getStatusOptions() {
        return request({
            url: '/api/inventory-check/status-options',
            method: 'get'
        })
    }
}

export default inventoryApi