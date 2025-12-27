<template>
  <div class="orders-container">
    <el-card class="orders-card">
      <div slot="header" class="clearfix">
        <span>我的订单</span>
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
      </div>
      
      <el-table 
        :data="orders" 
        style="width: 100%" 
        v-loading="loading"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="id" label="订单编号" width="100" />
        <el-table-column prop="flight.flightNumber" label="航班号" width="150" />
        <el-table-column prop="flight.airline" label="航空公司" width="150" />
        <el-table-column prop="flight.departureCity" label="出发地" width="120" />
        <el-table-column prop="flight.arrivalCity" label="目的地" width="120" />
        <el-table-column prop="flight.departureTime" label="出发时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.flight.departureTime) }}
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="danger" 
              size="small"
              :disabled="row.orderStatus === 'CANCELLED' || row.orderStatus === 'CONFIRMED'"
              @click="cancelOrder(row)"
            >
              取消订单
            </el-button>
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
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="orderDetailsVisible" title="订单详情" width="600px">
      <div v-if="selectedOrder" class="order-details">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单编号">
            {{ selectedOrder.id }}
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const orderDetailsVisible = ref(false)
const orders = ref([])
const totalOrders = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedOrder = ref(null)

// 获取订单列表
const fetchOrders = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/orders', {
      params: {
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

// 取消订单
const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm(
      `您确定要取消订单 ${order.id} 吗？`,
      '确认取消',
      {
        confirmButtonText: '是',
        cancelButtonText: '否',
        type: 'warning',
      }
    )
    
    const response = await axios.delete(`/api/orders/${order.id}`)
    ElMessage.success('订单已成功取消！')
    fetchOrders() // 刷新订单列表
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消订单失败：' + error.message)
    }
  }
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
.orders-container {
  padding: 20px;
}

.orders-card {
  margin-bottom: 20px;
}

.clearfix {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  float: right;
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