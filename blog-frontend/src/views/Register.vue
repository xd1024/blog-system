<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h2 class="register-title">创建新账号</h2>
        <p class="register-desc">填写以下信息注册您的账号</p>
      </div>
      <el-form 
        :model="registerForm" 
        :rules="rules" 
        ref="registerFormRef" 
        label-width="0"
        class="register-form"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="registerForm.username" 
            placeholder="请设置用户名"
            prefix-icon="User"
            class="register-input"
            size="large"
            @blur="checkUsername" 
          />
          <!-- 用户名校验提示 -->
          <div v-if="usernameCheckStatus !== ''" class="username-tip">
            <i v-if="usernameCheckStatus === 'success'" class="el-icon-success" style="color: green"></i>
            <span v-if="usernameCheckStatus === 'success'" style="color: green"> 用户名可用</span>
            
            <i v-if="usernameCheckStatus === 'error'" class="el-icon-error" style="color: red"></i>
            <span v-if="usernameCheckStatus === 'error'" style="color: red"> 用户名已存在，请更换</span>
          </div>
        </el-form-item>
        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请设置密码（至少6位）"
            prefix-icon="Lock"
            class="register-input"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item prop="checkPassword">
          <el-input 
            v-model="registerForm.checkPassword" 
            type="password" 
            placeholder="请确认密码"
            prefix-icon="Check"
            class="register-input"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item class="register-btn-group">
          <el-button 
            type="primary" 
            @click="handleRegister"
            class="register-btn"
            size="large"
            :loading="loading"
            :disabled="usernameCheckStatus === 'error'" 
          >
            注册
          </el-button>
          <el-button 
            @click="$router.push('/login')"
            class="back-btn"
            size="large"
          >
            返回登录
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
import axios from 'axios'

const registerFormRef = ref()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const usernameCheckStatus = ref('') // success=可用，error=已存在，''=未校验

// 注册表单
const registerForm = ref({
  username: '',
  password: '',
  checkPassword: ''
})

// 表单校验规则
const rules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, message: '用户名长度不能少于2位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  checkPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== registerForm.value.password) {
          callback(new Error('两次密码输入不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 新增：查询用户名是否已存在
const checkUsername = async () => {
  const username = registerForm.value.username.trim()
  if (!username) {
    usernameCheckStatus.value = ''
    return
  }
  try {
    const res = await axios.get('http://localhost:80/api/user/check-username', {
      params: { username }
    })
    if (res.data.code === 200) {
      if (res.data.data) {
        // 用户名已存在
        usernameCheckStatus.value = 'error'
      } else {
        // 用户名可用
        usernameCheckStatus.value = 'success'
      }
    } else {
      ElMessage.error(res.data.msg)
      usernameCheckStatus.value = ''
    }
  } catch (error) {
    ElMessage.error('查询用户名失败：' + (error.message || '网络异常'))
    usernameCheckStatus.value = ''
  }
}

// 注册方法（新增最终校验）
const handleRegister = async () => {
  try {
    await registerFormRef.value.validate()
    // 提交前再次校验用户名（防止绕过前端校验）
    await checkUsername()
    if (usernameCheckStatus.value === 'error') {
      ElMessage.error('用户名已存在，请更换')
      return
    }
    
    loading.value = true
    const res = await axios.post('http://localhost:80/api/user/register', registerForm.value)
    if (res.data.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* 原有样式保持不变 */
.register-container {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.register-card {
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

.register-card:hover {
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.2);
  transform: translateY(-2px);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.register-desc {
  font-size: 14px;
  color: #909399;
}

.register-form {
  width: 100%;
}

.register-input {
  margin-bottom: 10px;
  border-radius: 8px;
}

/* 新增：用户名校验提示样式 */
.username-tip {
  font-size: 12px;
  margin-top: 5px;
  margin-bottom: 10px;
  height: 20px;
  line-height: 20px;
}

.register-btn-group {
  margin-top: 10px;
  display: flex;
  gap: 12px;
}

.register-btn {
  flex: 1;
  border-radius: 8px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
  height: 48px;
  font-size: 16px;
  transition: all 0.3s ease;
}

.register-btn:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(240, 147, 251, 0.4);
}

.back-btn {
  flex: 1;
  border-radius: 8px;
  height: 48px;
  font-size: 16px;
  border: 1px solid #e5e7eb;
  color: #303133;
  transition: all 0.3s ease;
}

.back-btn:hover {
  border-color: #f5576c;
  color: #f5576c;
  transform: scale(1.02);
}
</style>