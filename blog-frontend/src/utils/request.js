import axios from 'axios'

// 创建 axios 实例，统一配置后端地址
const request = axios.create({
  baseURL: 'http://localhost:80/api',  // 后端接口前缀
  timeout: 5000  // 请求超时时间
})

export default request