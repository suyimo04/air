<template>
  <div class="admin-users-container">
    <el-card class="admin-users-card">
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>
      
      <el-table 
        :data="users" 
        style="width: 100%" 
        v-loading="loading"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="fullName" label="姓名" width="150" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag 
              :type="row.role === 'ADMIN' ? 'danger' : 'primary'"
              disable-transitions
            >
              {{ row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              :disabled="row.username === 'admin'"
              @click="changeUserRole(row)"
            >
              修改角色
            </el-button>
            <el-button 
              type="danger" 
              size="small"
              :disabled="row.username === 'admin'"
              @click="deleteUser(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        class="pagination"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[5, 10, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalUsers"
      />
    </el-card>

    <!-- 更改角色对话框 -->
    <el-dialog v-model="roleDialogVisible" title="修改用户角色" width="400px">
      <el-form :model="roleForm" label-width="120px">
        <el-form-item label="用户名">
          <el-input v-model="roleForm.username" disabled />
        </el-form-item>
        <el-form-item label="当前角色">
          <el-tag :type="roleForm.currentRole === 'ADMIN' ? 'danger' : 'primary'">
            {{ roleForm.currentRole }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新角色">
          <el-select v-model="roleForm.newRole" placeholder="选择新角色" style="width: 100%">
            <el-option label="用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="roleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmChangeRole" :loading="changingRole">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const changingRole = ref(false)
const roleDialogVisible = ref(false)
const users = ref([])
const totalUsers = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 角色表单
const roleForm = ref({
  id: null,
  username: '',
  currentRole: '',
  newRole: ''
})

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/admin/users', {
      params: {
        page: currentPage.value - 1,
        size: pageSize.value,
        sortBy: 'id',
        sortDir: 'asc'
      }
    })
    
    users.value = response.data.content
    totalUsers.value = response.data.totalItems
  } catch (error) {
    ElMessage.error('获取用户列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 更改用户角色
const changeUserRole = (user) => {
  Object.assign(roleForm.value, {
    id: user.id,
    username: user.username,
    currentRole: user.role,
    newRole: user.role === 'USER' ? 'ADMIN' : 'USER'
  })
  roleDialogVisible.value = true
}

// 确认更改角色
const confirmChangeRole = async () => {
  if (!roleForm.value.newRole) {
    ElMessage.warning('请选择一个角色')
    return
  }
  
  changingRole.value = true
  try {
    await axios.put(`/api/admin/users/${roleForm.value.id}`, {
      role: roleForm.value.newRole
    })
    
    ElMessage.success('用户角色更新成功！')
    roleDialogVisible.value = false
    fetchUsers() // 刷新用户列表
  } catch (error) {
    ElMessage.error('更新用户角色失败：' + error.message)
  } finally {
    changingRole.value = false
  }
}

// 删除用户
const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(
      `您确定要删除用户 ${user.username} 吗？`,
      '确认删除',
      {
        confirmButtonText: '是',
        cancelButtonText: '否',
        type: 'warning',
      }
    )
    
    await axios.delete(`/api/admin/users/${user.id}`)
    ElMessage.success('用户删除成功！')
    fetchUsers() // 刷新用户列表
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除用户失败：' + error.message)
    }
  }
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchUsers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchUsers()
}

// 格式化日期时间
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return ''
  const date = new Date(dateTimeStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.admin-users-container {
  padding: 20px;
}

.admin-users-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>