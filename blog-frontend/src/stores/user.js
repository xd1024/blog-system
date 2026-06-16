import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from 'axios'

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:80/api',
  timeout: 5000
})

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const username = ref('')

  // 登录方法
  const login = async (userForm) => {
    const res = await request.post('/user/login', userForm)
    token.value = res.data.token
    username.value = res.data.username
    localStorage.setItem('token', token.value)
    return res.data
  }

  // 注册方法
  const register = async (userForm) => {
    const res = await request.post('/user/register', userForm)
    return res.data
  }

  // 退出登录
  const logout = () => {
    // 1. 清空本地状态
    token.value = ''
    username.value = ''
    // 2. 清除本地缓存（避免刷新后恢复登录状态）
    localStorage.removeItem('token')
    // 3. 清空axios请求头中的token（可选，防止后续请求带无效token）
    request.defaults.headers.common['Authorization'] = ''
  }

  return { token, username, login, register, logout }
})

// 请求拦截器：添加token
request.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})