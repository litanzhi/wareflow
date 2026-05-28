import request from '@/utils/request'

export default {
    // 获取用户列表
    getUserList() {
        return request.get('/api/user/list')  // 注意：这里要加上/api前缀
    },

    // 根据ID获取用户
    getUserById(id) {
        return request.get(`/api/user/${id}`)
    },

    // 登录
    login(data) {
        return request.post('/api/user/login', data)
    },

    // 注册
    register(data) {
        return request.post('/api/user/register', data)
    },

    // 添加用户
    addUser(data) {
        return request.post('/api/user/add', data)
    },

    // 修改用户
    updateUser(data) {
        return request.put('/api/user/update', data)
    },

    // 删除用户
    deleteUser(id) {
        return request.delete(`/api/user/delete/${id}`)
    },

    // 禁用用户
    disableUser(id) {
        return request.put(`/api/user/disable/${id}`)
    },

    // 启用用户
    enableUser(id) {
        return request.put(`/api/user/enable/${id}`)
    },

    // 搜索用户
    searchUser(keyword) {
        return request.get(`/api/user/search?keyword=${keyword}`)
    }
}