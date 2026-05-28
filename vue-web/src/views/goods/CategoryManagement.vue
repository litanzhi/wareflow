<template>
  <div class="category-management">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchKeyword"
            placeholder="请输入分类编码、名称搜索"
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
        <el-button v-if="canEdit" type="primary" @click="handleAddTopCategory">
          <el-icon><Plus /></el-icon>
          添加顶级分类
        </el-button>
        <el-button @click="refreshList">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total || 0 }}</div>
              <div class="stat-label">总分类数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card active">
            <div class="stat-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.activeCount || 0 }}</div>
              <div class="stat-label">启用分类</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card inactive">
            <div class="stat-icon">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.inactiveCount || 0 }}</div>
              <div class="stat-label">停用分类</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card level1">
            <div class="stat-icon">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.level1Count || 0 }}</div>
              <div class="stat-label">一级分类</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 标签页切换 -->
    <div class="tabs-container">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <!-- 启用分类标签页 -->
        <el-tab-pane label="启用分类" name="active">
          <div class="table-container">
            <el-table
                :data="activeCategories"
                border
                stripe
                style="width: 100%"
                v-loading="loading"
                row-key="id"
                default-expand-all
                :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
            >
              <!-- 分类编码 -->
              <el-table-column
                  prop="categoryCode"
                  label="分类编码"
                  width="150"
              />

              <!-- 分类名称 -->
              <el-table-column
                  prop="categoryName"
                  label="分类名称"
                  min-width="200"
              >
                <template #default="{ row }">
                  <div :style="{ paddingLeft: (row.level - 1) * 20 + 'px' }">
                    <span class="category-name">{{ row.categoryName }}</span>
                    <span class="child-count" v-if="row.children && row.children.length > 0">
                      ({{ row.children.length }}个子类)
                    </span>
                  </div>
                </template>
              </el-table-column>

              <!-- 分类层级 -->
              <el-table-column
                  prop="level"
                  label="层级"
                  width="100"
                  align="center"
              >
                <template #default="{ row }">
                  <el-tag size="small" :type="getLevelTagType(row.level)">
                    第{{ row.level }}级
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 状态 -->
              <el-table-column
                  prop="status"
                  label="状态"
                  width="100"
                  align="center"
              >
                <template #default="{ row }">
                  <el-tag
                      :type="row.status === 1 ? 'success' : 'danger'"
                      size="small"
                      effect="plain"
                  >
                    {{ row.status === 1 ? '启用' : '停用' }}
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 商品数量 -->
              <el-table-column
                  prop="productCount"
                  label="商品数"
                  width="100"
                  align="center"
              >
                <template #default="{ row }">
                  <el-tag size="small" type="info">{{ row.productCount || 0 }}</el-tag>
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
                  width="350"
                  align="center"
                  fixed="right"
              >
                <template #default="{ row }">
                  <!-- 父类才显示添加子类按钮 -->
                  <el-button
                      v-if="row.level < 3"
                      type="success"
                      size="small"
                      @click="handleAddChild(row)"
                      style="margin-right: 8px"
                  >
                    添加子类
                  </el-button>

                  <el-button
                      type="primary"
                      size="small"
                      @click="handleEdit(row)"
                      style="margin-right: 8px"
                  >
                    编辑
                  </el-button>

                  <!-- 如果是子类且已启用，显示停用按钮 -->
                  <el-button
                      v-if="row.level > 1 && row.status === 1"
                      type="warning"
                      size="small"
                      @click="handleDisable(row.id)"
                      style="margin-right: 8px"
                  >
                    停用
                  </el-button>

                  <!-- 如果是子类且已停用，显示启用按钮 -->
                  <el-button
                      v-if="row.level > 1 && row.status === 0"
                      type="success"
                      size="small"
                      @click="handleEnable(row.id)"
                      style="margin-right: 8px"
                  >
                    启用
                  </el-button>

                  <!-- 如果是父类，显示停用按钮（停用整个分类树） -->
                  <el-button
                      v-if="row.level === 1"
                      type="warning"
                      size="small"
                      @click="handleDisable(row.id)"
                      style="margin-right: 8px"
                  >
                    停用
                  </el-button>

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

            <!-- 空状态显示 -->
            <div class="empty-state" v-if="activeCategories.length === 0 && !loading">
              <el-empty description="暂无启用分类">
                <el-button v-if="canEdit" type="primary" @click="handleAddTopCategory">
                  添加顶级分类
                </el-button>
              </el-empty>
            </div>
          </div>
        </el-tab-pane>

        <!-- 停用分类标签页 -->
        <el-tab-pane label="停用分类" name="inactive">
          <div class="table-container">
            <el-table
                :data="inactiveCategories"
                border
                stripe
                style="width: 100%"
                v-loading="loading"
                row-key="id"
                default-expand-all
                :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
            >
              <!-- 分类编码 -->
              <el-table-column
                  prop="categoryCode"
                  label="分类编码"
                  width="150"
              />

              <!-- 分类名称 -->
              <el-table-column
                  prop="categoryName"
                  label="分类名称"
                  min-width="200"
              >
                <template #default="{ row }">
                  <div :style="{ paddingLeft: (row.level - 1) * 20 + 'px' }">
                    <span class="category-name">{{ row.categoryName }}</span>
                    <span class="child-count" v-if="row.children && row.children.length > 0">
                      ({{ row.children.length }}个子类)
                    </span>
                  </div>
                </template>
              </el-table-column>

              <!-- 分类层级 -->
              <el-table-column
                  prop="level"
                  label="层级"
                  width="100"
                  align="center"
              >
                <template #default="{ row }">
                  <el-tag size="small" type="danger">
                    第{{ row.level }}级
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 状态 -->
              <el-table-column
                  prop="status"
                  label="状态"
                  width="100"
                  align="center"
              >
                <template #default="{ row }">
                  <el-tag type="danger" size="small" effect="plain">
                    停用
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

              <!-- 操作列（只能启用父类） -->
              <el-table-column
                  label="操作"
                  width="100"
                  align="center"
                  fixed="right"
              >
                <template #default="{ row }">
                  <!-- 只有一级分类（父类）才能启用 -->
                  <el-button
                      v-if="row.level === 1"
                      type="success"
                      size="small"
                      @click="handleEnable(row.id)"
                  >
                    启用
                  </el-button>
                  <span v-else class="no-operation">-</span>
                </template>
              </el-table-column>
            </el-table>

            <!-- 空状态显示 -->
            <div class="empty-state" v-if="inactiveCategories.length === 0 && !loading">
              <el-empty description="暂无停用分类" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 新增/编辑分类对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form
          ref="categoryFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-form-item label="父级分类" prop="parentId">
          <el-select
              v-model="formData.parentId"
              placeholder="请选择父级分类"
              style="width: 100%;"
              clearable
              :disabled="isEditMode"
          >
            <el-option label="顶级分类" :value="0" />
            <el-option
                v-for="item in parentOptions"
                :key="item.id"
                :label="item.label"
                :value="item.id"
            />
          </el-select>
          <div class="form-tip" v-if="formData.parentId !== 0">
            当前父级：{{ getParentName(formData.parentId) }}
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类编码" prop="categoryCode">
              <el-input
                  v-model="formData.categoryCode"
                  placeholder="请输入分类编码"
                  :disabled="isEditMode"
              />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="分类名称" prop="categoryName">
              <el-input
                  v-model="formData.categoryName"
                  placeholder="请输入分类名称"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="分类描述" prop="description">
          <el-input
              v-model="formData.description"
              type="textarea"
              :rows="2"
              placeholder="请输入分类描述（可选）"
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Plus,
  Refresh,
  Box,
  CircleCheck,
  CircleClose,
  TrendCharts
} from '@element-plus/icons-vue'
import categoryApi from '@/api/productCategory'
import { formatDateTime } from '@/utils/dateUtil'
import { canEditModule } from '@/utils/auth'

// ========== 数据定义 ==========
const loading = ref(false)

// 标签页相关
const activeTab = ref('active')

// 两个表格的数据
const activeCategories = ref([])    // 启用分类表格数据
const inactiveCategories = ref([])  // 停用分类表格数据

const searchKeyword = ref('')
const stats = ref({})
const canEdit = canEditModule('productCategory')

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const isEditMode = ref(false)
const categoryFormRef = ref()

// 父级分类选项（平级，用于下拉选择）
const parentOptions = ref([])

// 所有分类的映射，用于快速查找
const allCategoriesMap = ref({})

// 表单数据
const formData = reactive({
  id: null,
  parentId: 0,
  categoryCode: '',
  categoryName: '',
  status: 1,
  description: ''
})

// 表单验证规则
const formRules = {
  categoryCode: [
    { required: true, message: '请输入分类编码', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ]
}

// ========== 计算属性 ==========
const getParentName = computed(() => {
  return (parentId) => {
    if (parentId === 0) return '顶级分类'
    const parent = allCategoriesMap.value[parentId]
    return parent ? parent.categoryName : '未知分类'
  }
})

// ========== 生命周期 ==========
onMounted(() => {
  fetchCategoryData()
})

// ========== 方法定义 ==========

// 获取分类数据
const fetchCategoryData = async () => {
  try {
    loading.value = true
    await Promise.all([
      fetchActiveCategories(),
      fetchInactiveCategories(),
      fetchCategoryStats(),
      buildParentOptions()
    ])
  } finally {
    loading.value = false
  }
}

// 获取启用分类
const fetchActiveCategories = async () => {
  try {
    const response = await categoryApi.getActiveCategoryTree()
    if (response.success) {
      activeCategories.value = response.data || []
      // 更新所有分类映射
      updateAllCategoriesMap(activeCategories.value)
    } else {
      ElMessage.error(response.message || '获取启用分类失败')
    }
  } catch (error) {
    console.error('获取启用分类失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 获取停用分类
const fetchInactiveCategories = async () => {
  try {
    const response = await categoryApi.getInactiveCategoryTree()
    if (response.success) {
      inactiveCategories.value = response.data || []
      // 更新所有分类映射
      updateAllCategoriesMap(inactiveCategories.value)
    } else {
      ElMessage.error(response.message || '获取停用分类失败')
    }
  } catch (error) {
    console.error('获取停用分类失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 更新所有分类映射
const updateAllCategoriesMap = (categories) => {
  const processCategories = (list) => {
    list.forEach(category => {
      allCategoriesMap.value[category.id] = category
      if (category.children && category.children.length > 0) {
        processCategories(category.children)
      }
    })
  }
  processCategories(categories)
}

// 构建父级分类选项
const buildParentOptions = async () => {
  try {
    const response = await categoryApi.getLevelOneCategories()
    if (response.success) {
      parentOptions.value = [
        { id: 0, label: '顶级分类' },
        ...(response.data || []).map(item => ({
          id: item.id,
          label: item.categoryName
        }))
      ]
    }
  } catch (error) {
    console.error('构建父级分类选项失败:', error)
  }
}

// 获取分类统计信息
const fetchCategoryStats = async () => {
  try {
    const response = await categoryApi.getCategoryStats()
    if (response.success) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('获取分类统计失败:', error)
  }
}

// 标签页切换
const handleTabChange = (tab) => {
  if (tab.paneName === 'active') {
    fetchActiveCategories()
  } else {
    fetchInactiveCategories()
  }
}

// 搜索分类
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  try {
    loading.value = true
    const response = await categoryApi.searchCategory(searchKeyword.value)
    if (response.success) {
      // 这里可以处理搜索结果，暂时简单显示
      ElMessage.success(`找到 ${response.data.length} 个分类`)
      // 重新获取完整数据
      await fetchCategoryData()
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
  fetchCategoryData()
}

// 刷新列表
const refreshList = () => {
  fetchCategoryData()
}

// 新增顶级分类
const handleAddTopCategory = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '添加顶级分类'
  isEditMode.value = false

  Object.assign(formData, {
    id: null,
    parentId: 0,
    categoryCode: '',
    categoryName: '',
    status: 1,
    description: ''
  })

  dialogVisible.value = true
}

// 添加子分类
const handleAddChild = (parent) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  // 只有在启用表格中才能添加子类
  if (activeTab.value !== 'active') {
    ElMessage.warning('只能在启用分类中添加子类')
    return
  }

  // 确保不能添加超过3级的分类
  if (parent.level >= 3) {
    ElMessage.warning('分类最多支持3级，不能再添加子分类')
    return
  }

  dialogTitle.value = '添加子分类'
  isEditMode.value = false

  Object.assign(formData, {
    id: null,
    parentId: parent.id,
    categoryCode: '',
    categoryName: '',
    status: 1,
    description: ''
  })

  dialogVisible.value = true
}

// 编辑分类
const handleEdit = (data) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  // 只有在启用表格中才能编辑
  if (activeTab.value !== 'active') {
    ElMessage.warning('只能在启用分类中编辑分类')
    return
  }

  dialogTitle.value = '编辑分类'
  isEditMode.value = true

  Object.assign(formData, {
    id: data.id,
    parentId: data.parentId || 0,
    categoryCode: data.categoryCode,
    categoryName: data.categoryName,
    status: data.status,
    description: data.description || ''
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
    await categoryFormRef.value.validate()

    let response
    if (isEditMode.value) {
      // 编辑分类
      response = await categoryApi.updateCategory(formData)
    } else {
      // 新增分类
      response = await categoryApi.addCategory(formData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false

      // 刷新数据
      setTimeout(() => {
        fetchCategoryData()
      }, 300)
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 启用分类
const handleEnable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    const response = await categoryApi.enableCategory(id)
    if (response.success) {
      ElMessage.success(response.message)
      // 刷新所有数据
      await fetchCategoryData()
    } else {
      ElMessage.error(response.message || '启用失败')
    }
  } catch (error) {
    console.error('启用失败:', error)
    ElMessage.error('启用失败，请稍后重试')
  }
}

// 停用分类
const handleDisable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  // 只有在启用表格中才能停用
  if (activeTab.value !== 'active') {
    ElMessage.warning('只能在启用分类中停用分类')
    return
  }

  ElMessageBox.confirm(
      '确定要停用这个分类吗？停用后该分类及其所有子类都将被停用。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await categoryApi.disableCategory(id)
      if (response.success) {
        ElMessage.success(response.message)
        // 刷新所有数据
        await fetchCategoryData()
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

// 删除分类
const handleDelete = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  // 只有在启用表格中才能删除
  if (activeTab.value !== 'active') {
    ElMessage.warning('只能在启用分类中删除分类')
    return
  }

  ElMessageBox.confirm(
      '确定要删除这个分类吗？如果分类下有子分类或商品，将无法删除。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await categoryApi.deleteCategory(id)
      if (response.success) {
        ElMessage.success(response.message)
        // 刷新所有数据
        await fetchCategoryData()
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

// 获取层级标签类型
const getLevelTagType = (level) => {
  switch (level) {
    case 1: return 'primary'
    case 2: return 'success'
    case 3: return 'warning'
    default: return 'info'
  }
}
</script>

<style scoped>
/* 标签页样式 */
.tabs-container {
  margin-top: 20px;
}

.tabs-container .el-tabs__content {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 其他样式保持不变 */
.category-management {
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
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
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

.stat-card.total .stat-icon {
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
}

.stat-card.active .stat-icon {
  background-color: var(--el-color-success-light-9);
  color: var(--el-color-success);
}

.stat-card.inactive .stat-icon {
  background-color: var(--el-color-warning-light-9);
  color: var(--el-color-warning);
}

.stat-card.level1 .stat-icon {
  background-color: var(--el-color-info-light-9);
  color: var(--el-color-info);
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

/* 表格容器样式 */
.table-container {
  margin-top: 0;
}

/* 父类名称样式 */
.parent-category-name {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-name {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.child-count {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  background: var(--el-color-info-light-9);
  padding: 2px 6px;
  border-radius: 10px;
}

/* 子类表格容器 */
.child-table-wrapper {
  padding: 10px 0;
  background: #f9f9f9;
  border-radius: 4px;
}

.child-category-name {
  font-weight: 500;
  color: var(--el-text-color-regular);
}

/* 无操作提示 */
.no-operation {
  color: #999;
  font-size: 12px;
}

/* 空状态样式 */
.empty-state {
  padding: 40px 0;
  text-align: center;
}

/* 表单提示样式 */
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

/* 操作按钮样式 */
.el-button--small {
  margin: 0 2px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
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

  /* 移动端调整表格 */
  .child-table-wrapper {
    overflow-x: auto;
  }

  .child-table-wrapper .el-table {
    min-width: 600px;
  }
}
</style>
