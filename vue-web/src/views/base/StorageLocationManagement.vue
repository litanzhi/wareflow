<template>
  <div class="storage-location-management">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入库位编码、名称搜索"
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
          新增库位
        </el-button>
      </div>
    </div>

    <!-- 库位列表表格 -->
    <div class="table-container">
      <el-table
          :data="locationList"
          border
          stripe
          style="width: 100%"
          v-loading="loading"
      >
        <el-table-column
            prop="warehouseCode"
            label="仓库编码"
            width="120"
            align="center"
        />

        <el-table-column
            prop="warehouseName"
            label="仓库名称"
            width="150"
        />

        <el-table-column
            prop="locationCode"
            label="库位编码"
            width="150"
            align="center"
        />

        <el-table-column
            prop="locationName"
            label="库位名称"
            width="150"
        />

        <el-table-column
            prop="locationType"
            label="库位类型"
            width="100"
            align="center"
        >
          <template #default="{ row }">
            <el-tag :type="getLocationTypeTagType(row.locationType)" size="small">
              {{ formatLocationType(row.locationType) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
            prop="maxCapacity"
            label="最大容量"
            width="100"
            align="center"
        />

        <el-table-column
            prop="currentCapacity"
            label="当前容量"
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
              {{ row.status === 1 ? '空闲' : '占用' }}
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

            <!-- 状态操作按钮 -->
            <el-button
                v-if="row.status === 1"
                type="warning"
                size="small"
                @click="handleOccupy(row.id)"
            >
              标记占用
            </el-button>

            <el-button
                v-else
                type="success"
                size="small"
                @click="handleFree(row.id)"
            >
              标记空闲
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

    <!-- 新增/编辑库位对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="600px"
        :close-on-click-modal="false"
    >
      <!-- 库位表单 -->
      <el-form
          ref="locationFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属仓库" prop="warehouseId">
              <el-select
                  v-model="formData.warehouseId"
                  placeholder="请选择仓库"
                  style="width: 100%"
                  filterable
              >
                <el-option
                    v-for="warehouse in warehouseList"
                    :key="warehouse.id"
                    :label="`${warehouse.warehouseCode} - ${warehouse.warehouseName}`"
                    :value="warehouse.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="库位编码" prop="locationCode">
              <el-input
                  v-model="formData.locationCode"
                  placeholder="请输入库位编码"
                  :disabled="isEditMode"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库位名称" prop="locationName">
              <el-input
                  v-model="formData.locationName"
                  placeholder="请输入库位名称"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="库位类型" prop="locationType">
              <el-select
                  v-model="formData.locationType"
                  placeholder="请选择库位类型"
                  style="width: 100%"
              >
                <el-option label="存储位" :value="1" />
                <el-option label="拣货位" :value="2" />
                <el-option label="其他" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最大容量" prop="maxCapacity">
              <el-input-number
                  v-model="formData.maxCapacity"
                  :min="1"
                  :step="1"
                  style="width: 100%"
                  placeholder="最大容量"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select
                  v-model="formData.status"
                  placeholder="请选择状态"
                  style="width: 100%"
              >
                <el-option label="空闲" :value="1" />
                <el-option label="占用" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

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
import { Search, Plus } from '@element-plus/icons-vue'
import storageLocationApi from '@/api/storageLocation'
import warehouseApi from '@/api/warehouse'
import { canEditModule } from '@/utils/auth'

// ========== 数据定义 ==========
const loading = ref(false)
const locationList = ref([])  // 当前页显示的数据
const allLocationList = ref([])  // 所有数据
const searchResultList = ref([])  // 搜索结果数据
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchMode = ref(false)
const canEdit = canEditModule('storageLocation')

// 仓库列表
const warehouseList = ref([])

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增库位')
const isEditMode = ref(false)
const locationFormRef = ref()

// 表单数据
const formData = reactive({
  id: null,
  warehouseId: null,
  locationCode: '',
  locationName: '',
  locationType: 1,
  maxCapacity: 100,
  currentCapacity: 0,
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  warehouseId: [
    { required: true, message: '请选择仓库', trigger: 'change' }
  ],
  locationCode: [
    { required: true, message: '请输入库位编码', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  locationName: [
    { required: true, message: '请输入库位名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ]
}

// ========== 分页处理方法 ==========

// 更新分页数据
const updatePagedData = () => {
  if (searchMode.value) {
    // 搜索模式下，从搜索结果的全部数据中分页
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    locationList.value = searchResultList.value.slice(start, end)
    total.value = searchResultList.value.length
  } else {
    // 正常模式下，从全部数据中分页
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    locationList.value = allLocationList.value.slice(start, end)
    total.value = allLocationList.value.length
  }
}

// ========== 生命周期 ==========
onMounted(() => {
  fetchStorageLocationList()
  fetchWarehouseList()
})

// ========== 方法定义 ==========

// 获取库位列表
const fetchStorageLocationList = async () => {
  try {
    loading.value = true
    const response = await storageLocationApi.getStorageLocationList()
    if (response.success) {
      allLocationList.value = response.data  // 存储全部数据
      updatePagedData()  // 更新分页后的数据
    } else {
      ElMessage.error(response.message || '获取库位列表失败')
    }
  } catch (error) {
    console.error('获取库位列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取仓库列表
const fetchWarehouseList = async () => {
  try {
    const response = await warehouseApi.getWarehouseList()
    if (response.success) {
      warehouseList.value = response.data.filter(wh => wh.status === 1) // 只显示启用的仓库
    }
  } catch (error) {
    console.error('获取仓库列表失败:', error)
  }
}

// 搜索库位
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  try {
    loading.value = true
    const response = await storageLocationApi.searchStorageLocation(searchKeyword.value)
    if (response.success) {
      searchResultList.value = response.data  // 存储搜索结果
      searchMode.value = true
      currentPage.value = 1  // 搜索后重置到第一页
      updatePagedData()  // 更新分页后的数据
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
  searchResultList.value = []
  currentPage.value = 1  // 重置到第一页
  updatePagedData()  // 更新分页后的数据
}

// 新增库位
const handleAdd = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '新增库位'
  isEditMode.value = false

  // 重置表单数据
  Object.assign(formData, {
    id: null,
    warehouseId: null,
    locationCode: '',
    locationName: '',
    locationType: 1,
    maxCapacity: 100,
    currentCapacity: 0,
    status: 1,
    remark: ''
  })

  dialogVisible.value = true
}

// 编辑库位
const handleEdit = (row) => {
  dialogTitle.value = '编辑库位'
  isEditMode.value = true

  // 填充表单数据
  Object.assign(formData, {
    id: row.id,
    warehouseId: row.warehouseId,
    locationCode: row.locationCode,
    locationName: row.locationName,
    locationType: row.locationType,
    maxCapacity: row.maxCapacity,
    currentCapacity: row.currentCapacity,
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
    await locationFormRef.value.validate()

    let response
    if (isEditMode.value) {
      // 编辑库位
      response = await storageLocationApi.updateStorageLocation(formData)
    } else {
      // 新增库位
      response = await storageLocationApi.addStorageLocation(formData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false
      await fetchStorageLocationList() // 刷新列表
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 删除库位
const handleDelete = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要删除这个库位吗？此操作不可撤销。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await storageLocationApi.deleteStorageLocation(id)
      if (response.success) {
        ElMessage.success(response.message)
        await fetchStorageLocationList() // 刷新列表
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

// 标记占用
const handleOccupy = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要标记这个库位为占用吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await storageLocationApi.occupyStorageLocation(id)
      if (response.success) {
        ElMessage.success(response.message)
        await fetchStorageLocationList() // 刷新列表
      } else {
        ElMessage.error(response.message || '标记占用失败')
      }
    } catch (error) {
      console.error('标记占用失败:', error)
      ElMessage.error('标记占用失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 标记空闲
const handleFree = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    const response = await storageLocationApi.freeStorageLocation(id)
    if (response.success) {
      ElMessage.success(response.message)
      await fetchStorageLocationList() // 刷新列表
    } else {
      ElMessage.error(response.message || '标记空闲失败')
    }
  } catch (error) {
    console.error('标记空闲失败:', error)
    ElMessage.error('标记空闲失败，请稍后重试')
  }
}

// 分页大小改变
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1  // 每页大小改变时，重置到第一页
  updatePagedData()
}

// 当前页码改变
const handleCurrentChange = (val) => {
  currentPage.value = val
  updatePagedData()
}

// 格式化库位类型
const formatLocationType = (type) => {
  const typeMap = {
    1: '存储位',
    2: '拣货位',
    3: '其他'
  }
  return typeMap[type] || type
}

// 获取库位类型标签类型
const getLocationTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'info'
  }
  return typeMap[type] || 'info'
}
</script>

<style scoped>
.storage-location-management {
  padding: 20px;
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
