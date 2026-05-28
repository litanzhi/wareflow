<template>
  <div class="inventory-check-container">
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalChecks }}</div>
              <div class="stat-label">总盘点单</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card pending">
            <div class="stat-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingChecks }}</div>
              <div class="stat-label">待盘点</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card checking">
            <div class="stat-icon">
              <el-icon><Loading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.checkingChecks }}</div>
              <div class="stat-label">盘点中</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card completed">
            <div class="stat-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.completedChecks }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 主内容区域：左右布局 -->
    <div class="main-content">
      <el-row :gutter="20">
        <!-- 左侧：盘点单列表（70%） -->
        <el-col :span="16">
          <el-card class="list-card">
            <template #header>
              <div class="card-header">
                <span>盘点单列表</span>
                <div class="header-actions">
                  <el-button v-if="canEdit" type="primary" size="small" @click="showCreateForm = true">
                    <el-icon><Plus /></el-icon>
                    新建盘点
                  </el-button>
                  <el-button size="small" @click="refreshList">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </div>
            </template>

            <!-- 搜索区域 -->
            <div class="search-box">
              <el-form :inline="true" :model="searchForm" size="small">
                <el-form-item label="盘点单号">
                  <el-input
                      v-model="searchForm.checkCode"
                      placeholder="请输入盘点单号"
                      clearable
                      @clear="handleSearch"
                      @keyup.enter="handleSearch"
                      style="width: 180px"
                  />
                </el-form-item>
                <el-form-item label="仓库">
                  <el-select
                      v-model="searchForm.warehouseId"
                      placeholder="选择仓库"
                      clearable
                      style="width: 150px"
                      @change="handleSearch"
                  >
                    <el-option
                        v-for="item in warehouseOptions"
                        :key="item.id"
                        :label="item.warehouseName"
                        :value="item.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="类型">
                  <el-select
                      v-model="searchForm.checkType"
                      placeholder="选择类型"
                      clearable
                      style="width: 120px"
                      @change="handleSearch"
                  >
                    <el-option label="全盘" :value="1" />
                    <el-option label="循环盘点" :value="2" />
                  </el-select>
                </el-form-item>
                <el-form-item label="状态">
                  <el-select
                      v-model="searchForm.status"
                      placeholder="选择状态"
                      clearable
                      style="width: 120px"
                      @change="handleSearch"
                  >
                    <el-option label="待盘点" :value="1" />
                    <el-option label="盘点中" :value="2" />
                    <el-option label="已完成" :value="3" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSearch">搜索</el-button>
                  <el-button @click="resetSearch">重置</el-button>
                </el-form-item>
              </el-form>
            </div>

            <!-- 盘点单表格 -->
            <el-table
                :data="inventoryList"
                v-loading="loading"
                border
                stripe
                style="width: 100%"
                @row-click="handleRowClick"
                :row-class-name="tableRowClassName"
            >
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="checkCode" label="盘点单号" width="140" />
              <el-table-column prop="warehouseName" label="仓库" width="120" />
              <el-table-column prop="checkType" label="类型" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.checkType === 1 ? 'primary' : 'success'" size="small">
                    {{ row.checkType === 1 ? '全盘' : '循环盘点' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="checkDate" label="盘点日期" width="120" align="center" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getStatusTagType(row.status)" size="small">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalItems" label="总商品" width="80" align="center" />
              <el-table-column prop="checkedItems" label="已盘点" width="80" align="center">
                <template #default="{ row }">
                  <span :class="row.checkedItems === row.totalItems ? 'text-success' : 'text-warning'">
                    {{ row.checkedItems }}/{{ row.totalItems }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="140" />
              <el-table-column label="操作" width="120" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button
                      type="danger"
                      size="small"
                      @click.stop="handleDelete(row.id)"
                      v-if="row.status !== 3"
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
        </el-col>

        <!-- 右侧：操作面板（30%） -->
        <el-col :span="8">
          <el-card class="operation-card">
            <template #header>
              <div class="card-header">
                <span>操作面板</span>
                <el-tag v-if="selectedCheck" :type="getStatusTagType(selectedCheck.status)">
                  {{ getStatusText(selectedCheck.status) }}
                </el-tag>
              </div>
            </template>

            <!-- 如果没有选中盘点单 -->
            <div v-if="!selectedCheck" class="empty-state">
              <el-empty description="请从左侧选择一个盘点单" />
              <div class="create-tip">
                <p>或者创建一个新的盘点单：</p>
                <el-button v-if="canEdit" type="primary" @click="showCreateForm = true">
                  新建盘点单
                </el-button>
              </div>
            </div>

            <!-- 如果选中了盘点单 -->
            <div v-if="selectedCheck" class="selected-check-info">
              <!-- 盘点单基本信息 -->
              <div class="check-info">
                <h3>{{ selectedCheck.checkCode }}</h3>
                <div class="info-grid">
                  <div class="info-item">
                    <span class="label">仓库：</span>
                    <span class="value">{{ selectedCheck.warehouseName }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">类型：</span>
                    <span class="value">
                      <el-tag :type="selectedCheck.checkType === 1 ? 'primary' : 'success'" size="small">
                        {{ selectedCheck.checkType === 1 ? '全盘' : '循环盘点' }}
                      </el-tag>
                    </span>
                  </div>
                  <div class="info-item">
                    <span class="label">盘点日期：</span>
                    <span class="value">{{ selectedCheck.checkDate }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">创建人：</span>
                    <span class="value">{{ selectedCheck.createUser || 'admin' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">备注：</span>
                    <span class="value">{{ selectedCheck.remark || '无' }}</span>
                  </div>
                </div>
              </div>

              <!-- 统计信息 -->
              <div class="stats-info">
                <el-row :gutter="10">
                  <el-col :span="8">
                    <div class="stat-item">
                      <div class="stat-label">总商品</div>
                      <div class="stat-value">{{ selectedCheck.totalItems }}</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <div class="stat-label">已盘点</div>
                      <div class="stat-value">{{ selectedCheck.checkedItems }}</div>
                    </div>
                  </el-col>
                  <el-col :span="8">
                    <div class="stat-item">
                      <div class="stat-label">差异</div>
                      <div class="stat-value" :class="selectedCheck.totalDifference > 0 ? 'text-success' : selectedCheck.totalDifference < 0 ? 'text-danger' : ''">
                        {{ selectedCheck.totalDifference }}
                      </div>
                    </div>
                  </el-col>
                </el-row>
              </div>

              <!-- 操作按钮组 -->
              <div class="action-buttons">
                <el-button
                    type="primary"
                    :loading="recording"
                    @click="showRecordForm = true"
                    v-if="selectedCheck.status !== 3"
                >
                  <el-icon><Edit /></el-icon>
                  录入盘点结果
                </el-button>

                <el-button
                    type="success"
                    :loading="completing"
                    @click="handleComplete"
                    :disabled="selectedCheck.checkedItems < selectedCheck.totalItems"
                    v-if="selectedCheck.status !== 3"
                >
                  <el-icon><CircleCheck /></el-icon>
                  完成盘点
                </el-button>

                <el-button
                    type="info"
                    plain
                    @click="showDetail = true"
                >
                  <el-icon><View /></el-icon>
                  查看明细
                </el-button>
              </div>

              <!-- 完成盘点提示 -->
              <div v-if="selectedCheck.checkedItems < selectedCheck.totalItems && selectedCheck.status !== 3" class="completion-tip">
                <el-alert type="warning" :closable="false" show-icon>
                  还有 {{ selectedCheck.totalItems - selectedCheck.checkedItems }} 个商品未盘点，无法完成盘点
                </el-alert>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 创建盘点单对话框 -->
    <el-dialog
        v-model="showCreateForm"
        title="创建盘点单"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form
          ref="createFormRef"
          :model="createForm"
          :rules="createRules"
          label-width="100px"
      >
        <el-form-item label="仓库" prop="warehouseId">
          <el-select
              v-model="createForm.warehouseId"
              placeholder="请选择仓库"
              style="width: 100%"
              @change="handleWarehouseChange"
          >
            <el-option
                v-for="item in warehouseOptions"
                :key="item.id"
                :label="item.warehouseName"
                :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="盘点类型" prop="checkType">
          <el-select
              v-model="createForm.checkType"
              placeholder="请选择盘点类型"
              style="width: 100%"
          >
            <el-option label="全盘" :value="1" />
            <el-option label="循环盘点" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="盘点日期" prop="checkDate">
          <el-date-picker
              v-model="createForm.checkDate"
              type="date"
              placeholder="选择盘点日期"
              style="width: 100%"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
              v-model="createForm.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注（可选）"
          />
        </el-form-item>

        <!-- 显示仓库商品信息 -->
        <div v-if="warehouseProducts.length > 0" class="product-preview">
          <div class="preview-header">
            <el-icon><InfoFilled /></el-icon>
            <span>仓库商品预览（共 {{ warehouseProducts.length }} 件）</span>
          </div>
          <div class="product-list">
            <div v-for="(product, index) in warehouseProducts.slice(0, 5)" :key="index" class="product-item">
              <span class="product-code">{{ product.productCode }}</span>
              <span class="product-name">{{ product.productName }}</span>
              <span class="product-stock">库存：{{ product.currentStock }}</span>
            </div>
            <div v-if="warehouseProducts.length > 5" class="more-items">
              还有 {{ warehouseProducts.length - 5 }} 件商品...
            </div>
          </div>
        </div>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateForm = false">取消</el-button>
          <el-button v-if="canEdit" type="primary" @click="submitCreateForm" :loading="creating">
            创建盘点单
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 录入盘点结果对话框 -->
    <el-dialog
        v-model="showRecordForm"
        :title="`录入盘点结果 - ${selectedCheck?.checkCode}`"
        width="800px"
        :close-on-click-modal="false"
    >
      <div v-if="selectedCheck && selectedCheck.detailList">
        <div class="record-header">
          <el-alert type="info" :closable="false" show-icon>
            请输入每个商品的实际盘点数量，系统会自动计算差异
          </el-alert>
          <div class="progress-info">
            <span>进度：{{ selectedCheck.checkedItems }}/{{ selectedCheck.totalItems }}</span>
            <el-progress
                :percentage="Math.round((selectedCheck.checkedItems / selectedCheck.totalItems) * 100)"
                style="width: 200px; margin-left: 10px;"
            />
          </div>
        </div>

        <el-table
            :data="selectedCheck.detailList"
            border
            stripe
            style="width: 100%; margin-top: 20px;"
            max-height="400"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="productCode" label="商品编码" width="120" />
          <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />
          <el-table-column prop="systemQuantity" label="系统库存" width="100" align="center" />
          <el-table-column prop="batchNo" label="批次号" width="120" align="center" />
          <el-table-column label="实际数量" width="120" align="center">
            <template #default="{ row }">
              <el-input-number
                  v-model="row.actualQuantity"
                  :min="0"
                  :step="1"
                  size="small"
                  controls-position="right"
                  @change="handleQuantityChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="差异" width="100" align="center">
            <template #default="{ row }">
              <span :class="getDifferenceClass(row.difference)">
                {{ row.difference > 0 ? '+' : '' }}{{ row.difference }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" width="120">
            <template #default="{ row }">
              <el-input
                  v-model="row.remark"
                  size="small"
                  placeholder="备注"
                  @change="handleDetailChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : 'warning'" size="small">
                {{ row.status === 2 ? '已盘点' : '待盘点' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div class="record-summary">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">盘盈商品</div>
                <div class="summary-value text-success">{{ selectedCheck.profitItems || 0 }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">盘亏商品</div>
                <div class="summary-value text-danger">{{ selectedCheck.lossItems || 0 }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">总差异</div>
                <div class="summary-value" :class="getTotalDifferenceClass(selectedCheck.totalDifference)">
                  {{ selectedCheck.totalDifference > 0 ? '+' : '' }}{{ selectedCheck.totalDifference }}
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showRecordForm = false">取消</el-button>
          <el-button v-if="canEdit" type="primary" @click="submitRecordForm" :loading="recording">
            保存盘点结果
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看盘点明细对话框 -->
    <el-dialog
        v-model="showDetail"
        :title="`盘点明细 - ${selectedCheck?.checkCode}`"
        width="900px"
        :close-on-click-modal="false"
    >
      <div v-if="selectedCheck">
        <!-- 盘点单基本信息 -->
        <div class="detail-header">
          <el-descriptions :column="3" border size="small">
            <el-descriptions-item label="盘点单号">{{ selectedCheck.checkCode }}</el-descriptions-item>
            <el-descriptions-item label="仓库">{{ selectedCheck.warehouseName }}</el-descriptions-item>
            <el-descriptions-item label="盘点类型">
              <el-tag :type="selectedCheck.checkType === 1 ? 'primary' : 'success'" size="small">
                {{ selectedCheck.checkType === 1 ? '全盘' : '循环盘点' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="盘点日期">{{ selectedCheck.checkDate }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTagType(selectedCheck.status)" size="small">
                {{ getStatusText(selectedCheck.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建人">{{ selectedCheck.createUser }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 明细表格 -->
        <el-table
            :data="selectedCheck.detailList"
            border
            stripe
            style="width: 100%; margin-top: 20px;"
            max-height="400"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="productCode" label="商品编码" width="120" />
          <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />
          <el-table-column prop="batchNo" label="批次号" width="120" align="center" />
          <el-table-column prop="systemQuantity" label="系统库存" width="100" align="center" />
          <el-table-column prop="actualQuantity" label="实际数量" width="100" align="center" />
          <el-table-column label="差异" width="100" align="center">
            <template #default="{ row }">
              <span :class="getDifferenceClass(row.difference)">
                {{ row.difference > 0 ? '+' : '' }}{{ row.difference }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : 'warning'" size="small">
                {{ row.status === 2 ? '已盘点' : '待盘点' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        </el-table>

        <!-- 统计信息 -->
        <div class="detail-summary">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-card">
                <div class="summary-icon" style="background-color: #409EFF;">
                  <el-icon><Box /></el-icon>
                </div>
                <div class="summary-content">
                  <div class="summary-value">{{ selectedCheck.totalItems }}</div>
                  <div class="summary-label">总商品数</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-card">
                <div class="summary-icon" style="background-color: #67C23A;">
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="summary-content">
                  <div class="summary-value">{{ selectedCheck.checkedItems }}</div>
                  <div class="summary-label">已盘点</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-card">
                <div class="summary-icon" style="background-color: #E6A23C;">
                  <el-icon><SortDown /></el-icon>
                </div>
                <div class="summary-content">
                  <div class="summary-value" style="color: #67C23A;">+{{ selectedCheck.profitItems || 0 }}</div>
                  <div class="summary-label">盘盈商品</div>
                </div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-card">
                <div class="summary-icon" style="background-color: #F56C6C;">
                  <el-icon><ArrowDown /></el-icon>
                </div>
                <div class="summary-content">
                  <div class="summary-value" style="color: #F56C6C;">-{{ selectedCheck.lossItems || 0 }}</div>
                  <div class="summary-label">盘亏商品</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDetail = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document,
  Clock,
  Loading,
  CircleCheck,
  Plus,
  Refresh,
  Edit,
  View,
  InfoFilled,
  Box,
  SortDown,
  ArrowDown
} from '@element-plus/icons-vue'
import inventoryApi from '@/api/inventory.js'
import warehouseApi from '@/api/warehouse'
import productApi from '@/api/product'
import { canEditModule } from '@/utils/auth'

// ========== 数据定义 ==========
const loading = ref(false)
const creating = ref(false)
const recording = ref(false)
const completing = ref(false)
const canEdit = canEditModule('inventory')

// 盘点单列表数据
const inventoryList = ref([])
const total = ref(0)
const selectedCheck = ref(null)

// 搜索表单
const searchForm = reactive({
  checkCode: '',
  warehouseId: null,
  checkType: null,
  status: null,
  startDate: '',
  endDate: ''
})

// 分页
const pagination = reactive({
  current: 1,
  size: 10
})

// 统计信息
const stats = ref({
  totalChecks: 0,
  pendingChecks: 0,
  checkingChecks: 0,
  completedChecks: 0,
  todayChecks: 0
})

// 仓库选项
const warehouseOptions = ref([])
const warehouseProducts = ref([])

// 创建表单
const showCreateForm = ref(false)
const createFormRef = ref()
const createForm = reactive({
  warehouseId: null,
  warehouseName: '',
  checkType: 1,
  checkDate: new Date().toISOString().split('T')[0], // 默认今天
  remark: ''
})

// 创建表单验证规则
const createRules = {
  warehouseId: [
    { required: true, message: '请选择仓库', trigger: 'change' }
  ],
  checkType: [
    { required: true, message: '请选择盘点类型', trigger: 'change' }
  ],
  checkDate: [
    { required: true, message: '请选择盘点日期', trigger: 'change' }
  ]
}

// 录入结果表单
const showRecordForm = ref(false)

// 查看明细
const showDetail = ref(false)

// ========== 生命周期 ==========
onMounted(() => {
  fetchInventoryList()
  fetchWarehouseOptions()
  fetchInventoryStats()
})

// ========== 方法定义 ==========

// 获取盘点单列表
const fetchInventoryList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.current,
      size: pagination.size,
      ...searchForm
    }

    const response = await inventoryApi.getInventoryList(params)
    if (response.success) {
      inventoryList.value = response.data
      total.value = response.total
    } else {
      ElMessage.error(response.message || '获取盘点单列表失败')
    }
  } catch (error) {
    console.error('获取盘点单列表失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取仓库选项
const fetchWarehouseOptions = async () => {
  try {
    const response = await warehouseApi.getActiveWarehouses()
    if (response.success) {
      warehouseOptions.value = response.data
    }
  } catch (error) {
    console.error('获取仓库选项失败:', error)
  }
}

// 获取盘点统计信息
const fetchInventoryStats = async () => {
  try {
    const response = await inventoryApi.getInventoryStats()
    if (response.success && response.data) {
      stats.value = {
        ...stats.value, // 保留现有值
        ...response.data // 用新数据覆盖
      }
    }
  } catch (error) {
    console.error('获取盘点统计失败:', error)
  }
}

// 获取仓库商品信息
const fetchWarehouseProducts = async (warehouseId) => {
  try {
    // 这里简化处理，实际应该调用专门的接口
    // 我们使用商品列表接口，筛选指定仓库的商品
    const params = {
      page: 1,
      size: 100,
      warehouseId: warehouseId
    }

    const response = await productApi.getProductList(params)
    if (response.success) {
      warehouseProducts.value = response.data || []
    } else {
      warehouseProducts.value = []
    }
  } catch (error) {
    console.error('获取仓库商品失败:', error)
    warehouseProducts.value = []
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
    checkCode: '',
    warehouseId: null,
    checkType: null,
    status: null,
    startDate: '',
    endDate: ''
  })
  pagination.current = 1
  fetchInventoryList()
}

// 刷新列表
const refreshList = () => {
  fetchInventoryList()
  fetchInventoryStats()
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

// 表格行点击事件
const handleRowClick = async (row) => {
  try {
    const response = await inventoryApi.getInventoryById(row.id)
    if (response.success) {
      selectedCheck.value = response.data
    } else {
      ElMessage.error(response.message || '获取盘点单详情失败')
    }
  } catch (error) {
    console.error('获取盘点单详情失败:', error)
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 仓库选择变化
const handleWarehouseChange = (warehouseId) => {
  if (warehouseId) {
    const warehouse = warehouseOptions.value.find(w => w.id === warehouseId)
    if (warehouse) {
      createForm.warehouseName = warehouse.warehouseName
      fetchWarehouseProducts(warehouseId)
    }
  } else {
    createForm.warehouseName = ''
    warehouseProducts.value = []
  }
}

// 提交创建表单
const submitCreateForm = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    await createFormRef.value.validate()
    creating.value = true

    const formData = {
      ...createForm,
      warehouseName: warehouseOptions.value.find(w => w.id === createForm.warehouseId)?.warehouseName || ''
    }

    const response = await inventoryApi.createInventory(formData)
    if (response.success) {
      ElMessage.success('创建盘点单成功')
      showCreateForm.value = false

      // 重置表单
      createFormRef.value.resetFields()
      Object.assign(createForm, {
        warehouseId: null,
        warehouseName: '',
        checkType: 1,
        checkDate: new Date().toISOString().split('T')[0],
        remark: ''
      })
      warehouseProducts.value = []

      // 刷新列表并选中新建的盘点单
      await fetchInventoryList()

      // 如果有返回数据，自动选中
      if (response.data) {
        selectedCheck.value = response.data
      }
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    console.error('创建盘点单失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    creating.value = false
  }
}

// 数量变化处理
const handleQuantityChange = (row) => {
  // 重新计算差异
  row.difference = row.actualQuantity - row.systemQuantity
  row.status = row.actualQuantity > 0 ? 2 : 1

  // 更新统计
  updateCheckStatistics()
}

// 明细变化处理
const handleDetailChange = (row) => {
  // 可以在这里添加自动保存逻辑，这里暂时不实现
}

// 更新盘点单统计
const updateCheckStatistics = () => {
  if (!selectedCheck.value || !selectedCheck.value.detailList) return

  let checkedCount = 0
  let totalDiff = 0
  let profitCount = 0
  let lossCount = 0

  selectedCheck.value.detailList.forEach(detail => {
    if (detail.actualQuantity > 0) {
      checkedCount++
    }
    totalDiff += detail.difference
    if (detail.difference > 0) {
      profitCount++
    } else if (detail.difference < 0) {
      lossCount++
    }
  })

  selectedCheck.value.checkedItems = checkedCount
  selectedCheck.value.totalDifference = totalDiff
  selectedCheck.value.profitItems = profitCount
  selectedCheck.value.lossItems = lossCount
}

// 提交盘点结果
const submitRecordForm = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  if (!selectedCheck.value || !selectedCheck.value.detailList) {
    ElMessage.warning('没有盘点数据')
    return
  }

  try {
    recording.value = true

    // 筛选出有实际数量的明细
    const detailsToSave = selectedCheck.value.detailList.filter(detail => detail.actualQuantity > 0)

    if (detailsToSave.length === 0) {
      ElMessage.warning('请至少录入一个商品的盘点结果')
      return
    }

    const response = await inventoryApi.recordInventoryResult(detailsToSave)
    if (response.success) {
      ElMessage.success('盘点结果保存成功')
      showRecordForm.value = false

      // 刷新选中盘点单的数据
      await handleRowClick(selectedCheck.value)

      // 刷新列表
      fetchInventoryList()
      fetchInventoryStats()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存盘点结果失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    recording.value = false
  }
}

// 完成盘点
const handleComplete = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  if (!selectedCheck.value) return

  // 检查是否所有商品都已盘点
  if (selectedCheck.value.checkedItems < selectedCheck.value.totalItems) {
    ElMessage.warning('还有商品未盘点，无法完成盘点')
    return
  }

  ElMessageBox.confirm(
      '确定要完成盘点吗？系统将自动调整库存，此操作不可撤销。',
      '完成盘点确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      completing.value = true

      const response = await inventoryApi.completeInventory(selectedCheck.value.id)
      if (response.success) {
        ElMessage.success('盘点完成，库存已自动调整')

        // 刷新选中盘点单的数据
        await handleRowClick(selectedCheck.value)

        // 刷新列表和统计
        fetchInventoryList()
        fetchInventoryStats()
      } else {
        ElMessage.error(response.message || '完成盘点失败')
      }
    } catch (error) {
      console.error('完成盘点失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    } finally {
      completing.value = false
    }
  }).catch(() => {
    // 用户取消
  })
}

// 删除盘点单
const handleDelete = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm(
      '确定要删除这个盘点单吗？此操作不可撤销。',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
  ).then(async () => {
    try {
      const response = await inventoryApi.deleteInventory(id)
      if (response.success) {
        ElMessage.success('删除成功')

        // 如果删除的是当前选中的盘点单，清空选中
        if (selectedCheck.value && selectedCheck.value.id === id) {
          selectedCheck.value = null
        }

        // 刷新列表和统计
        fetchInventoryList()
        fetchInventoryStats()
      } else {
        ElMessage.error(response.message || '删除失败')
      }
    } catch (error) {
      console.error('删除盘点单失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消
  })
}

// ========== 工具方法 ==========

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 1: return 'warning'  // 待盘点
    case 2: return 'primary'  // 盘点中
    case 3: return 'success'  // 已完成
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 1: return '待盘点'
    case 2: return '盘点中'
    case 3: return '已完成'
    default: return '未知'
  }
}

// 获取差异样式类
const getDifferenceClass = (difference) => {
  if (difference > 0) return 'text-success'
  if (difference < 0) return 'text-danger'
  return ''
}

// 获取总差异样式类
const getTotalDifferenceClass = (difference) => {
  if (difference > 0) return 'text-success'
  if (difference < 0) return 'text-danger'
  return ''
}

// 表格行类名
const tableRowClassName = ({ row }) => {
  if (selectedCheck.value && row.id === selectedCheck.value.id) {
    return 'selected-row'
  }
  return ''
}

// 监听选中盘点单的变化
watch(selectedCheck, (newVal) => {
  if (newVal && newVal.detailList) {
    // 确保每个明细都有差异值
    newVal.detailList.forEach(detail => {
      if (detail.difference === undefined) {
        detail.difference = detail.actualQuantity - detail.systemQuantity
      }
    })
  }
})
</script>

<style scoped>
.inventory-check-container {
  padding: 20px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--el-text-color-primary);
}

.page-desc {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-bottom: 20px;
}

/* 统计卡片 */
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

.stat-card.checking .stat-icon {
  background-color: var(--el-color-info-light-9);
  color: var(--el-color-info);
}

.stat-card.completed .stat-icon {
  background-color: var(--el-color-success-light-9);
  color: var(--el-color-success);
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

/* 主内容区域 */
.main-content {
  margin-top: 20px;
}

.list-card, .operation-card {
  min-height: 600px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 搜索区域 */
.search-box {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--el-border-color-light);
}

/* 分页 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 操作面板 */
.empty-state {
  text-align: center;
  padding: 40px 0;
}

.create-tip {
  margin-top: 20px;
}

.create-tip p {
  margin-bottom: 15px;
  color: var(--el-text-color-secondary);
}

/* 选中盘点单信息 */
.selected-check-info {
  padding: 10px;
}

.check-info h3 {
  margin-bottom: 15px;
  color: var(--el-text-color-primary);
  font-size: 18px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  align-items: center;
}

.info-item .label {
  font-weight: 500;
  color: var(--el-text-color-secondary);
  min-width: 60px;
}

.info-item .value {
  color: var(--el-text-color-primary);
  flex: 1;
}

/* 统计信息 */
.stats-info {
  background: var(--el-color-info-light-9);
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 5px;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.completion-tip {
  margin-top: 15px;
}

/* 创建表单中的商品预览 */
.product-preview {
  margin-top: 20px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 6px;
  padding: 15px;
}

.preview-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: var(--el-color-info);
  font-size: 14px;
}

.preview-header .el-icon {
  margin-right: 8px;
}

.product-list {
  max-height: 150px;
  overflow-y: auto;
}

.product-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.product-item:last-child {
  border-bottom: none;
}

.product-code {
  font-weight: 500;
  color: var(--el-color-primary);
  width: 80px;
}

.product-name {
  flex: 1;
  color: var(--el-text-color-primary);
  margin: 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-stock {
  color: var(--el-color-success);
  width: 70px;
  text-align: right;
}

.more-items {
  text-align: center;
  padding: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

/* 录入结果对话框 */
.record-header {
  margin-bottom: 20px;
}

.progress-info {
  display: flex;
  align-items: center;
  margin-top: 10px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.record-summary {
  margin-top: 20px;
  padding: 20px;
  background: var(--el-color-info-light-9);
  border-radius: 8px;
}

.summary-item {
  text-align: center;
}

.summary-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 5px;
}

.summary-value {
  font-size: 24px;
  font-weight: 600;
}

/* 查看明细对话框 */
.detail-header {
  margin-bottom: 20px;
}

.detail-summary {
  margin-top: 20px;
}

.summary-card {
  background: #fff;
  border-radius: 8px;
  padding: 15px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.summary-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.summary-icon .el-icon {
  font-size: 24px;
  color: white;
}

.summary-content {
  flex: 1;
}

.summary-content .summary-value {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 2px;
}

.summary-content .summary-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* 文本颜色类 */
.text-success {
  color: var(--el-color-success);
}

.text-danger {
  color: var(--el-color-danger);
}

.text-warning {
  color: var(--el-color-warning);
}

/* 表格选中行样式 */
:deep(.selected-row) {
  background-color: var(--el-color-primary-light-9) !important;
}

:deep(.selected-row:hover > td) {
  background-color: var(--el-color-primary-light-8) !important;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .el-col {
    width: 100% !important;
  }

  .main-content .el-row {
    flex-direction: column;
  }

  .main-content .el-col {
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .search-box .el-form {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box .el-form-item {
    width: 100%;
    margin-right: 0;
    margin-bottom: 10px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
