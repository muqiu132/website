<template>
  <div class="page-container">
    <!-- 设备库管理 -->
    <el-card class="device-card">
      <template #header>
        <div class="card-header">
          <span>📱 设备库管理（被收缴电器）</span>
          <el-button type="primary" size="small" @click="showAddDeviceDialog = true">添加设备</el-button>
        </div>
      </template>
      <el-table 
        :data="deviceLibrary" 
        stripe 
        style="width: 100%"
        :row-style="{ height: '48px' }"
      >
        <el-table-column prop="name" label="设备名称" min-width="120" align="center" />
        <el-table-column prop="power" label="功率(W)" min-width="100" align="center" />
        <el-table-column prop="addedBy" label="添加宿舍" min-width="120" align="center" />
        <el-table-column label="添加时间" min-width="160" align="center">
  <template #default="{ row }">{{ formatDateTime(row.addTime) }}</template>
</el-table-column>
        <el-table-column label="操作" min-width="80" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="deleteDevice(row.id, row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 违规电器库管理 -->
    <el-card class="device-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>⚠️ 违规电器库管理</span>
          <el-button type="primary" size="small" @click="showAddViolationDialog = true">添加电器</el-button>
        </div>
      </template>
      <el-table 
        :data="violationDevices" 
        stripe 
        style="width: 100%"
        :row-style="{ height: '48px' }"
      >
        <el-table-column prop="name" label="电器名称" min-width="150" align="center" />
        <el-table-column prop="power" label="典型功率(W)" min-width="120" align="center" />
        <el-table-column prop="risk" label="风险等级" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.risk)" size="small">
              {{ getRiskName(row.risk) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="80" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="deleteViolationDevice(row.id,row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加设备对话框 -->
    <el-dialog v-model="showAddDeviceDialog" title="添加设备" width="500px">
      <el-form :model="newDevice">
        <el-form-item label="设备名称">
          <el-input v-model="newDevice.name" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="功率(W)">
          <el-input-number v-model="newDevice.power" :min="1" :max="3000" />
        </el-form-item>
        <el-form-item label="添加宿舍">
          <el-input v-model="newDevice.addedBy" placeholder="例如：A栋301" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDeviceDialog = false">取消</el-button>
        <el-button type="primary" @click="addDevice">确定添加</el-button>
      </template>
    </el-dialog>

    <!-- 添加违规电器对话框 -->
    <el-dialog v-model="showAddViolationDialog" title="添加违规电器" width="500px">
      <el-form :model="newViolationDevice">
        <el-form-item label="电器名称">
          <el-input v-model="newViolationDevice.name" placeholder="请输入电器名称" />
        </el-form-item>
        <el-form-item label="典型功率(W)">
          <el-input-number v-model="newViolationDevice.power" :min="1" :max="5000" />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="newViolationDevice.risk">
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
            <el-option label="高危" value="critical" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddViolationDialog = false">取消</el-button>
        <el-button type="primary" @click="addViolationDevice">确定添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { addLog } from '@/utils/log'

const deviceLibrary = ref([])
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
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}
const violationDevices = ref([])
const showAddDeviceDialog = ref(false)
const showAddViolationDialog = ref(false)

const newDevice = ref({ name: '', power: 0, addedBy: '' })
const newViolationDevice = ref({ name: '', power: 0, risk: 'medium' })

// 获取设备库
const fetchDevices = async () => {
  try {
    const res = await request.get('/device-library')
    if (res.code === 200) {
      deviceLibrary.value = res.data
      console.log('设备库数据:', deviceLibrary.value)
    }
  } catch (error) {
    console.error('获取设备库失败:', error)
  }
}

// 获取违规电器库
const fetchViolationDevices = async () => {
  try {
    const res = await request.get('/violation-device')
    if (res.code === 200) {
      violationDevices.value = res.data
      console.log('违规电器库数据:', violationDevices.value)
      console.log('数据长度:', violationDevices.value.length)
    }
  } catch (error) {
    console.error('获取违规电器库失败:', error)
  }
}

// 添加设备
const addDevice = async () => {
  if (!newDevice.value.name || !newDevice.value.addedBy) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  try {
    const res = await request.post('/device-library', newDevice.value)
    if (res.code === 200) {
      await addLog('添加设备', '设备库', `添加设备：${newDevice.value.name}，功率：${newDevice.value.power}W，添加宿舍：${newDevice.value.addedBy}`)
      ElMessage.success('添加成功')
      showAddDeviceDialog.value = false
      newDevice.value = { name: '', power: 0, addedBy: '' }
      await fetchDevices()
    }
  } catch (error) {
    console.error('添加失败:', error)
    ElMessage.error('添加失败')
  }
}

const deleteDevice = (id, row) => {
  ElMessageBox.confirm('确定删除该设备吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        const res = await request.delete(`/device-library/${id}`)
        if (res.code === 200) {
          await addLog('删除设备', '设备库', `删除设备：${row.name}（添加宿舍：${row.addedBy}）`)
          ElMessage.success('删除成功')
          await fetchDevices()
        } else {
          ElMessage.error(res.data.message || '删除失败')
        }
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {
      console.log('取消删除')
    })
}

// 添加违规电器
const addViolationDevice = async () => {
  if (!newViolationDevice.value.name) {
    ElMessage.warning('请填写电器名称')
    return
  }
  
  try {
    const res = await request.post('/violation-device', newViolationDevice.value)
    if (res.code === 200) {
      const riskName = getRiskName(newViolationDevice.value.risk)
      await addLog('添加电器', '违规电器库', `添加违规电器：${newViolationDevice.value.name}，功率：${newViolationDevice.value.power}W，风险等级：${riskName}`)
      ElMessage.success('添加成功')
      showAddViolationDialog.value = false
      newViolationDevice.value = { name: '', power: 0, risk: 'medium' }
      await fetchViolationDevices()
    }
  } catch (error) {
    console.error('添加失败:', error)
    ElMessage.error('添加失败')
  }
}

// 删除违规电器
const deleteViolationDevice = (id, row) => {
  ElMessageBox.confirm('确定删除该违规电器吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      await request.delete(`/violation-device/${id}`)
      await addLog('删除电器', '违规电器库', `删除违规电器：${row.name}`)
      ElMessage.success('删除成功')
      await fetchViolationDevices()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 辅助函数
const getRiskName = (risk) => {
  const risks = { medium: '中风险', high: '高风险', critical: '高危' }
  return risks[risk] || risk
}

const getRiskType = (risk) => {
  const types = { medium: 'warning', high: 'danger', critical: 'danger' }
  return types[risk] || 'info'
}

onMounted(() => {
  fetchDevices()
  fetchViolationDevices()
})
</script>

<style scoped>
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

:deep(.el-table__header) th,
:deep(.el-table__body) td {
  text-align: center;
}
</style>