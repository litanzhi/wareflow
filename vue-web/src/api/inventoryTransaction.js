import request from '@/utils/request'

const inventoryTransactionApi = {
    // 获取库存流水列表
    getTransactionList(params) {
        return request({
            url: '/api/inventory-transaction/list',
            method: 'get',
            params
        })
    },

    // 获取商品库存流水明细
    getProductTransactions(productId, params) {
        return request({
            url: `/api/inventory-transaction/product/${productId}`,
            method: 'get',
            params
        })
    },

    // 获取库存流水统计
    getTransactionStats(params) {
        return request({
            url: '/api/inventory-transaction/stats',
            method: 'get',
            params
        })
    },

    // 获取流水类型选项
    getTransactionTypes() {
        return request({
            url: '/api/inventory-transaction/transaction-types',
            method: 'get'
        })
    },

    // 获取订单类型选项
    getOrderTypes() {
        return request({
            url: '/api/inventory-transaction/order-types',
            method: 'get'
        })
    },

    // 测试记录流水
    testRecordTransaction(data) {
        return request({
            url: '/api/inventory-transaction/test-record',
            method: 'post',
            data
        })
    }
}

export default inventoryTransactionApi