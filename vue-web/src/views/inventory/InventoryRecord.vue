<template>
  <div class="inventory-record">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchForm.keyword"
            placeholder="请输入商品编码、名称、仓库搜索"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
            style="width: 300px; margin-right: 15px;"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select
            v-model="searchForm.warehouseId"
            placeholder="仓库"
            clearable
            style="width: 150px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in warehouseOptions"
              :key="item.id"
              :label="item.warehouseName"
              :value="item.id"
          />
        </el-select>

        <el-select
            v-model="searchForm.shipperId"
            placeholder="货主"
            clearable
            style="width: 150px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in shipperOptions"
              :key="item.id"
              :label="item.shipperName"
              :value="item.id"
          />
        </el-select>

        <el-select
            v-model="searchForm.stockStatus"
            placeholder="库存状态"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
          />
        </el-select>

        <el-select
            v-model="searchForm.warningType"
            placeholder="预警类型"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in warningOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
          />
        </el-select>

        <el-button type="primary" @click="handleSearch">
          搜索
        </el-button>

        <el-button @click="resetSearch">
          重置
        </el-button>
      </div>

      <div class="action-buttons">
        <!-- 按钮已删除 -->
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
              <div class="stat-value">{{ stats.totalItems || 0 }}</div>
              <div class="stat-label">库存商品数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stock">
            <div class="stat-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalStock || 0 }}</div>
              <div class="stat-label">总库存量</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card low">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.lowStockCount || 0 }}</div>
              <div class="stat-label">库存不足</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card over">
            <div class="stat-icon">
              <el-icon><WarningFilled /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.overStockCount || 0 }}</div>
              <div class="stat-label">库存超量</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 库存记录表格 -->
    <div class="main-content">
      <el-card class="table-card">
        <el-table
            :data="inventoryList"
            v-loading="loading"
            border
            stripe
            style="width: 100%"
            :default-sort="{prop: 'updateTime', order: 'descending'}"
            @sort-change="handleSortChange"
        >
          <el-table-column
              type="index"
              label="序号"
              width="60"
              align="center"
          />

          <el-table-column
              prop="productCode"
              label="商品编码"
              width="120"
              sortable
          >
            <template #default="{ row }">
              <el-tag type="primary">{{ row.productCode }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="productName"
              label="商品名称"
              min-width="150"
              show-overflow-tooltip
          />

          <el-table-column
              prop="warehouseName"
              label="仓库"
              width="120"
              align="center"
          />

          <el-table-column
              prop="shipperName"
              label="货主"
              width="120"
              align="center"
          />

          <el-table-column
              prop="categoryName"
              label="分类"
              width="120"
              align="center"
          />

          <el-table-column
              prop="currentStock"
              label="当前库存"
              width="100"
              align="center"
              sortable
          >
            <template #default="{ row }">
              <el-tag :type="getStockTagType(row)" size="small">
                {{ row.currentStock || 0 }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="minStock"
              label="最低库存"
              width="100"
              align="center"
          />

          <el-table-column
              prop="maxStock"
              label="最高库存"
              width="100"
              align="center"
          />

          <el-table-column
              prop="safetyStock"
              label="安全库存"
              width="100"
              align="center"
          />

          <el-table-column
              prop="stockStatus"
              label="库存状态"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <el-tag
                  :type="getStatusTagType(row.stockStatus)"
                  size="small"
              >
                {{ formatStatus(row.stockStatus) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="lastInboundTime"
              label="最后入库"
              width="150"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.lastInboundTime) }}
            </template>
          </el-table-column>

          <el-table-column
              prop="lastOutboundTime"
              label="最后出库"
              width="150"
          >
            <template #default="{ row }">
              {{ formatDateTime(row.lastOutboundTime) }}
            </template>
          </el-table-column>

          <el-table-column
              prop="updateTime"
              label="更新时间"
              width="150"
              sortable
          >
            <template #default="{ row }">
              {{ formatDateTime(row.updateTime) }}
            </template>
          </el-table-column>

          <el-table-column
              label="操作"
              width="80"
              align="center"
              fixed="right"
          >
            <template #default="{ row }">
              <el-button
                  type="primary"
                  size="small"
                  @click="handleView(row)"
              >
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination" v-if="total > 0">
          <el-pagination
              v-model:current-page="pagination.current"
              v-model:page-size="pagination.size"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 库存详情对话框 -->
    <el-dialog
        v-model="detailDialogVisible"
        title="库存详情"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-descriptions
          v-if="currentDetail"
          :column="2"
          border
      >
        <el-descriptions-item label="商品编码">{{ currentDetail.productCode }}</el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ currentDetail.productName }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ currentDetail.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="货主">{{ currentDetail.shipperName }}</el-descriptions-item>
        <el-descriptions-item label="当前库存">{{ currentDetail.currentStock }}</el-descriptions-item>
        <el-descriptions-item label="库存状态">
          <el-tag :type="getStatusTagType(currentDetail.stockStatus)" size="small">
            {{ formatStatus(currentDetail.stockStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最低库存">{{ currentDetail.minStock }}</el-descriptions-item>
        <el-descriptions-item label="最高库存">{{ currentDetail.maxStock }}</el-descriptions-item>
        <el-descriptions-item label="安全库存">{{ currentDetail.safetyStock }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ currentDetail.inboundQuantity || 0 }}</el-descriptions-item>
        <el-descriptions-item label="出库数量">{{ currentDetail.outboundQuantity || 0 }}</el-descriptions-item>
        <el-descriptions-item label="调整数量">{{ currentDetail.adjustQuantity || 0 }}</el-descriptions-item>
        <el-descriptions-item label="最后入库时间">{{ formatDateTime(currentDetail.lastInboundTime) }}</el-descriptions-item>
        <el-descriptions-item label="最后出库时间">{{ formatDateTime(currentDetail.lastOutboundTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(currentDetail.updateTime) }}</el-descriptions-item>
      </el-descriptions>

      <div v-else class="empty-detail">
        <el-empty description="暂无详情数据" />
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search,
  Box,
  Goods,
  Warning,
  WarningFilled
} from '@element-plus/icons-vue'

// 导入API
import inventoryRecordApi from '@/api/inventoryRecord'
import warehouseApi from '@/api/warehouse'
import shipperApi from '@/api/shipper'

// ========== 数据定义 ==========
const loading = ref(false)
const inventoryList = ref([])
const total = ref(0)
const stats = ref({})

// 搜索表单
const searchForm = reactive({
  keyword: '',
  warehouseId: null,
  shipperId: null,
  stockStatus: null,
  warningType: null,
  sortField: 'updateTime',
  sortOrder: 'desc'
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10
})

// 下拉选项
const warehouseOptions = ref([])
const shipperOptions = ref([])
const statusOptions = ref([])
const warningOptions = ref([])

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref(null)

// ========== 生命周期 ==========
onMounted(() => {
  fetchInventoryList()
  fetchInventoryStats()
  fetchWarehouseOptions()
  fetchShipperOptions()
  fetchStatusOptions()
  fetchWarningOptions()
})

// ========== 方法定义 ==========

// 获取库存记录列表
const fetchInventoryList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.current,
      size: pagination.size,
      ...searchForm
    }

    const response = await inventoryRecordApi.getInventoryRecordList(params)
    if (response.success) {
      inventoryList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取库存记录失败')
    }
  } catch (error) {
    console.error('获取库存记录失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取库存统计
const fetchInventoryStats = async () => {
  try {
    const response = await inventoryRecordApi.getInventoryRecordStats()
    if (response.success) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('获取库存统计失败:', error)
  }
}

// 获取仓库选项
const fetchWarehouseOptions = async () => {
  try {
    const response = await warehouseApi.getWarehouseList()
    if (response.success) {
      warehouseOptions.value = response.data.filter(wh => wh.status === 1)
    }
  } catch (error) {
    console.error('获取仓库选项失败:', error)
  }
}

// 获取货主选项
const fetchShipperOptions = async () => {
  try {
    const response = await shipperApi.getActiveShippers()
    if (response.success) {
      shipperOptions.value = response.data
    }
  } catch (error) {
    console.error('获取货主选项失败:', error)
  }
}

// 获取状态选项
const fetchStatusOptions = async () => {
  try {
    const response = await inventoryRecordApi.getStatusOptions()
    if (response.success) {
      statusOptions.value = response.data
    }
  } catch (error) {
    console.error('获取状态选项失败:', error)
    // 默认选项
    statusOptions.value = [
      { value: 1, label: '正常' },
      { value: 2, label: '库存不足' },
      { value: 3, label: '库存超量' }
    ]
  }
}

// 获取预警选项
const fetchWarningOptions = async () => {
  try {
    const response = await inventoryRecordApi.getWarningOptions()
    if (response.success) {
      warningOptions.value = response.data
    }
  } catch (error) {
    console.error('获取预警选项失败:', error)
    // 默认选项
    warningOptions.value = [
      { value: 1, label: '低于最低库存' },
      { value: 2, label: '高于最高库存' },
      { value: 3, label: '低于安全库存' }
    ]
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchInventoryList()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchForm, {
    keyword: '',
    warehouseId: null,
    shipperId: null,
    stockStatus: null,
    warningType: null,
    sortField: 'updateTime',
    sortOrder: 'desc'
  })
  pagination.current = 1
  fetchInventoryList()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchInventoryList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.current = page
  fetchInventoryList()
}

// 排序改变
const handleSortChange = ({ prop, order }) => {
  if (prop) {
    searchForm.sortField = prop
    searchForm.sortOrder = order === 'ascending' ? 'asc' : 'desc'
    fetchInventoryList()
  }
}

// 查看详情
const handleView = async (row) => {
  try {
    const response = await inventoryRecordApi.getProductStockDetail(row.id)
    if (response.success) {
      currentDetail.value = response.data.inventoryRecord
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('查看详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 格式化状态
const formatStatus = (status) => {
  const statusMap = {
    1: '正常',
    2: '库存不足',
    3: '库存超量'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签样式
const getStatusTagType = (status) => {
  const statusMap = {
    1: 'success',
    2: 'danger',
    3: 'warning'
  }
  return statusMap[status] || 'info'
}

// 获取库存标签样式
const getStockTagType = (row) => {
  const currentStock = row.currentStock || 0
  const minStock = row.minStock || 0
  const safetyStock = row.safetyStock || 0

  if (currentStock <= 0) return 'danger'
  if (currentStock < safetyStock) return 'warning'
  if (currentStock < minStock) return 'warning'
  return 'success'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}
</script>

<style scoped>
.inventory-record {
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
  background-color: #ecf5ff;
  color: #409eff;
}

.stat-card.stock .stat-icon {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-card.low .stat-icon {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-card.over .stat-icon {
  background-color: #fef0f0;
  color: #f56c6c;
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
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

/* 主要内容区域 */
.main-content {
  margin-top: 20px;
}

.table-card {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情对话框样式 */
.empty-detail {
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .action-bar {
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

@media (max-width: 768px) {
  .el-col {
    margin-bottom: 15px;
  }

  .search-box {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box > * {
    width: 100% !important;
    margin-right: 0 !important;
    margin-bottom: 10px;
  }
}
</style>