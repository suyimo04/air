<template>
  <div class="flights-container">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="出发城市">
          <el-input v-model="searchForm.departureCity" placeholder="请输入出发城市" />
        </el-form-item>
        <el-form-item label="到达城市">
          <el-input v-model="searchForm.arrivalCity" placeholder="请输入到达城市" />
        </el-form-item>
        <el-form-item label="出发日期">
          <el-date-picker
            v-model="searchForm.departureTime"
            type="datetime"
            placeholder="请选择出发日期和时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchFlights" :loading="loading">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="flights-list">
      <div slot="header" class="clearfix">
        <span>可用航班</span>
        <el-pagination
          class="pagination"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[5, 10, 20]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalFlights"
        />
      </div>
      
      <el-table 
        :data="flights" 
        style="width: 100%" 
        v-loading="loading"
        :row-class-name="tableRowClassName"
      >
        <el-table-column prop="flightNumber" label="航班号" width="150" />
        <el-table-column prop="airline" label="航空公司" width="150" />
        <el-table-column prop="departureCity" label="出发地" width="120" />
        <el-table-column prop="arrivalCity" label="目的地" width="120" />
        <el-table-column prop="departureTime" label="出发时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.departureTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="arrivalTime" label="到达时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.arrivalTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="seatsAvailable" label="可用座位" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              :disabled="row.seatsAvailable <= 0"
              @click="bookFlight(row)"
            >
              立即预订
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预订对话框 -->
    <el-dialog v-model="bookingDialogVisible" title="预订航班" width="500px">
      <el-form :model="bookingForm" label-width="120px">
        <el-form-item label="航班号">
          <el-input v-model="bookingForm.flightNumber" disabled />
        </el-form-item>
        <el-form-item label="航空公司">
          <el-input v-model="bookingForm.airline" disabled />
        </el-form-item>
        <el-form-item label="出发城市">
          <el-input v-model="bookingForm.departureCity" disabled />
        </el-form-item>
        <el-form-item label="到达城市">
          <el-input v-model="bookingForm.arrivalCity" disabled />
        </el-form-item>
        <el-form-item label="座位号">
          <el-input v-model="bookingForm.seatNumber" placeholder="请输入座位号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="bookingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmBooking" :loading="bookingLoading">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 响应式数据
const loading = ref(false)
const bookingLoading = ref(false)
const bookingDialogVisible = ref(false)
const flights = ref([])
const totalFlights = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 搜索表单
const searchForm = reactive({
  departureCity: '',
  arrivalCity: '',
  departureTime: ''
})

// 预订表单
const bookingForm = reactive({
  id: null,
  flightNumber: '',
  airline: '',
  departureCity: '',
  arrivalCity: '',
  seatNumber: ''
})

// 获取航班列表
const fetchFlights = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/flights', {
      params: {
        departureCity: searchForm.departureCity || undefined,
        arrivalCity: searchForm.arrivalCity || undefined,
        departureTime: searchForm.departureTime || undefined,
        page: currentPage.value - 1,
        size: pageSize.value,
        sortBy: 'departureTime',
        sortDir: 'asc'
      }
    })
    
    flights.value = response.data.content
    totalFlights.value = response.data.totalItems
  } catch (error) {
    ElMessage.error('获取航班列表失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 搜索航班
const searchFlights = () => {
  currentPage.value = 1
  fetchFlights()
}

// 重置搜索
const resetSearch = () => {
  searchForm.departureCity = ''
  searchForm.arrivalCity = ''
  searchForm.departureTime = ''
  currentPage.value = 1
  fetchFlights()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchFlights()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchFlights()
}

// 预订航班
const bookFlight = (flight) => {
  Object.assign(bookingForm, {
    id: flight.id,
    flightNumber: flight.flightNumber,
    airline: flight.airline,
    departureCity: flight.departureCity,
    arrivalCity: flight.arrivalCity,
    seatNumber: ''
  })
  bookingDialogVisible.value = true
}

// 确认预订
const confirmBooking = async () => {
  if (!bookingForm.seatNumber) {
    ElMessage.warning('请输入座位号')
    return
  }
  
  bookingLoading.value = true
  try {
    await axios.post('/api/orders', {
      flightId: bookingForm.id,
      seatNumber: bookingForm.seatNumber
    })
    
    ElMessage.success('航班预订成功！')
    bookingDialogVisible.value = false
    fetchFlights() // 刷新航班列表
  } catch (error) {
    ElMessage.error('预订失败：' + error.message)
  } finally {
    bookingLoading.value = false
  }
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

// 表格行样式
const tableRowClassName = ({ row }) => {
  if (row.seatsAvailable <= 0) {
    return 'warning-row'
  }
  return ''
}

onMounted(() => {
  fetchFlights()
})
</script>

<style scoped>
.flights-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.flights-list {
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

:deep(.el-table .warning-row) {
  --el-table-tr-bg-color: var(--el-color-warning-light-9);
}
</style>