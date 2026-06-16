<template>
  <div class="edit-blog-container">
    <el-page-header content="编辑文章" @back="$router.push('/blogs')"></el-page-header>
    <el-form :model="blogForm" :rules="rules" ref="blogFormRef" label-width="80px" style="margin-top: 20px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="blogForm.title"></el-input>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <el-input v-model="blogForm.content" type="textarea" :rows="10"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleUpdate">更新</el-button>
        <el-button @click="$router.push('/blogs')">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const blogFormRef = ref()
const blogId = route.params.id

// 文章表单
const blogForm = ref({
  title: '',
  content: ''
})

// 校验规则
const rules = ref({
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入文章内容', trigger: 'blur' }]
})

// 获取文章详情
const getBlogDetail = async () => {
  try {
    const res = await axios.get(`http://localhost:80/api/blog/${blogId}`)
    blogForm.value = res.data
  } catch (error) {
    ElMessage.error('获取文章详情失败')
  }
}

// 提交更新
const handleUpdate = async () => {
  try {
    await blogFormRef.value.validate()
    await axios.put(`http://localhost:80/api/blog/${blogId}`, blogForm.value)
    ElMessage.success('更新文章成功')
    router.push('/blogs')
  } catch (error) {
    ElMessage.error('更新文章失败')
  }
}

// 页面加载时获取详情
onMounted(() => {
  getBlogDetail()
})
</script>

<style scoped>
.edit-blog-container {
  padding: 20px;
}
</style>