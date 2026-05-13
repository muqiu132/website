<template>
  <div class="page-container">
    <!-- 第一行：4个统计卡片 - 铺满宽度，更大尺寸 -->
    <div class="stats-grid">
      <!-- 宿舍总数卡片 -->
      <div class="stat-card">
        <div class="stat-icon stat-icon-purple">
          <el-icon><House /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ totalDorms }}</div>
          <div class="stat-label">宿舍总数</div>
          <div class="stat-trend">
            <span class="trend-up">+{{ newDorms }}</span> 本月新增
          </div>
        </div>
        <div class="stat-extras">
          <div class="extra-item">
            <div class="extra-label">入住率</div>
            <div class="extra-value">{{ occupancyRate }}%</div>
            <el-progress :percentage="occupancyRate" :stroke-width="6" :show-text="false" color="#10b981" />
          </div>
        </div>
      </div>

      <!-- 今日预警卡片 -->
      <div class="stat-card">
        <div class="stat-icon stat-icon-orange">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ todayAlerts }}</div>
          <div class="stat-label">今日预警</div>
          <div class="stat-trend">
            <span v-if="alertTrend >= 0" class="trend-up">↑ 较昨日 +{{ alertTrend }}</span>
            <span v-else class="trend-down">↓ 较昨日 {{ alertTrend }}</span>
          </div>
        </div>
        <div class="stat-extras">
          <div class="alert-types">
            <span class="type-badge overload">过载: {{ overloadCount }}</span>
            <span class="type-badge high-power">大功率: {{ highPowerCount }}</span>
            <span class="type-badge low-balance">低电量: {{ lowBalanceCount }}</span>
          </div>
        </div>
      </div>

      <!-- 待处理报修卡片 -->
      <div class="stat-card">
        <div class="stat-icon stat-icon-blue">
          <el-icon><Tools /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ pendingRepairs }}</div>
          <div class="stat-label">待处理报修</div>
          <div class="stat-trend">
            <span v-if="pendingRepairs > 0" class="trend-warning">需尽快处理</span>
            <span v-else class="trend-success">暂无待处理</span>
          </div>
        </div>
        <div class="stat-extras">
          <div class="repair-stats">
            <div>电路故障: {{ circuitRepairs }}</div>
            <div>电表故障: {{ meterRepairs }}</div>
            <div>插座故障: {{ socketRepairs }}</div>
          </div>
        </div>
      </div>

      <!-- 今日用电卡片 -->
      <div class="stat-card">
        <div class="stat-icon stat-icon-green">
          <el-icon><DataLine /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ todayPower }} <span class="unit">kWh</span></div>
          <div class="stat-label">今日用电</div>
          <div class="stat-trend">
            <span class="trend-up">↑ 较昨日 +{{ powerTrend }}%</span>
          </div>
        </div>
        <div class="stat-extras">
          <div class="power-stats">
            <div>峰值: {{ peakPower }} kWh</div>
            <div>平均: {{ avgPower }} kWh</div>
            <div>节能率: {{ saveRate }}%</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 第二行：用电趋势图 + 预警趋势 - 更大尺寸 -->
  <div class="charts-row">
  <div class="chart-card">
    <div class="chart-header">
      <span>近7日用电趋势</span>
      <el-tag size="small" type="info">同比上升 {{ weekCompare }}%</el-tag>
    </div>
    <div class="trend-chart">
      <!-- 添加 v-if 判断 -->
      <div v-if="weeklyData && weeklyData.length > 0" class="trend-bars">
        <div v-for="(item, idx) in weeklyData" :key="idx" class="bar-item">
          <div class="bar" :style="{ height: item.height + 'px' }"></div>
          <div class="bar-value">{{ item.value }}<span class="small-unit">kWh</span></div>
          <div class="bar-label">{{ weekDays[idx] }}</div>
        </div>
      </div>
      <div v-else class="trend-bars">加载中...</div>
    </div>
  </div>
  
  <div class="chart-card">
    <div class="chart-header">
      <span>预警趋势(近7日)</span>
      <el-tag size="small" type="warning">今日{{ todayAlerts }}条</el-tag>
    </div>
    <div class="alert-trend-chart">
      <!-- 添加 v-if 判断 -->
      <div v-if="alertTrendData && alertTrendData.length > 0" class="trend-bars">
        <div v-for="(item, idx) in alertTrendData" :key="idx" class="bar-item">
          <div class="alert-bar" :style="{ height: item.height + 'px' }"></div>
          <div class="bar-value">{{ item.count }}</div>
          <div class="bar-label">{{ weekDays[idx] }}</div>
        </div>
      </div>
      <div v-else class="trend-bars">加载中...</div>
    </div>
  </div>
</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useDormitoryStore } from '@/stores/dormitory.js'
import request from '@/utils/request'

const store = useDormitoryStore()
const dormitories = computed(() => store.dormitories)
const alerts = computed(() => store.alerts)
const repairs = computed(() => store.repairs)

const totalDorms = ref(0)
const occupancyRate = ref(0)
const pendingRepairs = ref(0)
const circuitRepairs = ref(0)
const meterRepairs = ref(0)
const socketRepairs = ref(0)

const currentDorm = computed(() => {
  if (dormitories.value.length > 0) {
    return dormitories.value[0]
  }
  return { power: 500 }
})

const todayPower = computed(() => {
  const power = currentDorm.value?.power || 500
  const hour = new Date().getHours()
  
  let usedHours = 0
  if (hour < 8) usedHours = 2
  else if (hour < 12) usedHours = 4
  else if (hour < 14) usedHours = 5
  else if (hour < 18) usedHours = 7
  else if (hour < 22) usedHours = 10
  else usedHours = 12
  
  let estimated = (power * usedHours / 1000).toFixed(1)
  if (estimated < 0.5) estimated = 0.5
  
  return parseFloat(estimated)
})

const peakPower = computed(() => {
  const powers = dormitories.value.map(d => d.power)
  let maxPower = Math.max(...powers, 0)
  if (maxPower > 2000) maxPower = 2000
  return (maxPower / 1000).toFixed(1)
})

const avgPower = computed(() => {
  if (dormitories.value.length === 0) return 0
  const total = dormitories.value.reduce((sum, d) => sum + d.power, 0)
  return (total / dormitories.value.length / 1000).toFixed(1)
})

const saveRate = computed(() => (Math.random() * 10 + 5).toFixed(1))

const fetchRepairStats = async () => {
  try {
    const res = await request.get('/repairs/statistics')
    if (res.code === 200) {
      pendingRepairs.value = res.data.pending
      circuitRepairs.value = res.data.circuit
      meterRepairs.value = res.data.meter
      socketRepairs.value = res.data.socket
    }
  } catch (error) {
    console.error('获取报修统计失败:', error)
  }
}

const fetchStatistics = async () => {
  try {
    const res = await request.get('/dormitory/statistics')
    if (res.code === 200) {
      totalDorms.value = res.data.totalDorms
      occupancyRate.value = res.data.occupancyRate
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const newDorms = computed(() => Math.floor(Math.random() * 5) + 1)
const alertTrend = computed(() => Math.floor(Math.random() * 10) - 3)
const powerTrend = computed(() => (Math.random() * 15 + 2).toFixed(1))
const weekCompare = computed(() => (Math.random() * 12 + 2).toFixed(1))

const overloadCount = ref(0)
const highPowerCount = ref(0)
const lowBalanceCount = ref(0)

const fetchAlertStats = async () => {
  try {
    const res = await request.get('/dormitory/alerts')
    if (res.code === 200) {
      const alerts = res.data
      overloadCount.value = alerts.filter(a => a.type === 'overload').length
      highPowerCount.value = alerts.filter(a => a.type === 'high_power').length
      lowBalanceCount.value = alerts.filter(a => a.type === 'low_balance').length
    }
  } catch (error) {
    console.error('获取预警统计失败:', error)
  }
}

const weeklyData = ref([
  { value: 1250, height: 156 },
  { value: 1320, height: 165 },
  { value: 1280, height: 160 },
  { value: 1450, height: 181 },
  { value: 1520, height: 190 },
  { value: 1680, height: 210 },
  { value: 1550, height: 194 }
])
const weekDays = ['一', '二', '三', '四', '五', '六', '日']
const alertTrendData = ref([
  { count: 8, height: 80 },
  { count: 12, height: 120 },
  { count: 5, height: 50 },
  { count: 15, height: 150 },
  { count: 10, height: 100 },
  { count: 7, height: 70 },
  { count: 4, height: 40 }
])

const todayAlerts = ref(0)

const fetchTodayAlerts = async () => {
  try {
    const res = await request.get('/dormitory/alerts')
    if (res.code === 200) {
      todayAlerts.value = res.data.length
      console.log('今日预警数量:', todayAlerts.value)
    }
  } catch (error) {
    console.error('获取今日预警失败:', error)
  }
}

const fetchAlertTrend = async () => {
  try {
    const res = await request.get('/dormitory/alerts/trend')
    if (res.code === 200) {
      alertTrendData.value = res.data.map(item => ({
        count: item.count,
        height: item.count * 8
      }))
    }
  } catch (error) {
    console.error('获取预警趋势失败:', error)
  }
}

onMounted(() => {
  fetchAlertStats()
  fetchTodayAlerts()
  fetchRepairStats()
  fetchStatistics()
  fetchAlertTrend()
})
</script>
<style scoped>
.page-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 24px;
  overflow-y: auto;
  padding: 4px;
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.stat-card {
  background: #ffffff;
  border-radius: 24px;
  padding: 28px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon-purple { background: linear-gradient(135deg, #667eea, #764ba2); }
.stat-icon-orange { background: linear-gradient(135deg, #f59e0b, #d97706); }
.stat-icon-blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.stat-icon-green { background: linear-gradient(135deg, #10b981, #059669); }

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 44px;
  font-weight: 800;
  color: #1f2937;
  line-height: 1.1;
}

.stat-value .unit {
  font-size: 18px;
  font-weight: 500;
  color: #9ca3af;
}

.stat-label {
  font-size: 15px;
  font-weight: 500;
  color: #6b7280;
  margin: 8px 0 10px;
}

.stat-trend {
  font-size: 13px;
}

.trend-up { color: #10b981; }
.trend-down { color: #ef4444; }
.trend-warning { color: #f59e0b; }
.trend-success { color: #10b981; }

.stat-extras {
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.extra-item .extra-label {
  font-size: 12px;
  color: #9ca3af;
  margin-bottom: 6px;
}

.extra-item .extra-value {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
}

.alert-types, .repair-stats, .power-stats {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 13px;
}

.type-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
}

.type-badge.overload { background: #fee2e2; color: #dc2626; }
.type-badge.high-power { background: #fff3e0; color: #f59e0b; }
.type-badge.low-balance { background: #e0f2fe; color: #0284c7; }

/* 图表行 */
.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.chart-card {
  background: #ffffff;
  border-radius: 24px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f0f0;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  font-weight: 600;
  font-size: 16px;
  color: #1f2937;
}

.trend-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 250px;  /* 增加高度 */
  padding: 10px 0;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  width: 65px;
}

.bar {
  width: 40px;
  background: linear-gradient(180deg, #3b82f6, #60a5fa);
  border-radius: 8px 8px 0 0;
  transition: height 0.3s;
  min-height: 20px;  /* 最小高度 */
}

.alert-bar {
  width: 40px;
  background: linear-gradient(180deg, #f59e0b, #fbbf24);
  border-radius: 8px 8px 0 0;
  transition: height 0.3s;
}

.bar-value {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}

.bar-value .small-unit {
  font-size: 10px;
  color: #9ca3af;
}

.bar-label {
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>