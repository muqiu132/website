<template>
  <div class="repair-page">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>提交报修申请</span>
          </template>
          
          <el-form :model="repairForm" :rules="rules" ref="formRef" label-width="100px">
            <el-form-item label="故障类型" prop="type">
              <el-select v-model="repairForm.type" placeholder="请选择故障类型">
                <el-option label="电路故障" value="circuit" />
                <el-option label="电表故障" value="meter" />
                <el-option label="插座损坏" value="socket" />
                <el-option label="照明故障" value="light" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="故障描述" prop="description">
              <el-input
                v-model="repairForm.description"
                type="textarea"
                :rows="4"
                placeholder="请详细描述故障情况..."
              />
            </el-form-item>
            
            <el-form-item label="上传图片">
              <el-upload
                action="#"
                list-type="picture-card"
                :auto-upload="false"
                :on-change="handleImageChange"
                :limit="3"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="submitRepair" :loading="submitting">
                提交申请
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>我的报修记录</span>
          </template>
          
          <div v-for="repair in myRepairs" :key="repair.id" v-if="myRepairs.length > 0" class="repair-item">
            <div class="repair-header">
              <span class="repair-type">{{ getTypeName(repair.type) }}</span>
              <el-tag :type="getStatusType(repair.status)">
                {{ getStatusName(repair.status) }}
              </el-tag>
            </div>
            <div class="repair-description">{{ repair.description }}</div>
            <div class="repair-time">{{ repair.createTime }}</div>
            <div v-if="repair.status === 'completed'" class="repair-complete">
              <el-icon><CircleCheck /></el-icon>
              <span>已完成维修</span>
            </div>
          </div>
          
          <div v-if="myRepairs.length === 0" class="empty">
            <el-empty description="暂无报修记录" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory'

const store = useDormitoryStore()
const formRef = ref()
const submitting = ref(false)

const repairForm = ref({
  type: '',
  description: '',
  images: []
})

const rules = {
  type: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
  description: [{ required: true, message: '请填写故障描述', trigger: 'blur' }]
}

//const myRepairs = computed(() => store.repairs)
const myRepairs = computed(() => store.repairs || [])

const handleImageChange = (file) => {
  repairForm.value.images.push(file)
}

const getTypeName = (type) => {
  const types = {
    circuit: '电路故障',
    meter: '电表故障',
    socket: '插座损坏',
    light: '照明故障',
    other: '其他'
  }
  return types[type] || type
}

const getStatusName = (status) => {
  const statuses = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成'
  }
  return statuses[status] || status
}

const getStatusType = (status) => {
  const types = {
    pending: 'danger',
    processing: 'warning',
    completed: 'success'
  }
  return types[status] || 'info'
}

const submitRepair = async () => {
  await formRef.value.validate()
  
  submitting.value = true
  setTimeout(() => {
    store.addRepair({
      type: repairForm.value.type,
      description: repairForm.value.description,
      images: repairForm.value.images
    })
    ElMessage.success('报修申请已提交，请等待处理')
    resetForm()
    submitting.value = false
  }, 1000)
}

const resetForm = () => {
  repairForm.value = {
    type: '',
    description: '',
    images: []
  }
  formRef.value?.resetFields()
}
</script>

<style scoped>
.repair-item {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 10px;
}

.repair-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.repair-type {
  font-weight: bold;
  color: #303133;
}

.repair-description {
  color: #606266;
  margin-bottom: 8px;
}

.repair-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.repair-complete {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #67C23A;
  font-size: 12px;
}

.empty {
  padding: 40px 0;
}
</style>