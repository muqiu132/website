<template>
  <div class="apply-page">
    <el-card>
      <template #header>
        <span>自助合闸申请</span>
      </template>
      
      <div class="apply-info">
        <el-alert
          title="注意"
          type="warning"
          description="跳闸后需要确认安全后方可申请恢复供电，请确保已移除违规电器"
          show-icon
          :closable="false"
        />
        
        <div class="dorm-status">
          <div class="status-label">当前状态</div>
          <div class="status-value" :class="statusClass">
            <el-icon><CircleCheck v-if="isNormal" /><CircleClose v-else /></el-icon>
            <span>{{ statusText }}</span>
          </div>
        </div>
        
        <div v-if="!isNormal" class="apply-section">
          <div class="apply-tips">
            <div class="tip">
              <el-icon><Warning /></el-icon>
              <span>跳闸原因：{{ tripReason }}</span>
            </div>
            <div class="tip">
              <el-icon><Check /></el-icon>
              <span>请确认已移除违规电器或消除安全隐患</span>
            </div>
          </div>
          
          <el-button
            type="primary"
            size="large"
            :loading="applying"
            @click="handleApply"
            class="apply-btn"
          >
            申请恢复供电
          </el-button>
          
          <div v-if="countdown > 0" class="countdown">
            恢复供电倒计时: {{ countdown }} 秒
          </div>
        </div>
        
        <div v-else class="normal-tips">
          <el-icon><SuccessFilled /></el-icon>
          <span>供电正常，请继续遵守用电规范</span>
        </div>
      </div>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <template #header>
        <span>用电安全规范</span>
      </template>
      
      <div class="rules">
        <div class="rule-item">
          <el-icon><WarningFilled /></el-icon>
          <span>严禁使用大功率违规电器（电热水壶、电饭煲、电暖器等）</span>
        </div>
        <div class="rule-item">
          <el-icon><WarningFilled /></el-icon>
          <span>禁止私拉乱接电线</span>
        </div>
        <div class="rule-item">
          <el-icon><WarningFilled /></el-icon>
          <span>离开宿舍请关闭所有电源</span>
        </div>
        <div class="rule-item">
          <el-icon><WarningFilled /></el-icon>
          <span>发现用电异常及时报修</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory'

const store = useDormitoryStore()
const currentDorm = computed(() => store.dormitories[0])
const isNormal = computed(() => currentDorm.value.status === 'normal')
const applying = ref(false)
const countdown = ref(0)

const statusText = computed(() => {
  if (isNormal.value) return '供电正常'
  if (currentDorm.value.status === 'low') return '低电量预警'
  if (currentDorm.value.status === 'warning') return '功率过高预警'
  return '跳闸断电'
})

const statusClass = computed(() => {
  if (isNormal.value) return 'normal'
  return 'warning'
})

const tripReason = computed(() => {
  if (currentDorm.value.power > 2000) return '功率超过安全阈值'
  if (currentDorm.value.balance < 10) return '电费余额不足'
  return '检测到疑似违规电器'
})

const handleApply = async () => {
  applying.value = true
  ElMessage.info('正在验证用电安全...')
  
  setTimeout(() => {
    ElMessage.success('验证通过，30秒后恢复供电')
    applying.value = false
    countdown.value = 30
    
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        store.applyPower(currentDorm.value.id)
        ElMessage.success('供电已恢复')
      }
    }, 1000)
  }, 2000)
}
</script>

<style scoped>
.apply-info {
  padding: 20px;
}

.dorm-status {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
}

.status-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.status-value {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 24px;
  font-weight: bold;
}

.status-value.normal {
  color: #67C23A;
}

.status-value.warning {
  color: #F56C6C;
}

.apply-section {
  text-align: center;
  margin-top: 20px;
}

.apply-tips {
  background: #fef0f0;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  text-align: left;
}

.tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 8px 0;
  color: #F56C6C;
}

.apply-btn {
  width: 200px;
}

.countdown {
  margin-top: 15px;
  font-size: 18px;
  color: #409EFF;
  font-weight: bold;
}

.normal-tips {
  text-align: center;
  padding: 40px;
  color: #67C23A;
}

.normal-tips .el-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.rules {
  padding: 10px 0;
}

.rule-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  color: #F56C6C;
}
</style>