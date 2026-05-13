<template>
  <div class="recharge-page">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>电费充值</span>
          </template>
          
          <div class="balance-info">
            <div class="balance-label">当前余额</div>
            <div class="balance-value">¥{{ currentBalance }}</div>
            <el-progress :percentage="balancePercent" :color="balanceColor" />
          </div>
          
          <div class="recharge-amounts">
            <div class="section-title">选择充值金额</div>
            <div class="amount-grid">
              <div
                v-for="amount in amounts"
                :key="amount"
                class="amount-item"
                :class="{ active: selectedAmount === amount }"
                @click="selectedAmount = amount"
              >
                ¥{{ amount }}
              </div>
            </div>
          </div>
          
          <div class="custom-amount">
            <span>自定义金额：</span>
            <el-input-number v-model="customAmount" :min="1" :max="1000" />
            <el-button type="primary" @click="selectedAmount = customAmount">确定</el-button>
          </div>
          
          <div class="recharge-actions">
            <el-button type="primary" size="large" @click="handleRecharge" :loading="loading">
              立即充值
            </el-button>
            <el-button size="large" @click="showRechargeHistory = true">
              充值记录
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>充值说明</span>
          </template>
          <div class="tips">
            <div class="tip">
              <el-icon><InfoFilled /></el-icon>
              <span>电费单价：0.6元/度</span>
            </div>
            <div class="tip">
              <el-icon><Clock /></el-icon>
              <span>充值后实时到账</span>
            </div>
            <div class="tip">
              <el-icon><Bell /></el-icon>
              <span>余额低于30元将收到提醒</span>
            </div>
            <div class="tip">
              <el-icon><Phone /></el-icon>
              <span>如有问题请联系后勤处</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 充值记录对话框 -->
    <el-dialog v-model="showRechargeHistory" title="充值记录" width="600px">
      <el-table :data="rechargeHistory" stripe>
        <el-table-column prop="time" label="时间" width="180" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '成功' ? 'success' : 'danger'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory'

const store = useDormitoryStore()
const currentDorm = computed(() => store.dormitories[0])
const currentBalance = computed(() => currentDorm.value.balance)

const amounts = [20, 50, 100, 200, 500]
const selectedAmount = ref(50)
const customAmount = ref(null)
const loading = ref(false)
const showRechargeHistory = ref(false)

const balancePercent = computed(() => (currentBalance.value / 500) * 100)
const balanceColor = computed(() => {
  if (currentBalance.value > 100) return '#67C23A'
  if (currentBalance.value > 50) return '#E6A23C'
  return '#F56C6C'
})

const rechargeHistory = ref([
  { time: '2024-01-10 14:30:00', amount: 100, status: '成功' },
  { time: '2023-12-25 09:15:00', amount: 50, status: '成功' },
  { time: '2023-12-01 16:20:00', amount: 200, status: '成功' }
])

const handleRecharge = async () => {
  const amount = selectedAmount.value || customAmount.value
  if (!amount || amount <= 0) {
    ElMessage.warning('请选择或输入充值金额')
    return
  }
  
  loading.value = true
  setTimeout(() => {
    store.recharge(currentDorm.value.id, amount)
    ElMessage.success(`充值成功！到账¥${amount}`)
    loading.value = false
    rechargeHistory.value.unshift({
      time: new Date().toLocaleString(),
      amount: amount,
      status: '成功'
    })
  }, 1000)
}
</script>

<style scoped>
.balance-info {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  margin-bottom: 30px;
}

.balance-label {
  font-size: 14px;
  opacity: 0.9;
}

.balance-value {
  font-size: 48px;
  font-weight: bold;
  margin: 10px 0;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #303133;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.amount-item {
  text-align: center;
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.amount-item:hover {
  border-color: #409EFF;
  color: #409EFF;
}

.amount-item.active {
  background: #409EFF;
  border-color: #409EFF;
  color: white;
}

.custom-amount {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.recharge-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.recharge-actions .el-button {
  flex: 1;
}

.tips {
  padding: 10px 0;
}

.tip {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.tip .el-icon {
  color: #409EFF;
  font-size: 18px;
}
</style>