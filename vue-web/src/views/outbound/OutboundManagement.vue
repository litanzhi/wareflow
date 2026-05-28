<template>
  <div class="outbound-management">
    <!-- 搜索和操作区域 -->
    <div class="action-bar">
      <div class="search-box">
        <el-input
            v-model="searchForm.keyword"
            placeholder="请输入出库单号、仓库、货主搜索"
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
            v-model="searchForm.status"
            placeholder="状态"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option label="待出库" :value="1" />
          <el-option label="出库中" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>

        <el-select
            v-model="searchForm.orderType"
            placeholder="出库类型"
            clearable
            style="width: 120px; margin-right: 15px;"
            @change="handleSearch"
        >
          <el-option label="销售出库" :value="1" />
          <el-option label="退货出库" :value="2" />
          <el-option label="调拨出库" :value="3" />
        </el-select>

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
          新增出库单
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
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalCount || 0 }}</div>
              <div class="stat-label">总出库单</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card pending">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingCount || 0 }}</div>
              <div class="stat-label">待出库</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card today">
            <div class="stat-icon">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.todayCount || 0 }}</div>
              <div class="stat-label">今日出库</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card amount">
            <div class="stat-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ formatAmount(stats.todayAmount) }}</div>
              <div class="stat-label">今日金额</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 出库单列表表格 -->
    <div class="main-content">
      <el-card class="table-card">
        <el-table
            :data="outboundOrderList"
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
              prop="orderCode"
              label="出库单号"
              width="150"
              sortable
          >
            <template #default="{ row }">
              <el-tag type="primary">{{ row.orderCode }}</el-tag>
            </template>
          </el-table-column>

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
              prop="orderType"
              label="出库类型"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <el-tag :type="getOrderTypeTagType(row.orderType)" size="small">
                {{ formatOrderType(row.orderType) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="totalQuantity"
              label="总数量"
              width="100"
              align="center"
          />

          <el-table-column
              prop="totalAmount"
              label="总金额"
              width="100"
              align="right"
          >
            <template #default="{ row }">
              {{ formatAmount(row.totalAmount) }}
            </template>
          </el-table-column>

          <el-table-column
              prop="status"
              label="状态"
              width="100"
              align="center"
          >
            <template #default="{ row }">
              <el-tag
                  :type="getStatusTagType(row.status)"
                  size="small"
              >
                {{ formatStatus(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
              prop="createTime"
              label="创建时间"
              width="180"
          />

          <el-table-column
              prop="createUser"
              label="创建人"
              width="100"
              align="center"
          />

          <el-table-column
              label="操作"
              width="220"
              align="center"
              fixed="right"
          >
            <template #default="{ row }">
              <el-button
                  type="primary"
                  size="small"
                  @click="handleView(row)"
              >
                查看
              </el-button>

              <el-button
                  v-if="row.status === 1"
                  type="success"
                  size="small"
                  @click="handleConfirm(row.id)"
              >
                确认
              </el-button>

              <el-button
                  v-if="row.status === 1 || row.status === 2"
                  type="warning"
                  size="small"
                  @click="handleCancel(row.id)"
              >
                取消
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

    <!-- 新增/编辑出库单对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="900px"
        :close-on-click-modal="false"
    >
      <el-form
          ref="outboundFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出库类型" prop="orderType">
              <el-select
                  v-model="formData.orderType"
                  placeholder="请选择出库类型"
                  style="width: 100%;"
              >
                <el-option label="销售出库" :value="1" />
                <el-option label="退货出库" :value="2" />
                <el-option label="调拨出库" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select
                  v-model="formData.warehouseId"
                  placeholder="请选择仓库"
                  style="width: 100%;"
                  @change="handleWarehouseChange"
              >
                <el-option
                    v-for="item in warehouseOptions"
                    :key="item.id"
                    :label="`${item.warehouseCode} - ${item.warehouseName}`"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="货主" prop="shipperId">
              <el-select
                  v-model="formData.shipperId"
                  placeholder="请选择货主"
                  style="width: 100%;"
                  @change="handleShipperChange"
              >
                <el-option
                    v-for="item in shipperOptions"
                    :key="item.id"
                    :label="item.shipperName"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 商品明细表格 -->
        <div class="detail-table">
          <div class="detail-header">
            <h4>出库商品明细</h4>
            <el-button v-if="canEdit" type="primary" size="small" @click="addDetail">
              <el-icon><Plus /></el-icon>
              添加商品
            </el-button>
          </div>

          <el-table :data="formData.details" border style="width: 100%; margin-top: 10px;">
            <el-table-column label="商品" width="250">
              <template #default="{ row, $index }">
                <el-select
                    v-model="row.productId"
                    placeholder="请选择商品"
                    style="width: 100%;"
                    @change="(val) => handleProductChange(val, $index)"
                >
                  <el-option
                      v-for="item in productOptions"
                      :key="item.id"
                      :label="`${item.productCode} - ${item.productName}`"
                      :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column label="数量" width="120">
              <template #default="{ row, $index }">
                <el-input-number
                    v-model="row.quantity"
                    :min="1"
                    :step="1"
                    style="width: 100%;"
                    @change="calculateDetailAmount($index)"
                />
              </template>
            </el-table-column>

            <el-table-column label="单价" width="120">
              <template #default="{ row, $index }">
                <el-input-number
                    v-model="row.price"
                    :min="0"
                    :step="0.01"
                    style="width: 100%;"
                    @change="calculateDetailAmount($index)"
                />
              </template>
            </el-table-column>

            <el-table-column label="金额" width="120">
              <template #default="{ row }">
                {{ formatAmount(row.amount) }}
              </template>
            </el-table-column>

            <el-table-column label="库位" width="150">
              <template #default="{ row, $index }">
                <el-select
                    v-model="row.locationId"
                    placeholder="请选择库位"
                    style="width: 100%;"
                >
                  <el-option
                      v-for="item in locationOptions"
                      :key="item.id"
                      :label="item.locationCode"
                      :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>

            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }">
                <el-button
                    type="danger"
                    size="small"
                    @click="removeDetail($index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="detail-total" style="text-align: right; margin-top: 10px;">
          <span style="margin-right: 20px;">总数量: {{ formData.totalQuantity }}</span>
          <span>总金额: {{ formatAmount(formData.totalAmount) }}</span>
        </div>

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
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Plus,
  Refresh,
  Document,
  Clock,
  TrendCharts,
  Money
} from '@element-plus/icons-vue'
// 导入API
import outboundApi from '@/api/outbound'
import warehouseApi from '@/api/warehouse'
import shipperApi from '@/api/shipper'
import productApi from '@/api/product'
import storageLocationApi from '@/api/storageLocation'
// 导入认证工具
import { canEditModule, getCurrentUser } from '@/utils/auth'

// 数据定义
const loading = ref(false)
const outboundOrderList = ref([])
const total = ref(0)
const stats = ref({})
const canEdit = canEditModule('outbound')

// 搜索表单
const searchForm = reactive({
  keyword: '',
  status: null,
  orderType: null
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10
})

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增出库单')
const isEditMode = ref(false)
const outboundFormRef = ref()

// 表单数据
const formData = reactive({
  id: null,
  orderCode: '',
  warehouseId: null,
  warehouseName: '',
  shipperId: null,
  shipperName: '',
  orderType: 1,
  totalQuantity: 0,
  totalAmount: 0,
  status: 1,
  remark: '',
  details: []
})

// 表单验证规则
const formRules = {
  warehouseId: [
    { required: true, message: '请选择仓库', trigger: 'change' }
  ],
  shipperId: [
    { required: true, message: '请选择货主', trigger: 'change' }
  ]
}

// 下拉选项
const warehouseOptions = ref([])
const shipperOptions = ref([])
const productOptions = ref([])
const locationOptions = ref([])

// 生命周期
onMounted(() => {
  fetchOutboundOrderList()
  fetchOutboundStats()
  fetchWarehouseOptions()
  fetchShipperOptions()
  fetchProductOptions()
})

// 获取出库单列表
const fetchOutboundOrderList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.current,
      size: pagination.size,
      ...searchForm
    }

    const response = await outboundApi.getOutboundOrderList(params)
    if (response.success) {
      outboundOrderList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取出库单列表失败')
    }
  } catch (error) {
    console.error('获取出库单列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取出库统计
const fetchOutboundStats = async () => {
  try {
    const response = await outboundApi.getOutboundStats()
    if (response.success) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('获取出库统计失败:', error)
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

// 获取商品选项
const fetchProductOptions = async () => {
  try {
    const response = await productApi.getEnabledProducts()
    if (response.success) {
      productOptions.value = response.data
    }
  } catch (error) {
    console.error('获取商品选项失败:', error)
  }
}

// 获取库位选项
const fetchLocationOptions = async (warehouseId) => {
  try {
    if (!warehouseId) return
    const response = await storageLocationApi.getStorageLocationsByWarehouseId(warehouseId)
    if (response.success) {
      locationOptions.value = response.data
    }
  } catch (error) {
    console.error('获取库位选项失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchOutboundOrderList()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchForm, {
    keyword: '',
    status: null,
    orderType: null
  })
  pagination.current = 1
  fetchOutboundOrderList()
}

// 刷新列表
const refreshList = () => {
  fetchOutboundOrderList()
  fetchOutboundStats()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchOutboundOrderList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.current = page
  fetchOutboundOrderList()
}

// 新增出库单
const handleAdd = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '新增出库单'
  isEditMode.value = false

  // 重置表单数据
  Object.assign(formData, {
    id: null,
    orderCode: '',
    warehouseId: null,
    warehouseName: '',
    shipperId: null,
    shipperName: '',
    orderType: 1,
    totalQuantity: 0,
    totalAmount: 0,
    status: 1,
    remark: '',
    details: []
  })

  dialogVisible.value = true
}

// 查看出库单
const handleView = async (row) => {
  try {
    const response = await outboundApi.getOutboundOrderById(row.id)
    if (response.success) {
      dialogTitle.value = '查看出库单'
      isEditMode.value = true

      Object.assign(formData, response.data)

      // 获取库位选项
      if (response.data.warehouseId) {
        await fetchLocationOptions(response.data.warehouseId)
      }

      dialogVisible.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('查看出库单失败:', error)
    ElMessage.error('获取详情失败')
  }
}

// 仓库改变
const handleWarehouseChange = (warehouseId) => {
  const warehouse = warehouseOptions.value.find(item => item.id === warehouseId)
  if (warehouse) {
    formData.warehouseName = warehouse.warehouseName
    // 获取该仓库的库位
    fetchLocationOptions(warehouseId)
  }
}

// 货主改变
const handleShipperChange = (shipperId) => {
  const shipper = shipperOptions.value.find(item => item.id === shipperId)
  if (shipper) {
    formData.shipperName = shipper.shipperName
  }
}

// 商品改变
const handleProductChange = (productId, index) => {
  const product = productOptions.value.find(item => item.id === productId)
  if (product && formData.details[index]) {
    formData.details[index].productCode = product.productCode
    formData.details[index].productName = product.productName
    formData.details[index].price = product.price || 0
    calculateDetailAmount(index)
  }
}

// 添加明细
const addDetail = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  formData.details.push({
    productId: null,
    productCode: '',
    productName: '',
    quantity: 1,
    price: 0,
    amount: 0,
    locationId: null,
    locationCode: '',
    batchNo: '',
    remark: ''
  })
}

// 删除明细
const removeDetail = (index) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  formData.details.splice(index, 1)
  calculateTotal()
}

// 计算明细金额
const calculateDetailAmount = (index) => {
  if (formData.details[index]) {
    const detail = formData.details[index]
    if (detail.quantity && detail.price) {
      detail.amount = detail.quantity * detail.price
    } else {
      detail.amount = 0
    }
    calculateTotal()
  }
}

// 计算总计
const calculateTotal = () => {
  let totalQuantity = 0
  let totalAmount = 0

  formData.details.forEach(detail => {
    totalQuantity += detail.quantity || 0
    totalAmount += detail.amount || 0
  })

  formData.totalQuantity = totalQuantity
  formData.totalAmount = totalAmount
}

// 提交表单
const submitForm = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    // 验证表单
    await outboundFormRef.value.validate()

    // 验证必须有明细
    if (!formData.details || formData.details.length === 0) {
      ElMessage.warning('请至少添加一个商品明细')
      return
    }

    // 添加操作人信息
    const currentUser = getCurrentUser()
    if (currentUser && currentUser.username) {
      formData.createUser = currentUser.username
    }

    let response
    if (isEditMode.value) {
      response = await outboundApi.updateOutboundOrder(formData)
    } else {
      response = await outboundApi.addOutboundOrder(formData)
    }

    if (response.success) {
      ElMessage.success(response.message)
      dialogVisible.value = false
      fetchOutboundOrderList()
      fetchOutboundStats()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    console.error('表单提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 确认出库
const handleConfirm = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要确认出库吗？确认后将无法修改。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await outboundApi.confirmOutboundOrder(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchOutboundOrderList()
        fetchOutboundStats()
      } else {
        ElMessage.error(response.message || '确认失败')
      }
    } catch (error) {
      console.error('确认出库失败:', error)
      ElMessage.error('确认失败，请稍后重试')
    }
  }).catch(() => {})
}

// 取消出库单
const handleCancel = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要取消这个出库单吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await outboundApi.cancelOutboundOrder(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchOutboundOrderList()
        fetchOutboundStats()
      } else {
        ElMessage.error(response.message || '取消失败')
      }
    } catch (error) {
      console.error('取消出库单失败:', error)
      ElMessage.error('取消失败，请稍后重试')
    }
  }).catch(() => {})
}

// 删除出库单
const handleDelete = (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要删除这个出库单吗？此操作不可撤销。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await outboundApi.deleteOutboundOrder(id)
      if (response.success) {
        ElMessage.success(response.message)
        fetchOutboundOrderList()
        fetchOutboundStats()
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      console.error('删除出库单失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

// 格式化金额
const formatAmount = (amount) => {
  if (amount === null || amount === undefined) return '0.00'
  return parseFloat(amount).toFixed(2)
}

// 格式化出库类型
const formatOrderType = (type) => {
  const typeMap = {
    1: '销售出库',
    2: '退货出库',
    3: '调拨出库'
  }
  return typeMap[type] || type
}

// 获取出库类型标签样式
const getOrderTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'warning',
    3: 'info'
  }
  return typeMap[type] || 'info'
}

// 格式化状态
const formatStatus = (status) => {
  const statusMap = {
    1: '待出库',
    2: '出库中',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || status
}

// 获取状态标签样式
const getStatusTagType = (status) => {
  const statusMap = {
    1: 'warning',
    2: 'info',
    3: 'success',
    4: 'danger'
  }
  return statusMap[status] || 'info'
}
</script>

<style scoped>
.outbound-management {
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
  background-color: var(--el-color-primary-light-9);
  color: var(--el-color-primary);
}

.stat-card.pending .stat-icon {
  background-color: var(--el-color-warning-light-9);
  color: var(--el-color-warning);
}

.stat-card.today .stat-icon {
  background-color: var(--el-color-success-light-9);
  color: var(--el-color-success);
}

.stat-card.amount .stat-icon {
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

/* 明细表格样式 */
.detail-table {
  margin-bottom: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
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
