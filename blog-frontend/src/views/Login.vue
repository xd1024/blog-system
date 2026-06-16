<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h2 class="login-title">博客系统登录</h2>
        <p class="login-desc">欢迎回来，请登录您的账号</p>
      </div>
      <el-form 
        :model="loginForm" 
        :rules="rules" 
        ref="loginFormRef" 
        label-width="0"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
            prefix-icon="User"
            class="login-input"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码"
            prefix-icon="Lock"
            class="login-input"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item class="login-btn-group">
          <el-button 
            type="primary" 
            @click="handleLogin"
            class="login-btn"
            size="large"
            :loading="loading"
          >
            登录
          </el-button>
          <el-button 
            @click="$router.push('/register')"
            class="register-btn"
            size="large"
          >
            注册账号
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'

const loginFormRef = ref()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false) // 登录加载状态

// 登录表单
const loginForm = ref({
  username: '',
  password: ''
})

// 表单校验规则
const rules = ref({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 登录方法
const handleLogin = async () => {
  try {
    loading.value = true
    await loginFormRef.value.validate()
    const res = await userStore.login(loginForm.value)
    ElMessage.success('登录成功')
    router.push('/blogs')
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 整体容器 */
.login-container {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

/* 登录卡片 */
.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  padding: 40px 30px;
  backdrop-filter: blur(4px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  transition: all 0.3s ease;
}

.login-card:hover {
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.2);
  transform: translateY(-2px);
}

/* 登录头部 */
.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.login-desc {
  font-size: 14px;
  color: #909399;
}

/* 表单样式 */
.login-form {
  width: 100%;
}

.login-input {
  margin-bottom: 20px;
  border-radius: 8px;
}

/* 按钮组 */
.login-btn-group {
  margin-top: 10px;
  display: flex;
  gap: 12px;
}

.login-btn {
  flex: 1;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  height: 48px;
  font-size: 16px;
  transition: all 0.3s ease;
}

.login-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.register-btn {
  flex: 1;
  border-radius: 8px;
  height: 48px;
  font-size: 16px;
  border: 1px solid #e5e7eb;
  color: #303133;
  transition: all 0.3s ease;
}

.register-btn:hover {
  border-color: #667eea;
  color: #667eea;
  transform: scale(1.02);
}
</style>