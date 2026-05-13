<template>
  <div class="electricity-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用电详情</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="small"
          />
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="日用电" name="daily">
          <v-chart :option="dailyOption" autoresize style="height: 400px" />
        </el-tab-pane>
        <el-tab-pane label="周用电" name="weekly">
          <v-chart :option="weeklyOption" autoresize style="height: 400px" />
        </el-tab-pane>
        <el-tab-pane label="月用电" name="monthly">
          <v-chart :option="monthlyOption" autoresize style="height: 400px" />
        </el-tab-pane>
      </el-tabs>
      
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-label">本月用电</div>
          <div class="stat-value">{{ monthlyTotal }} kWh</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">本月电费</div>
          <div class="stat-value">¥{{ monthlyCost }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">日均用电</div>
          <div class="stat-value">{{ dailyAvg }} kWh</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">峰值功率</div>
          <div class="stat-value">{{ peakPower }} W</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'

use([CanvasRenderer, LineChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const activeTab = ref('daily')
const dateRange = ref([])

// 模拟数据
const dailyData = Array.from({ length: 24 }, (_, i) => ({
  hour: `${i}:00`,
  power: Math.floor(Math.random() * 800) + 200
}))

const weeklyData = Array.from({ length: 7 }, (_, i) => {
  const date = new Date()
  date.setDate(date.getDate() - (6 - i))
  return {
    date: `${date.getMonth() + 1}/${date.getDate()}`,
    power: Math.floor(Math.random() * 1500) + 500
  }
})

const monthlyData = Array.from({ length: 30 }, (_, i) => ({
  day: `${i + 1}日`,
  power: Math.floor(Math.random() * 2000) + 800
}))

const dailyOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: dailyData.map(d => d.hour) },
  yAxis: { type: 'value', name: '用电量 (W)' },
  series: [{
    data: dailyData.map(d => d.power),
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.3 },
    lineStyle: { color: '#409EFF' }
  }]
}))

const weeklyOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: weeklyData.map(d => d.date) },
  yAxis: { type: 'value', name: '用电量 (kWh)' },
  series: [{
    data: weeklyData.map(d => d.power),
    type: 'bar',
    itemStyle: { color: '#67C23A' }
  }]
}))

const monthlyOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: monthlyData.map(d => d.day) },
  yAxis: { type: 'value', name: '用电量 (kWh)' },
  series: [{
    data: monthlyData.map(d => d.power),
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.3 }
  }]
}))

const monthlyTotal = computed(() => monthlyData.reduce((sum, d) => sum + d.power, 0))
const monthlyCost = computed(() => (monthlyTotal.value * 0.6).toFixed(2))
const dailyAvg = computed(() => (monthlyTotal.value / 30).toFixed(1))
const peakPower = computed(() => Math.max(...dailyData.map(d => d.power)))
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
</style>