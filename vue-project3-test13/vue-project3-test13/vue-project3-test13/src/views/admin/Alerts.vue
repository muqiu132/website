<template>
  <div class="alerts-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <div class="alert-stats">
            <div class="stat-title">今日预警</div>
            <div class="stat-number">{{ todayAlerts }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="alert-stats">
            <div class="stat-title">待处理</div>
            <div class="stat-number">{{ pendingAlerts }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="alert-stats">
            <div class="stat-title">本月累计</div>
            <div class="stat-number">{{ monthAlerts }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="alert-stats">
            <div class="stat-title">已处理</div>
            <div class="stat-number">{{ resolvedAlerts }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>预警列表</span>
          <el-select v-model="filterType" placeholder="预警类型" clearable>
            <el-option label="过载" value="overload" />
            <el-option label="大功率电器" value="high_power" />
            <el-option label="低电量" value="low_balance" />
          </el-select>
        </div>
      </template>
      
      <el-table :data="filteredAlerts" stripe>
        <el-table-column prop="dormitory" label="宿舍" width="120" />
        <el-table-column prop="type" label="预警类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getAlertType(row.type)">
              {{ getAlertName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="power" label="功率/电量" width="120">
          <template #default="{ row }">
            <span v-if="row.power">{{ row.power }}W</span>
            <span v-else-if="row.balance">¥{{ row.balance }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="阈值" width="100">
          <template #default="{ row }">
            <span v-if="row.threshold">{{ row.threshold }}W</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间" width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'pending' ? 'danger' : 'success'">
              {{ row.status === 'pending' ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button 
              size="small" 
              type="primary" 
              @click="handleAlert(row)"
              :disabled="row.status !== 'pending'"
            >
              处理
            </el-button>
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useDormitoryStore } from '@/stores/dormitory'
import { ElMessage } from 'element-plus'

const store = useDormitoryStore()
const filterType = ref('')

const todayAlerts = computed(() => {
  const today = new Date().toISOString().slice(0, 10)
  return store.alerts.filter(a => a.time.slice(0, 10) === today).length
})

const pendingAlerts = computed(() => store.alerts.filter(a => a.status === 'pending').length)
const monthAlerts = computed(() => store.alerts.length)
const resolvedAlerts = computed(() => store.alerts.filter(a => a.status !== 'pending').length)

const filteredAlerts = computed(() => {
  let alerts = store.alerts
  if (filterType.value) {
    alerts = alerts.filter(a => a.type === filterType.value)
  }
  return alerts
})

const getAlertType = (type) => {
  const types = { overload: 'danger', high_power: 'warning', low_balance: 'info' }
  return types[type] || 'info'
}

const getAlertName = (type) => {
  const names = { overload: '过载', high_power: '大功率电器', low_balance: '低电量' }
  return names[type] || type
}

const handleAlert = (alert) => {
  alert.status = 'handling'
  ElMessage.success(`已处理 ${alert.dormitory} 的预警`)
}

const viewDetail = (alert) => {
  ElMessage.info(`查看 ${alert.dormitory} 的预警详情`)
}
</script>

<style scoped>
.alert-stats {
  text-align: center;
  padding: 10px;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>