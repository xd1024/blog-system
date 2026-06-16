<template>
  <div class="user-info-container">
    <!-- 头像区域 -->
    <div class="avatar-wrapper">
      <el-avatar 
        :size="80" 
        :src="userAvatar" 
        class="user-avatar"
        @click="handleAvatarUpload"
      >
        {{ username ? username.charAt(0).toUpperCase() : 'U' }}
      </el-avatar>
      <el-button 
        type="text" 
        class="change-avatar-btn"
        @click="handleAvatarUpload"
      >
        更换头像
      </el-button>
    </div>
    
    <!-- 用户信息 -->
    <div class="user-info">
      <h3 class="username">{{ username || '未登录' }}</h3>
      <p class="user-desc">欢迎使用个人博客系统</p>
    </div>
    
    <!-- 头像上传弹窗 -->
    <el-dialog v-model="avatarDialogVisible" title="更换头像" width="400px">
      <el-upload
        class="avatar-uploader"
        action="http://localhost:80/api/upload/avatar"
        :show-file-list="false"
        :on-success="handleAvatarSuccess"
        :before-upload="beforeAvatarUpload"
      >
        <!-- 修复所有标签错误 + v-if/v-else 配对 -->
        <img v-if="userAvatar" :src="userAvatar" class="avatar-preview" />
        <i v-else class="el-icon-plus avatar-uploader-icon"></i>
      </el-upload>
      <template #footer>
        <el-button @click="avatarDialogVisible = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

// 初始化状态（加容错，避免undefined）
const userStore = useUserStore()
const username = ref(userStore.username || '游客')
const userAvatar = ref(localStorage.getItem('userAvatar') || '')
const avatarDialogVisible = ref(false)

// 监听用户名变化
watch(() => userStore.username, (newVal) => {
  username.value = newVal || '游客'
})

// 打开上传弹窗
const handleAvatarUpload = () => {
  avatarDialogVisible.value = true
}

// 头像上传成功（前端本地预览，无需后端）
const handleAvatarSuccess = (response, file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    userAvatar.value = e.target.result
    localStorage.setItem('userAvatar', userAvatar.value)
    ElMessage.success('头像上传成功！')
    avatarDialogVisible.value = false
  }
  reader.readAsDataURL(file.raw)
}

// 上传前校验
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片格式（jpg/png/gif）！')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB！')
    return false
  }
  return true
}
</script>

<style scoped>
.user-info-container {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
}

.avatar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 30px;
}

.user-avatar {
  cursor: pointer;
  border: 3px solid #f0f2f5;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
  border-color: #667eea;
}

.change-avatar-btn {
  margin-top: 10px;
  color: #667eea;
  font-size: 14px;
  padding: 0;
}

.change-avatar-btn:hover {
  color: #764ba2;
}

.user-info {
  flex: 1;
}

.username {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.user-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.avatar-uploader {
  text-align: center;
}

.avatar-preview {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  line-height: 150px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  cursor: pointer;
}
</style>