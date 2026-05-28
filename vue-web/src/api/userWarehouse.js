import request from '@/utils/request'

// 用户-仓库关联API
export default {
    // 为用户分配仓库
    assignWarehouseToUser(data) {
        return request.post('/api/user-warehouse/assign', data)
    },

    // 移除用户的仓库权限
    removeWarehouseFromUser(data) {
        return request.delete('/api/user-warehouse/remove', { data })
    },

    // 获取用户的所有仓库
    getUserWarehouses(userId) {
        return request.get(`/api/user-warehouse/user/${userId}`)
    },

    // 获取仓库的所有用户
    getWarehouseUsers(warehouseId) {
        return request.get(`/api/user-warehouse/warehouse/${warehouseId}`)
    },

    // 检查用户是否有仓库访问权限
    checkUserAccess(userId, warehouseId) {
        return request.get(`/api/user-warehouse/check-access?userId=${userId}&warehouseId=${warehouseId}`)
    },

    // 批量分配仓库给用户
    batchAssignWarehouses(data) {
        return request.post('/api/user-warehouse/batch-assign', data)
    },

    // 更新用户的仓库权限
    updateUserWarehouseAccess(data) {
        return request.put('/api/user-warehouse/update-access', data)
    }
}