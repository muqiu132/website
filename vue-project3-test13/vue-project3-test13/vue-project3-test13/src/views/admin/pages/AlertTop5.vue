<template>
  <div class="alert-page">
    <!-- 顶部统计卡片 - 保持较大尺寸 -->
    <div class="stats-row">
      <div class="stat-card stat-red">
        <div class="stat-icon"><el-icon><WarningFilled /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ totalAlerts }}</div>
          <div class="stat-label">总预警数</div>
          <div class="stat-trend">较昨日 +{{ alertIncrease }}%</div>
        </div>
      </div>
      <div class="stat-card stat-orange">
        <div class="stat-icon"><el-icon><Lightning /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ overloadCount }}</div>
          <div class="stat-label">过载预警</div>
          <div class="stat-trend">占比 {{ overloadPercent }}%</div>
        </div>
      </div>
      <div class="stat-card stat-yellow">
        <div class="stat-icon"><el-icon><Connection /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ highPowerCount }}</div>
          <div class="stat-label">大功率电器</div>
          <div class="stat-trend">占比 {{ highPowerPercent }}%</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon><Warning /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ lowBalanceCount }}</div>
          <div class="stat-label">低电量预警</div>
          <div class="stat-trend">占比 {{ lowBalancePercent }}%</div>
        </div>
      </div>
    </div>

    <div v-if="topAlerts.length > 0" class="alert-top5-container">
      <div class="top5-header">
        <span class="title">⚠️ 违规电器预警TOP5</span>
        <el-button type="primary" size="small" plain @click="handleBatchProcess">批量处理</el-button>
      </div>
      <div class="alert-list-scroll">
        <div v-for="(alert, index) in topAlerts" :key="alert.id" class="alert-item">
          <div class="alert-rank" :class="getRankClass(index)">{{ index + 1 }}</div>
          <div class="alert-content">
            <div class="alert-header">
              <el-tag :type="getAlertTagType(alert.type)" size="small">{{ getAlertTypeName(alert.type) }}</el-tag>
              <span class="alert-time">{{ formatTime(alert.time) }}</span>
            </div>
            <div class="alert-info">
              <span class="alert-dorm">{{ alert.dormitory }}</span>
              <span class="alert-power">{{ alert.power }}W</span>
              <span v-if="alert.matchedDevice" class="alert-device">{{ alert.matchedDevice }}</span>
              <span v-else-if="alert.type === 'low_balance'" class="alert-device">余额不足</span>
            </div>
            <div class="alert-desc">{{ getAlertDesc(alert.type) }}</div>
          </div>
          <div class="alert-actions">
            <el-button type="primary" size="small" @click="handleAlert(alert)">处理</el-button>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="empty-alert">
      <el-empty description="暂无预警数据" :image-size="100" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '@/stores/dormitory.js'
import request from '@/utils/request'

const alerts = ref([])

// 获取预警列表
const fetchAlerts = async () => {
  try {
    const res = await request.get('/dormitory/alerts')
    if (res.code === 200) {
      alerts.value = res.data
    }
  } catch (error) {
    console.error('获取预警列表失败:', error)
  }
}

// 统计卡片数据
const totalAlerts = computed(() => alerts.value.length)
const overloadCount = computed(() => alerts.value.filter(a => a.type === 'overload').length)
const highPowerCount = computed(() => alerts.value.filter(a => a.type === 'high_power').length)
const lowBalanceCount = computed(() => alerts.value.filter(a => a.type === 'low_balance').length)

const overloadPercent = computed(() => totalAlerts.value ? ((overloadCount.value / totalAlerts.value) * 100).toFixed(1) : 0)
const highPowerPercent = computed(() => totalAlerts.value ? ((highPowerCount.value / totalAlerts.value) * 100).toFixed(1) : 0)
const lowBalancePercent = computed(() => totalAlerts.value ? ((lowBalanceCount.value / totalAlerts.value) * 100).toFixed(1) : 0)
const alertIncrease = computed(() => Math.floor(Math.random() * 20) + 5)

// TOP5 预警
const topAlerts = computed(() => {
  return alerts.value.slice(0, 5).map((alert) => ({
    ...alert,
    matchedDevice: getMatchedDevice(alert.power, alert.type)
  }))
})

// 辅助函数
const getMatchedDevice = (power, type) => {
  if (type === 'overload') {
    if (power > 2000) return '电磁炉/电暖器'
    if (power > 1500) return '电热水壶'
    return '大功率电器'
  }
  if (type === 'high_power') {
    if (power > 2000) return '电暖器'
    if (power > 1500) return '电热水壶'
    return '电饭煲'
  }
  return null
}

const getAlertDesc = (type) => {
  const desc = {
    overload: '功率过载，存在安全隐患',
    high_power: '疑似使用大功率违规电器',
    low_balance: '电费余额不足，请及时充值'
  }
  return desc[type] || '异常用电'
}

const getAlertTagType = (type) => {
  const types = { overload: 'danger', high_power: 'warning', low_balance: 'info' }
  return types[type] || 'info'
}

const getAlertTypeName = (type) => {
  const names = { overload: '过载', high_power: '大功率', low_balance: '低电量' }
  return names[type] || type
}

const getRankClass = (index) => {
  if (index === 0) return 'rank-first'
  if (index === 1) return 'rank-second'
  if (index === 2) return 'rank-third'
  return ''
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  // 加 8 小时转北京时间
  date.setHours(date.getHours() + 8)
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${month}/${day} ${hours}:${minutes}`
}

// 处理预警
const handleAlert = async (alert) => {
  try {
    await request.delete(`/dormitory/alerts/${alert.id}`)
    ElMessage.success(`已处理 ${alert.dormitory} 的预警`)
    await fetchAlerts()
  } catch (error) {
    console.error('处理预警失败:', error)
    ElMessage.error('处理失败')
  }
}

// 批量处理
const handleBatchProcess = async () => {
  if (alerts.value.length === 0) {
    ElMessage.warning('暂无预警可处理')
    return
  }
  try {
    await request.delete('/dormitory/alerts/batch')
    ElMessage.success('已批量处理所有预警')
    await fetchAlerts()
  } catch (error) {
    console.error('批量处理失败:', error)
    ElMessage.error('批量处理失败')
  }
}

onMounted(() => {
  fetchAlerts()
})
</script>

<style scoped>
.alert-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  padding: 0;
}

/* 统计卡片行 - 较大尺寸 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  flex-shrink: 0;
}

.stat-card {
  background: #ffffff;
  border-radius: 20px;
  padding: 18px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f2f5;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  flex-shrink: 0;
}

.stat-red .stat-icon { background: linear-gradient(135deg, #ef4444, #dc2626); }
.stat-orange .stat-icon { background: linear-gradient(135deg, #f59e0b, #d97706); }
.stat-yellow .stat-icon { background: linear-gradient(135deg, #eab308, #ca8a04); }
.stat-blue .stat-icon { background: linear-gradient(135deg, #3b82f6, #2563eb); }

.stat-info { flex: 1; }
.stat-value { font-size: 32px; font-weight: 700; color: #1f2937; line-height: 1.2; }
.stat-label { font-size: 13px; color: #6b7280; margin: 4px 0; }
.stat-trend { font-size: 12px; color: #10b981; }

.alert-top5-container {
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid #f0f2f5;
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}


.top5-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f2f5;
  flex-shrink: 0;
  background: #fafcff;
}

.title {
  font-size: 25px;
  font-weight: 600;
  color: #1f2937;
  background: linear-gradient(135deg, #1f2937, #ef4444);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 滚动列表 */
.alert-list-scroll {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.alert-list-scroll::-webkit-scrollbar {
  width: 4px;
}
.alert-list-scroll::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 10px;
}
.alert-list-scroll::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}

.alert-item {
  display: flex;
  align-items:  center;
  gap: 15px;
  padding: 15px 20px;
  margin-bottom: 10px;
  background: #ffffff;
  border-radius: 15px;
  border: 1px solid #f0f2f5;
  transition: all 0.2s;
}

.alert-item:last-child {
  margin-bottom: 0;
}

.alert-rank {
  width: 30px;
  height: 30px;
  background: #f3f4f6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 15px;
  color: #6b7280;
  flex-shrink: 0;
}

.rank-first .alert-rank {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  color: white;
}

.rank-second .alert-rank {
  background: linear-gradient(135deg, #94a3b8, #64748b);
  color: white;
}

.rank-third .alert-rank {
  background: linear-gradient(135deg, #cd7f32, #b87333);
  color: white;
}

.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
  flex-wrap: wrap;
}

.alert-time {
  font-size: 15px;
  color: #9ca3af;
}

.alert-info {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 30px;
  margin-bottom: 6px;
}

.alert-info span {
  font-size: 15px;
  gap: 20px;
}

.alert-dorm {
  font-weight: 500;
  color: #1f2937;
}

.alert-power {
  color: #f59e0b;
  font-weight: 500;
}

.alert-device {
  color: #ef4444;
  font-size: 15px;
}

.alert-desc {
  font-size: 15px;
  color: #6b7280;
}

.alert-actions {
  flex-shrink: 0;
}

.empty-alert {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid #f0f2f5;
}

:deep(.el-button--small) {
  padding: 10px 20px;
  font-size: 15px;
  border-radius: 6px;
}

@media (max-width: 1000px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
}
</style>