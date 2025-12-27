<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      
      <el-form 
        :model="profileForm" 
        :rules="profileRules" 
        ref="profileFormRef"
        label-width="120px"
        class="profile-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="profileForm.username" disabled />
        </el-form-item>
        
        <el-form-item label="姓名" prop="fullName">
          <el-input v-model="profileForm.fullName" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="profileForm.email" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
        
        <el-form-item label="角色">
          <el-tag type="info">{{ profileForm.role }}</el-tag>
        </el-form-item>
        
        <el-form-item label="密码">
          <el-input 
            v-model="profileForm.password" 
            type="password" 
            placeholder="不修改请留空"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="updateProfile" 
            :loading="loading"
          >
            更新信息
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useAuthStore } from '@/store/auth'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const authStore = useAuthStore()
const loading = ref(false)

// 个人资料表单
const profileForm = reactive({
  id: null,
  username: '',
  fullName: '',
  email: '',
  phone: '',
  role: '',
  password: ''
})

const profileRules = {
  fullName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' }
  ]
}

const profileFormRef = ref()

// 获取用户信息
const fetchUserProfile = async () => {
  try {
    const response = await axios.get('/api/users/me')
    const userData = response.data
    
    Object.assign(profileForm, {
      id: userData.id,
      username: userData.username,
      fullName: userData.fullName,
      email: userData.email,
      phone: userData.phone,
      role: userData.role
    })
  } catch (error) {
    ElMessage.error('获取用户信息失败：' + error.message)
  }
}

// 更新个人资料
const updateProfile = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const updateData = {
          fullName: profileForm.fullName,
          email: profileForm.email,
          phone: profileForm.phone
        }
        
        // 只有在输入了新密码时才发送密码更新
        if (profileForm.password) {
          updateData.password = profileForm.password
        }
        
        const response = await axios.put('/api/users/me', updateData)
        ElMessage.success('信息更新成功！')
        
        // 更新认证状态中的用户信息
        await authStore.updateProfile(response.data)
        
        // 重新获取用户信息
        await fetchUserProfile()
      } catch (error) {
        ElMessage.error('更新信息失败：' + error.message)
      } finally {
        loading.value = false
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  fetchUserProfile()
}

onMounted(() => {
  fetchUserProfile()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 600px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.profile-form {
  margin-top: 20px;
}
</style>