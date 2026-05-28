<template>
  <div class="dashboard-container">
    <!-- 快速统计卡片 -->
    <div class="quick-stats-section">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
          <div class="stat-card" :class="{ loading: loading.quickStats }">
            <div class="stat-icon" style="background-color: #409EFF;">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ quickStats.totalStock || 0 }}</div>
              <div class="stat-label">总库存量</div>
              <div class="stat-trend">
                <span class="trend-up">↑ 12%</span>
                <span class="trend-text">较昨日</span>
              </div>
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
          <div class="stat-card" :class="{ loading: loading.quickStats }">
            <div class="stat-icon" style="background-color: #67C23A;">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ quickStats.todayInboundCount || 0 }}</div>
              <div class="stat-label">今日入库</div>
              <div class="stat-trend">
                <span class="trend-up">↑ 8%</span>
                <span class="trend-text">较昨日</span>
              </div>
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
          <div class="stat-card" :class="{ loading: loading.quickStats }">
            <div class="stat-icon" style="background-color: #E6A23C;">
              <el-icon><Van /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ quickStats.todayOutboundCount || 0 }}</div>
              <div class="stat-label">今日出库</div>
              <div class="stat-trend">
                <span class="trend-down">↓ 5%</span>
                <span class="trend-text">较昨日</span>
              </div>
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6" :lg="6" :xl="6">
          <div class="stat-card" :class="{ loading: loading.quickStats }">
            <div class="stat-icon" style="background-color: #F56C6C;">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ quickStats.totalAlerts || 0 }}</div>
              <div class="stat-label">库存预警</div>
              <div class="stat-trend">
                <span class="trend-up">↑ 3%</span>
                <span class="trend-text">需处理</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <el-row :gutter="20">
        <!-- 左侧：出入库趋势图表 -->
        <el-col :xs="24" :sm="24" :md="16" :lg="16" :xl="16">
          <el-card class="chart-card" :class="{ loading: loading.trend }">
            <template #header>
              <div class="chart-header">
                <span>出入库趋势（近30天）</span>
                <div class="chart-actions">
                  <el-select v-model="trendDays" size="small" style="width: 100px;" @change="fetchTrendData">
                    <el-option label="7天" :value="7" />
                    <el-option label="30天" :value="30" />
                    <el-option label="90天" :value="90" />
                  </el-select>
                </div>
              </div>
            </template>
            <div ref="trendChartRef" style="height: 300px; width: 100%;"></div>
          </el-card>
        </el-col>

        <!-- 右侧：库存概览 -->
        <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
          <el-card class="overview-card" :class="{ loading: loading.inventoryOverview }">
            <template #header>
              <div class="overview-header">
                <span>库存概览</span>
                <el-tag type="success" size="small">实时</el-tag>
              </div>
            </template>
            <div class="overview-content">
              <div class="overview-item">
                <div class="overview-label">总库存价值</div>
                <div class="overview-value">¥ {{ formatAmount(inventoryOverview.totalValue) }}</div>
              </div>
              <div class="overview-item">
                <div class="overview-label">库存商品数</div>
                <div class="overview-value">{{ inventoryOverview.totalItems || 0 }}</div>
              </div>
              <div class="overview-item">
                <div class="overview-label">库存不足</div>
                <div class="overview-value">
                  <el-tag type="danger" size="small">{{ inventoryOverview.lowStockCount || 0 }}</el-tag>
                </div>
              </div>
              <div class="overview-item">
                <div class="overview-label">库存超量</div>
                <div class="overview-value">
                  <el-tag type="warning" size="small">{{ inventoryOverview.overStockCount || 0 }}</el-tag>
                </div>
              </div>
              <div class="overview-item">
                <div class="overview-label">平均周转率</div>
                <div class="overview-value">{{ inventoryOverview.avgTurnoverRate || 0 }}%</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <!-- 库存预警 -->
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card class="alert-card" :class="{ loading: loading.alerts }">
            <template #header>
              <div class="alert-header">
                <span>库存预警</span>
                <el-badge :value="inventoryAlerts.totalAlerts || 0" :max="99" type="danger">
                  <el-icon><Bell /></el-icon>
                </el-badge>
              </div>
            </template>
            <div class="alert-content">
              <div class="alert-list" v-if="hasAlerts">
                <!-- 库存不足预警 -->
                <div class="alert-section" v-if="inventoryAlerts.lowStockAlerts && inventoryAlerts.lowStockAlerts.length > 0">
                  <div class="alert-title">
                    <el-icon color="#E6A23C"><Warning /></el-icon>
                    <span>库存不足 ({{ inventoryAlerts.lowStockCount || 0 }})</span>
                  </div>
                  <div class="alert-items">
                    <div v-for="alert in inventoryAlerts.lowStockAlerts.slice(0, 3)" :key="alert.productId"
                         class="alert-item" @click="handleViewProduct(alert.productId)">
                      <div class="alert-product">{{ alert.productName }}</div>
                      <div class="alert-info">
                        <span>当前: {{ alert.currentStock }}</span>
                        <span>最低: {{ alert.minStock }}</span>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 库存超量预警 -->
                <div class="alert-section" v-if="inventoryAlerts.overStockAlerts && inventoryAlerts.overStockAlerts.length > 0">
                  <div class="alert-title">
                    <el-icon color="#F56C6C"><WarningFilled /></el-icon>
                    <span>库存超量 ({{ inventoryAlerts.overStockCount || 0 }})</span>
                  </div>
                  <div class="alert-items">
                    <div v-for="alert in inventoryAlerts.overStockAlerts.slice(0, 3)" :key="alert.productId"
                         class="alert-item" @click="handleViewProduct(alert.productId)">
                      <div class="alert-product">{{ alert.productName }}</div>
                      <div class="alert-info">
                        <span>当前: {{ alert.currentStock }}</span>
                        <span>最高: {{ alert.maxStock }}</span>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 零库存预警 -->
                <div class="alert-section" v-if="inventoryAlerts.zeroStockAlerts && inventoryAlerts.zeroStockAlerts.length > 0">
                  <div class="alert-title">
                    <el-icon color="#F56C6C"><CircleClose /></el-icon>
                    <span>零库存 ({{ inventoryAlerts.zeroStockCount || 0 }})</span>
                  </div>
                  <div class="alert-items">
                    <div v-for="alert in inventoryAlerts.zeroStockAlerts.slice(0, 3)" :key="alert.productId"
                         class="alert-item" @click="handleViewProduct(alert.productId)">
                      <div class="alert-product">{{ alert.productName }}</div>
                      <div class="alert-info">
                        <span>当前: {{ alert.currentStock }}</span>
                        <span>最低: {{ alert.minStock }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="no-alerts" v-else>
                <el-empty description="暂无库存预警" :image-size="80" />
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 商品库存排行 -->
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card class="rank-card" :class="{ loading: loading.rank }">
            <template #header>
              <div class="rank-header">
                <span>商品库存排行</span>
              </div>
            </template>
            <div class="rank-content">
              <el-table :data="productStockRank" size="small" stripe style="width: 100%">
                <el-table-column type="index" label="排名" width="60" align="center" />
                <el-table-column prop="productName" label="商品名称" width="200" show-overflow-tooltip />
                <el-table-column prop="productCode" label="商品编码" width="120" align="center" />
                <el-table-column prop="warehouseName" label="仓库" width="120" align="center" />
                <el-table-column prop="currentStock" label="当前库存" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStockTagType(row.currentStock, row.minStock)" size="small">
                      {{ row.currentStock }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="minStock" label="最低库存" width="100" align="center" />
                <el-table-column prop="maxStock" label="最高库存" width="100" align="center" />
                <el-table-column label="库存状态" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="getStatusTagType(row.stockStatus)" size="small">
                      {{ row.stockStatus }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="80" align="center">
                  <template #default="{ row }">
                    <el-button type="primary" link size="small" @click="handleViewProduct(row.productId)">
                      查看
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, onActivated, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Box,
  ShoppingCart,
  Van,
  Warning,
  WarningFilled,
  Bell,
  CircleClose
} from '@element-plus/icons-vue'

// 导入API
import dashboardApi from '@/api/dashboard'
import { getCurrentUser } from '@/utils/auth'

// 路由
const router = useRouter()

// 用户信息
const userName = ref('管理员')

// 加载状态
const loading = reactive({
  quickStats: false,
  inventoryOverview: false,
  trend: false,
  alerts: false,
  rank: false
  // 修改一：删除tasks加载状态
})

// 数据状态
const quickStats = ref({})
const inventoryOverview = ref({})
const trendData = ref([])
const inventoryAlerts = ref({})
const productStockRank = ref([])
// 修改二：删除todayTasks数据状态

// 图表实例和容器引用
const trendChart = ref(null)
const trendChartRef = ref(null)

// 配置
const trendDays = ref(30)
const currentTime = ref('')

// 图表是否已初始化的标记
const chartsInitialized = ref(false)

// 路由重新激活时的处理
onActivated(() => {
  console.log('控制台被重新激活')
  // 延迟重新渲染图表，确保DOM已更新
  setTimeout(() => {
    initCharts()
    // 如果已有数据，重新渲染图表
    if (trendData.value.length > 0) {
      updateTrendChart()
    }
  }, 100)
})

// 生命周期
onMounted(() => {
  // 初始化用户信息
  const user = getCurrentUser()
  if (user && user.name) {
    userName.value = user.name
  }

  // 更新时间
  updateCurrentTime()
  const timeInterval = setInterval(updateCurrentTime, 1000)

  // 清理定时器
  onBeforeUnmount(() => {
    clearInterval(timeInterval)
    destroyCharts()
  })

  // 初始化图表
  setTimeout(() => {
    initCharts()
  }, 300)

  // 加载数据
  loadAllData()
})

onBeforeUnmount(() => {
  destroyCharts()
})

// 图表初始化逻辑
const initCharts = () => {
  console.log('初始化图表')

  // 确保DOM元素存在且图表未初始化
  if (!chartsInitialized.value) {
    // 初始化趋势图表
    if (trendChartRef.value && !trendChart.value) {
      trendChart.value = echarts.init(trendChartRef.value)
      console.log('趋势图表初始化完成')

      // 添加窗口resize监听
      const handleResize = () => {
        if (trendChart.value) {
          trendChart.value.resize()
        }
      }

      window.addEventListener('resize', handleResize)

      // 清理监听器
      onBeforeUnmount(() => {
        window.removeEventListener('resize', handleResize)
      })
    }

    // 标记图表已初始化
    chartsInitialized.value = true
  }
}

// 销毁图表逻辑
const destroyCharts = () => {
  if (trendChart.value) {
    trendChart.value.dispose()
    trendChart.value = null
  }
  chartsInitialized.value = false
}

// 更新当前时间
const updateCurrentTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

// 加载所有数据
const loadAllData = async () => {
  try {
    // 使用单个接口获取所有数据
    loading.quickStats = true
    loading.inventoryOverview = true
    loading.trend = true
    loading.alerts = true
    loading.rank = true

    const response = await dashboardApi.getAllDashboardData()

    if (response.success) {
      // 提取各模块数据
      if (response.overview && response.overview.success) {
        quickStats.value = response.overview.data || {}
      }

      if (response.inventoryOverview && response.inventoryOverview.success) {
        inventoryOverview.value = response.inventoryOverview.data || {}
      }

      if (response.quickStats && response.quickStats.success) {
        // 合并快速统计
        Object.assign(quickStats.value, response.quickStats.data || {})
      }

      if (response.inventoryAlerts && response.inventoryAlerts.success) {
        inventoryAlerts.value = response.inventoryAlerts.data || {}
      }

      if (response.productStockRank && response.productStockRank.success) {
        productStockRank.value = response.productStockRank.data || []
      }

      // 修改三：不再加载今日任务数据
      // 只加载趋势数据
      await fetchTrendData()

      ElMessage.success('控制台数据加载完成')
    } else {
      ElMessage.error('加载控制台数据失败')
    }
  } catch (error) {
    console.error('加载控制台数据失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    // 重置加载状态
    Object.keys(loading).forEach(key => {
      loading[key] = false
    })
  }
}

// 获取趋势数据
const fetchTrendData = async () => {
  try {
    loading.trend = true
    const response = await dashboardApi.getInboundOutboundTrend(trendDays.value)

    if (response.success) {
      trendData.value = response.data.trendData || []
      // 确保图表已初始化
      if (!trendChart.value) {
        initCharts()
      }
      // 延迟更新图表，确保数据已准备好
      setTimeout(() => {
        updateTrendChart()
      }, 100)
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
  } finally {
    loading.trend = false
  }
}

// 更新趋势图表
const updateTrendChart = () => {
  if (!trendChart.value) {
    console.warn('趋势图表未初始化')
    // 尝试重新初始化
    initCharts()
    return
  }

  if (!trendData.value || trendData.value.length === 0) {
    console.warn('趋势数据为空')
    // 显示空状态
    trendChart.value.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#999',
          fontSize: 14
        }
      }
    })
    return
  }

  const dates = trendData.value.map(item => item.date)
  const inboundQuantities = trendData.value.map(item => item.inboundQuantity)
  const outboundQuantities = trendData.value.map(item => item.outboundQuantity)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['入库数量', '出库数量'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: '数量'
    },
    series: [
      {
        name: '入库数量',
        type: 'line',
        smooth: true,
        data: inboundQuantities,
        itemStyle: {
          color: '#67C23A'
        },
        lineStyle: {
          color: '#67C23A'
        },
        symbol: 'circle',
        symbolSize: 6
      },
      {
        name: '出库数量',
        type: 'line',
        smooth: true,
        data: outboundQuantities,
        itemStyle: {
          color: '#E6A23C'
        },
        lineStyle: {
          color: '#E6A23C'
        },
        symbol: 'circle',
        symbolSize: 6
      }
    ]
  }

  trendChart.value.setOption(option, true) // true表示不清除之前的配置
}



// 格式化金额
const formatAmount = (amount) => {
  if (!amount) return '0.00'
  return parseFloat(amount).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 修改四：删除getTaskTypeTag方法

// 获取库存标签类型
const getStockTagType = (currentStock, minStock) => {
  if (!currentStock || currentStock === 0) return 'danger'
  if (currentStock < minStock) return 'warning'
  return 'success'
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case '缺货': return 'danger'
    case '不足': return 'warning'
    case '超量': return 'warning'
    default: return 'success'
  }
}

// 修改五：删除handleProcessTask方法

// 计算属性：是否有任何类型的库存预警
const hasAlerts = computed(() => {
  return (inventoryAlerts.value.lowStockAlerts && inventoryAlerts.value.lowStockAlerts.length > 0) ||
         (inventoryAlerts.value.overStockAlerts && inventoryAlerts.value.overStockAlerts.length > 0) ||
         (inventoryAlerts.value.zeroStockAlerts && inventoryAlerts.value.zeroStockAlerts.length > 0)
})

// 查看商品
const handleViewProduct = (productId) => {
  router.push(`/product/detail/${productId}`)
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  position: relative;
}

/* 头部样式 */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 10px;
}

.header-left h1 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.welcome-text {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
  display: block;
}

.header-right {
  display: flex;
  gap: 10px;
}

/* 快速统计卡片 */
.quick-stats-section {
  margin-bottom: 20px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  height: 100px;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
}

.stat-card.loading {
  opacity: 0.7;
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

.stat-icon .el-icon {
  font-size: 28px;
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 5px;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
}

.trend-up {
  color: #67C23A;
}

.trend-down {
  color: #F56C6C;
}

.trend-text {
  color: #909399;
}

/* 图表卡片 */
.chart-card, .overview-card, .alert-card, .rank-card {
  background: white;
  border-radius: 8px;
  margin-bottom: 20px;
  transition: all 0.3s;
  min-height: 400px;
}

.chart-card:hover, .overview-card:hover, .alert-card:hover, .rank-card:hover {
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
}

.chart-card.loading, .overview-card.loading, .alert-card.loading, .rank-card.loading {
  opacity: 0.7;
}

.chart-header, .overview-header, .alert-header, .rank-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #303133;
}

/* 概览内容 */
.overview-content {
  padding: 10px 0;
}

.overview-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.overview-item:last-child {
  border-bottom: none;
}

.overview-label {
  font-size: 14px;
  color: #606266;
}

.overview-value {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 预警内容 */
.alert-content {
  padding: 10px 0;
}

.alert-section {
  margin-bottom: 15px;
}

.alert-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-weight: 500;
  color: #606266;
}

.alert-items {
  background-color: #fafafa;
  border-radius: 4px;
  padding: 10px;
}

.alert-item {
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s;
}

.alert-item:hover {
  background-color: #f5f5f5;
}

.alert-item:last-child {
  border-bottom: none;
}

.alert-product {
  font-weight: 500;
  margin-bottom: 4px;
  color: #303133;
}

.alert-info {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}

.no-alerts {
  padding: 40px 0;
  text-align: center;
}

/* 修改六：删除任务相关的CSS样式 */

/* 排行内容 */
.rank-content {
  padding: 10px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .header-right {
    width: 100%;
    justify-content: flex-start;
  }

  .chart-card, .overview-card, .alert-card, .rank-card {
    min-height: 350px;
  }
}

/* 加载动画 */
@keyframes pulse {
  0% { opacity: 0.6; }
  50% { opacity: 1; }
  100% { opacity: 0.6; }
}

.loading {
  animation: pulse 1.5s infinite;
}
</style>