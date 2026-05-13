<template>
  <div class="devices-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>合规电器管理</span>
          <el-button type="primary" @click="showAddDevice = true">
            <el-icon><Plus /></el-icon>
            添加电器
          </el-button>
        </div>
      </template>
      
      <div class="device-list">
        <div v-for="device in myDevices" :key="device.id" class="device-item">
          <div class="device-info">
            <div class="device-name">{{ device.name }}</div>
            <div class="device-power">功率: {{ device.power }}W</div>
          </div>
          <div class="device-actions">
            <el-tag :type="getRiskType(device.risk)" size="small">
              {{ getRiskName(device.risk) }}
            </el-tag>
            <el-button type="danger" size="small" @click="deleteDevice(device.id)">
              删除
            </el-button>
          </div>
        </div>
        
        <div v-if="myDevices.length === 0" class="empty">
          <el-empty description="暂无登记电器" />
        </div>
      </div>
    </el-card>
    
    <!-- 添加电器对话框 -->
    <el-dialog v-model="showAddDevice" title="添加合规电器" width="500px">
      <el-form :model="deviceForm" label-width="100px">
        <el-form-item label="电器名称">
          <el-input v-model="deviceForm.name" placeholder="请输入电器名称" />
        </el-form-item>
        <el-form-item label="功率(W)">
          <el-input-number v-model="deviceForm.power" :min="1" :max="2000" />
        </el-form-item>
        <el-form-item label="电器类型">
          <el-select v-model="deviceForm.type">
            <el-option label="照明设备" value="light" />
            <el-option label="电脑设备" value="computer" />
            <el-option label="生活电器" value="daily" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDevice = false">取消</el-button>
        <el-button type="primary" @click="addDevice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const showAddDevice = ref(false)

const myDevices = ref([
  { id: 1, name: '笔记本电脑', power: 65, type: 'computer', risk: 'low' },
  { id: 2, name: '台灯', power: 20, type: 'light', risk: 'low' },
  { id: 3, name: '手机充电器', power: 10, type: 'daily', risk: 'low' }
])

const deviceForm = ref({
  name: '',
  power: 0,
  type: ''
})

const getRiskName = (risk) => {
  const risks = { low: '低风险', medium: '中风险', high: '高风险', critical: '高危' }
  return risks[risk] || '未知'
}

const getRiskType = (risk) => {
  const types = { low: 'success', medium: 'warning', high: 'danger', critical: 'danger' }
  return types[risk] || 'info'
}

const addDevice = () => {
  if (!deviceForm.value.name) {
    ElMessage.warning('请输入电器名称')
    return
  }
  
  myDevices.value.push({
    id: Date.now(),
    ...deviceForm.value,
    risk: 'low'
  })
  ElMessage.success('添加成功')
  showAddDevice.value = false
  deviceForm.value = { name: '', power: 0, type: '' }
}

const deleteDevice = (id) => {
  myDevices.value = myDevices.value.filter(d => d.id !== id)
  ElMessage.success('删除成功')
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.device-list {
  padding: 10px 0;
}

.device-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.device-info {
  flex: 1;
}

.device-name {
  font-weight: bold;
  margin-bottom: 5px;
}

.device-power {
  font-size: 12px;
  color: #909399;
}

.device-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.empty {
  padding: 40px 0;
}
</style>