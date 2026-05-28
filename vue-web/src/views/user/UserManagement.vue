<template>
  <div class="user-management">
    <!-- 搜索和操作区域 -->
    <div class="header">
      <!-- 搜索框 -->
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入用户名、姓名或手机号搜索"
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

      <!-- 新增按钮 -->
      <div class="action-buttons">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
      </div>
    </div>

    <!-- 用户列表表格 -->
    <div class="table-container">
      <el-table
          :data="userList"
          border
          stripe
          style="width: 100%"
          v-loading="loading"
      >
        

        <el-table-column
            prop="username"
            label="用户名"
            min-width="120"
        />

        <el-table-column
            prop="realName"
            label="真实姓名"
            min-width="100"
        />

        <el-table-column
            prop="phone"
            label="手机号"
            min-width="130"
        />

        <el-table-column
            prop="email"
            label="邮箱"
            min-width="180"
        />

        <!-- 状态列 -->
        <el-table-column
            prop="status"
            label="状态"
            min-width="80"
            align="center"
        >
          <template #default="{ row }">
            <el-tag
                :type="row.status === 1 ? 'success' : 'danger'"
                effect="plain"
            >
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 角色列 -->
        <el-table-column
            prop="role"
            label="角色"
            min-width="100"
            align="center"
        >
          <template #default="{ row }">
            <el-tag
                :type="getRoleTagType(row.role)"
            >
              {{ formatRole(row.role) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 创建时间 -->
        <el-table-column
            prop="createTime"
            label="创建时间"
            min-width="150"
        />

        <!-- 操作列 -->
        <el-table-column
            label="操作"
            min-width="180"
            align="center"
        >
          <template #default="{ row }">
            <!-- 编辑按钮 -->
            <el-button
                type="primary"
                size="small"
                @click="handleEdit(row)"
            >
              编辑
            </el-button>

            <!-- 禁用/启用按钮 -->
            <el-button
                v-if="row.status === 1"
                type="warning"
                size="small"
                @click="handleDisable(row.id)"
            >
              禁用
            </el-button>

            <el-button
                v-else
                type="success"
                size="small"
                @click="handleEnable(row.id)"
            >
              启用
            </el-button>

            <!-- 删除按钮 -->
            <el-button
                type="danger"
                size="small"
                @click="handleDelete(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页组件 -->
    <div class="pagination" v-if="!searchMode">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <!-- 新增/编辑用户对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="500px"
        :close-on-click-modal="false"
    >
      <!-- 用户表单 -->
      <el-form
          ref="userFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="formData.username"
              placeholder="请输入用户名"
              :disabled="isEditMode"
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="formData.password"
              type="password"
              placeholder="请输入密码"
              show-password
          />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input
              v-model="formData.realName"
              placeholder="请输入真实姓名"
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="formData.phone"
              placeholder="请输入手机号"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="formData.email"
              placeholder="请输入邮箱"
          />
        </el-form-item>

        <el-form-item label="角色" prop="role">
          <el-select
              v-model="formData.role"
              placeholder="请选择角色"
              style="width: 100%"
          >
            <el-option label="管理员" value="admin" />
            <el-option label="经理" value="manager" />
            <el-option label="普通用户" value="user" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
              v-model="formData.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import userApi from '../../api/user.js' // 引入API

// ========== 数据定义 ==========
const loading = ref(false) // 加载状态
const userList = ref([]) // 用户列表数据
const total = ref(0) // 总数据量
const currentPage = ref(1) // 当前页码
const pageSize = ref(10) // 每页数量
const searchKeyword = ref('') // 搜索关键词
const searchMode = ref(false) // 是否处于搜索模式

// 对话框相关
const dialogVisible = ref(false) // 对话框显示状态
const dialogTitle = ref('新增用户') // 对话框标题
const isEditMode = ref(false) // 是否为编辑模式
const userFormRef = ref() // 表单引用

// 表单数据
const formData = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  role: 'user',
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

// ========== 生命周期 ==========
onMounted(() => {
  fetchUserList()
})

// ========== 方法定义 ==========

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const response = await userApi.getUserList()
    if (response.success) {
      userList.value = response.data
      total.value = response.total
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

// 新增用户
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  isEditMode.value = false

  // 重置表单数据
  Object.assign(formData, {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    role: 'user',
    status: 1,
    remark: ''
  })

  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  isEditMode.value = true

  // 填充表单数据
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    password: '', // 密码留空，让用户决定是否修改
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    role: row.role,
    status: row.status,
    remark: row.remark || ''
  })

  dialogVisible.value = true
}

// 提交表单（新增或编辑）
const submitForm = async () => {
  try {
    // 验证表单
    await userFormRef.value.validate()

    const userData = { ...formData }

    // 如果是编辑模式且密码为空，则删除password字段（不修改密码）
    if (isEditMode.value && !userData.password) {
      delete userData.password
    }

    let response
    if (isEditMode.value) {
      // 编辑用户
      response = await userApi.updateUser(userData)
    } else {
      // 新增用户
      response = await userApi.addUser(userData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false
      fetchUserList() // 刷新列表
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 删除用户
const handleDelete = (id) => {
  ElMessageBox.confirm(
      '确定要删除这个用户吗？此操作不可撤销。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await userApi.deleteUser(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchUserList() // 刷新列表
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 禁用用户
const handleDisable = async (id) => {
  ElMessageBox.confirm(
      '确定要禁用这个用户吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await userApi.disableUser(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchUserList() // 刷新列表
      } else {
        ElMessage.error(response.message || '禁用失败')
      }
    } catch (error) {
      console.error('禁用失败:', error)
      ElMessage.error('禁用失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 启用用户
const handleEnable = async (id) => {
  try {
    const response = await userApi.enableUser(id)
    if (response.success) {
      ElMessage.success(response.message)
      fetchUserList() // 刷新列表
    } else {
      ElMessage.error(response.message || '启用失败')
    }
  } catch (error) {
    console.error('启用失败:', error)
    ElMessage.error('启用失败，请稍后重试')
  }
}

// 分页大小改变
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchUserList()
}

// 当前页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchUserList()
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
.user-management {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  align-items: center;
}

.action-buttons {
  display: flex;
  align-items: center;
}

.table-container {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }

  .search-box {
    justify-content: flex-start;
  }

  .action-buttons {
    justify-content: flex-start;
  }
}
</style>