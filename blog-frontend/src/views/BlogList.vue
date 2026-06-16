<template>
  <div class="blog-list-container">
    <!-- 顶部导航栏 -->
    <div class="blog-header">
      <div class="header-left">
        <h1 class="blog-title">✍️ 我的个人博客</h1>
      </div>
      <div class="header-right">
        <el-button 
          type="primary" 
          @click="$router.push('/add-blog')"
          icon="Plus"
          size="default"
        >
          新增文章
        </el-button>
        <el-button 
          type="danger" 
          @click="handleLogout"
          icon="Logout"
          size="default"
          style="margin-left: 10px"
          :loading="logoutLoading"
        >
          退出登录
        </el-button>
      </div>
    </div>

    <!-- 用户信息区域 -->
    <UserInfo />

    <!-- 搜索 + 列表区域 -->
    <div class="blog-content">
      <!-- 搜索框 -->
      <el-input 
        v-model="searchKeyword" 
        placeholder="请输入文章标题搜索" 
        style="width: 400px; margin-bottom: 20px"
        @keyup.enter="getBlogList"
        size="large"
        prefix-icon="Search"
      >
        <template #append>
          <el-button @click="getBlogList" type="primary">搜索</el-button>
        </template>
      </el-input>

      <!-- 文章列表（所有标签正确闭合） -->
      <el-table 
        :data="blogList" 
        border 
        style="width: 100%"
        stripe
        hover
        empty-text="暂无文章数据，点击「新增文章」创建你的第一篇博客吧～"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="标题" min-width="300" align="center" />
        <el-table-column prop="content" label="内容" min-width="500" show-overflow-tooltip align="center" />
        <el-table-column prop="createTime" label="创建时间" width="200" align="center" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small" 
              @click="goToEdit(scope.row.id)"
              icon="Edit"
            >
              编辑
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="deleteBlog(scope.row.id)"
              icon="Delete"
              style="margin-left: 8px"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import axios from 'axios'
import UserInfo from '../components/UserInfo.vue'

// 初始化变量（加容错）
const router = useRouter()
const userStore = useUserStore()
const blogList = ref([])
const searchKeyword = ref('')
const logoutLoading = ref(false)

// 获取文章列表
const getBlogList = async () => {
  try {
    const res = await axios.get('http://localhost:80/api/blog', {
      params: { title: searchKeyword.value }
    })
    // 后端返回的 data 字段才是文章列表
    if (res.data.code === 200) {
      blogList.value = res.data.data;
      ElMessage.success(res.data.msg);
      if (res.data.data.length === 0 && searchKeyword.value) {
        ElMessage.warning(`未找到包含「${searchKeyword.value}」的文章`);
      }
    } else {
      ElMessage.error(res.data.msg);
    }
  } catch (error) {
    ElMessage.error('获取文章列表失败：' + (error.message || '网络异常'));
  }
}

// 编辑文章
const goToEdit = (id) => {
  router.push(`/edit-blog/${id}`)
}

// 删除文章
const deleteBlog = async (id) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这篇文章吗？',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }
    )
    const res = await axios.delete(`http://localhost:80/api/blog/${id}`);
    if (res.data && res.data.code === 200) {
      ElMessage.success(res.data.msg)
      getBlogList()
    } else {
      ElMessage.error(res.data?.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + (error.message || '操作异常'))
    }
  }
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？退出后将返回登录页面',
      '退出确认',
      {
        confirmButtonText: '确定退出',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }
    )
    logoutLoading.value = true
    userStore.logout()
    localStorage.removeItem('userAvatar')
    ElMessage.success('退出登录成功！欢迎再次使用')
    router.push('/login')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退出失败：' + (error.message || '操作异常'))
    }
  } finally {
    logoutLoading.value = false
  }
}

// 页面加载
onMounted(() => {
  getBlogList()
})
</script>

<style scoped>
.blog-list-container {
  padding: 30px;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.blog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  margin-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.header-left .blog-title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.blog-content {
  background-color: #fff;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

:deep(.el-table) {
  --el-table-header-text-color: #303133;
  --el-table-row-hover-bg-color: #f0f8ff;
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table th) {
  background-color: #eef2f7;
  font-weight: 600;
}

:deep(.el-button) {
  border-radius: 6px;
  transition: all 0.2s ease;
}

:deep(.el-button:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

:deep(.el-input) {
  --el-input-border-radius: 6px;
}
</style>