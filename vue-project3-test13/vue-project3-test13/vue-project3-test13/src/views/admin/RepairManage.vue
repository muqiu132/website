<template>
  <div class="repair-manage">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="待处理" name="pending">
        <RepairList :repairs="pendingRepairs" @process="processRepair" />
      </el-tab-pane>
      <el-tab-pane label="处理中" name="processing">
        <RepairList :repairs="processingRepairs" @process="processRepair" />
      </el-tab-pane>
      <el-tab-pane label="已完成" name="completed">
        <RepairList :repairs="completedRepairs" />
      </el-tab-pane>
    </el-tabs>
    
    <!-- 处理对话框 -->
    <el-dialog v-model="showProcess" title="处理报修" width="500px">
      <el-form :model="processForm">
        <el-form-item label="处理方式">
          <el-radio-group v-model="processForm.method">
            <el-radio label="assign">派单维修</el-radio>
            <el-radio label="auto">自动处理</el-radio>
            <el-radio label="reject">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="维修人员" v-if="processForm.method === 'assign'">
          <el-select v-model="processForm.worker">
            <el-option label="张师傅" value="张师傅" />
            <el-option label="李师傅" value="李师傅" />
            <el-option label="王师傅" value="王师傅" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="processForm.remark" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProcess = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useDormitoryStore } from '@/stores/dormitory'
import { ElMessage } from 'element-plus'
import RepairList from '@/components/RepairList.vue'

const store = useDormitoryStore()
const activeTab = ref('pending')
const showProcess = ref(false)
const currentRepair = ref(null)

const processForm = ref({
  method: 'assign',
  worker: '',
  remark: ''
})

const pendingRepairs = computed(() => store.repairs.filter(r => r.status === 'pending'))
const processingRepairs = computed(() => store.repairs.filter(r => r.status === 'processing'))
const completedRepairs = computed(() => store.repairs.filter(r => r.status === 'completed'))

const processRepair = (repair) => {
  currentRepair.value = repair
  showProcess.value = true
}

const submitProcess = () => {
  if (currentRepair.value) {
    if (processForm.value.method === 'assign') {
      currentRepair.value.status = 'processing'
      ElMessage.success(`已派单给 ${processForm.value.worker}`)
    } else if (processForm.value.method === 'auto') {
      currentRepair.value.status = 'completed'
      ElMessage.success('已自动处理')
    } else if (processForm.value.method === 'reject') {
      store.repairs = store.repairs.filter(r => r.id !== currentRepair.value.id)
      ElMessage.warning('已驳回申请')
    }
  }
  showProcess.value = false
  processForm.value = { method: 'assign', worker: '', remark: '' }
}
</script>

<style scoped>
.repair-manage {
  padding: 0;
}
</style>