<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="dashboard-row">
      <el-col :span="24">
        <el-card class="welcome-card">
          <h2>欢迎使用机票预订系统</h2>
          <p>您好，{{ authStore.user?.username }}！您的角色是 {{ authStore.user?.role === 'ADMIN' ? '管理员' : '普通用户' }}。</p>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="dashboard-row">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Tickets /></el-icon>
            </div>
            <div class="stat-text">
              <h3>可用航班</h3>
              <p>{{ flightCount }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-text">
              <h3>我的订单</h3>
              <p>{{ orderCount }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-text">
              <h3>用户资料</h3>
              <p>管理</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="dashboard-row">
      <el-col :span="16">
        <el-card class="recent-flights">
          <template #header>
            <div class="card-header">
              <span>最近航班</span>
              <el-button type="primary" @click="$router.push('/flights')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentFlights" style="width: 100%">
            <el-table-column prop="flightNumber" label="航班号" width="120" />
            <el-table-column prop="airline" label="航空公司" width="120" />
            <el-table-column prop="departureCity" label="出发地" width="120" />
            <el-table-column prop="arrivalCity" label="目的地" width="120" />
            <el-table-column prop="departureTime" label="出发时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.departureTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">
                ¥{{ row.price }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="quick-actions">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="action-buttons">
            <el-button type="primary" size="large" @click="$router.push('/flights')" class="action-btn">
              <el-icon><Search /></el-icon>
              搜索航班
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/orders')" class="action-btn">
              <el-icon><Document /></el-icon>
              我的订单
            </el-button>
            <el-button type="info" size="large" @click="$router.push('/profile')" class="action-btn">
              <el-icon><User /></el-icon>
              个人资料
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/store/auth'
import { Tickets, Document, User, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const authStore = useAuthStore()
const flightCount = ref(0)
const orderCount = ref(0)
const recentFlights = ref([])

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

// 获取统计数据
const fetchStats = async () => {
  try {
    // 获取航班数量
    const flightsResponse = await axios.get('/api/flights', {
      params: { page: 0, size: 1 }
    })
    flightCount.value = flightsResponse.data.totalItems

    // 获取订单数量
    const ordersResponse = await axios.get('/api/orders', {
      params: { page: 0, size: 1 }
    })
    orderCount.value = ordersResponse.data.totalItems

    // 获取最近航班
    const recentFlightsResponse = await axios.get('/api/flights', {
      params: { page: 0, size: 5, sortBy: 'departureTime', sortDir: 'asc' }
    })
    recentFlights.value = recentFlightsResponse.data.content
  } catch (error) {
    console.error('Error fetching dashboard stats:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.dashboard-row {
  margin-bottom: 20px;
}

.welcome-card {
  text-align: center;
  padding: 30px;
}

.welcome-card h2 {
  margin-bottom: 10px;
  color: #333;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 40px;
  color: #409eff;
  margin-right: 20px;
}

.stat-text h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #666;
}

.stat-text p {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.recent-flights {
  height: 400px;
}

.quick-actions {
  height: 400px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.action-btn {
  width: 100%;
  justify-content: flex-start;
  gap: 10px;
}
</style>