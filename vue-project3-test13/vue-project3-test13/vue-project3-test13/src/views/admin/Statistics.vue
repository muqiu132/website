<template>
  <div class="statistics-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据统计</span>
          <el-date-picker
            v-model="dateRange"
            type="monthrange"
            range-separator="至"
            start-placeholder="开始月份"
            end-placeholder="结束月份"
          />
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <h3>各楼栋用电对比</h3>
            <v-chart :option="buildingOption" autoresize style="height: 350px" />
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <h3>预警类型分布</h3>
            <v-chart :option="alertOption" autoresize style="height: 350px" />
          </div>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <div class="chart-container">
            <h3>用电趋势预测</h3>
            <v-chart :option="trendOption" autoresize style="height: 350px" />
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <h3>节能成效</h3>
            <div class="eco-stats">
              <div class="eco-item">
                <div class="eco-value">{{ totalSaving }} kWh</div>
                <div class="eco-label">累计节电</div>
              </div>
              <div class="eco-item">
                <div class="eco-value">{{ carbonReduction }} kg</div>
                <div class="eco-label">碳减排</div>
              </div>
              <div class="eco-item">
                <div class="eco-value">{{ treesPlanted }}</div>
                <div class="eco-label">相当于植树</div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useDormitoryStore } from '@/stores/dormitory'

use([CanvasRenderer, LineChart, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useDormitoryStore()
const dateRange = ref([])

const buildingOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: ['A栋', 'B栋', 'C栋', 'D栋', 'E栋'] },
  yAxis: { type: 'value', name: '用电量 (kWh)' },
  series: [{
    data: [12500, 9800, 15600, 8700, 11200],
    type: 'bar',
    itemStyle: { color: '#409EFF' }
  }]
}))

const alertOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { orient: 'vertical', left: 'left' },
  series: [{
    type: 'pie',
    radius: '50%',
    data: [
      { value: 45, name: '过载', itemStyle: { color: '#F56C6C' } },
      { value: 28, name: '大功率电器', itemStyle: { color: '#E6A23C' } },
      { value: 32, name: '低电量', itemStyle: { color: '#409EFF' } }
    ]
  }]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月'] },
  yAxis: { type: 'value', name: '用电量 (kWh)' },
  series: [
    {
      name: '实际用电',
      data: [12500, 13200, 12800, 13500, 14200, 13800],
      type: 'line'
    },
    {
      name: '预测用电',
      data: [12300, 13000, 12600, 13300, 14000, 13600],
      type: 'line',
      lineStyle: { type: 'dashed' }
    }
  ]
}))

const totalSaving = computed(() => 12580)
const carbonReduction = computed(() => (totalSaving.value * 0.785).toFixed(0))
const treesPlanted = computed(() => (carbonReduction.value / 18).toFixed(0))
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
}

.chart-container h3 {
  margin-bottom: 15px;
  font-size: 16px;
}

.eco-stats {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 300px;
}

.eco-item {
  text-align: center;
}

.eco-value {
  font-size: 36px;
  font-weight: bold;
  color: #67C23A;
}

.eco-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}
</style>