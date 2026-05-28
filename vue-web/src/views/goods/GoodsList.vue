<template>
  <div class="goods-management">
    <div class="action-bar">
      <div class="search-box">
        <el-input
          v-model="searchForm.keyword"
          placeholder="请输入商品编码、名称、条形码搜索"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
          style="width: 300px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select
          v-model="searchForm.categoryId"
          placeholder="分类"
          clearable
          style="width: 150px"
          @change="handleSearch"
        >
          <el-option
            v-for="item in categoryOptions"
            :key="item.id"
            :label="item.categoryName"
            :value="item.id"
          />
        </el-select>

        <el-select
          v-model="searchForm.shipperId"
          placeholder="货主"
          clearable
          style="width: 150px"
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
          v-model="searchForm.status"
          placeholder="状态"
          clearable
          style="width: 120px"
          @change="handleSearch"
        >
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>

        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>

      <div class="action-buttons">
        <el-button v-if="canEdit" type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增商品
        </el-button>
        <el-button @click="refreshList">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-icon"><el-icon><Box /></el-icon></div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.total || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card active">
            <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.enabledCount || 0 }}</div>
              <div class="stat-label">启用商品</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card inactive">
            <div class="stat-icon"><el-icon><CircleClose /></el-icon></div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.disabledCount || 0 }}</div>
              <div class="stat-label">停用商品</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card today">
            <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.todayCount || 0 }}</div>
              <div class="stat-label">今日新增</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="main-content">
      <el-card class="table-card">
        <el-table
          :data="productList"
          v-loading="loading"
          border
          stripe
          style="width: 100%"
          :default-sort="{ prop: 'updateTime', order: 'descending' }"
        >
          <el-table-column type="index" label="序号" width="60" align="center" />

          <el-table-column prop="productCode" label="商品编码" width="120" sortable>
            <template #default="{ row }">
              <el-tag type="primary">{{ row.productCode }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />

          <el-table-column prop="imageUrl" label="商品图片" width="110" align="center">
            <template #default="{ row }">
              <el-image
                v-if="row.imageUrl"
                :src="buildImageUrl(row.imageUrl)"
                :preview-src-list="[buildImageUrl(row.imageUrl)]"
                fit="cover"
                style="width: 50px; height: 50px; border-radius: 6px"
                preview-teleported
              />
              <span v-else>-</span>
            </template>
          </el-table-column>

          <el-table-column prop="categoryName" label="商品分类" width="120" align="center" />
          <el-table-column prop="shipperName" label="货主" width="120" align="center" />
          <el-table-column prop="barcode" label="条形码" width="140" align="center" />
          <el-table-column prop="brand" label="品牌" width="100" align="center" />
          <el-table-column prop="specModel" label="规格型号" width="120" align="center" />
          <el-table-column prop="unit" label="单位" width="80" align="center" />

          <el-table-column prop="currentStock" label="当前库存" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStockTagType(row)" size="small">
                {{ row.currentStock || 0 }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="minStock" label="最低库存" width="100" align="center" />
          <el-table-column prop="maxStock" label="最高库存" width="100" align="center" />

          <el-table-column prop="price" label="单价" width="100" align="right">
            <template #default="{ row }">
              {{ formatPrice(row.price) }}
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column v-if="canEdit" label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>

              <el-button
                v-if="row.status === 1"
                type="warning"
                size="small"
                @click="handleDisable(row.id)"
              >
                停用
              </el-button>

              <el-button
                v-else
                type="success"
                size="small"
                @click="handleEnable(row.id)"
              >
                启用
              </el-button>

              <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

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

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="820px"
      :close-on-click-modal="false"
    >
      <el-form ref="productFormRef" :model="formData" :rules="formRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="productCode">
              <el-input
                v-model="formData.productCode"
                placeholder="请输入商品编码"
                :disabled="isEditMode"
                @blur="checkProductCode"
              >
                <template #append>
                  <el-button @click="generateCode" :disabled="isEditMode">生成</el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="formData.productName" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select
                v-model="formData.categoryId"
                placeholder="请选择商品分类"
                style="width: 100%"
                clearable
              >
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.id"
                  :label="item.categoryName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="货主" prop="shipperId">
              <el-select
                v-model="formData.shipperId"
                placeholder="请选择货主"
                style="width: 100%"
                clearable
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

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="条形码" prop="barcode">
              <el-input
                v-model="formData.barcode"
                placeholder="请输入条形码"
                @blur="checkBarcode"
              >
                <template #append>
                  <el-button @click="generateBarcode">生成</el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="formData.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格型号" prop="specModel">
              <el-input v-model="formData.specModel" placeholder="请输入规格型号" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="formData.unit" placeholder="请选择单位" style="width: 100%">
                <el-option label="个" value="个" />
                <el-option label="件" value="件" />
                <el-option label="箱" value="箱" />
                <el-option label="袋" value="袋" />
                <el-option label="包" value="包" />
                <el-option label="千克" value="千克" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品图片">
              <div class="image-upload-wrapper">
                <el-upload
                  v-if="canEdit"
                  class="image-uploader"
                  :show-file-list="false"
                  :http-request="handleImageUpload"
                  :before-upload="beforeImageUpload"
                  accept="image/*"
                >
                  <div v-if="formData.imageUrl" class="image-preview-box">
                    <img :src="buildImageUrl(formData.imageUrl)" alt="商品图片" class="preview-image" />
                    <div class="image-mask">
                      <span>点击重新上传</span>
                    </div>
                  </div>
                  <div v-else class="upload-placeholder" :class="{ uploading: uploading }">
                    <el-icon v-if="!uploading"><Plus /></el-icon>
                    <span>{{ uploading ? '上传中...' : '上传图片' }}</span>
                  </div>
                </el-upload>

                <div v-else class="image-preview-box readonly">
                  <img
                    v-if="formData.imageUrl"
                    :src="buildImageUrl(formData.imageUrl)"
                    alt="商品图片"
                    class="preview-image"
                  />
                  <div v-else class="upload-placeholder readonly">暂无图片</div>
                </div>

                <el-button
                  v-if="canEdit && formData.imageUrl"
                  type="danger"
                  link
                  @click="handleRemoveImage"
                >
                  删除图片
                </el-button>
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="最低库存" prop="minStock">
              <el-input-number v-model="formData.minStock" :min="0" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="最高库存" prop="maxStock">
              <el-input-number v-model="formData.maxStock" :min="0" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="安全库存" prop="safetyStock">
              <el-input-number v-model="formData.safetyStock" :min="0" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="单价" prop="price">
              <el-input-number v-model="formData.price" :min="0" :step="0.01" style="width: 100%" />
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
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
import { reactive, ref, onMounted } from 'vue'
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
import productApi from '@/api/product'
import categoryApi from '@/api/productCategory'
import shipperApi from '@/api/shipper'
import { API_BASE_URL } from '@/utils/request'
import { canEditModule } from '@/utils/auth'

const canEdit = canEditModule('product')
const loading = ref(false)
const uploading = ref(false)
const productList = ref([])
const total = ref(0)
const stats = ref({})
const categoryOptions = ref([])
const shipperOptions = ref([])

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  shipperId: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增商品')
const isEditMode = ref(false)
const productFormRef = ref()

const createDefaultForm = () => ({
  id: null,
  productCode: '',
  productName: '',
  categoryId: null,
  shipperId: null,
  specModel: '',
  unit: '个',
  barcode: '',
  brand: '',
  safetyStock: 0,
  maxStock: 99999,
  minStock: 0,
  currentStock: 0,
  price: 0,
  status: 1,
  imageUrl: '',
  remark: ''
})

const formData = reactive(createDefaultForm())

const formRules = {
  productCode: [
    { required: true, message: '请输入商品编码', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 200, message: '长度在 2 到 200 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ]
}

onMounted(() => {
  fetchProductList()
  fetchCategoryOptions()
  fetchShipperOptions()
  fetchProductStats()
})

const fetchProductList = async () => {
  try {
    loading.value = true
    const response = await productApi.getProductList({
      page: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    if (response.success) {
      productList.value = response.data || []
      total.value = response.total || 0
      return
    }
    ElMessage.error(response.message || '获取商品列表失败')
  } catch (error) {
    console.error('fetch product list failed', error)
    ElMessage.error('获取商品列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const fetchCategoryOptions = async () => {
  try {
    const response = await categoryApi.getCategoryTree()
    if (!response.success) {
      return
    }

    const flattenCategories = (categories, level = 1) => {
      let result = []
      categories.forEach(item => {
        result.push({
          id: item.id,
          categoryName: `${'--'.repeat(level - 1)}${item.categoryName}`
        })
        if (item.children?.length) {
          result = result.concat(flattenCategories(item.children, level + 1))
        }
      })
      return result
    }

    categoryOptions.value = flattenCategories(response.data || [])
  } catch (error) {
    console.error('fetch category options failed', error)
  }
}

const fetchShipperOptions = async () => {
  try {
    const response = await shipperApi.getActiveShippers()
    if (response.success) {
      shipperOptions.value = response.data || []
    }
  } catch (error) {
    console.error('fetch shipper options failed', error)
  }
}

const fetchProductStats = async () => {
  try {
    const response = await productApi.getProductStats()
    if (response.success) {
      stats.value = response.data || {}
    }
  } catch (error) {
    console.error('fetch product stats failed', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchProductList()
}

const resetSearch = () => {
  Object.assign(searchForm, {
    keyword: '',
    categoryId: null,
    shipperId: null,
    status: null
  })
  pagination.current = 1
  fetchProductList()
}

const refreshList = () => {
  fetchProductList()
  fetchProductStats()
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  fetchProductList()
}

const handleCurrentChange = (page) => {
  pagination.current = page
  fetchProductList()
}

const handleAdd = () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '新增商品'
  isEditMode.value = false
  Object.assign(formData, createDefaultForm())
  dialogVisible.value = true
}

const handleEdit = (data) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  dialogTitle.value = '编辑商品'
  isEditMode.value = true
  Object.assign(formData, createDefaultForm(), {
    ...data,
    unit: data.unit || '个',
    imageUrl: data.imageUrl || ''
  })
  dialogVisible.value = true
}

const checkProductCode = async () => {
  if (!formData.productCode) return
  try {
    const response = await productApi.checkProductCode(formData.productCode, formData.id)
    if (response.success && response.exists) {
      ElMessage.warning('商品编码已存在')
    }
  } catch (error) {
    console.error('check product code failed', error)
  }
}

const checkBarcode = async () => {
  if (!formData.barcode) return
  try {
    const response = await productApi.checkProductCode(formData.barcode, formData.id)
    if (response.success && response.exists) {
      ElMessage.warning('条形码已存在')
    }
  } catch (error) {
    console.error('check barcode failed', error)
  }
}

const generateCode = () => {
  const timestamp = String(Date.now()).slice(-6)
  const random = Math.floor(Math.random() * 1000).toString().padStart(3, '0')
  formData.productCode = `P${timestamp}${random}`
}

const generateBarcode = () => {
  const timestamp = String(Date.now())
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
  formData.barcode = `69${timestamp.slice(-10)}${random}`
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleImageUpload = async (option) => {
  try {
    uploading.value = true
    const response = await productApi.uploadImage(option.file)
    if (response.success) {
      formData.imageUrl = response.data || response.imageUrl || response.url || ''
      ElMessage.success(response.message || '图片上传成功')
      option.onSuccess?.(response)
      return
    }
    throw new Error(response.message || '图片上传失败')
  } catch (error) {
    console.error('upload image failed', error)
    ElMessage.error(error.message || '图片上传失败')
    option.onError?.(error)
  } finally {
    uploading.value = false
  }
}

const handleRemoveImage = () => {
  formData.imageUrl = ''
}

const submitForm = async () => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    await productFormRef.value.validate()
    const payload = { ...formData }
    const response = isEditMode.value
      ? await productApi.updateProduct(payload)
      : await productApi.addProduct(payload)

    if (response.success) {
      ElMessage.success(response.message || '操作成功')
      dialogVisible.value = false
      fetchProductList()
      fetchProductStats()
      return
    }
    ElMessage.error(response.message || '操作失败')
  } catch (error) {
    console.error('submit product form failed', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

const handleEnable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  try {
    const response = await productApi.enableProduct(id)
    if (response.success) {
      ElMessage.success(response.message || '启用成功')
      fetchProductList()
      fetchProductStats()
      return
    }
    ElMessage.error(response.message || '启用失败')
  } catch (error) {
    console.error('enable product failed', error)
    ElMessage.error('启用失败，请稍后重试')
  }
}

const handleDisable = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm('确定要停用这个商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await productApi.disableProduct(id)
      if (response.success) {
        ElMessage.success(response.message || '停用成功')
        fetchProductList()
        fetchProductStats()
        return
      }
      ElMessage.error(response.message || '停用失败')
    } catch (error) {
      console.error('disable product failed', error)
      ElMessage.error('停用失败，请稍后重试')
    }
  }).catch(() => {})
}

const handleDelete = async (id) => {
  if (!canEdit) {
    ElMessage.warning('当前账号仅可查看')
    return
  }
  ElMessageBox.confirm('确定要删除这个商品吗？此操作不可撤销。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await productApi.deleteProduct(id)
      if (response.success) {
        ElMessage.success(response.message || '删除成功')
        fetchProductList()
        fetchProductStats()
        return
      }
      ElMessage.error(response.message || '删除失败')
    } catch (error) {
      console.error('delete product failed', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

const formatPrice = (price) => {
  if (price === null || price === undefined) return '0.00'
  return parseFloat(price).toFixed(2)
}

const getStockTagType = (row) => {
  const currentStock = row.currentStock || 0
  const minStock = row.minStock || 0
  if (currentStock <= 0) return 'danger'
  if (currentStock <= minStock) return 'warning'
  return 'success'
}

const buildImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) {
    return path
  }
  return `${API_BASE_URL}${path}`
}
</script>

<style scoped>
.goods-management {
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

.stat-card.active .stat-icon {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-card.inactive .stat-icon {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-card.today .stat-icon {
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

.image-upload-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.image-uploader {
  width: 180px;
}

.upload-placeholder,
.image-preview-box {
  width: 160px;
  height: 160px;
  border: 1px dashed var(--el-border-color);
  border-radius: 8px;
  overflow: hidden;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--el-text-color-secondary);
  cursor: pointer;
  background: var(--el-fill-color-lighter);
}

.upload-placeholder.uploading {
  cursor: progress;
}

.upload-placeholder.readonly {
  cursor: default;
}

.image-preview-box {
  position: relative;
}

.image-preview-box.readonly {
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.image-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.45);
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.image-preview-box:hover .image-mask {
  opacity: 1;
}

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
  }
}
</style>
