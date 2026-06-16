<template>
  <div class="add-blog-container">
    <el-page-header content="新增文章" @back="$router.push('/blogs')"></el-page-header>
    <el-form :model="blogForm" :rules="rules" ref="blogFormRef" label-width="80px" style="margin-top: 20px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="blogForm.title"></el-input>
      </el-form-item>
      <el-form-item label="内容" prop="content">
        <el-input v-model="blogForm.content" type="textarea" :rows="10"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
        <el-button @click="$router.push('/blogs')">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const blogFormRef = ref()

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

// 提交新增
const handleSubmit = async () => {
  try {
    await blogFormRef.value.validate()
    await axios.post('http://localhost:80/api/blog', blogForm.value)
    ElMessage.success('新增文章成功')
    router.push('/blogs')
  } catch (error) {
    ElMessage.error('新增文章失败')
  }
}
</script>

<style scoped>
.add-blog-container {
  padding: 20px;
}
</style>