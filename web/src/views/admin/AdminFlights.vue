<template>
  <div class="admin-flights-container">
    <el-card class="admin-flights-card">
      <template #header>
        <div class="card-header">
          <span>航班管理</span>
          <el-button type="primary" @click="showAddFlightDialog">添加航班</el-button>
        </div>
      </template>
      
      <el-table 
        :data="flights" 
        style="width: 100%" 
        v-loading="loading"
        row-key="id"
      >
        <el-table-column prop="id" label="ID" width="80" />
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
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small"
              @click="editFlight(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="danger" 
              size="small"
              @click="deleteFlight(row)"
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
        :total="totalFlights"
      />
    </el-card>

    <!-- 添加/编辑航班对话框 -->
    <el-dialog 
      v-model="flightDialogVisible" 
      :title="editingFlight ? '编辑航班' : '添加航班'" 
      width="600px"
    >
      <el-form 
        :model="flightForm" 
        :rules="flightRules" 
        ref="flightFormRef"
        label-width="120px"
      >
        <el-form-item label="航班号" prop="flightNumber">
          <el-input v-model="flightForm.flightNumber" />
        </el-form-item>
        <el-form-item label="航空公司" prop="airline">
          <el-input v-model="flightForm.airline" />
        </el-form-item>
        <el-form-item label="出发城市" prop="departureCity">
          <el-input v-model="flightForm.departureCity" />
        </el-form-item>
        <el-form-item label="到达城市" prop="arrivalCity">
          <el-input v-model="flightForm.arrivalCity" />
        </el-form-item>
        <el-form-item label="出发时间" prop="departureTime">
          <el-date-picker
            v-model="flightForm.departureTime"
            type="datetime"
            placeholder="请选择出发时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="到达时间" prop="arrivalTime">
          <el-date-picker
            v-model="flightForm.arrivalTime"
            type="datetime"
            placeholder="请选择到达时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number 
            v-model="flightForm.price" 
            :min="0" 
            :step="100" 
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="可用座位" prop="seatsAvailable">
          <el-input-number 
            v-model="flightForm.seatsAvailable" 
            :min="0" 
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="flightDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveFlight" :loading="saving">保存</el-button>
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
const saving = ref(false)
const flightDialogVisible = ref(false)
const flights = ref([])
const totalFlights = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const editingFlight = ref(null)

// 航班表单
const flightForm = reactive({
  id: null,
  flightNumber: '',
  airline: '',
  departureCity: '',
  arrivalCity: '',
  departureTime: '',
  arrivalTime: '',
  price: 0,
  seatsAvailable: 0
})

const flightRules = {
  flightNumber: [
    { required: true, message: '请输入航班号', trigger: 'blur' }
  ],
  airline: [
    { required: true, message: '请输入航空公司', trigger: 'blur' }
  ],
  departureCity: [
    { required: true, message: '请输入出发城市', trigger: 'blur' }
  ],
  arrivalCity: [
    { required: true, message: '请输入到达城市', trigger: 'blur' }
  ],
  departureTime: [
    { required: true, message: '请选择出发时间', trigger: 'change' }
  ],
  arrivalTime: [
    { required: true, message: '请选择到达时间', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' }
  ],
  seatsAvailable: [
    { required: true, message: '请输入可用座位数', trigger: 'blur' }
  ]
}

const flightFormRef = ref()

// 获取航班列表
const fetchFlights = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/flights', {
      params: {
        page: currentPage.value - 1,
        size: pageSize.value,
        sortBy: 'id',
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

// 显示添加航班对话框
const showAddFlightDialog = () => {
  Object.assign(flightForm, {
    id: null,
    flightNumber: '',
    airline: '',
    departureCity: '',
    arrivalCity: '',
    departureTime: '',
    arrivalTime: '',
    price: 0,
    seatsAvailable: 0
  })
  editingFlight.value = false
  flightDialogVisible.value = true
}

// 编辑航班
const editFlight = (flight) => {
  Object.assign(flightForm, flight)
  editingFlight.value = true
  flightDialogVisible.value = true
}

// 保存航班
const saveFlight = async () => {
  if (!flightFormRef.value) return
  
  await flightFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        if (editingFlight.value) {
          // 更新航班
          await axios.put(`/api/flights/${flightForm.id}`, flightForm)
          ElMessage.success('航班更新成功！')
        } else {
          // 添加航班
          await axios.post('/api/flights', flightForm)
          ElMessage.success('航班添加成功！')
        }
        
        flightDialogVisible.value = false
        fetchFlights() // 刷新航班列表
      } catch (error) {
        ElMessage.error('保存航班失败：' + error.message)
      } finally {
        saving.value = false
      }
    }
  })
}

// 删除航班
const deleteFlight = async (flight) => {
  try {
    await ElMessageBox.confirm(
      `您确定要删除航班 ${flight.flightNumber} 吗？`,
      '确认删除',
      {
        confirmButtonText: '是',
        cancelButtonText: '否',
        type: 'warning',
      }
    )
    
    await axios.delete(`/api/flights/${flight.id}`)
    ElMessage.success('航班删除成功！')
    fetchFlights() // 刷新航班列表
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除航班失败：' + error.message)
    }
  }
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
  fetchFlights()
})
</script>

<style scoped>
.admin-flights-container {
  padding: 20px;
}

.admin-flights-card {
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