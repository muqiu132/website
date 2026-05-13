<template>
  <div class="dormitories-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>宿舍管理</span>
          <el-input
            v-model="searchText"
            placeholder="搜索宿舍"
            style="width: 200px"
            clearable
          />
        </div>
      </template>
      
      <el-table :data="filteredDorms" stripe>
        <el-table-column prop="building" label="楼栋" width="100" />
        <el-table-column prop="room" label="宿舍号" width="100" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="power" label="当前功率(W)" sortable>
          <template #default="{ row }">
            <el-progress 
              :percentage="(row.power / 2000) * 100" 
              :color="getPowerColor(row.power)"
              :stroke-width="15"
            />
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额(元)" sortable>
          <template #default="{ row }">
            <span :style="{ color: row.balance < 30 ? '#F56C6C' : '#67C23A' }">
              ¥{{ row.balance }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="primary" @click="recharge(row)">充值</el-button>
            <el-button size="small" type="danger" @click="alert(row)">预警</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 宿舍详情对话框 -->
    <el-dialog v-model="showDetail" title="宿舍详情" width="600px">
      <div v-if="selectedDorm">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="楼栋">{{ selectedDorm.building }}</el-descriptions-item>
          <el-descriptions-item label="宿舍号">{{ selectedDorm.room }}</el-descriptions-item>
          <el-descriptions-item label="楼层">{{ selectedDorm.floor }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ getStatusName(selectedDorm.status) }}</el-descriptions-item>
          <el-descriptions-item label="当前功率">{{ selectedDorm.power }}W</el-descriptions-item>
          <el-descriptions-item label="当前电流">{{ selectedDorm.current }}A</el-descriptions-item>
          <el-descriptions-item label="电压">{{ selectedDorm.voltage }}V</el-descriptions-item>
          <el-descriptions-item label="电费余额">¥{{ selectedDorm.balance }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="history-power">
          <h4>近7天用电趋势</h4>
          <v-chart :option="detailChartOption" autoresize style="height: 300px" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { useDormitoryStore } from '@/stores/dormitory'
import { ElMessage } from 'element-plus'

use([CanvasRenderer, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useDormitoryStore()
const searchText = ref('')
const showDetail = ref(false)
const selectedDorm = ref(null)

const filteredDorms = computed(() => {
  if (!searchText.value) return store.dormitories
  return store.dormitories.filter(d => 
    d.building.includes(searchText.value) || 
    d.room.includes(searchText.value)
  )
})

const detailChartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: Array.from({ length: 7 }, (_, i) => {
      const date = new Date()
      date.setDate(date.getDate() - (6 - i))
      return `${date.getMonth() + 1}/${date.getDate()}`
    })
  },
  yAxis: { type: 'value', name: '用电量 (kWh)' },
  series: [{
    data: Array.from({ length: 7 }, () => Math.floor(Math.random() * 800) + 200),
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.3 }
  }]
}))

const getPowerColor = (power) => {
  if (power < 1000) return '#67C23A'
  if (power < 1500) return '#E6A23C'
  return '#F56C6C'
}

const getStatusType = (status) => {
  const types = { normal: 'success', low: 'warning', warning: 'danger', danger: 'danger' }
  return types[status] || 'info'
}

const getStatusName = (status) => {
  const names = { normal: '正常', low: '低电量', warning: '预警', danger: '跳闸' }
  return names[status] || status
}

const viewDetail = (dorm) => {
  selectedDorm.value = dorm
  showDetail.value = true
}

const recharge = (dorm) => {
  ElMessage.info(`正在为 ${dorm.building + dorm.room} 充值`)
}

const alert = (dorm) => {
  ElMessage.warning(`已向 ${dorm.building + dorm.room} 发送预警通知`)
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-power {
  margin-top: 20px;
}

.history-power h4 {
  margin-bottom: 15px;
}
</style>