<template>
  <div class="inventory-transaction">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchForm.productCode"
            placeholder="商品编码"
            clearable
            @clear="handleSearch"
            style="width: 150px; margin-right: 15px;"
        />

        <el-input
            v-model="searchForm.productName"
            placeholder="商品名称"
            clearable
            @clear="handleSearch"
            style="width: 150px; margin-right: 15px;"
        />

        <el-select
            v-model="searchForm.warehouseId"
            placeholder="仓库"
            clearable
            style="width: 120px; margin-right: 15px;"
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
            v-model="searchForm.transactionType"
            placeholder="流水类型"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in transactionTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
          />
        </el-select>

        <el-select
            v-model="searchForm.orderType"
            placeholder="单据类型"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option
              v-for="item in orderTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
          />
        </el-select>

        <el-input
            v-model="searchForm.orderCode"
            placeholder="单据号"
            clearable
            @clear="handleSearch"
            style="width: 150px; margin-right: 15px;"
        />

        <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px; margin-right: 15px;"
            @change="handleDateChange"
        />

        <el-button type="primary" @click="handleSearch">
          搜索
        </el-button>

        <el-button @click="resetSearch">
          重置
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards" v-if="statsData">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><List /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statsData.totalCount || 0 }}</div>
              <div class="stat-label">总流水数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card inbound">
            <div class="stat-icon">
              <el-icon><Upload /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statsData.inboundQuantity || 0 }}</div>
              <div class="stat-label">入库总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card outbound">
            <div class="stat-icon">
              <el-icon><Download /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statsData.outboundQuantity || 0 }}</div>
              <div class="stat-label">出库总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card active">
            <div class="stat-icon">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ activeProductCount || 0 }}</div>
              <div class="stat-label">活跃商品数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 库存流水表格 -->
    <div class="main-content">
      <el-card class="table-card">
        <el-table
            :data="transactionList"
            v-loading="loading"
            border
            stripe
            style="width: 100%"
            :default-sort="{prop: 'createTime', order: 'descending'}"
        >
          <el-table-column
              type="index"
              label="序号"
              width="60"
              align="center"
          />

          <el-table-column
              prop="transactionCode"
              label="流水号"
              width="180"
          />

          <el-table-column
              prop="createTime"
              label="流水时间"
              width="160"
              sortable
          >
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>

          <el-table-column
              prop="transactionTypeName"
              label="流水类型"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <el-tag
                  :type="getTransactionTagType(row.transactionType)"
                  size="small"
              >
                {{ row.transactionTypeName }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="productCode"
              label="商品编码"
              width="120"
          />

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
          />

          <el-table-column
              prop="beforeQuantity"
              label="变动前"
              width="80"
              align="center"
          />

          <el-table-column
              prop="changeQuantity"
              label="变动数量"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <span :class="getChangeClass(row.changeQuantity)">
                {{ row.changeQuantity > 0 ? '+' + row.changeQuantity : row.changeQuantity }}
              </span>
            </template>
          </el-table-column>

          <el-table-column
              prop="afterQuantity"
              label="变动后"
              width="80"
              align="center"
          />

          <el-table-column
              prop="orderTypeName"
              label="单据类型"
              width="100"
          />

          <el-table-column
              prop="orderCode"
              label="关联单据号"
              width="160"
          />

          <el-table-column
              prop="createUser"
              label="操作人"
              width="100"
          />

          <el-table-column
              prop="remark"
              label="备注"
              min-width="150"
              show-overflow-tooltip
          />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  List,
  Upload,
  Download,
  TrendCharts
} from '@element-plus/icons-vue'

// 导入API
import inventoryTransactionApi from '@/api/inventoryTransaction'
import warehouseApi from '@/api/warehouse'

// ========== 数据定义 ==========
const loading = ref(false)
const transactionList = ref([])
const total = ref(0)
const statsData = ref(null)
const dateRange = ref([])

// 搜索表单
const searchForm = reactive({
  productCode: '',
  productName: '',
  warehouseId: null,
  transactionType: null,
  orderType: null,
  orderCode: '',
  startDate: '',
  endDate: ''
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10
})

// 下拉选项
const warehouseOptions = ref([])
const transactionTypeOptions = ref([])
const orderTypeOptions = ref([])

// ========== 计算属性 ==========
const activeProductCount = computed(() => {
  if (statsData.value && statsData.value.activeProducts) {
    return statsData.value.activeProducts.length
  }
  return 0
})

// ========== 生命周期 ==========
onMounted(() => {
  fetchTransactionList()
  fetchTransactionStats()
  fetchWarehouseOptions()
  fetchTransactionTypes()
  fetchOrderTypes()
})

// 修改九：监听日期范围变化
watch(dateRange, (newVal) => {
  if (!newVal || newVal.length === 0) {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
})

// ========== 方法定义 ==========

// 获取库存流水列表
const fetchTransactionList = async () => {
  try {
    loading.value = true

    // 修改十：清理空字符串参数
    const params = {
      page: pagination.current,
      size: pagination.size
    }

    // 只传递非空参数
    if (searchForm.productCode && searchForm.productCode.trim() !== '') {
      params.productCode = searchForm.productCode
    }
    if (searchForm.productName && searchForm.productName.trim() !== '') {
      params.productName = searchForm.productName
    }
    if (searchForm.warehouseId) {
      params.warehouseId = searchForm.warehouseId
    }
    if (searchForm.transactionType) {
      params.transactionType = searchForm.transactionType
    }
    if (searchForm.orderType) {
      params.orderType = searchForm.orderType
    }
    if (searchForm.orderCode && searchForm.orderCode.trim() !== '') {
      params.orderCode = searchForm.orderCode
    }
    if (searchForm.startDate && searchForm.startDate.trim() !== '') {
      params.startDate = searchForm.startDate
    }
    if (searchForm.endDate && searchForm.endDate.trim() !== '') {
      params.endDate = searchForm.endDate
    }

    const response = await inventoryTransactionApi.getTransactionList(params)
    if (response.success) {
      transactionList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取库存流水失败')
    }
  } catch (error) {
    console.error('获取库存流水失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取库存流水统计
const fetchTransactionStats = async () => {
  try {
    const params = {}

    // 修改十一：安全传递日期参数
    if (searchForm.startDate && searchForm.startDate.trim() !== '') {
      params.startDate = searchForm.startDate
    }
    if (searchForm.endDate && searchForm.endDate.trim() !== '') {
      params.endDate = searchForm.endDate
    }

    const response = await inventoryTransactionApi.getTransactionStats(params)
    if (response.success) {
      statsData.value = response.data
    }
  } catch (error) {
    console.error('获取流水统计失败:', error)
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

// 获取流水类型选项
const fetchTransactionTypes = async () => {
  try {
    const response = await inventoryTransactionApi.getTransactionTypes()
    if (response.success) {
      transactionTypeOptions.value = response.data
    }
  } catch (error) {
    console.error('获取流水类型选项失败:', error)
    // 默认选项
    transactionTypeOptions.value = [
      { value: 1, label: '入库' },
      { value: 2, label: '出库' },
      { value: 3, label: '盘点调整' },
      { value: 4, label: '移库' },
      { value: 5, label: '报损' }
    ]
  }
}

// 获取订单类型选项
const fetchOrderTypes = async () => {
  try {
    const response = await inventoryTransactionApi.getOrderTypes()
    if (response.success) {
      orderTypeOptions.value = response.data
    }
  } catch (error) {
    console.error('获取订单类型选项失败:', error)
    // 默认选项
    orderTypeOptions.value = [
      { value: 1, label: '入库单' },
      { value: 2, label: '出库单' },
      { value: 3, label: '盘点单' }
    ]
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchTransactionList()
  fetchTransactionStats()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchForm, {
    productCode: '',
    productName: '',
    warehouseId: null,
    transactionType: null,
    orderType: null,
    orderCode: '',
    startDate: '',
    endDate: ''
  })
  dateRange.value = []
  pagination.current = 1
  fetchTransactionList()
  fetchTransactionStats()
}

// 日期范围改变
const handleDateChange = (dates) => {
  if (dates && dates.length === 2) {
    searchForm.startDate = formatDate(dates[0])
    searchForm.endDate = formatDate(dates[1])
  } else {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchTransactionList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.current = page
  fetchTransactionList()
}

// 获取流水标签样式
const getTransactionTagType = (transactionType) => {
  const typeMap = {
    1: 'success',  // 入库
    2: 'warning',  // 出库
    3: 'info',     // 盘点调整
    4: 'primary',  // 移库
    5: 'danger'    // 报损
  }
  return typeMap[transactionType] || 'info'
}

// 获取变动数量样式
const getChangeClass = (changeQuantity) => {
  return changeQuantity > 0 ? 'positive-change' : 'negative-change'
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  // 确保返回 YYYY-MM-DD 格式
  return date
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  try {
    return new Date(dateTime).toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch (e) {
    return dateTime
  }
}
</script>

<style scoped>
.inventory-transaction {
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

.stat-card.inbound .stat-icon {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-card.outbound .stat-icon {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-card.active .stat-icon {
  background-color: #f4f4f5;
  color: #909399;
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

/* 变动数量样式 */
.positive-change {
  color: #67c23a;
  font-weight: bold;
}

.negative-change {
  color: #f56c6c;
  font-weight: bold;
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