<template>
  <div class="outbound-statistics">
    <!-- 统计概览卡片 -->
    <div class="overview-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="card-content">
              <div class="card-icon" style="background-color: #409EFF;">
                <el-icon><Document /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ overview.totalOrders || 0 }}</div>
                <div class="card-label">总出库单数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="card-content">
              <div class="card-icon" style="background-color: #67C23A;">
                <el-icon><Box /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ overview.totalQuantity || 0 }}</div>
                <div class="card-label">总出库数量</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="card-content">
              <div class="card-icon" style="background-color: #E6A23C;">
                <el-icon><Money /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ formatAmount(overview.totalAmount) }}</div>
                <div class="card-label">总出库金额</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="card-content">
              <div class="card-icon" style="background-color: #F56C6C;">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ overview.typeCount || 0 }}</div>
                <div class="card-label">出库类型数</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表展示区域 -->
    <div class="chart-area">
      <el-row :gutter="20">
        <!-- 出库类型分布饼图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="chart-header">
                <span>出库类型分布（按单数）</span>
              </div>
            </template>
            <div id="typeChart" style="height: 300px;"></div>
          </el-card>
        </el-col>

        <!-- 出库类型明细表格 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="chart-header">
                <span>出库类型明细</span>
              </div>
            </template>
            <el-table
                :data="typeDistribution"
                border
                stripe
                size="small"
                style="height: 300px;"
            >
              <el-table-column prop="typeName" label="出库类型" width="100" align="center" />
              <el-table-column prop="orderCount" label="单数" width="80" align="center">
                <template #default="{ row }">
                  <el-tag type="primary">{{ row.orderCount }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="orderPercent" label="占比" width="100" align="center">
                <template #default="{ row }">
                  {{ row.orderPercent }}%
                </template>
              </el-table-column>
              <el-table-column prop="totalQuantity" label="总数量" width="100" align="center" />
              <el-table-column prop="totalAmount" label="总金额" width="120" align="right">
                <template #default="{ row }">
                  {{ formatAmount(row.totalAmount) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 排行表格区域 -->
    <div class="rank-area">
      <el-row :gutter="20">
        <!-- 商品出库排行 -->
        <el-col :span="12">
          <el-card class="rank-card">
            <template #header>
              <div class="rank-header">
                <span>商品出库排行 TOP 10</span>
              </div>
            </template>
            <el-table :data="productRank" border stripe size="small">
              <el-table-column type="index" label="排名" width="60" align="center" />
              <el-table-column prop="productName" label="商品名称" show-overflow-tooltip />
              <el-table-column prop="quantity" label="出库数量" width="120" align="center" />
              <el-table-column prop="amount" label="出库金额" width="120" align="right">
                <template #default="{ row }">
                  {{ formatAmount(row.amount) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>

        <!-- 货主出库排行 -->
        <el-col :span="12">
          <el-card class="rank-card">
            <template #header>
              <div class="rank-header">
                <span>货主出库排行 TOP 10</span>
              </div>
            </template>
            <el-table :data="shipperRank" border stripe size="small">
              <el-table-column type="index" label="排名" width="60" align="center" />
              <el-table-column prop="shipperName" label="货主名称" show-overflow-tooltip />
              <el-table-column prop="orderCount" label="出库单数" width="100" align="center" />
              <el-table-column prop="quantity" label="出库数量" width="120" align="center" />
              <el-table-column prop="amount" label="出库金额" width="120" align="right">
                <template #default="{ row }">
                  {{ formatAmount(row.amount) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Document, Box, Money, TrendCharts } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import outboundApi from '@/api/outbound'

// 数据定义
const loading = ref(false)

// 统计概览数据
const overview = reactive({
  totalOrders: 0,
  totalQuantity: 0,
  totalAmount: 0,
  typeCount: 0
})

// 出库类型分布数据
const typeDistribution = ref([])

// 排行数据
const productRank = ref([])
const shipperRank = ref([])

// ECharts实例
let typeChart = null

// 生命周期
onMounted(() => {
  // 初始化图表
  nextTick(() => {
    initChart()
  })

  // 加载统计数据
  fetchStatistics()
})

// 获取统计数据
const fetchStatistics = () => {
  // 计算最近30天的日期范围
  const dateRange = getLast30Days()

  // 获取类型分布数据
  fetchTypeDistribution(dateRange.startDate, dateRange.endDate)

  // 获取排行数据
  fetchRankData(dateRange.startDate, dateRange.endDate)
}

// 获取最近30天的日期范围
const getLast30Days = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 30)

  const formatDate = (date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  return {
    startDate: formatDate(start),
    endDate: formatDate(end)
  }
}

// 获取出库类型分布
const fetchTypeDistribution = async (startDate, endDate) => {
  try {
    loading.value = true

    const response = await outboundApi.getOutboundTypeDistribution({
      startDate: startDate,
      endDate: endDate
    })

    if (response.success) {
      typeDistribution.value = response.data || []

      // 更新概览数据
      overview.totalOrders = response.totalOrders || 0
      overview.totalQuantity = response.totalQuantity || 0
      overview.totalAmount = response.totalAmount || 0
      overview.typeCount = typeDistribution.value.length

      // 更新饼图
      updateTypeChart(typeDistribution.value)
    } else {
      ElMessage.error(response.message || '获取类型分布失败')
    }
  } catch (error) {
    console.error('获取类型分布失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取排行数据
const fetchRankData = async (startDate, endDate) => {
  try {
    // 获取商品排行
    const productResponse = await outboundApi.getOutboundProductRank({
      startDate: startDate,
      endDate: endDate,
      limit: 10
    })

    if (productResponse.success) {
      productRank.value = productResponse.data || []
    }

    // 获取货主排行
    const shipperResponse = await outboundApi.getOutboundShipperRank({
      startDate: startDate,
      endDate: endDate,
      limit: 10
    })

    if (shipperResponse.success) {
      shipperRank.value = shipperResponse.data || []
    }
  } catch (error) {
    console.error('获取排行数据失败:', error)
  }
}

// 初始化图表
const initChart = () => {
  if (typeChart) {
    typeChart.dispose()
  }

  typeChart = echarts.init(document.getElementById('typeChart'))

  // 监听窗口大小变化，重新渲染图表
  window.addEventListener('resize', () => {
    if (typeChart) typeChart.resize()
  })
}

// 更新类型分布饼图
const updateTypeChart = (distributionData) => {
  if (!typeChart) return

  // 转换为饼图需要的数据格式
  const chartData = distributionData.map(item => ({
    value: item.orderCount,
    name: item.typeName,
    percent: item.orderPercent
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: function(params) {
        return `${params.name}<br/>单数: ${params.value}单<br/>占比: ${params.data.percent}%`
      }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: {
        fontSize: 12
      }
    },
    series: [
      {
        name: '出库类型',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: chartData,
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
    ]
  }

  typeChart.setOption(option)
}

// 格式化金额
const formatAmount = (amount) => {
  if (amount === null || amount === undefined) return '0.00'
  return parseFloat(amount).toFixed(2)
}
</script>

<style scoped>
.outbound-statistics {
  padding: 20px;
}

.overview-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-card .card-content {
  display: flex;
  align-items: center;
}

.stat-card .card-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-card .card-icon .el-icon {
  font-size: 30px;
  color: white;
}

.stat-card .card-info {
  flex: 1;
}

.stat-card .card-value {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 5px;
  color: var(--el-text-color-primary);
}

.stat-card .card-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.chart-area {
  margin-bottom: 20px;
}

.chart-card, .rank-card {
  background: #fff;
  border-radius: 8px;
}

.chart-header {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.rank-header {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.rank-area {
  margin-bottom: 20px;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .el-col {
    margin-bottom: 15px;
  }

  .chart-area .el-col,
  .rank-area .el-col {
    width: 100%;
  }
}
</style>