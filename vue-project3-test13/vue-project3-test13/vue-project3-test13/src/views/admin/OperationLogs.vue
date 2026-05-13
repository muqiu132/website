<template>
  <div style="padding: 10px; height: 100%; display: flex; flex-direction: column;">
    <el-card style="flex: 1; display: flex; flex-direction: column;">
      <template #header>
        <div class="card-header">
          <span>操作日志审计</span>
          <el-button type="primary" @click="exportLogs" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出Excel
          </el-button>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="操作人员">
          <el-input v-model="filters.operator" placeholder="请输入操作人员" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="filters.action" placeholder="请选择操作类型" clearable style="width: 140px">
            <el-option label="登录系统" value="登录系统" />
            <el-option label="处理预警" value="处理预警" />
            <el-option label="派单维修" value="派单维修" />
            <el-option label="添加电器" value="添加电器" />
            <el-option label="删除电器" value="删除电器" />
            <el-option label="发送预警" value="发送预警" />
            <el-option label="导出数据" value="导出数据" />
            <el-option label="查看详情" value="查看详情" />
            <el-option label="修改规则" value="修改规则" />
            <el-option label="完成报修" value="完成报修" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchLogs">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-header">
                <el-icon><Document /></el-icon>
                <span>总操作次数</span>
              </div>
              <div class="stat-value">{{ totalLogs }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-header">
                <el-icon><User /></el-icon>
                <span>操作人员</span>
              </div>
              <div class="stat-value">{{ operatorCount }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-header">
                <el-icon><DataAnalysis /></el-icon>
                <span>今日操作</span>
              </div>
              <div class="stat-value">{{ todayLogs }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-header">
                <el-icon><Clock /></el-icon>
                <span>最近操作</span>
              </div>
              <div class="stat-value" style="font-size: 18px;">{{ latestTime }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 日志表格 -->
      <div class="log-table-wrapper">
        <el-table 
          :data="paginatedLogs" 
          stripe 
          style="width: 100%"
          height="400px"
        >
          <el-table-column prop="time" label="操作时间" min-width="170" align="center">
            <template #default="{ row }">
              <span>{{ formatTime(row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="operator" label="操作人员" min-width="110" align="center" />
          <el-table-column prop="action" label="操作类型" min-width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="getActionType(row.action)" size="small">
                {{ row.action }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="target" label="操作对象" min-width="110" align="center" />
          <el-table-column prop="details" label="操作详情" min-width="260" align="center" />
          <el-table-column prop="ip" label="IP地址" min-width="130" align="center" />
        </el-table>
      </div>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="filteredLogs.length"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx'
import request from '@/utils/request'

const allLogs = ref([])
const exporting = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const filters = ref({
  operator: '',
  action: '',
  dateRange: []
})

// 格式化时间（UTC 转北京时间）
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  // 加 8 小时转北京时间
  date.setHours(date.getHours() + 8)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 从后端获取日志列表
const fetchLogs = async () => {
  loading.value = true
  try {
    const res = await request.get('/operation-logs')
    if (res.code === 200) {
      allLogs.value = res.data
      console.log('日志数据:', allLogs.value)
    }
  } catch (error) {
    console.error('获取日志失败:', error)
    ElMessage.error('获取日志失败，请检查后端')
  } finally {
    loading.value = false
  }
}

// 筛选后的日志
const filteredLogs = computed(() => {
  let logs = allLogs.value
  
  if (filters.value.operator) {
    logs = logs.filter(log => log.operator?.includes(filters.value.operator))
  }
  if (filters.value.action) {
    logs = logs.filter(log => log.action === filters.value.action)
  }
  if (filters.value.dateRange && filters.value.dateRange.length === 2) {
    const start = new Date(filters.value.dateRange[0])
    const end = new Date(filters.value.dateRange[1])
    end.setDate(end.getDate() + 1)
    logs = logs.filter(log => {
      const logTime = new Date(log.createTime)
      return logTime >= start && logTime <= end
    })
  }
  
  return logs
})

// 分页后的日志
const paginatedLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredLogs.value.slice(start, end)
})

// 统计数据
const totalLogs = computed(() => filteredLogs.value.length)
const operatorCount = computed(() => {
  const operators = new Set(allLogs.value.map(log => log.operator))
  return operators.size
})
const todayLogs = computed(() => {
  const today = new Date().toISOString().slice(0, 10)
  return allLogs.value.filter(log => log.createTime?.slice(0, 10) === today).length
})
const latestTime = computed(() => {
  if (allLogs.value.length === 0) return '暂无'
  const time = allLogs.value[0]?.createTime
  return time ? formatTime(time).slice(5, 16) : '暂无'
})

const getActionType = (action) => {
  const types = {
    '登录系统': 'success',
    '处理预警': 'warning',
    '派单维修': 'primary',
    '添加电器': 'info',
    '删除电器': 'danger',
    '发送预警': 'warning',
    '导出数据': 'success',
    '查看详情': 'info',
    '修改规则': 'warning',
    '完成报修': 'success'
  }
  return types[action] || 'info'
}

const searchLogs = () => {
  currentPage.value = 1
  ElMessage.success('查询成功')
}

const resetFilters = () => {
  filters.value = { operator: '', action: '', dateRange: [] }
  currentPage.value = 1
  ElMessage.success('已重置筛选条件')
}

const exportLogs = () => {
  exporting.value = true
  setTimeout(() => {
    try {
      const data = filteredLogs.value.map(log => ({
        '操作时间': formatTime(log.createTime),
        '操作人员': log.operator,
        '操作类型': log.action,
        '操作对象': log.target,
        '操作详情': log.details,
        'IP地址': log.ip
      }))
      
      const ws = XLSX.utils.json_to_sheet(data)
      const wb = XLSX.utils.book_new()
      
      ws['!cols'] = [
        { wch: 20 }, { wch: 12 }, { wch: 12 }, { wch: 15 }, { wch: 40 }, { wch: 15 }
      ]
      
      XLSX.utils.book_append_sheet(wb, ws, '操作日志')
      
      const fileName = `操作日志_${new Date().toISOString().slice(0, 19).replace(/:/g, '-')}.xlsx`
      XLSX.writeFile(wb, fileName)
      
      ElMessage.success(`导出成功，共导出 ${data.length} 条记录`)
    } catch (error) {
      console.error('导出失败:', error)
      ElMessage.error('导出失败，请重试')
    } finally {
      exporting.value = false
    }
  }, 500)
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-form {
  margin-bottom: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-card {
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-content {
  text-align: center;
  width: 100%;
}

.stat-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
  font-size: 13px;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

/* 表格容器 */
.log-table-wrapper {
  flex: 1;
  overflow: hidden;
  min-height: 0;
}

/* 表格固定高度，表头固定 */
:deep(.el-table) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-table__body-wrapper) {
  flex: 1;
  overflow-y: auto;
}

/* 表头固定 */
:deep(.el-table__header-wrapper) {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
}

/* 表格列居中对齐 */
:deep(.el-table__header) th,
:deep(.el-table__body) td {
  text-align: center;
}

/* 自定义滚动条 */
:deep(.el-table__body-wrapper)::-webkit-scrollbar {
  width: 6px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 10px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
</style>