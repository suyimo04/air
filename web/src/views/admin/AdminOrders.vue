<template>
  <div class="admin-orders-container">
    <el-card class="admin-orders-card">
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
        </div>
      </template>
      
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="按用户名搜索" />
        </el-form-item>
        <el-form-item label="航班号">
          <el-input v-model="searchForm.flightNumber" placeholder="按航班号搜索" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchOrders">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table 
        :data="orders" 
        style="width: 100%" 
        v-loading="loading"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="id" label="订单编号" width="100" />
        <el-table-column prop="user.username" label="用户名" width="120" />
        <el-table-column prop="flight.flightNumber" label="航班号" width="150" />
        <el-table-column prop="flight.airline" label="航空公司" width="150" />
        <el-table-column prop="flight.departureCity" label="出发地" width="120" />
        <el-table-column prop="flight.arrivalCity" label="目的地" width="120" />
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="orderStatus" label="状态" width="120">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusType(row.orderStatus)"
              disable-transitions
            >
              {{ row.orderStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button 
              type="info" 
              size="small"
              @click="viewOrderDetails(row)"
            >
              详情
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
        :total="totalOrders"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="orderDetailsVisible" title="订单详情" width="600px">
      <div v-if="selectedOrder" class="order-details">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单编号">
            {{ selectedOrder.id }}
          </el-descriptions-item>
          <el-descriptions-item label="用户名">
            {{ selectedOrder.user.username }}
          </el-descriptions-item>
          <el-descriptions-item label="航班号">
            {{ selectedOrder.flight.flightNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="航空公司">
            {{ selectedOrder.flight.airline }}
          </el-descriptions-item>
          <el-descriptions-item label="出发城市">
            {{ selectedOrder.flight.departureCity }}
          </el-descriptions-item>
          <el-descriptions-item label="到达城市">
            {{ selectedOrder.flight.arrivalCity }}
          </el-descriptions-item>
          <el-descriptions-item label="出发时间">
            {{ formatDateTime(selectedOrder.flight.departureTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="到达时间">
            {{ formatDateTime(selectedOrder.flight.arrivalTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="价格">
            ¥{{ selectedOrder.flight.price }}
          </el-descriptions-item>
          <el-descriptions-item label="座位号">
            {{ selectedOrder.seatNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedOrder.orderStatus)">
              {{ selectedOrder.orderStatus }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(selectedOrder.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="orderDetailsVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const orderDetailsVisible = ref(false)
const orders = ref([])
const totalOrders = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedOrder = ref(null)

// 搜索表单
const searchForm = reactive({
  username: '',
  flightNumber: ''
})

// 获取订单列表
const fetchOrders = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/orders/admin', {
      params: {
        username: searchForm.username || undefined,
        flightNumber: searchForm.flightNumber || undefined,
        page: currentPage.value - 1,
        size: pageSize.value,
        sortBy: 'createdAt',
        sortDir: 'desc'
      }
    })
    
    orders.value = response.data.content
    totalOrders.value = response.data.totalItems
  } catch (error) {
    ElMessage.error('获取订单列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索订单
const searchOrders = () => {
  currentPage.value = 1
  fetchOrders()
}

// 重置搜索
const resetSearch = () => {
  searchForm.username = ''
  searchForm.flightNumber = ''
  currentPage.value = 1
  fetchOrders()
}

// 查看订单详情
const viewOrderDetails = (order) => {
  selectedOrder.value = order
  orderDetailsVisible.value = true
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchOrders()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchOrders()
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

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'PENDING':
      return 'warning'
    case 'CONFIRMED':
      return 'success'
    case 'CANCELLED':
      return 'danger'
    default:
      return 'info'
  }
}

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.orderStatus === 'CANCELLED') {
    return 'cancelled-row'
  }
  return ''
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.admin-orders-container {
  padding: 20px;
}

.admin-orders-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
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

.order-details {
  padding: 20px 0;
}

:deep(.el-table .cancelled-row) {
  --el-table-tr-bg-color: var(--el-color-danger-light-9);
}
</style>