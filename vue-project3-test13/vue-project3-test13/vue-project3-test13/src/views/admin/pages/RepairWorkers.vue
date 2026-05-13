<template>
  <div class="page-container">
    <!-- 维修人员管理 -->
    <el-card class="worker-card">
      <template #header>
        <div class="card-header">
          <span>👨‍🔧 维修人员管理</span>
          <el-button type="primary" size="small" @click="addWorker">添加维修人员</el-button>
        </div>
      </template>
      <div class="worker-table-container">
        <el-table 
          :data="enhancedRepairWorkers" 
          stripe 
          style="width: 100%"
          height="160px"
        >
          <el-table-column prop="name" label="姓名" min-width="80" align="center" />
          <el-table-column prop="phone" label="联系电话" min-width="110" align="center" />
          <el-table-column prop="specialty" label="专长" min-width="80" align="center" />
          <el-table-column prop="status" label="状态" min-width="70" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === '空闲' ? 'success' : row.status === '忙碌' ? 'danger' : 'info'" size="small">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="currentTask" label="当前任务" min-width="100" align="center">
            <template #default="{ row }">{{ row.currentTask || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" min-width="150" align="center">
            <template #default="{ row }">
              <el-button size="small" @click="setWorkerStatus(row.id, '空闲')" :disabled="row.status === '空闲'">空闲</el-button>
              <el-button size="small" type="warning" @click="setWorkerStatus(row.id, '忙碌')" :disabled="row.status === '忙碌'">忙碌</el-button>
              <el-button size="small" type="info" @click="setWorkerStatus(row.id, '休息')" :disabled="row.status === '休息'">休息</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="worker-stats">
        <div class="stat-item">
          <span class="stat-label">空闲</span>
          <span class="stat-value">{{ idleCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">忙碌</span>
          <span class="stat-value">{{ busyCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">休息</span>
          <span class="stat-value">{{ restCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">总计</span>
          <span class="stat-value">{{ repairWorkers.length }}</span>
        </div>
      </div>
    </el-card>

    <!-- 报修工单管理 -->
    <el-card class="repair-card" style="margin-top: 20px" v-if="store.repairs && Array.isArray(store.repairs)">
      <template #header>
        <div class="card-header">
          <span>📋 报修工单管理</span>
          <el-badge :value="pendingRepairs" :hidden="pendingRepairs === 0">
            <el-tag type="danger" size="small">待处理: {{ pendingRepairs }}</el-tag>
          </el-badge>
        </div>
      </template>
      <el-tabs v-model="repairTab">
        <!-- 待处理 -->
        <el-tab-pane label="待处理" name="pending">
          <div class="repair-table-container">
            <el-table 
              :data="pendingRepairList" 
              stripe 
              style="width: 100%"
              :row-style="{ height: '60px' }"
              
            >
              <el-table-column label="提交时间" min-width="140" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
              <el-table-column prop="dormitory" label="宿舍" min-width="90" align="center" />
              <el-table-column prop="type" label="故障类型" min-width="90" align="center">
                <template #default="{ row }">{{ getRepairTypeName(row.type) }}</template>
              </el-table-column>
              <el-table-column label="维修人员" min-width="90" align="center">
                <template #default="{ row }">{{ row.worker || '-' }}</template>
              </el-table-column>
              <el-table-column label="图片" min-width="100" align="center">
  <template #default="{ row }">
    <template v-if="row.images">
      <!-- 解析图片数据 -->
      <template v-if="getImageCount(row.images) > 0">
        <span style="color: #67C23A;">
          📷 {{ getImageCount(row.images) }}张
        </span>
      </template>
      <span v-else style="color: #909399;">-</span>
    </template>
    <span v-else style="color: #909399;">-</span>
  </template>
</el-table-column>
              <el-table-column label="操作" min-width="80" align="center">
                <template #default="{ row }">
                  <el-button size="small" type="primary" @click="showAssignDialog(row)">派单</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 处理中 -->
        <el-tab-pane label="处理中" name="processing">
          <div class="repair-table-container">
            <el-table 
              :data="processingRepairList" 
              stripe 
              style="width: 100%"
              :row-style="{ height: '60px' }"
              
            >
              <el-table-column label="提交时间" min-width="140" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
              <el-table-column prop="dormitory" label="宿舍" min-width="90" align="center" />
              <el-table-column prop="type" label="故障类型" min-width="100" align="center">
                <template #default="{ row }">{{ getRepairTypeName(row.type) }}</template>
              </el-table-column>
              <el-table-column prop="worker" label="维修人员" min-width="90" align="center" />
             <el-table-column label="图片" min-width="100" align="center">
  <template #default="{ row }">
    <template v-if="row.images">
      <!-- 解析图片数据 -->
      <template v-if="getImageCount(row.images) > 0">
        <span style="color: #67C23A;">
          📷 {{ getImageCount(row.images) }}张
        </span>
      </template>
      <span v-else style="color: #909399;">-</span>
    </template>
    <span v-else style="color: #909399;">-</span>
  </template>
</el-table-column>
              <el-table-column label="操作" min-width="80" align="center">
                <template #default="{ row }">
                  <el-button size="small" type="success" @click="completeRepair(row)">完成</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 已完成 -->
        <el-tab-pane label="已完成" name="completed">
          <div class="repair-table-container">
            <el-table 
              :data="completedRepairList" 
              stripe 
              style="width: 100%"
              :row-style="{ height: '60px' }"
              
            >
              <el-table-column label="提交时间" min-width="150" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
              <el-table-column prop="dormitory" label="宿舍" min-width="100" align="center" />
              <el-table-column prop="type" label="故障类型" min-width="100" align="center">
                <template #default="{ row }">{{ getRepairTypeName(row.type) }}</template>
              </el-table-column>
              <el-table-column prop="worker" label="维修人员" min-width="100" align="center" />
             <el-table-column prop="completeTime" label="完成时间" min-width="150" align="center">
  <template #default="{ row }">{{ formatDateTime(row.completeTime) }}</template>
</el-table-column>
             <el-table-column label="图片" min-width="100" align="center">
  <template #default="{ row }">
    <template v-if="row.images">
      <!-- 解析图片数据 -->
      <template v-if="getImageCount(row.images) > 0">
        <span style="color: #67C23A;">
          📷 {{ getImageCount(row.images) }}张
        </span>
      </template>
      <span v-else style="color: #909399;">-</span>
    </template>
    <span v-else style="color: #909399;">-</span>
  </template>
</el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 派单对话框 -->
    <el-dialog v-model="showAssignDialogVisible" title="派单" width="500px">
      <el-form :model="assignForm">
        <el-form-item label="报修宿舍"><span>{{ currentRepair?.dormitory }}</span></el-form-item>
        <el-form-item label="故障描述"><span>{{ currentRepair?.description }}</span></el-form-item>
      
<el-form-item label="上传图片" v-if="currentRepair?.images">
  <div class="dialog-images">
    <template v-if="getImageCount(currentRepair.images) > 0">
      <img 
        :src="getImageUrl(currentRepair.images)"
        class="dialog-thumb"
        @error="handleImageError"
      />
      <span v-if="getImageCount(currentRepair.images) > 1" class="more-images">
        等{{ getImageCount(currentRepair.images) }}张
      </span>
    </template>
    <span v-else>无图片</span>
  </div>
</el-form-item>
        <el-form-item label="选择维修人员">
          <el-select v-model="assignForm.workerId" placeholder="请选择空闲维修人员">
            <el-option v-for="worker in availableWorkers" :key="worker.id" :label="`${worker.name} (${worker.specialty})`" :value="worker.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预计到达时间">
          <el-date-picker v-model="assignForm.scheduledTime" type="datetime" placeholder="选择预计到达时间" format="YYYY-MM-DD HH:mm" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAssignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssign" :loading="assignLoading">确认派单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory.js'
import { addLog } from '@/utils/log'

// 格式化时间（加 8 小时转北京时间）
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  date.setHours(date.getHours() + 8)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const store = useDormitoryStore()
const repairs = computed(() => store.repairs)
const repairWorkers = computed(() => store.repairWorkers)
// 增强的维修人员列表（带当前任务）
const enhancedRepairWorkers = computed(() => {
  return repairWorkers.value.map(worker => {
    if (worker.status === '忙碌') {
      const activeRepair = store.repairs?.find(r => 
        r.worker === worker.name && (r.status === 'assigned' || r.status === 'processing')
      )
      return {
        ...worker,
        currentTask: activeRepair ? activeRepair.dormitoryNo : worker.currentTask
      }
    }
    return worker
  })
})
const repairTab = ref('pending')
const showAssignDialogVisible = ref(false)
const currentRepair = ref(null)
const assignForm = ref({ workerId: null, scheduledTime: null })
const assignLoading = ref(false)

// 获取图片URL（兼容多种格式）
const getImageUrl = (imagesData) => {
  if (!imagesData) return ''
  
  // 如果是字符串，尝试解析为 JSON
  let images = imagesData
  if (typeof imagesData === 'string') {
    try {
      images = JSON.parse(imagesData)
    } catch (e) {
      // 如果解析失败，当作普通字符串处理
      return imagesData
    }
  }
  
  // 如果是数组，取第一个元素
  if (Array.isArray(images) && images.length > 0) {
    const img = images[0]
    if (typeof img === 'string') return img
    if (img.url) return img.url
  }
  
  return ''
}

// 获取图片数量
const getImageCount = (imagesData) => {
  if (!imagesData) return 0
  
  try {
    // 如果是字符串，尝试解析为 JSON
    let images = imagesData
    if (typeof imagesData === 'string') {
      images = JSON.parse(imagesData)
    }
    // 如果是数组，返回长度
    if (Array.isArray(images)) {
      return images.length
    }
  } catch (e) {
    // 解析失败，返回 0
    return 0
  }
  return 0
}
// 图片加载失败时显示占位符
const handleImageError = (e) => {
  e.target.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"%3E%3Crect width="100" height="100" fill="%23f0f0f0"/%3E%3Ctext x="50" y="55" text-anchor="middle" fill="%23999"%3E❌%3C/text%3E%3C/svg%3E'
}

// 预览图片（新窗口打开第一张）
const previewImages = (images) => {
  if (images && images.length > 0) {
    const img = images[0];
    const url = typeof img === 'string' ? img : img?.url;
    if (url) {
      window.open(url, '_blank');
    } else {
      ElMessage.warning('无法预览图片');
    }
  }
}
// 计算属性
const pendingRepairs = computed(() => {
  if (!store.repairs || !Array.isArray(store.repairs)) return 0
  return store.repairs.filter(r => r.status === 'pending').length
})

// 报修列表（添加 dormitory 字段）
const pendingRepairList = computed(() => {
  if (!store.repairs || !Array.isArray(store.repairs)) return []
  return store.repairs.filter(r => r.status === 'pending').map(r => ({
    ...r,
    dormitory: r.dormitoryNo
  }))
})

const processingRepairList = computed(() => {
  if (!store.repairs || !Array.isArray(store.repairs)) return []
  return store.repairs.filter(r => r.status === 'assigned').map(r => ({
    ...r,
    dormitory: r.dormitoryNo
  }))
})

const completedRepairList = computed(() => {
  if (!store.repairs || !Array.isArray(store.repairs)) return []
  return store.repairs.filter(r => r.status === 'completed').map(r => ({
    ...r,
    dormitory: r.dormitoryNo
  }))
})
const availableWorkers = computed(() => store.repairWorkers?.filter(w => w.status === '空闲') || [])

const idleCount = computed(() => store.repairWorkers?.filter(w => w.status === '空闲').length || 0)
const busyCount = computed(() => store.repairWorkers?.filter(w => w.status === '忙碌').length || 0)
const restCount = computed(() => store.repairWorkers?.filter(w => w.status === '休息').length || 0)

// 方法
const getRepairTypeName = (type) => {
  const types = { circuit: '电路故障', meter: '电表故障', socket: '插座损坏', light: '照明故障', other: '其他' }
  return types[type] || type
}

const showAssignDialog = (repair) => {
  currentRepair.value = repair
  assignForm.value = { workerId: null, scheduledTime: null }
  showAssignDialogVisible.value = true
}

const setWorkerStatus = async (workerId, status) => {
  const worker = store.repairWorkers.find(w => w.id === workerId)
  if (worker) {
    // 记录日志
    await addLog('修改状态', '维修人员管理', `修改维修人员 ${worker.name} 的状态为：${status}`)
    
    store.setWorkerStatus(workerId, status)
  }
}

const addWorker = async () => {
  try {
    const { value: name } = await ElMessageBox.prompt('请输入维修人员姓名', '添加维修人员')
    if (!name) return
    
    const { value: phone } = await ElMessageBox.prompt('请输入手机号', '添加维修人员')
    if (!phone) return
    
    const { value: specialty } = await ElMessageBox.prompt('请输入专长', '添加维修人员')
    if (!specialty) return
    
    const newId = Date.now()
    store.repairWorkers.push({ id: newId, name, phone, status: '空闲', specialty, currentTask: null })
    
    // 记录日志
    await addLog('添加维修人员', '维修人员管理', `添加维修人员：${name}，专长：${specialty}，电话：${phone}`)
    
    ElMessage.success(`已添加维修人员：${name}`)
  } catch (error) {
    // 用户取消操作
    console.log('用户取消添加')
  }
}

const ensureRepairs = () => {
  console.log('报修数据:', store.repairs)
}
// 派单 - 调用真实 API
const confirmAssign = async () => {
  if (!assignForm.value.workerId) { 
    ElMessage.warning('请选择维修人员')
    return
  }
  if (!assignForm.value.scheduledTime) {
    ElMessage.warning('请选择预计到达时间')
    return
  }
  
  assignLoading.value = true
  
  const worker = availableWorkers.value.find(w => w.id === assignForm.value.workerId)
  
  // 1. 调用派单接口
  const success = await store.assignRepairApi(currentRepair.value.id, {
    worker: worker.name,
    workerPhone: worker.phone,
    scheduledTime: new Date(assignForm.value.scheduledTime).toLocaleString()
  })
  
  if (success) {
     await addLog('派单维修', '报修工单', `派单给 ${worker.name} 处理 ${currentRepair.value.dormitory} 的${getRepairTypeName(currentRepair.value.type)}故障`)
    // 2. 更新维修人员状态为"忙碌"
    await store.setWorkerStatus(worker.id, '忙碌')
    
    ElMessage.success(`已派单给 ${worker.name}`)
    showAssignDialogVisible.value = false
    
    // 3. 刷新数据
    await store.loadRepairs()
    await store.loadWorkers()
  } else {
    ElMessage.error('派单失败')
  }
  assignLoading.value = false
}

// 完成报修 - 调用真实 API
const completeRepair = async (repair) => {
  // 找到对应的维修人员
  const worker = store.repairWorkers.find(w => w.name === repair.worker)
  
  const success = await store.completeRepairApi(repair.id, {
    result: '维修完成'
  })
  
  if (success) {
    await addLog('完成报修', '报修工单', `完成 ${repair.dormitory} 的报修，维修人员：${repair.worker}`)
    // 如果找到了维修人员，把状态改回"空闲"
    if (worker) {
      await store.setWorkerStatus(worker.id, '空闲')
    }
    ElMessage.success('报修已完成')
    await store.loadRepairs()
    await store.loadWorkers()
  } else {
    ElMessage.error('操作失败')
  }
}

onMounted(async () => {
   await store.loadRepairs()
  await store.loadWorkers()
  console.log('报修数据:', store.repairs)
  console.log('维修人员数据:', store.repairWorkers)
// 添加这些打印
  if (store.repairs && store.repairs.length > 0) {
    const firstRepair = store.repairs[0]
    console.log('=== 图片数据调试 ===')
    console.log('images 值:', firstRepair.images)
    console.log('images 类型:', typeof firstRepair.images)
    console.log('是数组吗:', Array.isArray(firstRepair.images))
    if (typeof firstRepair.images === 'string') {
      console.log('字符串长度:', firstRepair.images.length)
      console.log('前100个字符:', firstRepair.images.substring(0, 100))
    }
    if (Array.isArray(firstRepair.images)) {
      console.log('数组长度:', firstRepair.images.length)
    }
  }
  ensureRepairs()

})

</script>

<style scoped>
.page-container {
  padding: 0;
  min-height: 800px;
  height: auto;
  overflow: visible;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.worker-card {
  flex-shrink: 0;
  margin-bottom: 20px;
}

/* 第二个卡片 - 占满剩余空间 */
.repair-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}
/* 让 el-card 内部也可以滚动 */
.repair-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding: 20px;
}

/* 让 tabs 容器占满 */
.repair-card :deep(.el-tabs) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.repair-card :deep(.el-tabs__content) {
  flex: 1;
  overflow: hidden;
}

/* 表格容器 */
.worker-table-container,
.repair-table-container {
  flex: 1;
  overflow: auto;
  min-height: 0;
}

/* 表格固定高度，表头自动固定 */
:deep(.el-table) {
  overflow: auto;
}

/* 表头固定 - 滚动时表头始终显示 */
:deep(.el-table__header-wrapper) {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
}

/* 表格列居中对齐 */
:deep(.el-table__header) th,
:deep(.el-table__body) td {
  text-align: center;
}

/* 维修人员统计卡片 */
.worker-stats {
  display: flex;
  justify-content: space-around;
  padding: 12px 0 4px;
  border-top: 1px solid #f0f2f5;
  margin-top: 12px;
}

.stat-item {
  text-align: center;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 12px;
  min-width: 70px;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
  display: block;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
}

.repair-images {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.more-images {
  font-size: 10px;
  color: #909399;
}

.dialog-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.repair-thumb {
  width: 32px;
  height: 32px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
}

.dialog-thumb {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 8px;
}

/* 自定义滚动条 */
:deep(.el-table__body-wrapper)::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 10px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>
