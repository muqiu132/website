<template>
  <div class="page-container">
    <el-card class="chart-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title">📊 各楼栋用电对比</span>
            <div class="period-switch">
              <el-radio-group v-model="period" size="small" @change="handlePeriodChange">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
                <el-radio-button label="custom">自定义</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="header-right">
            <!-- 自定义时间范围选择器 -->
            <div v-if="period === 'custom'" class="date-range">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                :shortcuts="dateShortcuts"
                @change="handleDateChange"
                format="MM/dd"
                value-format="YYYY-MM-DD"
              />
            </div>
            <el-select v-model="viewType" placeholder="查看方式" size="small" class="custom-select">
              <el-option label="🏢 按楼栋" value="building" />
              <el-option label="🏠 按楼层" value="floor" />
            </el-select>
            <el-select v-model="selectedBuilding" placeholder="选择楼栋" clearable size="small" class="custom-select">
              <el-option label="全部楼栋" value="" />
              <el-option label="A栋" value="A栋" />
              <el-option label="B栋" value="B栋" />
              <el-option label="C栋" value="C栋" />
              <el-option label="D栋" value="D栋" />
            </el-select>
            <el-select 
              v-if="viewType === 'floor' && selectedBuilding" 
              v-model="selectedFloor" 
              placeholder="选择楼层" 
              clearable 
              size="small" 
              class="custom-select"
            >
              <el-option label="全部楼层" value="" />
              <el-option label="1楼" value="1" />
              <el-option label="2楼" value="2" />
              <el-option label="3楼" value="3" />
            </el-select>
          </div>
        </div>
      </template>
      
      <!-- 图表区域 - 周视图和自定义都用圆饼图 -->
      <div class="chart-wrapper">
        <div v-if="period === 'week' || period === 'custom'" class="pie-chart-container">
          <div class="pie-chart">
            <v-chart :option="pieChartOption" autoresize style="height: 380px" />
          </div>
          <div class="pie-legend">
            <div class="pie-header">
              <span class="pie-title">{{ period === 'week' ? '本周用电占比' : dateRangeText + ' 用电占比' }}</span>
              <el-tag size="small" type="info">总用电: {{ totalPiePower }} kWh</el-tag>
            </div>
            <div class="legend-list">
              <div v-for="item in pieData" :key="item.name" class="legend-item">
                <span class="legend-color" :style="{ background: item.color }"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.value.toFixed(1) }} kWh</span>
                <span class="legend-percent">{{ item.percent }}%</span>
              </div>
            </div>
          </div>
        </div>
        <!-- 日/月视图用折线图 -->
        <div v-else>
          <v-chart :option="chartOption" autoresize style="height: 400px" />
        </div>
      </div>
      
      <!-- 数据统计卡片 -->
      <div class="stats-footer">
        <div class="stats-title">
          <span>📈 用电占比分析</span>
          <el-tag size="small" type="info">总用电 {{ totalConsumption }} kWh</el-tag>
        </div>
        <div class="stats-grid">
          <div v-for="item in currentStats" :key="item.name" class="stat-item">
            <div class="stat-header">
              <span class="stat-dot" :style="{ background: item.color }"></span>
              <span class="stat-name">{{ item.name }}</span>
            </div>
            <div class="stat-value">{{ item.total }} <span class="unit">kWh</span></div>
            <div class="stat-progress">
              <div class="progress-bar" :style="{ width: item.percent + '%', background: item.color }"></div>
            </div>
            <div class="stat-percent">{{ item.percent }}%</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useDormitoryStore } from '@/stores/dormitory.js'
import dayjs from 'dayjs'

use([CanvasRenderer, BarChart, LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useDormitoryStore()
const dormitories = computed(() => store.dormitories)

// 筛选参数
const period = ref('week')
const viewType = ref('building')
const selectedBuilding = ref('')
const selectedFloor = ref('')
const dateRange = ref([])
const customData = ref([])

// 日期快捷选项
const dateShortcuts = [
  {
    text: '最近7天',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '最近30天',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  }
]

// 日期范围文本
const dateRangeText = computed(() => {
  if (!dateRange.value || dateRange.value.length !== 2) return '自定义'
  const start = dayjs(dateRange.value[0]).format('MM/DD')
  const end = dayjs(dateRange.value[1]).format('MM/DD')
  return `${start} - ${end}`
})

// 颜色配置
const buildingColors = {
  'A栋': '#3b82f6',
  'B栋': '#10b981',
  'C栋': '#f59e0b',
  'D栋': '#ef4444'
}

const floorColors = {
  '1': '#60a5fa',
  '2': '#34d399',
  '3': '#fbbf24'
}

// 饼图数据（周视图和自定义共用）
const pieData = computed(() => {
  let data = []
  
  if (period.value === 'week') {
    // 周视图：使用当前周的数据
    if (viewType.value === 'building') {
      let buildings = ['A栋', 'B栋', 'C栋', 'D栋']
      if (selectedBuilding.value) {
        buildings = [selectedBuilding.value]
      }
      
      data = buildings.map(building => {
        const power = dormitories.value
          .filter(d => d.building === building)
          .reduce((sum, d) => sum + d.power, 0) / 1000
        return {
          name: building,
          value: power,
          percent: 0,
          color: buildingColors[building]
        }
      })
    } else {
      let targetDorms = dormitories.value
      if (selectedBuilding.value) {
        targetDorms = dormitories.value.filter(d => d.building === selectedBuilding.value)
      }
      
      const floors = {}
      targetDorms.forEach(d => {
        if (!floors[d.floor]) floors[d.floor] = 0
        floors[d.floor] += d.power / 1000
      })
      
      data = Object.entries(floors).map(([floor, power]) => ({
        name: `${floor}楼`,
        value: power,
        percent: 0,
        color: floorColors[floor]
      }))
    }
  } else {
    // 自定义视图：使用选中的日期范围数据
    if (customData.value.length === 0) return []
    
    if (viewType.value === 'building') {
      const buildings = selectedBuilding.value ? [selectedBuilding.value] : ['A栋', 'B栋', 'C栋', 'D栋']
      data = buildings.map(building => {
        const total = customData.value
          .filter(d => d.building === building)
          .reduce((sum, d) => sum + d.value, 0)
        return {
          name: building,
          value: total,
          percent: 0,
          color: buildingColors[building]
        }
      })
    } else {
      let targetData = customData.value
      if (selectedBuilding.value) {
        targetData = customData.value.filter(d => d.building === selectedBuilding.value)
      }
      
      const floors = {}
      targetData.forEach(d => {
        const floor = d.floor
        if (!floors[floor]) floors[floor] = 0
        floors[floor] += d.value
      })
      
      data = Object.entries(floors).map(([floor, power]) => ({
        name: `${floor}楼`,
        value: power,
        percent: 0,
        color: floorColors[floor]
      }))
    }
  }
  
  // 计算百分比
  const total = data.reduce((sum, d) => sum + d.value, 0)
  data.forEach(d => {
    d.percent = ((d.value / total) * 100).toFixed(1)
  })
  
  // 按值排序
  return data.sort((a, b) => b.value - a.value)
})

// 饼图总用电量
const totalPiePower = computed(() => {
  return pieData.value.reduce((sum, d) => sum + d.value, 0).toFixed(1)
})

// 饼图配置
const pieChartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(255, 255, 255, 0.96)',
    borderColor: '#e5e7eb',
    borderWidth: 1,
    borderRadius: 12,
    formatter: (params) => {
      return `${params.name}: ${params.percent.toFixed(1)}% (${params.value.toFixed(1)} kWh)`
    }
  },
  series: [{
    name: '用电占比',
    type: 'pie',
    radius: ['45%', '70%'],
    center: ['50%', '50%'],
    data: pieData.value.map(item => ({
      name: item.name,
      value: item.value,
      itemStyle: { color: item.color }
    })),
    label: {
      show: true,
      formatter: '{b}\n{d}%',
      color: '#374151',
      fontSize: 12,
      fontWeight: 500
    },
    labelLine: {
      length: 15,
      length2: 10,
      smooth: true
    },
    emphasis: {
      scale: true,
      label: { show: true, fontWeight: 'bold' }
    },
    itemStyle: {
      borderRadius: 8,
      borderColor: '#fff',
      borderWidth: 2
    }
  }]
}))

// 生成自定义时间数据（最近7天默认）
const generateCustomData = () => {
  if (!dateRange.value || dateRange.value.length !== 2) return
  
  const start = new Date(dateRange.value[0])
  const end = new Date(dateRange.value[1])
  const days = Math.ceil((end - start) / (1000 * 60 * 60 * 24)) + 1
  
  let buildings = ['A栋', 'B栋', 'C栋', 'D栋']
  if (selectedBuilding.value) {
    buildings = [selectedBuilding.value]
  }
  
  const result = []
  for (let i = 0; i < days; i++) {
    const currentDate = new Date(start)
    currentDate.setDate(start.getDate() + i)
    
    buildings.forEach(building => {
      // 模拟每天数据
      const base = building === 'A栋' ? 1250 : building === 'B栋' ? 980 : building === 'C栋' ? 1560 : 1120
      const factor = 0.7 + Math.random() * 0.8
      const power = (base * factor) / 1000
      
      // 获取楼层信息
      const buildingDorms = dormitories.value.filter(d => d.building === building)
      buildingDorms.forEach(dorm => {
        result.push({
          date: currentDate,
          building: building,
          floor: dorm.floor,
          value: power / buildingDorms.length
        })
      })
    })
  }
  
  customData.value = result
}

// 周期数据
const periodData = {
  day: {
    labels: ['00:00', '02:00', '04:00', '06:00', '08:00', '10:00', '12:00', '14:00', '16:00', '18:00', '20:00', '22:00'],
    getValue: (building, hour) => {
      const base = building === 'A栋' ? 1200 : building === 'B栋' ? 900 : building === 'C栋' ? 1500 : 800
      const factor = hour < 8 ? 0.3 : hour < 12 ? 0.6 : hour < 14 ? 0.9 : hour < 18 ? 0.8 : hour < 22 ? 0.7 : 0.4
      return Math.floor(base * factor * (0.85 + Math.random() * 0.3))
    }
  },
  month: {
    labels: ['第一周', '第二周', '第三周', '第四周'],
    getValue: (building, week) => {
      const base = building === 'A栋' ? 8500 : building === 'B栋' ? 6800 : building === 'C栋' ? 10800 : 7800
      const factor = week < 2 ? 0.9 : week < 3 ? 1.0 : 1.1
      return Math.floor(base * factor / 4)
    }
  }
}

// 总用电量
const totalConsumption = computed(() => {
  const total = dormitories.value.reduce((sum, d) => sum + d.power, 0)
  return (total / 1000).toFixed(1)
})

// 当前统计数据
const currentStats = computed(() => {
  if (viewType.value === 'building') {
    let buildings = ['A栋', 'B栋', 'C栋', 'D栋']
    if (selectedBuilding.value) {
      buildings = [selectedBuilding.value]
    }
    
    const stats = buildings.map(building => {
      const power = dormitories.value
        .filter(d => d.building === building)
        .reduce((sum, d) => sum + d.power, 0) / 1000
      return {
        name: building,
        total: power.toFixed(1),
        percent: 0,
        color: buildingColors[building]
      }
    })
    
    const total = stats.reduce((sum, s) => sum + parseFloat(s.total), 0)
    stats.forEach(s => {
      s.percent = ((parseFloat(s.total) / total) * 100).toFixed(1)
    })
    return stats
  } else {
    let targetDorms = dormitories.value
    if (selectedBuilding.value) {
      targetDorms = dormitories.value.filter(d => d.building === selectedBuilding.value)
    }
    
    const floors = {}
    targetDorms.forEach(d => {
      if (!floors[d.floor]) floors[d.floor] = 0
      floors[d.floor] += d.power / 1000
    })
    
    const stats = Object.entries(floors).map(([floor, power]) => ({
      name: `${floor}楼`,
      total: power.toFixed(1),
      percent: 0,
      color: floorColors[floor]
    }))
    
    const total = stats.reduce((sum, s) => sum + parseFloat(s.total), 0)
    stats.forEach(s => {
      s.percent = ((parseFloat(s.total) / total) * 100).toFixed(1)
    })
    return stats.sort((a, b) => b.percent - a.percent)
  }
})

// 获取当前显示的数据（日/月视图）
const currentData = computed(() => {
  const data = periodData[period.value]
  if (!data) return { labels: [], series: [] }
  
  const labels = data.labels
  
  if (viewType.value === 'building') {
    let buildings = ['A栋', 'B栋', 'C栋', 'D栋']
    if (selectedBuilding.value) {
      buildings = [selectedBuilding.value]
    }
    
    const series = buildings.map(building => ({
      name: building,
      type: 'line',
      data: labels.map((_, idx) => data.getValue(building, idx)),
      smooth: true,
      lineStyle: {
        width: 2.5,
        color: buildingColors[building],
        shadowBlur: 8,
        shadowColor: 'rgba(59, 130, 246, 0.3)'
      },
      symbol: 'circle',
      symbolSize: 6,
      areaStyle: {
        opacity: 0.1,
        color: buildingColors[building]
      }
    }))
    
    return { labels, series }
  } else {
    let buildings = selectedBuilding.value ? [selectedBuilding.value] : ['A栋', 'B栋', 'C栋', 'D栋']
    const floors = [1, 2, 3].filter(f => {
      if (selectedFloor.value) return f === parseInt(selectedFloor.value)
      return true
    })
    
    const series = []
    buildings.forEach(building => {
      floors.forEach(floor => {
        const floorData = dormitories.value.filter(d => d.building === building && d.floor === floor)
        const totalPower = floorData.reduce((sum, d) => sum + d.power, 0)
        if (totalPower > 0) {
          series.push({
            name: `${building} ${floor}楼`,
            type: 'line',
            data: labels.map((_, idx) => {
              const base = totalPower / 1000
              const factor = idx < 3 ? 0.8 : idx < 5 ? 1.0 : 0.9
              return +(base * factor).toFixed(1)
            }),
            lineStyle: {
              width: 2,
              color: buildingColors[building],
              opacity: 0.7
            },
            symbol: 'circle',
            symbolSize: 4
          })
        }
      })
    })
    
    return { labels, series: series.slice(0, 8) }
  }
})

// 图表配置（日/月视图）
const chartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(255, 255, 255, 0.96)',
    borderColor: '#e5e7eb',
    borderWidth: 1,
    borderRadius: 12,
    textStyle: { color: '#374151', fontSize: 12 }
  },
  legend: {
    data: currentData.value.series.map(s => s.name),
    top: 0,
    right: 0,
    itemWidth: 25,
    itemHeight: 12,
    textStyle: { color: '#6b7280', fontSize: 12 },
    icon: 'circle'
  },
  grid: {
    left: '8%',
    right: '6%',
    top: '12%',
    bottom: '8%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: currentData.value.labels,
    axisLabel: {
      color: '#6b7280',
      fontSize: 11,
      rotate: period.value === 'day' ? 30 : 0
    },
    axisLine: { lineStyle: { color: '#e5e7eb' } },
    axisTick: { show: false }
  },
  yAxis: {
    type: 'value',
    name: '用电量 (kWh)',
    nameTextStyle: { color: '#9ca3af', fontSize: 12 },
    axisLabel: { color: '#6b7280' },
    splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } }
  },
  series: currentData.value.series
}))

const handlePeriodChange = () => {
  if (period.value === 'custom' && dateRange.value.length === 0) {
    // 默认选择最近7天
    const end = new Date()
    const start = new Date()
    start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
    dateRange.value = [start, end]
    generateCustomData()
  }
}

const handleDateChange = () => {
  generateCustomData()
}

watch(selectedBuilding, () => {
  selectedFloor.value = ''
  if (period.value === 'custom') {
    generateCustomData()
  }
})

watch(viewType, () => {
  if (period.value === 'custom') {
    generateCustomData()
  }
})
</script>

<style scoped>
.page-container {
  padding: 0;
  height: 100%;
}

.chart-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 20px;
  border: 1px solid #f0f2f5;
  background: #ffffff;
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  padding: 8px 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  background: linear-gradient(135deg, #1f2937, #4b5563);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.date-range {
  margin-right: 4px;
}

.custom-select {
  width: 130px;
}

:deep(.custom-select .el-input__wrapper) {
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  box-shadow: none;
}

:deep(.custom-select .el-input__wrapper:hover) {
  border-color: #3b82f6;
}

.period-switch {
  background: #f1f5f9;
  border-radius: 28px;
  padding: 3px;
}

:deep(.el-radio-button__inner) {
  background: transparent;
  border: none;
  color: #64748b;
  font-size: 13px;
  font-weight: 500;
  padding: 6px 16px;
  border-radius: 24px;
  transition: all 0.3s;
}

:deep(.el-radio-button.is-active .el-radio-button__inner) {
  background: #ffffff;
  color: #3b82f6;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.15);
}

.chart-wrapper {
  padding: 8px 0;
}

.pie-chart-container {
  display: flex;
  gap: 24px;
  align-items: flex-start;
  flex-wrap: wrap;
}

.pie-chart {
  flex: 2;
  min-width: 320px;
}

.pie-legend {
  flex: 1;
  min-width: 220px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
  background: #fafcff;
  border-radius: 20px;
}

.pie-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;
}

.pie-title {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.legend-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 280px;
  overflow-y: auto;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: #ffffff;
  border-radius: 12px;
  transition: all 0.3s;
  border: 1px solid #f0f2f5;
}

.legend-item:hover {
  transform: translateX(4px);
  border-color: #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.legend-name {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.legend-value {
  font-size: 13px;
  color: #6b7280;
}

.legend-percent {
  font-size: 13px;
  font-weight: 600;
  color: #10b981;
  min-width: 45px;
  text-align: right;
}

.stats-footer {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f2f5;
}

.stats-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.stat-item {
  background: #fafcff;
  border-radius: 16px;
  padding: 16px;
  transition: all 0.3s;
  border: 1px solid #f0f2f5;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border-color: #e5e7eb;
}

.stat-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.stat-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.stat-name {
  font-size: 14px;
  font-weight: 500;
  color: #4b5563;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.stat-value .unit {
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
}

.stat-progress {
  background: #f1f5f9;
  border-radius: 20px;
  height: 6px;
  margin: 10px 0 8px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 20px;
  transition: width 0.5s ease;
}

.stat-percent {
  font-size: 12px;
  font-weight: 500;
  color: #10b981;
  text-align: right;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-right {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .date-range {
    width: 100%;
  }
  
  .date-range :deep(.el-date-editor) {
    width: 100%;
  }
  
  .pie-chart-container {
    flex-direction: column;
  }
  
  .pie-chart, .pie-legend {
    width: 100%;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>