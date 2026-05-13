<template>
  <div class="big-screen">
    <div class="screen-header">
      <h1>校园宿舍智能用电管理平台</h1>
      <div class="datetime">{{ currentTime }}</div>
    </div>
    <div class="screen-content">
      <!-- 第一行：实时用电数据 + 楼栋用电排行 -->
      <div class="row">
        <div class="col-6">
          <div class="panel realtime-panel">
            <h3>
              用电实时数据
              <el-select v-model="selectedScope" size="small" style="width: 160px; margin-left: 15px;">
                <el-option label="全校" value="school" />
                <el-option label="电子信息工程学院" value="电子信息工程学院" />
                <el-option label="语言与传播学院" value="语言与传播学院" />
                <el-option label="人工智能与数据科学学院" value="人工智能与数据科学学院" />
                <el-option label="经济管理学院" value="经济管理学院" />
              </el-select>
            </h3>
            <div class="realtime-power">
              <div class="power-number">
                {{ currentTotalPower }}<span>kW</span>
              </div>
              <div class="power-label">{{ scopeLabel }}总功率</div>
            </div>
            <div class="power-details">
              <div class="detail-item">
                <div class="detail-label">今日用电</div>
                <div class="detail-value">{{ currentTodayPower }} kWh</div>
              </div>
              <div class="detail-item">
                <div class="detail-label">本月用电</div>
                <div class="detail-value">{{ currentMonthPower }} kWh</div>
              </div>
              <div class="detail-item">
                <div class="detail-label">同比昨日</div>
                <div class="detail-value" :class="trendClass">{{ trendValue }}%</div>
              </div>
            </div>
            <div class="power-stats">
              <div class="stat-item">
                <div class="stat-number">{{ currentActiveDorms }}</div>
                <div class="stat-label">活跃宿舍</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ currentAvgPower }}</div>
                <div class="stat-label">平均功率(kW)</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ currentPeakPower }}</div>
                <div class="stat-label">峰值功率(kW)</div>
              </div>
            </div>
          </div>
        </div>
        <div class="col-6">
          <div class="panel ranking-panel">
            <h3>楼栋用电排行</h3>
            <div class="ranking-list">
              <div v-for="(item, index) in ranking" :key="index" class="ranking-item">
                <div class="rank-badge" :class="getRankClass(index)">
                  {{ index + 1 }}
                </div>
                <div class="rank-info">
                  <div class="rank-building">{{ item.building }}</div>
                  <div class="rank-power">{{ item.totalPower }} kWh</div>
                </div>
                <el-progress 
                  :percentage="item.percent" 
                  :color="getRankColor(index)"
                  :stroke-width="12"
                  :show-text="false"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 第二行：能耗趋势 + 安全热力图 -->
      <div class="row">
        <div class="col-6">
          <div class="panel trend-panel">
            <h3>能耗趋势</h3>
            <v-chart :option="trendOption" autoresize style="height: 280px" />
          </div>
        </div>
        <div class="col-6">
          <div class="panel heatmap-panel">
            <h3>安全热力图</h3>
            <div class="heatmap">
              <div v-for="building in heatmapData" :key="building.name" class="heatmap-item">
                <div class="heatmap-label">
                  <span>{{ building.name }}</span>
                  <span class="heatmap-value">{{ building.load.toFixed(1) }}%</span>
                </div>
                <el-progress 
                  :percentage="building.load" 
                  :color="getHeatColor(building.load)" 
                  :stroke-width="20" 
                  :show-text="false"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 第三行：安全预警滚动 + 安全事件统计 -->
      <div class="row">
        <div class="col-6">
          <div class="panel alert-scroll-panel">
            <h3>安全预警滚动</h3>
            <div class="alert-scroll" ref="alertScrollRef" @mouseenter="stopScroll" @mouseleave="startScroll">
              <div class="alert-list" ref="alertListRef">
                <div v-for="alert in rollingAlerts" :key="alert.id" class="alert-item">
                  <div class="alert-left">
                    <el-tag :type="getAlertType(alert.type)" size="small" class="alert-tag">
                      {{ getAlertName(alert.type) }}
                    </el-tag>
                    <span class="alert-dorm">{{ alert.dormitory }}</span>
                  </div>
                  <div class="alert-right">
                    <span v-if="alert.power" class="alert-power">{{ alert.power }}W</span>
                    <span class="alert-time">{{ formatTime(alert.time) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="col-6">
          <div class="panel stats-panel">
            <h3>安全事件统计</h3>
            <v-chart :option="pieOption" autoresize style="height: 260px" />
            <div class="stats-footer">
              <div class="stat-badge">
                <span class="dot" style="background: #F56C6C;"></span>
                <span>过载: {{ overloadCount }}次</span>
              </div>
              <div class="stat-badge">
                <span class="dot" style="background: #E6A23C;"></span>
                <span>大功率电器: {{ highPowerCount }}次</span>
              </div>
              <div class="stat-badge">
                <span class="dot" style="background: #409EFF;"></span>
                <span>低电量: {{ lowBalanceCount }}次</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 第四行：环保贡献 + 碳排放换算 -->
      <div class="row">
        <div class="col-12">
          <div class="panel eco-panel">
            <h3>环保贡献 & 碳排放换算</h3>
            <div class="eco-content">
              <div class="eco-card">
                <div class="eco-icon">⚡</div>
                <div class="eco-number">{{ totalPower }}<span>kW</span></div>
                <div class="eco-label">总用电量</div>
              </div>
              <div class="eco-arrow">→</div>
              <div class="eco-card">
                <div class="eco-icon">🌿</div>
                <div class="eco-number">{{ carbon }}<span>kg</span></div>
                <div class="eco-label">碳排放量</div>
              </div>
              <div class="eco-arrow">→</div>
              <div class="eco-card">
                <div class="eco-icon">🌳</div>
                <div class="eco-number">{{ trees }}<span>棵</span></div>
                <div class="eco-label">相当于植树</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import * as echarts from 'echarts'
import { useDormitoryStore } from '/src/stores/dormitory.js'
import request from '@/utils/request'

use([CanvasRenderer, LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useDormitoryStore()
const currentTime = ref('')
const selectedScope = ref('school')
const dormitories = computed(() => store.dormitories)

// ========== 滚动相关 ==========
const alertScrollRef = ref(null)
let scrollInterval = null
let scrollSpeed = 1.5

// ========== 预警数据（从数据库获取） ==========
const rollingAlerts = ref([])
const overloadCount = ref(0)
const highPowerCount = ref(0)
const lowBalanceCount = ref(0)

// 从后端获取预警数据
const fetchAlertData = async () => {
  try {
    const res = await request.get('/dormitory/alerts')
    if (res.code === 200) {
      const alerts = res.data
      
      // 滚动列表（最多20条）
      rollingAlerts.value = alerts.slice(0, 20).map(alert => ({
        id: alert.id,
        dormitory: alert.dormitory,
        type: alert.type,
        power: alert.power,
        time: new Date(alert.createTime).toLocaleString()
      }))
      
      // 统计数量
      overloadCount.value = alerts.filter(a => a.type === 'overload').length
      highPowerCount.value = alerts.filter(a => a.type === 'high_power').length
      lowBalanceCount.value = alerts.filter(a => a.type === 'low_balance').length
      
      console.log('预警数据已更新:', { overloadCount: overloadCount.value, highPowerCount: highPowerCount.value })
    }
  } catch (error) {
    console.error('获取预警数据失败:', error)
  }
}

// 滚动函数
const startScroll = () => {
  if (scrollInterval) clearInterval(scrollInterval)
  if (!alertScrollRef.value) return
  
  scrollInterval = setInterval(() => {
    if (!alertScrollRef.value) return
    
    const scrollTop = alertScrollRef.value.scrollTop
    const scrollHeight = alertScrollRef.value.scrollHeight
    const clientHeight = alertScrollRef.value.clientHeight
    
    if (scrollTop + clientHeight >= scrollHeight - 2) {
      alertScrollRef.value.scrollTop = 0
    } else {
      alertScrollRef.value.scrollTop += scrollSpeed
    }
  }, 30)
}

const stopScroll = () => {
  if (scrollInterval) {
    clearInterval(scrollInterval)
    scrollInterval = null
  }
}

// ========== 根据选择返回不同的数据源 ==========
const currentData = computed(() => {
  if (selectedScope.value === 'school') {
    return dormitories.value
  }
  return dormitories.value.filter(d => d.college === selectedScope.value)
})

const scopeLabel = computed(() => {
  if (selectedScope.value === 'school') return '全校'
  return selectedScope.value
})

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const match = timeStr.match(/(\d{1,2}:\d{2}:\d{2})/)
  return match ? match[1] : timeStr.slice(11, 19)
}

// ========== 实时数据 ==========
const totalPower = computed(() => {
  const total = dormitories.value.reduce((sum, d) => sum + d.power, 0)
  return (total / 1000).toFixed(1)
})

const currentTotalPower = computed(() => {
  const total = currentData.value.reduce((sum, d) => sum + d.power, 0)
  return (total / 1000).toFixed(1)
})

const currentTodayPower = computed(() => (currentTotalPower.value * 0.5).toFixed(1))
const currentMonthPower = computed(() => (currentTodayPower.value * 30).toFixed(0))
const trendValue = computed(() => ((Math.random() * 10) - 5).toFixed(1))
const trendClass = computed(() => parseFloat(trendValue.value) >= 0 ? 'trend-up' : 'trend-down')

const currentActiveDorms = computed(() => currentData.value.filter(d => d.status !== 'danger').length)
const currentAvgPower = computed(() => (currentTotalPower.value / (currentData.value.length || 1)).toFixed(1))
const currentPeakPower = computed(() => {
  const maxPower = Math.max(...currentData.value.map(d => d.power), 0)
  return (maxPower / 1000).toFixed(1)
})

// ========== 热力图数据 ==========
const heatmapData = computed(() => {
  const buildings = {}
  dormitories.value.forEach(d => {
    if (!buildings[d.building]) buildings[d.building] = { totalPower: 0, count: 0 }
    buildings[d.building].totalPower += d.power
    buildings[d.building].count++
  })
  return Object.keys(buildings).map(name => ({
    name,
    load: Number(((buildings[name].totalPower / (buildings[name].count * 2000)) * 100).toFixed(1)) 
  }))
})
// ========== 楼栋排行 ==========
const ranking = computed(() => {
  const buildings = {}
  dormitories.value.forEach(d => {
    if (!buildings[d.building]) buildings[d.building] = 0
    buildings[d.building] += d.power / 1000
  })
  const total = Object.values(buildings).reduce((a, b) => a + b, 0)
  return Object.entries(buildings).map(([building, power]) => ({
    building,
    totalPower: power.toFixed(1),
    percent: Number((power / total * 100).toFixed(1))  
  })).sort((a, b) => b.totalPower - a.totalPower)
})

const getRankClass = (index) => {
  if (index === 0) return 'rank-1'
  if (index === 1) return 'rank-2'
  if (index === 2) return 'rank-3'
  return ''
}

const getRankColor = (index) => {
  if (index === 0) return '#FFD700'
  if (index === 1) return '#C0C0C0'
  if (index === 2) return '#CD7F32'
  return '#409EFF'
}

// ========== 能耗趋势图表 ==========
const trendOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { top: 30, left: 50, right: 20, bottom: 20 },
  xAxis: { 
    type: 'category', 
    data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    axisLabel: { color: '#fff', fontSize: 12 },
    axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } }
  },
  yAxis: { 
    type: 'value', 
    name: '用电量 (kWh)',
    nameTextStyle: { color: '#fff' },
    axisLabel: { color: '#fff' },
    splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)', type: 'dashed' } }
  },
  series: [{
    data: [1250, 1320, 1280, 1350, 1420, 1380, 1450],
    type: 'line',
    smooth: true,
    areaStyle: { 
      opacity: 0.4, 
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(64,158,255,0.5)' },
        { offset: 1, color: 'rgba(64,158,255,0.1)' }
      ])
    },
    lineStyle: { color: '#409EFF', width: 3, shadowBlur: 10, shadowColor: 'rgba(64,158,255,0.5)' },
    symbol: 'circle',
    symbolSize: 8,
    itemStyle: { color: '#fff', borderColor: '#409EFF', borderWidth: 2 },
    emphasis: { scale: 1.2 }
  }]
}))

// ========== 安全事件统计饼图 ==========
const pieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { 
    orient: 'vertical', 
    left: 'left',
    textStyle: { color: '#fff' }
  },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: [
      { value: overloadCount.value, name: '过载', itemStyle: { color: '#F56C6C' } },
      { value: highPowerCount.value, name: '大功率电器', itemStyle: { color: '#E6A23C' } },
      { value: lowBalanceCount.value, name: '低电量', itemStyle: { color: '#409EFF' } }
    ],
    label: { color: '#fff', formatter: '{b}: {d}%' },
    labelLine: { lineStyle: { color: '#fff' } },
    emphasis: { scale: true }
  }]
}))

const getHeatColor = (load) => {
  if (load < 50) return '#67C23A'
  if (load < 80) return '#E6A23C'
  return '#F56C6C'
}

const getAlertType = (type) => {
  const types = { overload: 'danger', high_power: 'warning', low_balance: 'info' }
  return types[type] || 'info'
}

const getAlertName = (type) => {
  const names = { overload: '过载', high_power: '大功率', low_balance: '低电量' }
  return names[type] || type
}

const carbon = computed(() => (totalPower.value * 0.785).toFixed(0))
const trees = computed(() => (carbon.value / 18).toFixed(0))

let timer
let alertInterval

onMounted(() => {
  store.initMockData()
  
  // 获取预警数据
  fetchAlertData()
  
  // 每30秒刷新预警数据
  alertInterval = setInterval(fetchAlertData, 30000)
  
  // 更新时间
  const updateTime = () => {
    currentTime.value = new Date().toLocaleString()
  }
  updateTime()
  timer = setInterval(updateTime, 1000)
  
  // 延迟启动滚动
  setTimeout(() => {
    startScroll()
  }, 500)
})

onUnmounted(() => {
  clearInterval(timer)
  if (alertInterval) clearInterval(alertInterval)
  if (scrollInterval) clearInterval(scrollInterval)
})
</script>

<style scoped>
.big-screen {
  background: linear-gradient(135deg, #0a2b3e 0%, #1a4a6f 100%);
  min-height: 100vh;
  padding: 20px;
  color: #fff;
  position: relative;
  overflow-x: hidden;
}

/* 动态背景光效 */
.big-screen::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 20% 50%, rgba(64,158,255,0.15) 0%, transparent 50%),
              radial-gradient(circle at 80% 80%, rgba(64,158,255,0.1) 0%, transparent 50%),
              radial-gradient(circle at 50% 20%, rgba(255,255,255,0.05) 0%, transparent 60%);
  pointer-events: none;
  animation: bgPulse 4s ease-in-out infinite;
}

@keyframes bgPulse {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

/* 粒子效果 */
.big-screen::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: radial-gradient(2px 2px at 20px 30px, #fff, rgba(0,0,0,0)),
                    radial-gradient(2px 2px at 80px 150px, rgba(64,158,255,0.8), rgba(0,0,0,0)),
                    radial-gradient(3px 3px at 200px 400px, #fff, rgba(0,0,0,0)),
                    radial-gradient(1px 1px at 500px 200px, rgba(64,158,255,0.6), rgba(0,0,0,0));
  background-size: 300px 300px, 400px 400px, 500px 500px, 350px 350px;
  background-repeat: no-repeat;
  pointer-events: none;
  animation: particleMove 20s linear infinite;
  opacity: 0.3;
}

@keyframes particleMove {
  0% { background-position: 0 0, 0 0, 0 0, 0 0; }
  100% { background-position: 300px 300px, 400px 400px, 500px 500px, 350px 350px; }
}

.screen-header {
  text-align: center;
  padding: 20px;
  border-bottom: 1px solid rgba(255,255,255,0.2);
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
  animation: headerGlow 3s ease-in-out infinite;
}

@keyframes headerGlow {
  0%, 100% { text-shadow: 0 0 10px rgba(64,158,255,0.3); }
  50% { text-shadow: 0 0 30px rgba(64,158,255,0.6); }
}

.screen-header h1 {
  font-size: 36px;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #fff, #a0c0e0, #409EFF, #a0c0e0, #fff);
  background-size: 300% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleShine 4s ease infinite;
}

@keyframes titleShine {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.datetime {
  font-size: 18px;
  opacity: 0.9;
  position: relative;
  display: inline-block;
  padding: 5px 20px;
  background: rgba(255,255,255,0.1);
  border-radius: 30px;
  backdrop-filter: blur(5px);
  border: 1px solid rgba(64,158,255,0.3);
  animation: timePulse 2s ease-in-out infinite;
}

@keyframes timePulse {
  0%, 100% { border-color: rgba(64,158,255,0.3); }
  50% { border-color: rgba(64,158,255,0.8); }
}

.screen-content {
  max-width: 1400px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

.row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.col-6 {
  flex: 1;
  width: 50%;
}

.col-12 {
  width: 100%;
}

.panel {
  background: rgba(255,255,255,0.06);
  backdrop-filter: blur(15px);
  border-radius: 24px;
  padding: 20px;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255,255,255,0.1);
  position: relative;
  overflow: hidden;
  animation: panelFloat 3s ease-in-out infinite;
}

@keyframes panelFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.panel::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(64,158,255,0.1) 0%, transparent 70%);
  animation: panelRotate 12s linear infinite;
  pointer-events: none;
}

@keyframes panelRotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.panel::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 24px;
  padding: 1px;
  background: linear-gradient(135deg, rgba(64,158,255,0.3), transparent, rgba(64,158,255,0.3));
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  -webkit-mask-composite: xor;
  pointer-events: none;
}

.panel:hover {
  transform: translateY(-8px);
  background: rgba(255,255,255,0.1);
  border-color: rgba(64,158,255,0.5);
  box-shadow: 0 15px 40px rgba(0,0,0,0.3), 0 0 20px rgba(64,158,255,0.2);
}

.panel h3 {
  margin-bottom: 20px;
  font-size: 18px;
  border-left: 4px solid #409EFF;
  padding-left: 12px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
}

.realtime-panel {
  text-align: center;
}

.realtime-power {
  margin-bottom: 20px;
  position: relative;
}

.power-number {
  font-size: 64px;
  font-weight: bold;
  line-height: 1;
  text-shadow: 0 0 30px rgba(64,158,255,0.6);
  animation: numberGlow 2s ease-in-out infinite;
}

@keyframes numberGlow {
  0%, 100% { text-shadow: 0 0 20px rgba(64,158,255,0.4); }
  50% { text-shadow: 0 0 50px rgba(64,158,255,0.8); }
}

.power-number span {
  font-size: 28px;
  margin-left: 5px;
}

.power-label {
  font-size: 14px;
  opacity: 0.8;
  margin-top: 5px;
}

.power-details {
  display: flex;
  justify-content: space-around;
  margin: 20px 0;
  padding: 15px 0;
  border-top: 1px solid rgba(255,255,255,0.2);
  border-bottom: 1px solid rgba(255,255,255,0.2);
}

.detail-item {
  text-align: center;
  transition: all 0.3s;
  cursor: pointer;
}

.detail-item:hover {
  transform: scale(1.1);
  text-shadow: 0 0 10px rgba(64,158,255,0.5);
}

.detail-label {
  font-size: 12px;
  opacity: 0.7;
  margin-bottom: 5px;
}

.detail-value {
  font-size: 18px;
  font-weight: bold;
}

.trend-up {
  color: #67C23A;
  animation: trendUpPulse 1s ease-in-out infinite;
}

@keyframes trendUpPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.trend-down {
  color: #F56C6C;
}

.power-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 15px;
}

.stat-item {
  text-align: center;
  transition: all 0.3s;
  cursor: pointer;
}

.stat-item:hover {
  transform: translateY(-5px);
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
}

.stat-label {
  font-size: 12px;
  opacity: 0.7;
  margin-top: 5px;
}

.ranking-panel {
  height: 100%;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.ranking-item {
  position: relative;
  padding-left: 45px;
  transition: all 0.3s;
}

.ranking-item:hover {
  transform: translateX(8px);
}

.rank-badge {
  position: absolute;
  left: 0;
  top: 0;
  width: 34px;
  height: 34px;
  line-height: 34px;
  text-align: center;
  background: rgba(255,255,255,0.2);
  border-radius: 10px;
  font-weight: bold;
  font-size: 14px;
  transition: all 0.3s;
  animation: badgeGlow 2s ease-in-out infinite;
}

@keyframes badgeGlow {
  0%, 100% { box-shadow: 0 0 5px rgba(255,255,255,0.3); }
  50% { box-shadow: 0 0 15px rgba(255,255,255,0.6); }
}

.rank-badge.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFA500);
  box-shadow: 0 0 15px rgba(255,215,0,0.6);
}

.rank-badge.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #A0A0A0);
}

.rank-badge.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #B87333);
}

.rank-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.rank-building {
  font-weight: bold;
  font-size: 14px;
}

.rank-power {
  font-size: 14px;
  color: #409EFF;
  font-weight: bold;
}

.heatmap-panel {
  height: 100%;
}

.heatmap-item {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.heatmap-item:hover {
  transform: translateX(5px);
}

.heatmap-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.heatmap-value {
  font-weight: bold;
}

.alert-scroll-panel {
  height: 100%;
}

.alert-scroll {
  height: 360px;
  overflow-y: hidden;
  position: relative;
}

.alert-list {
  animation: none;
}

.alert-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  transition: all 0.3s;
  animation: slideIn 0.5s ease;
  cursor: pointer;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.alert-item:hover {
  background: rgba(64,158,255,0.2);
  transform: scale(1.01);
  border-radius: 8px;
}

.alert-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.alert-right {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-shrink: 0;
}

.alert-tag {
  width: 80px;
  text-align: center;
  flex-shrink: 0;
}

.alert-dorm {
  font-weight: 500;
  white-space: nowrap;
}

.alert-power {
  color: #F56C6C;
  font-weight: bold;
  white-space: nowrap;
}

.alert-time {
  font-size: 12px;
  opacity: 0.7;
  white-space: nowrap;
  min-width: 70px;
  text-align: right;
}

.stats-panel {
  height: 100%;
}

.stats-footer {
  display: flex;
  justify-content: center;
  gap: 35px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid rgba(255,255,255,0.2);
}

.stat-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  transition: all 0.3s;
  cursor: pointer;
}

.stat-badge:hover {
  transform: scale(1.1);
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  animation: dotGlow 1.5s ease-in-out infinite;
}

@keyframes dotGlow {
  0%, 100% { opacity: 0.5; transform: scale(1); box-shadow: 0 0 0 0 rgba(255,255,255,0); }
  50% { opacity: 1; transform: scale(1.2); box-shadow: 0 0 10px 2px currentColor; }
}

.eco-panel {
  text-align: center;
}

.eco-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 35px;
  padding: 20px;
}

.eco-card {
  background: rgba(255,255,255,0.1);
  border-radius: 20px;
  padding: 25px 35px;
  min-width: 160px;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.eco-card::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(64,158,255,0.2) 0%, transparent 70%);
  transition: transform 0.6s;
  transform: scale(0);
}

.eco-card:hover::before {
  transform: scale(1);
}

.eco-card:hover {
  transform: scale(1.12);
  background: rgba(255,255,255,0.2);
  box-shadow: 0 15px 40px rgba(0,0,0,0.3), 0 0 30px rgba(64,158,255,0.3);
}

.eco-icon {
  font-size: 40px;
  margin-bottom: 12px;
  animation: iconFloat 2s ease-in-out infinite;
}

@keyframes iconFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.eco-number {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.eco-number span {
  font-size: 16px;
  margin-left: 5px;
}

.eco-label {
  font-size: 13px;
  opacity: 0.9;
}

.eco-arrow {
  font-size: 28px;
  color: #409EFF;
  animation: arrowMove 1s ease-in-out infinite;
}

@keyframes arrowMove {
  0%, 100% { transform: translateX(0); opacity: 0.7; }
  50% { transform: translateX(8px); opacity: 1; }
}

@media (max-width: 1024px) {
  .row {
    flex-direction: column;
  }
  
  .col-6 {
    width: 100%;
  }
  
  .eco-content {
    flex-direction: column;
  }
  
  .eco-arrow {
    transform: rotate(90deg);
  }
  
  .alert-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .alert-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>