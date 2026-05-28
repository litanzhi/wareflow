<template>
  <div class="user-role-management">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入用户名、姓名搜索用户"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
            style="width: 300px; margin-right: 15px;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearch">
          搜索
        </el-button>
        <el-button @click="resetSearch">
          重置
        </el-button>
      </div>
    </div>

    <!-- 用户列表和权限分配区域 -->
    <div class="main-content">
      <!-- 左侧：用户列表 -->
      <div class="user-list-section">
        <div class="section-header">
          <h3>用户列表</h3>
          <span>共 {{ totalUsers }} 个用户</span>
        </div>

        <div class="user-list-container">
          <el-table
              :data="userList"
              border
              stripe
              style="width: 100%"
              v-loading="loading"
              highlight-current-row
              @row-click="handleUserSelect"
          >
            <el-table-column
                prop="username"
                label="用户名"
                width="120"
            >
              <template #default="{ row }">
                <div class="user-info">
                  <div class="username">{{ row.username }}</div>
                  <div class="real-name" v-if="row.realName">{{ row.realName }}</div>
                </div>
              </template>
            </el-table-column>

            <el-table-column
                prop="role"
                label="角色"
                width="100"
                align="center"
            >
              <template #default="{ row }">
                <el-tag :type="getRoleTagType(row.role)" size="small">
                  {{ formatRole(row.role) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column
                prop="warehouseCount"
                label="仓库权限数"
                width="100"
                align="center"
            >
              <template #default="{ row }">
                <el-tag type="info" size="small">
                  {{ row.warehouseCount || 0 }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column
                prop="status"
                label="状态"
                width="80"
                align="center"
            >
              <template #default="{ row }">
                <el-tag
                    :type="row.status === 1 ? 'success' : 'danger'"
                    size="small"
                >
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 分页 -->
        <div class="pagination">
          <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next"
              :total="totalUsers"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <!-- 右侧：权限分配区域 -->
      <div class="permission-section" v-if="selectedUser">
        <div class="section-header">
          <h3>仓库权限分配</h3>
          <div class="user-info-display">
            <span>当前用户：{{ selectedUser.username }}</span>
            <span v-if="selectedUser.realName">({{ selectedUser.realName }})</span>
          </div>
        </div>

        <!-- 批量分配区域 -->
        <div class="batch-assign-section">
          <el-card class="box-card">
            <template #header>
              <div class="card-header">
                <span>批量分配仓库</span>
              </div>
            </template>

            <div class="batch-assign-content">
              <div class="form-row">
                <el-select
                    v-model="selectedWarehouses"
                    multiple
                    placeholder="选择要分配的仓库"
                    style="width: 100%; margin-bottom: 15px;"
                    filterable
                >
                  <el-option
                      v-for="warehouse in allWarehouses"
                      :key="warehouse.id"
                      :label="`${warehouse.warehouseCode} - ${warehouse.warehouseName}`"
                      :value="warehouse.id"
                  />
                </el-select>
              </div>

              <div class="form-row">
                <el-select
                    v-model="batchAccessLevel"
                    placeholder="选择权限级别"
                    style="width: 200px; margin-right: 15px;"
                >
                  <el-option label="只读" value="read" />
                  <el-option label="读写" value="write" />
                  <el-option label="管理" value="admin" />
                </el-select>

                <el-button
                    type="primary"
                    :disabled="selectedWarehouses.length === 0 || !batchAccessLevel"
                    @click="handleBatchAssign"
                >
                  批量分配
                </el-button>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 已分配仓库列表 -->
        <div class="assigned-warehouses-section">
          <el-card class="box-card">
            <template #header>
              <div class="card-header">
                <span>已分配的仓库 ({{ userWarehouses.length }})</span>
                <el-button
                    type="danger"
                    size="small"
                    :disabled="selectedRows.length === 0"
                    @click="handleBatchRemove"
                >
                  批量移除
                </el-button>
              </div>
            </template>

            <div class="warehouse-table-container">
              <el-table
                  :data="userWarehouses"
                  border
                  stripe
                  style="width: 100%"
                  v-loading="warehouseLoading"
                  @selection-change="handleSelectionChange"
              >
                <el-table-column type="selection" min-width="55" />

                <el-table-column
                    prop="warehouseCode"
                    label="仓库编码"
                    min-width="100"
                />

                <el-table-column
                    prop="warehouseName"
                    label="仓库名称"
                    min-width="120"
                />

                <el-table-column
                    prop="address"
                    label="仓库地址"
                    min-width="150"
                    show-overflow-tooltip
                />

                <el-table-column
                    prop="accessLevel"
                    label="权限级别"
                    min-width="100"
                    align="center"
                >
                  <template #default="{ row }">
                    <el-select
                        v-model="row.accessLevel"
                        size="small"
                        @change="updateAccessLevel(row.warehouseId, row.accessLevel)"
                    >
                      <el-option label="只读" value="read" />
                      <el-option label="读写" value="write" />
                      <el-option label="管理" value="admin" />
                    </el-select>
                  </template>
                </el-table-column>

                <el-table-column
                    prop="assignTime"
                    label="分配时间"
                    min-width="150"
                />

                <el-table-column
                    label="操作"
                    min-width="80"
                    align="center"
                >
                  <template #default="{ row }">
                    <el-button
                        type="danger"
                        size="small"
                        @click="removeWarehousePermission(row.warehouseId)"
                    >
                      移除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 空状态 -->
            <div class="empty-state" v-if="userWarehouses.length === 0 && !warehouseLoading">
              <el-empty description="该用户暂无仓库权限">
                <el-button type="primary" @click="scrollToBatchAssign">
                  去分配仓库
                </el-button>
              </el-empty>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 右侧空状态 -->
      <div class="permission-section empty" v-else>
        <div class="empty-content">
          <el-icon><User /></el-icon>
          <p>请从左侧选择一个用户进行权限管理</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, User } from '@element-plus/icons-vue'
import userApi from '@/api/user'
import warehouseApi from '@/api/warehouse'
import userWarehouseApi from '@/api/userWarehouse'
import { formatDateTime } from '@/utils/dateUtil.js'

// ========== 数据定义 ==========
const loading = ref(false)
const userList = ref([])
const totalUsers = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchMode = ref(false)

// 选中的用户
const selectedUser = ref(null)

// 所有仓库列表
const allWarehouses = ref([])
const selectedWarehouses = ref([])
const batchAccessLevel = ref('read')

// 用户仓库权限
const userWarehouses = ref([])
const warehouseLoading = ref(false)
const selectedRows = ref([])

// ========== 生命周期 ==========
onMounted(() => {
  fetchUserList()
  fetchAllWarehouses()
})

// ========== 方法定义 ==========

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const response = await userApi.getUserList()
    if (response.success) {
      userList.value = response.data
      totalUsers.value = response.total

      // 为每个用户添加仓库数量统计
      for (const user of userList.value) {
        await fetchUserWarehouseCount(user)
      }
    } else {
      ElMessage.error(response.message || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取用户仓库数量
const fetchUserWarehouseCount = async (user) => {
  try {
    const response = await userWarehouseApi.getUserWarehouses(user.id)
    if (response.success) {
      user.warehouseCount = response.data.length
    }
  } catch (error) {
    console.error('获取用户仓库数量失败:', error)
    user.warehouseCount = 0
  }
}

// 获取所有仓库
const fetchAllWarehouses = async () => {
  try {
    const response = await warehouseApi.getWarehouseList()
    if (response.success) {
      allWarehouses.value = response.data.filter(wh => wh.status === 1) // 只显示启用的仓库
    }
  } catch (error) {
    console.error('获取仓库列表失败:', error)
  }
}

// 搜索用户
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  try {
    loading.value = true
    const response = await userApi.searchUser(searchKeyword.value)
    if (response.success) {
      userList.value = response.data
      searchMode.value = true
      totalUsers.value = response.data.length
    } else {
      ElMessage.error(response.message || '搜索失败')
    }
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = ''
  searchMode.value = false
  fetchUserList()
}

// 选择用户
const handleUserSelect = async (user) => {
  selectedUser.value = user
  selectedWarehouses.value = []
  batchAccessLevel.value = 'read'

  // 获取用户的仓库权限
  await fetchUserWarehouses(user.id)
}

// 获取用户的仓库权限
const fetchUserWarehouses = async (userId) => {
  try {
    warehouseLoading.value = true
    const response = await userWarehouseApi.getUserWarehouses(userId)
    if (response.success) {
      userWarehouses.value = response.data.map(item => ({
        ...item,
        assignTime: formatDateTime(item.createTime)
      }))
    } else {
      ElMessage.error(response.message || '获取仓库权限失败')
      userWarehouses.value = []
    }
  } catch (error) {
    console.error('获取用户仓库权限失败:', error)
    ElMessage.error('获取仓库权限失败，请稍后重试')
    userWarehouses.value = []
  } finally {
    warehouseLoading.value = false
  }
}

// 批量分配仓库
const handleBatchAssign = async () => {
  if (!selectedUser.value) {
    ElMessage.warning('请先选择用户')
    return
  }

  if (selectedWarehouses.value.length === 0) {
    ElMessage.warning('请选择要分配的仓库')
    return
  }

  if (!batchAccessLevel.value) {
    ElMessage.warning('请选择权限级别')
    return
  }

  try {
    const data = {
      userId: selectedUser.value.id,
      warehouseIds: selectedWarehouses.value,
      accessLevel: batchAccessLevel.value
    }

    const response = await userWarehouseApi.batchAssignWarehouses(data)
    if (response.success) {
      ElMessage.success('批量分配成功')

      // 刷新数据
      await Promise.all([
        fetchUserWarehouses(selectedUser.value.id),
        fetchUserWarehouseCount(selectedUser.value)
      ])

      // 清空选择
      selectedWarehouses.value = []
    } else {
      ElMessage.error(response.message || '批量分配失败')
    }
  } catch (error) {
    console.error('批量分配失败:', error)
    ElMessage.error('批量分配失败，请稍后重试')
  }
}

// 更新权限级别
const updateAccessLevel = async (warehouseId, accessLevel) => {
  try {
    const data = {
      userId: selectedUser.value.id,
      warehouseId: warehouseId,
      accessLevel: accessLevel
    }

    const response = await userWarehouseApi.updateUserWarehouseAccess(data)
    if (response.success) {
      ElMessage.success('权限更新成功')
    } else {
      ElMessage.error(response.message || '权限更新失败')
    }
  } catch (error) {
    console.error('权限更新失败:', error)
    ElMessage.error('权限更新失败，请稍后重试')
  }
}

// 移除单个仓库权限
const removeWarehousePermission = async (warehouseId) => {
  ElMessageBox.confirm(
      '确定要移除这个仓库权限吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const data = {
        userId: selectedUser.value.id,
        warehouseId: warehouseId
      }

      const response = await userWarehouseApi.removeWarehouseFromUser(data)
      if (response.success) {
        ElMessage.success('移除成功')

        // 刷新数据
        await Promise.all([
          fetchUserWarehouses(selectedUser.value.id),
          fetchUserWarehouseCount(selectedUser.value)
        ])
      } else {
        ElMessage.error(response.message || '移除失败')
      }
    } catch (error) {
      console.error('移除失败:', error)
      ElMessage.error('移除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 批量移除
const handleBatchRemove = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要移除的仓库')
    return
  }

  ElMessageBox.confirm(
      `确定要移除选中的 ${selectedRows.value.length} 个仓库权限吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const promises = selectedRows.value.map(row =>
          userWarehouseApi.removeWarehouseFromUser({
            userId: selectedUser.value.id,
            warehouseId: row.warehouseId
          })
      )

      const results = await Promise.all(promises)
      const allSuccess = results.every(res => res.success)

      if (allSuccess) {
        ElMessage.success(`成功移除 ${selectedRows.value.length} 个仓库权限`)

        // 刷新数据
        await Promise.all([
          fetchUserWarehouses(selectedUser.value.id),
          fetchUserWarehouseCount(selectedUser.value)
        ])

        // 清空选择
        selectedRows.value = []
      } else {
        ElMessage.error('部分移除失败，请重试')
      }
    } catch (error) {
      console.error('批量移除失败:', error)
      ElMessage.error('批量移除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 表格行选择变化
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

// 滚动到批量分配区域
const scrollToBatchAssign = () => {
  nextTick(() => {
    const batchSection = document.querySelector('.batch-assign-section')
    if (batchSection) {
      batchSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  })
}

// 分页大小改变
const handleSizeChange = (val) => {
  pageSize.value = val
  if (!searchMode.value) {
    fetchUserList()
  }
}

// 当前页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  if (!searchMode.value) {
    fetchUserList()
  }
}

// 格式化角色显示
const formatRole = (role) => {
  const roleMap = {
    admin: '管理员',
    manager: '经理',
    user: '普通用户'
  }
  return roleMap[role] || role
}

// 获取角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    admin: 'danger',
    manager: 'warning',
    user: 'success'
  }
  return typeMap[role] || 'info'
}
</script>

<style scoped>
.user-role-management {
  padding: 20px;
  height: 100%;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 10px;
  color: var(--el-text-color-primary);
}

.search-box {
  display: flex;
  align-items: center;
}

.main-content {
  display: flex;
  gap: 20px;
  height: calc(100vh - 180px);
}

.user-list-section {
  flex: 0 0 400px;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 15px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--el-border-color);
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.user-list-container {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 15px;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 500;
}

.real-name {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}

.pagination {
  padding-top: 15px;
  border-top: 1px solid var(--el-border-color);
}

.permission-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.permission-section.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.empty-content {
  text-align: center;
}

.empty-content .el-icon {
  font-size: 60px;
  color: var(--el-color-info-light-5);
  margin-bottom: 15px;
}

.empty-content p {
  font-size: 16px;
  color: var(--el-text-color-secondary);
}

.batch-assign-section .box-card {
  height: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.assigned-warehouses-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.warehouse-table-container {
  flex: 1;
  overflow-y: auto;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

.user-info-display {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

/* 滚动条样式 */
.user-list-container::-webkit-scrollbar,
.warehouse-table-container::-webkit-scrollbar {
  width: 6px;
}

.user-list-container::-webkit-scrollbar-track,
.warehouse-table-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.user-list-container::-webkit-scrollbar-thumb,
.warehouse-table-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.user-list-container::-webkit-scrollbar-thumb:hover,
.warehouse-table-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    flex-direction: column;
    height: auto;
  }

  .user-list-section {
    flex: none;
    height: 400px;
  }

  .permission-section {
    min-height: 500px;
  }
}
</style>