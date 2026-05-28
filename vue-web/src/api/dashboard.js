import request from '@/utils/request'

// 控制台仪表板API
export default {
    // 获取控制台概览数据
    getDashboardOverview() {
        return request.get('/api/dashboard/overview')
    },

    // 获取库存概览数据
    getInventoryOverview() {
        return request.get('/api/dashboard/inventory-overview')
    },

    // 获取出入库统计趋势
    getInboundOutboundTrend(days = 30) {
        return request.get('/api/dashboard/inbound-outbound-trend', {
            params: { days }
        })
    },

    // 获取仓库使用率统计
    getWarehouseUsage() {
        return request.get('/api/dashboard/warehouse-usage')
    },

    // 获取库存预警数据
    getInventoryAlerts() {
        return request.get('/api/dashboard/inventory-alerts')
    },

    // 获取快速统计卡片数据
    getQuickStats() {
        return request.get('/api/dashboard/quick-stats')
    },

    // 获取商品库存排行
    getProductStockRank(limit = 10) {
        return request.get('/api/dashboard/product-stock-rank', {
            params: { limit }
        })
    },

    // 获取今日待办任务
    getTodayTasks() {
        return request.get('/api/dashboard/today-tasks')
    },

    // 获取系统性能指标
    getSystemMetrics() {
        return request.get('/api/dashboard/system-metrics')
    },

    // 获取所有控制台数据（一次性获取）
    getAllDashboardData() {
        return request.get('/api/dashboard/all-data')
    }
}