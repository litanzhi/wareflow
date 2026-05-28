<template>
  <div class="base-data">
    <div class="page-header">
      <h2>{{ pageTitle }}</h2>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>基础资料</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="placeholder-content">
      <el-icon><Notebook /></el-icon>
      <h3>{{ pageTitle }} 管理</h3>
      <p>此功能正在开发中，敬请期待...</p>
      <el-button type="primary" @click="goBack">返回上一页</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Notebook } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// 根据路由计算页面标题
const pageTitle = computed(() => {
  return route.meta?.title || '基础资料'
})

const goBack = () => {
  router.push('/dashboard')
}
</script>

<style scoped>
.base-data {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 10px;
}

.placeholder-content {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.placeholder-content .el-icon {
  font-size: 80px;
  color: var(--el-color-info-light-5);
  margin-bottom: 20px;
}

.placeholder-content h3 {
  font-size: 20px;
  margin-bottom: 10px;
  color: var(--el-text-color-primary);
}

.placeholder-content p {
  font-size: 16px;
  color: var(--el-text-color-secondary);
  margin-bottom: 30px;
}
</style>