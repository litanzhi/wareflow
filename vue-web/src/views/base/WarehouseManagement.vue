<template>
  <div class="warehouse-management">

    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入仓库编码、名称或地址搜索"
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
          新增仓库
        </el-button>
      </div>
    </div>

    <!-- 仓库列表表格 -->
    <div class="table-container">
      <el-table
          :data="warehouseList"
          border
          stripe
          style="width: 100%"
          v-loading="loading"
      >
        <el-table-column
            prop="warehouseCode"
            label="仓库编码"
            width="150"
            align="center"
        />

        <el-table-column
            prop="warehouseName"
            label="仓库名称"
            width="200"
        />

        <el-table-column
            prop="address"
            label="仓库地址"
            width="250"
            show-overflow-tooltip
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
            prop="area"
            label="仓库面积(㎡)"
            width="120"
            align="center"
        >
          <template #default="{ row }">
            {{ row.area ? row.area.toFixed(2) : '-' }}
          </template>
        </el-table-column>

        <el-table-column
            prop="capacity"
            label="库位容量"
            width="100"
            align="center"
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
        />

        <!-- 操作列 -->
        <el-table-column
            label="操作"
            width="250"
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

    <!-- 新增/编辑仓库对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="600px"
        :close-on-click-modal="false"
    >
      <!-- 仓库表单 -->
      <el-form
          ref="warehouseFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仓库编码" prop="warehouseCode">
              <el-input
                  v-model="formData.warehouseCode"
                  placeholder="请输入仓库编码"
                  :disabled="isEditMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="仓库名称" prop="warehouseName">
              <el-input
                  v-model="formData.warehouseName"
                  placeholder="请输入仓库名称"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="仓库地址" prop="address">
          <el-input
              v-model="formData.address"
              placeholder="请输入仓库地址"
          />
        </el-form-item>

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

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仓库面积(㎡)" prop="area">
              <el-input-number
                  v-model="formData.area"
                  :min="0"
                  :step="0.01"
                  style="width: 100%"
                  placeholder="请输入仓库面积"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="库位容量" prop="capacity">
              <el-input-number
                  v-model="formData.capacity"
                  :min="0"
                  :step="1"
                  style="width: 100%"
                  placeholder="请输入库位容量"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="仓库描述" prop="description">
          <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="请输入仓库描述"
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
import { Search, Plus } from '@element-plus/icons-vue'
import warehouseApi from '@/api/warehouse'
import { canEditModule } from '@/utils/auth'

// ========== 数据定义 ==========
const loading = ref(false)
const warehouseList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchMode = ref(false)
const canEdit = canEditModule('warehouse')

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增仓库')
const isEditMode = ref(false)
const warehouseFormRef = ref()

// 表单数据
const formData = reactive({
  id: null,
  warehouseCode: '',
  warehouseName: '',
  address: '',
  contactPerson: '',
  contactPhone: '',
  area: null,
  capacity: null,
  status: 1,
  description: ''
})

// 表单验证规则
const formRules = {
  warehouseCode: [
    { required: true, message: '请输入仓库编码', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  warehouseName: [
    { required: true, message: '请输入仓库名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  contactPhone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  area: [
    { type: 'number', message: '仓库面积必须为数字', trigger: 'blur' }
  ],
  capacity: [
    { type: 'number', message: '库位容量必须为整数', trigger: 'blur' }
  ]
}

// ========== 生命周期 ==========
onMounted(() => {
  fetchWarehouseList()
})

// ========== 方法定义 ==========

// 获取仓库列表
const fetchWarehouseList = async () => {
  try {
    loading.value = true
    const response = await warehouseApi.getWarehouseList()
    if (response.success) {
      warehouseList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取仓库列表失败')
    }
  } catch (error) {
    console.error('获取仓库列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 搜索仓库
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  try {
    loading.value = true
    const response = await warehouseApi.searchWarehouse(searchKeyword.value)
    if (response.success) {
      warehouseList.value = response.data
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
  fetchWarehouseList()
}

// 新增仓库
const handleAdd = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '新增仓库'
  isEditMode.value = false

  // 重置表单数据
  Object.assign(formData, {
    id: null,
    warehouseCode: '',
    warehouseName: '',
    address: '',
    contactPerson: '',
    contactPhone: '',
    area: null,
    capacity: null,
    status: 1,
    description: ''
  })

  dialogVisible.value = true
}

// 编辑仓库
const handleEdit = (row) => {
  dialogTitle.value = '编辑仓库'
  isEditMode.value = true

  // 填充表单数据
  Object.assign(formData, {
    id: row.id,
    warehouseCode: row.warehouseCode,
    warehouseName: row.warehouseName,
    address: row.address,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    area: row.area,
    capacity: row.capacity,
    status: row.status,
    description: row.description || ''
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
    await warehouseFormRef.value.validate()

    let response
    if (isEditMode.value) {
      // 编辑仓库
      response = await warehouseApi.updateWarehouse(formData)
    } else {
      // 新增仓库
      response = await warehouseApi.addWarehouse(formData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false
      fetchWarehouseList() // 刷新列表
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 删除仓库
const handleDelete = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要删除这个仓库吗？此操作不可撤销，同时会删除该仓库的所有用户关联。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await warehouseApi.deleteWarehouse(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchWarehouseList() // 刷新列表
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

// 停用仓库
const handleDisable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要停用这个仓库吗？停用后用户将无法访问该仓库。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await warehouseApi.disableWarehouse(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchWarehouseList() // 刷新列表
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

// 启用仓库
const handleEnable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    const response = await warehouseApi.enableWarehouse(id)
    if (response.success) {
      ElMessage.success(response.message)
      fetchWarehouseList() // 刷新列表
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
  fetchWarehouseList()
}

// 当前页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchWarehouseList()
}
</script>

<style scoped>
.warehouse-management {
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
}
</style>
