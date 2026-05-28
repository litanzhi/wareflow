<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="logo">
          <el-icon><OfficeBuilding /></el-icon>
          <span>仓库管理系统</span>
        </div>
        <h2>用户登录</h2>
      </div>

      <el-form
          ref="loginFormRef"
          :model="formData"
          :rules="formRules"
          class="login-form"
      >
        <el-form-item prop="username">
          <el-input
              v-model="formData.username"
              placeholder="请输入用户名"
              size="large"
              @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="formData.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              style="width: 100%;"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="login-footer">
          <p>仓库管理系统</p>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import { OfficeBuilding, User, Lock } from '@element-plus/icons-vue'
import { login, isLoggedIn } from '@/utils/auth'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)

const formData = reactive({
  username: '',
  password: ''
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ]
}

// ==================== 修改三：真实登录函数 ====================
const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
  } catch (error) {
    ElMessage.error('请正确填写表单')
    return
  }

  loading.value = true

  try {
    // 调用真实的登录API
    const result = await login(formData.username, formData.password)

    if (result.success) {
      ElMessage.success('登录成功')

      ElNotification({
        title: '欢迎回来',
        message: `欢迎 ${result.data.realName || result.data.username} 登录系统`,
        type: 'success',
        duration: 3000
      })

      // 跳转到控制台
      router.push('/dashboard')
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  } catch (error) {
    console.error('登录错误:', error)
    ElMessage.error(error.message || '网络错误，请检查连接')
  } finally {
    loading.value = false
  }
}

// ==================== 修改四：添加页面加载时的检查 ====================
onMounted(() => {
  // 检查是否已经登录
  if (isLoggedIn()) {
    ElMessage.info('您已登录，正在跳转...')
    router.push('/dashboard')
  }
})
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
  color: var(--el-color-primary);
}

.logo .el-icon {
  margin-right: 10px;
  font-size: 28px;
}

.login-header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--el-text-color-primary);
}

.login-form {
  margin-top: 20px;
}

.login-footer {
  text-align: center;
  margin-top: 20px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

/* ==================== 修改五：测试账号样式 ==================== */
.test-accounts {
  background-color: var(--el-color-info-light-9);
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 10px;
  text-align: left;
}

.test-accounts strong {
  color: var(--el-color-primary);
}

.hint {
  font-size: 12px;
  color: var(--el-color-danger);
  margin-top: 5px;
}
</style>