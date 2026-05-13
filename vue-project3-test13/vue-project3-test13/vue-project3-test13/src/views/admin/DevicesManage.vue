<template>
  <div class="devices-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>违规电器库管理</span>
          <el-button type="primary" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            添加电器
          </el-button>
        </div>
      </template>
      
      <el-table :data="store.devices" stripe>
        <el-table-column prop="name" label="电器名称" width="150" />
        <el-table-column prop="power" label="典型功率(W)" width="120" sortable />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            {{ getTypeName(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="risk" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.risk)">
              {{ getRiskName(row.risk) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="editDevice(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteDevice(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="showAddDialog" :title="dialogTitle" width="500px">
      <el-form :model="deviceForm" label-width="100px">
        <el-form-item label="电器名称">
          <el-input v-model="deviceForm.name" placeholder="请输入电器名称" />
        </el-form-item>
        <el-form-item label="典型功率(W)">
          <el-input-number v-model="deviceForm.power" :min="1" :max="5000" />
        </el-form-item>
        <el-form-item label="电器类型">
          <el-select v-model="deviceForm.type">
            <el-option label="大功率电器" value="high_power" />
            <el-option label="烹饪电器" value="cooking" />
            <el-option label="取暖电器" value="heating" />
            <el-option label="个人电器" value="personal" />
          </el-select>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="deviceForm.risk">
            <el-option label="中风险" value="medium" />
            <el-option label="高风险" value="high" />
            <el-option label="高危" value="critical" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveDevice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useDormitoryStore } from '@/stores/dormitory'
import { ElMessage } from 'element-plus'

const store = useDormitoryStore()
const showAddDialog = ref(false)
const editingId = ref(null)

const deviceForm = ref({
  name: '',
  power: 0,
  type: '',
  risk: ''
})

const dialogTitle = computed(() => editingId.value ? '编辑电器' : '添加电器')

const getTypeName = (type) => {
  const types = {
    high_power: '大功率电器',
    cooking: '烹饪电器',
    heating: '取暖电器',
    personal: '个人电器'
  }
  return types[type] || type
}

const getRiskName = (risk) => {
  const risks = { medium: '中风险', high: '高风险', critical: '高危' }
  return risks[risk] || risk
}

const getRiskType = (risk) => {
  const types = { medium: 'warning', high: 'danger', critical: 'danger' }
  return types[risk] || 'info'
}

const editDevice = (device) => {
  editingId.value = device.id
  deviceForm.value = { ...device }
  showAddDialog.value = true
}

const deleteDevice = (id) => {
  ElMessageBox.confirm('确定要删除该电器吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = store.devices.findIndex(d => d.id === id)
    if (index !== -1) {
      store.devices.splice(index, 1)
      ElMessage.success('删除成功')
    }
  })
}

const saveDevice = () => {
  if (!deviceForm.value.name || !deviceForm.value.power) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  if (editingId.value) {
    const index = store.devices.findIndex(d => d.id === editingId.value)
    if (index !== -1) {
      store.devices[index] = { ...deviceForm.value, id: editingId.value }
      ElMessage.success('修改成功')
    }
  } else {
    store.devices.push({
      ...deviceForm.value,
      id: Date.now()
    })
    ElMessage.success('添加成功')
  }
  
  showAddDialog.value = false
  deviceForm.value = { name: '', power: 0, type: '', risk: '' }
  editingId.value = null
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>