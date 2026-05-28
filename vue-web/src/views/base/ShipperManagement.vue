<template>
  <div class="shipper-management">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入货主编码、名称、联系人搜索"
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

      <div class="action-buttons">
        <el-button v-if="canEdit" type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增货主
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards" v-if="!searchMode">
      <el-row :gutter="20">
        <el-col :span="8">
          <div class="stat-card">
            <div class="stat-icon total">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total || 0 }}</div>
              <div class="stat-label">总货主数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-card">
            <div class="stat-icon active">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.activeCount || 0 }}</div>
              <div class="stat-label">启用货主</div>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-card">
            <div class="stat-icon inactive">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.inactiveCount || 0 }}</div>
              <div class="stat-label">停用货主</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 货主列表表格 -->
    <div class="table-container">
      <el-table
          :data="shipperList"
          border
          stripe
          style="width: 100%"
          v-loading="loading"
      >
        <el-table-column
            prop="shipperCode"
            label="货主编码"
            width="150"
            align="center"
        />

        <el-table-column
            prop="shipperName"
            label="货主名称"
            width="200"
        />

        <el-table-column
            prop="contactPerson"
            label="联系人"
            width="120"
        />

        <el-table-column
            prop="contactPhone"
            label="联系电话"
            width="150"
        />

        <el-table-column
            prop="address"
            label="地址"
            width="200"
            show-overflow-tooltip
        />

        <!-- 状态列 -->
        <el-table-column
            prop="status"
            label="状态"
            width="100"
            align="center"
        >
          <template #default="{ row }">
            <el-tag
                :type="row.status === 1 ? 'success' : 'danger'"
                effect="plain"
            >
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 创建时间 -->
        <el-table-column
            prop="createTime"
            label="创建时间"
            width="180"
        >
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column
            label="操作"
            width="200"
            align="center"
            fixed="right"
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

            <!-- 启用/停用按钮 -->
            <el-button
                v-if="row.status === 0"
                type="success"
                size="small"
                @click="handleEnable(row.id)"
            >
              启用
            </el-button>

            <el-button
                v-else
                type="warning"
                size="small"
                @click="handleDisable(row.id)"
            >
              停用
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
    <div class="pagination">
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

    <!-- 新增/编辑货主对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="700px"
        :close-on-click-modal="false"
    >
      <!-- 货主表单 -->
      <el-form
          ref="shipperFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="货主编码" prop="shipperCode">
              <el-input
                  v-model="formData.shipperCode"
                  placeholder="请输入货主编码"
                  :disabled="isEditMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="货主名称" prop="shipperName">
              <el-input
                  v-model="formData.shipperName"
                  placeholder="请输入货主名称"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 修改八：删除公司和税号行 -->

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input
                  v-model="formData.contactPerson"
                  placeholder="请输入联系人"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input
                  v-model="formData.contactPhone"
                  placeholder="请输入联系电话"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 修改九：删除邮箱和信用等级行 -->

        <el-form-item label="地址" prop="address">
          <el-input
              v-model="formData.address"
              placeholder="请输入地址"
          />
        </el-form-item>

        <!-- 修改十：删除银行账号和开户行行 -->

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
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
          <el-button v-if="canEdit" type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, User, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import shipperApi from '@/api/shipper'
import { formatDateTime } from '@/utils/dateUtil'
import { canEditModule } from '@/utils/auth'

// ========== 数据定义 ==========
const loading = ref(false)
const shipperList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchMode = ref(false)
const stats = ref({})
const canEdit = canEditModule('shipper')

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增货主')
const isEditMode = ref(false)
const shipperFormRef = ref()

// 表单数据
const formData = reactive({
  id: null,
  shipperCode: '',
  shipperName: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  shipperCode: [
    { required: true, message: '请输入货主编码', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  shipperName: [
    { required: true, message: '请输入货主名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ]
}

// ========== 生命周期 ==========
onMounted(() => {
  fetchShipperList()
  fetchShipperStats()
})

// ========== 方法定义 ==========

// 获取货主列表
const fetchShipperList = async () => {
  try {
    loading.value = true
    const response = await shipperApi.getShipperList()
    if (response.success) {
      shipperList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取货主列表失败')
    }
  } catch (error) {
    console.error('获取货主列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取货主统计信息
const fetchShipperStats = async () => {
  try {
    const response = await shipperApi.getShipperStats()
    if (response.success) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('获取货主统计失败:', error)
  }
}

// 搜索货主
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  try {
    loading.value = true
    const response = await shipperApi.searchShipper(searchKeyword.value)
    if (response.success) {
      shipperList.value = response.data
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
  fetchShipperList()
  fetchShipperStats()
}

// 新增货主
const handleAdd = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '新增货主'
  isEditMode.value = false

  // 重置表单数据
  Object.assign(formData, {
    id: null,
    shipperCode: '',
    shipperName: '',
    company: '',
    taxNumber: '',
    contactPerson: '',
    contactPhone: '',
    email: '',
    address: '',
    bankName: '',
    bankAccount: '',
    creditLevel: 3,
    status: 1,
    remark: ''
  })

  dialogVisible.value = true
}

// 编辑货主
const handleEdit = (row) => {
  dialogTitle.value = '编辑货主'
  isEditMode.value = true

  // 填充表单数据
  Object.assign(formData, {
    id: row.id,
    shipperCode: row.shipperCode,
    shipperName: row.shipperName,
    company: row.company || '',
    taxNumber: row.taxNumber || '',
    contactPerson: row.contactPerson || '',
    contactPhone: row.contactPhone || '',
    email: row.email || '',
    address: row.address || '',
    bankName: row.bankName || '',
    bankAccount: row.bankAccount || '',
    creditLevel: row.creditLevel || 3,
    status: row.status,
    remark: row.remark || ''
  })

  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    // 验证表单
    await shipperFormRef.value.validate()

    let response
    if (isEditMode.value) {
      // 编辑货主
      response = await shipperApi.updateShipper(formData)
    } else {
      // 新增货主
      response = await shipperApi.addShipper(formData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false
      fetchShipperList() // 刷新列表
      fetchShipperStats() // 刷新统计
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 删除货主
const handleDelete = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要删除这个货主吗？此操作不可撤销。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await shipperApi.deleteShipper(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchShipperList() // 刷新列表
        fetchShipperStats() // 刷新统计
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

// 停用货主
const handleDisable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要停用这个货主吗？停用后相关业务将受影响。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await shipperApi.disableShipper(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchShipperList() // 刷新列表
        fetchShipperStats() // 刷新统计
      } else {
        ElMessage.error(response.message || '停用失败')
      }
    } catch (error) {
      console.error('停用失败:', error)
      ElMessage.error('停用失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 启用货主
const handleEnable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    const response = await shipperApi.enableShipper(id)
    if (response.success) {
      ElMessage.success(response.message)
      fetchShipperList() // 刷新列表
      fetchShipperStats() // 刷新统计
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
  fetchShipperList()
}

// 当前页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchShipperList()
}
</script>

<style scoped>
.shipper-management {
  padding: 20px;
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

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-box {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.action-buttons {
  display: flex;
  align-items: center;
}

/* 统计卡片样式 */
.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
  height: 100px;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-icon.total {
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
}

.stat-icon.active {
  background-color: var(--el-color-success-light-9);
  color: var(--el-color-success);
}

.stat-icon.inactive {
  background-color: var(--el-color-warning-light-9);
  color: var(--el-color-warning);
}

.stat-icon .el-icon {
  font-size: 28px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 4px;
  color: var(--el-text-color-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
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
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    justify-content: flex-start;
    margin-bottom: 10px;
  }

  .action-buttons {
    justify-content: flex-start;
  }

  .el-col {
    margin-bottom: 15px;
  }
}
</style>
