<template>
  <div style="padding: 20px;">
    <!-- 用电异常通知弹窗 -->
    <el-dialog
      v-model="showAbnormalDialog"
      :title="abnormalTitle"
      width="500px"
      :close-on-click-modal="false"
      :show-close="false"
    >
      <div class="abnormal-content">
        <div class="abnormal-icon" :class="abnormalType">
          <el-icon v-if="abnormalType === 'overload'"><WarningFilled /></el-icon>
          <el-icon v-else-if="abnormalType === 'tripped'"><CircleCloseFilled /></el-icon>
          <el-icon v-else><InfoFilled /></el-icon>
        </div>
        <div class="abnormal-message">{{ abnormalMessage }}</div>
        <div class="abnormal-detail" v-if="abnormalDetail">
          <p><strong>异常详情：</strong>{{ abnormalDetail }}</p>
          <p><strong>处理建议：</strong>{{ abnormalSuggestion }}</p>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="handleAbnormalClose">我知道了</el-button>
        <el-button v-if="abnormalType === 'tripped'" type="success" @click="goToApplyPower">立即申请合闸</el-button>
      </template>
    </el-dialog>

    <!-- 低电量提醒横幅 -->
    <el-alert
      v-if="lowBalanceAlert.show"
      :title="lowBalanceAlert.message"
      :type="lowBalanceAlert.type"
      :closable="true"
      show-icon
      style="margin-bottom: 20px;"
    />
    
    <!-- 实时用电异常横幅 -->
    <el-alert
      v-if="currentAbnormal.show"
      :title="currentAbnormal.title"
      :type="currentAbnormal.type"
      show-icon
      :closable="true"
      style="margin-bottom: 20px;"
      @close="currentAbnormal.show = false"
    />
    
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-header">
              <el-icon><Money /></el-icon>
              <span>当前余额</span>
            </div>
            <div class="stat-value">¥{{ currentDorm.balance }}</div>
            <div class="stat-tip" v-if="currentDorm.balance < 30">
              <el-tag type="danger" size="small">余额不足</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-header">
              <el-icon><Lightning /></el-icon>
              <span>今日用电</span>
            </div>
            <div class="stat-value">{{ todayPower }} kWh</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-header">
              <el-icon><TrendCharts /></el-icon>
              <span>当前功率</span>
            </div>
            <div class="stat-value" :class="{ 'abnormal-power': currentDorm.power > 2000 }">
              {{ currentDorm.power }} W
            </div>
            <el-progress 
              :percentage="(currentDorm.power / 2000) * 100" 
              :color="getPowerColor" 
              :stroke-width="8" 
            />
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-warning" @click="showAlertDetail = true" style="cursor: pointer;">
          <div class="stat-content">
            <div class="stat-header">
              <el-icon><Warning /></el-icon>
              <span>安全预警</span>
              <el-badge :value="alertsCount" :hidden="alertsCount === 0" class="alert-badge" />
            </div>
            <div class="stat-value" :class="{ 'has-alert': alertsCount > 0 }">
              {{ alertsCount }}
            </div>
            <div class="stat-tip" v-if="alertsCount > 0">
              <el-tag type="danger" size="small">点击查看详情</el-tag>
            </div>
            <div class="stat-tip" v-else>
              <el-tag type="success" size="small">暂无预警</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 用电趋势和快捷操作 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用电趋势</span>
              <el-radio-group v-model="chartPeriod" size="small" class="period-switch">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart :option="chartOption" autoresize style="height: 350px" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="action-card">
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="showRecharge = true" class="action-btn">
              <el-icon><Money /></el-icon>
              <span>电费充值</span>
            </el-button>
            <el-button type="warning" @click="showRepair = true" class="action-btn">
              <el-icon><Tools /></el-icon>
              <span>在线报修</span>
            </el-button>
            <el-button type="success" @click="showApplyPower = true" class="action-btn">
              <el-icon><Switch /></el-icon>
              <span>自助合闸</span>
            </el-button>
            <el-button type="info" @click="showDevices = true" class="action-btn">
              <el-icon><Iphone /></el-icon>
              <span>设备管理</span>
            </el-button>
            <el-button type="danger" @click="showBills = true" class="action-btn">
              <el-icon><Document /></el-icon>
              <span>月度账单</span>
            </el-button>
            <el-button type="default" @click="showFeedback = true" class="action-btn">
              <el-icon><ChatLineSquare /></el-icon>
              <span>意见反馈</span>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 报修记录-->
    <el-row style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的报修记录</span>
              <el-button 
              type="primary" 
              size="small" 
              @click="showRepair = true" 
              class="submit-btn"
              >
              <el-icon><Plus /></el-icon>
              <span>提交报修</span>
            </el-button>
          </div>
        </template>
          <el-table :data="myRepairsList" stripe style="width: 100%">
            <el-table-column prop="createTime" label="时间" min-width="140" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
            <el-table-column prop="dormitory" label="宿舍" min-width="100" align="center" />
            <el-table-column prop="type" label="故障类型" min-width="100" align="center">
              <template #default="{ row }">{{ getRepairTypeName(row.type) }}</template>
            </el-table-column>
            <el-table-column prop="description" label="故障描述" min-width="160" align="center" />
            <el-table-column prop="worker" label="维修人员" min-width="100" align="center">
              <template #default="{ row }">
                <span v-if="row.worker">{{ row.worker }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="workerPhone" label="联系方式" min-width="110" align="center">
              <template #default="{ row }">
                <span v-if="row.workerPhone">{{ row.workerPhone }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="scheduledTime" label="预计到达时间" min-width="140" align="center">
              <template #default="{ row }">
                <span v-if="row.scheduledTime">{{ formatDateTime(row.scheduledTime) }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" min-width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="getRepairStatusType(row.status)">
                  {{ getRepairStatusName(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 报修对话框 -->
    <el-dialog v-model="showRepair" title="在线报修" width="600px" destroy-on-close>
      <el-form :model="repairForm" :rules="repairRules" ref="repairFormRef" label-width="100px">
        <el-form-item label="故障类型" prop="type">
          <el-select v-model="repairForm.type" placeholder="请选择故障类型">
            <el-option label="电路故障" value="circuit" />
            <el-option label="电表故障" value="meter" />
            <el-option label="插座损坏" value="socket" />
            <el-option label="照明故障" value="light" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="故障描述" prop="description">
          <el-input 
            v-model="repairForm.description" 
            type="textarea" 
            :rows="4" 
            placeholder="请详细描述故障情况，如：插座无法通电、电表显示异常等..."
          />
        </el-form-item>
        
        <el-form-item label="上传图片">
          <el-upload
            v-model:file-list="repairForm.fileList"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-preview="handleImagePreview"
            :on-remove="handleImageRemove"
            :limit="5"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">
            <el-text size="small" type="info">
                 支持上传jpg、png格式图片,最多5张,单张不超过2MB
            </el-text>
          </div>
        </el-form-item>
        
        <el-form-item label="联系方式" prop="contact">
          <el-input 
            v-model="repairForm.contact" 
            placeholder="请输入手机号，方便维修人员联系您"
          />
        </el-form-item>
      </el-form>
      
      <div v-if="repairForm.previewImage" class="image-preview-dialog">
        <el-image :src="repairForm.previewImage" fit="contain" />
      </div>
      
      <template #footer>
        <el-button @click="showRepair = false">取消</el-button>
        <el-button 
        type="primary" 
        @click="submitRepair" 
        :loading="repairSubmitting"
        class="submit-repair-btn"
        >
        提交报修
      </el-button>
    </template>
  </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px">
      <el-image :src="previewUrl" fit="contain" style="width: 100%;" />
    </el-dialog>

    <el-dialog v-model="showAlertDetail" title="安全预警详情" width="600px">
      <div v-if="alertsCount > 0">
        <div v-for="alert in alertList" :key="alert.id" class="alert-detail-item">
          <div class="alert-detail-header">
            <el-tag :type="getAlertDetailType(alert.type)" size="large">
              {{ getAlertDetailName(alert.type) }}
            </el-tag>
            <span class="alert-detail-time">{{ alert.time }}</span>
          </div>
          <div class="alert-detail-content">
            <p><strong>预警宿舍：</strong>{{ alert.dormitory }}</p>
            <p v-if="alert.power"><strong>异常功率：</strong>{{ alert.power }}W</p>
            <p><strong>预警说明：</strong>{{ getAlertDescription(alert.type, alert.power) }}</p>
            <p><strong>处理建议：</strong>{{ getAlertSuggestion(alert.type) }}</p>
          </div>
        </div>
      </div>
      <div v-else class="no-alert">
        <el-empty description="暂无安全预警，继续保持！" />
      </div>
      <template #footer>
        <el-button type="primary" @click="showAlertDetail = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 我的反馈记录 -->
     <el-row style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的反馈记录</span>
              <el-button 
              type="primary"
              size="small" 
              @click="showFeedback = true" 
              class="submit-btn feedback-btn"
              >
              <el-icon><ChatDotRound /></el-icon>
              <span>提交反馈</span>
            </el-button>
          </div>
        </template>
          <el-table :data="myFeedbacksList" stripe style="width: 100%">
            <el-table-column prop="createTime" label="时间" min-width="150" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
            <el-table-column prop="type" label="反馈类型" min-width="100" align="center">
              <template #default="{ row }">
                {{ { suggestion: '功能建议', problem: '使用问题', complaint: '投诉建议', other: '其他' }[row.type] || row.type }}
              </template>
            </el-table-column>
            <el-table-column prop="content" label="反馈内容" min-width="200" align="center" />
            <el-table-column prop="status" label="状态" min-width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 'pending' ? 'warning' : row.status === 'processing' ? 'info' : 'success'">
                  {{ row.status === 'pending' ? '待处理' : row.status === 'processing' ? '处理中' : '已采纳/已解决' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reply" label="回复内容" min-width="200" align="center">
              <template #default="{ row }">
                <span v-if="row.reply">{{ row.reply }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 月度账单对话框 -->
    <el-dialog v-model="showBills" title="月度账单" width="700px">
      <el-table :data="monthlyBills" stripe>
        <el-table-column prop="month" label="月份" width="120" />
        <el-table-column prop="totalPower" label="总用电量(kWh)" width="140">
          <template #default="{ row }">
            {{ row.totalPower }} kWh
          </template>
        </el-table-column>
        <el-table-column prop="totalCost" label="电费(元)" width="120">
          <template #default="{ row }">
            ¥{{ row.totalCost }}
          </template>
        </el-table-column>
        <el-table-column prop="avgDaily" label="日均用电(kWh)" width="140">
          <template #default="{ row }">
            {{ row.avgDaily }} kWh
          </template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="80" />
      </el-table>
      <template #footer>
        <el-button @click="showBills = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 意见反馈对话框 -->
    <el-dialog v-model="showFeedback" title="意见反馈" width="600px">
     <el-tabs>
       <el-tab-pane label="常见问题">
         <div class="faq-list">
            <el-collapse>
             <el-collapse-item v-for="faq in faqs" :key="faq.id" :title="faq.question">
                <div>{{ faq.answer }}</div>
              </el-collapse-item>
           </el-collapse>
         </div>
       </el-tab-pane>
        <el-tab-pane label="意见反馈">
         <el-form :model="feedbackForm">
           <el-form-item label="反馈类型">
              <el-select v-model="feedbackForm.type">
                <el-option label="功能建议" value="suggestion" />
               <el-option label="使用问题" value="problem" />
               <el-option label="投诉建议" value="complaint" />
               <el-option label="其他" value="other" />
             </el-select>
           </el-form-item>
            <el-form-item label="反馈内容">
              <el-input
                v-model="feedbackForm.content"
                type="textarea"
                :rows="5"
                placeholder="请详细描述您的意见或建议..."
              />
           </el-form-item>
           <el-form-item label="联系方式（选填）">
             <el-input v-model="feedbackForm.contact" placeholder="手机号/邮箱" />
           </el-form-item>
         </el-form>
       </el-tab-pane>
      </el-tabs>
     <template #footer>
      <el-button @click="showFeedback = false">取消</el-button>
      <el-button 
      type="primary" 
      @click="submitFeedback"
      class="submit-feedback-btn"
      >
      提交反馈
    </el-button>
  </template>
</el-dialog>

    <!-- 充值对话框 -->
    <el-dialog v-model="showRecharge" title="电费充值" width="500px">
      <div class="balance-info">当前余额：¥{{ currentDorm.balance }}</div>
      <el-radio-group v-model="rechargeAmount" class="recharge-amounts">
        <el-radio-button :value="20">¥20</el-radio-button>
        <el-radio-button :value="50">¥50</el-radio-button>
        <el-radio-button :value="100">¥100</el-radio-button>
        <el-radio-button :value="200">¥200</el-radio-button>
      </el-radio-group>
      <div class="custom-amount">
        <span>自定义：</span>
        <el-input-number v-model="customAmount" :min="1" :max="1000" />
      </div>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 自助合闸对话框 -->
    <el-dialog v-model="showApplyPower" title="自助合闸申请" width="500px">
      <el-alert
        title="注意"
        type="warning"
        description="请确认已移除违规电器，消除安全隐患后申请恢复供电"
        show-icon
      />
      <div style="margin-top: 20px; text-align: center;">
        <el-button type="primary" @click="applyPower" :loading="applying">确认申请恢复供电</el-button>
      </div>
      <div v-if="countdown > 0" style="text-align: center; margin-top: 15px; font-size: 18px; color: #409EFF;">
        恢复供电倒计时：{{ countdown }} 秒
      </div>
    </el-dialog>

    <!-- 设备管理对话框 -->
    <el-dialog v-model="showDevices" title="设备管理" width="600px">
      <el-table :data="myDevices" stripe>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="power" label="功率(W)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="deleteDevice(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 15px;">
        <el-input v-model="newDeviceName" placeholder="设备名称" style="width: 200px" />
        <el-input-number v-model="newDevicePower" :min="1" :max="2000" style="margin: 0 10px" />
        <el-button type="primary" @click="addDevice">添加设备</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { ElMessage } from 'element-plus'
import { useDormitoryStore } from '/src/stores/dormitory.js'
import * as echarts from 'echarts'
import request from '@/utils/request'

use([CanvasRenderer, LineChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const store = useDormitoryStore()
const dormitories = computed(() => store.dormitories)
const currentDorm = ref({
  balance: 0,
  power: 0,
  status: 'normal',
  dorm_id: ''
})

const fetchDormData = async () => {
  try {
    const userStr = localStorage.getItem('user')
    if (!userStr) return
    
    const userInfo = JSON.parse(userStr)
    const dormId = userInfo.dorm_id
    
    const res = await request.get('/dormitory/electricity', {
      params: { dormId: dormId }
    })
    console.log('res 完整结构:', JSON.stringify(res))
    console.log('fetchDormData 返回的 res:', res)
    if (res.code === 200) {
      currentDorm.value = {
        dorm_id: dormId,
        balance: res.data.balance,
        power: res.data.power,
        status: res.data.status || 'normal'
      }
      console.log('获取宿舍数据成功:', currentDorm.value)
    } else {
      console.error('获取宿舍数据失败:', res.message)
    }
  } catch (error) {
    console.error('获取数据失败', error)
  }
}
const alertList = ref([])
const alerts = computed(() => store.alerts)
const alertsCount = ref(0)
const fetchAlertsCount = async () => {
  try {
    const res = await request.get('/dormitory/alerts')
    if (res.code === 200) {
      alertsCount.value = res.data.length
      alertList.value = res.data
    }
  } catch (error) {
    console.error('获取预警数量失败:', error)
  }
}
const myRepairs = computed(() => store.repairs)
const monthlyBills = ref([])
const faqs = computed(() => store.faqs)

const repairFormRef = ref()
const repairSubmitting = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')

const repairForm = ref({
  type: '',
  description: '',
  fileList: [],
  contact: '',
  images: []
})

const repairRules = {
  type: [{ required: true, message: '请选择故障类型', trigger: 'change' }],
  description: [{ required: true, message: '请填写故障描述', trigger: 'blur' }]
}

const handleImageChange = (file, fileList) => {
  const isImage = file.raw.type === 'image/jpeg' || file.raw.type === 'image/png'
  if (!isImage) {
    ElMessage.error('只能上传jpg或png格式的图片！')
    return false
  }
  
  const isLt2M = file.raw.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB！')
    return false
  }
  
  const reader = new FileReader()
  reader.onload = (e) => {
    repairForm.value.images.push({
      name: file.name,
      url: e.target.result,
      size: file.raw.size
    })
  }
  reader.readAsDataURL(file.raw)
  
  repairForm.value.fileList = fileList
  return true
}

const handleImagePreview = (file) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

const handleImageRemove = (file, fileList) => {
  const index = repairForm.value.images.findIndex(img => img.name === file.name)
  if (index !== -1) {
    repairForm.value.images.splice(index, 1)
  }
  repairForm.value.fileList = fileList
}

const beforeUpload = (file) => {
  return false
}

const showAbnormalDialog = ref(false)
const abnormalType = ref('')
const abnormalTitle = ref('')
const abnormalMessage = ref('')
const abnormalDetail = ref('')
const abnormalSuggestion = ref('')
const currentAbnormal = ref({ show: false, title: '', type: '' })

let lastPower = 300
let lastAlertTime = 0

const simulatePower = () => {
  const hour = new Date().getHours()
  let targetPower = 300
  let isOverload = false
  
  if (hour >= 0 && hour < 6) {
    targetPower = 200 + Math.random() * 100
  } else if (hour >= 6 && hour < 8) {
    targetPower = 400 + Math.random() * 200
  } else if (hour >= 8 && hour < 12) {
    targetPower = 250 + Math.random() * 150
  } else if (hour >= 12 && hour < 14) {
    targetPower = 600 + Math.random() * 300
  } else if (hour >= 14 && hour < 18) {
    targetPower = 300 + Math.random() * 200
  } else if (hour >= 18 && hour < 23) {
    const rand = Math.random()
    if (rand < 0.12) {
      targetPower = 2100 + Math.random() * 500
      isOverload = true
    } else if (rand < 0.25) {
      targetPower = 1500 + Math.random() * 500
    } else {
      targetPower = 800 + Math.random() * 500
    }
  } else {
    targetPower = 500 + Math.random() * 300
  }
  
  let change = targetPower - lastPower
  if (Math.abs(change) > 150) {
    change = change > 0 ? 150 : -150
  }
  let newPower = lastPower + change
  
  if (newPower < 100) newPower = 100
  if (newPower > 2600) newPower = 2600
  
  lastPower = newPower
  currentDorm.value.power = Math.floor(newPower)
  
  const now = Date.now()
  if (currentDorm.value.power > 2000 && (now - lastAlertTime) > 30000) {
    lastAlertTime = now
    addOverloadAlert(currentDorm.value.power)
  }
}

const addOverloadAlert = async (power) => {
  const now = new Date()
  const alertDate = now.toISOString().slice(0, 10)
  
  const newAlert = {
    id: Date.now(),
    dormitory: currentDorm.value.dorm_id,
    type: 'overload',
    power: power,
    time: now.toLocaleString(),
    status: 'pending'
  }
  
  store.alerts.unshift(newAlert)
  
  try {
    await request.post('/dormitory/alerts/record', {
      dormitory: currentDorm.value.dorm_id,
      type: 'overload',
      power: power,
      alertDate: alertDate
    })
    ElMessage.warning(`⚠️ 检测到用电过载！当前功率 ${power}W，请及时处理！`)
    console.log(`[预警] ${newAlert.time} - ${newAlert.dormitory} 过载 ${power}W`)
  } catch (error) {
    console.error('记录预警失败:', error)
  }
}

let lastOverloadPower = 0
const checkOverload = (power) => {
  if (power > 2000 && lastOverloadPower <= 2000) {
    showAbnormalNotification('overload', power)
    setTimeout(() => {
      triggerTripped(power)
    }, 3000)
  }
  if (power < 1800 && currentDorm.value.status === 'danger') {
    currentDorm.value.status = 'normal'
    currentAbnormal.value.show = false
  }
  lastOverloadPower = power
}

watch(() => currentDorm.value.power, (newPower) => {
  checkOverload(newPower)
})

const triggerTripped = (power) => {
  if (currentDorm.value.status !== 'danger') {
    currentDorm.value.status = 'danger'
    showAbnormalNotification('tripped', power)
  }
}

const showAbnormalNotification = (type, power) => {
  if (type === 'overload') {
    abnormalType.value = 'overload'
    abnormalTitle.value = '⚠️ 用电过载预警'
    abnormalMessage.value = '检测到用电功率过高！'
    abnormalDetail.value = `当前功率 ${power}W 超过安全阈值 2000W,存在安全隐患。`
    abnormalSuggestion.value = '请立即关闭大功率电器,系统将在3秒后自动跳闸保护。'
    currentAbnormal.value = {
      show: true,
      title: `⚠️ 用电过载预警！当前功率 ${power}W,请立即关闭大功率电器!`,
      type: 'error'
    }
  } else if (type === 'tripped') {
    abnormalType.value = 'tripped'
    abnormalTitle.value = '⚠️ 跳闸通知'
    abnormalMessage.value = '宿舍已自动断电！'
    abnormalDetail.value = '由于检测到用电过载或违规电器使用，系统已自动跳闸保护。'
    abnormalSuggestion.value = '请移除违规电器后，点击"自助合闸"申请恢复供电。'
    currentAbnormal.value = {
      show: true,
      title: '⚠️ 跳闸通知！宿舍已自动断电，请移除违规电器后申请合闸。',
      type: 'error'
    }
    console.log(`[预警] ${new Date().toLocaleString()} - 宿舍跳闸，功率: ${power}W`)
    store.addAlert({
      dormitory: currentDorm.value.dorm_id || '未知宿舍',
      type: 'tripped',
      power: power,
      time: new Date().toLocaleString()
    })
  }
  showAbnormalDialog.value = true
}

const applyPower = () => {
  applying.value = true
  setTimeout(() => {
    ElMessage.success('验证通过,30秒后恢复供电')
    countdown.value = 30
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
        ElMessage.success('供电已恢复')
        currentDorm.value.status = 'normal'
        currentAbnormal.value.show = false
        currentDorm.value.power = 500
        lastPower = 500
      }
    }, 1000)
    applying.value = false
    showApplyPower.value = false
  }, 2000)
}

const handleAbnormalClose = () => {
  showAbnormalDialog.value = false
}

const goToApplyPower = () => {
  showAbnormalDialog.value = false
  showApplyPower.value = true
}

watch(() => currentDorm.value.power, (newPower) => {
  checkOverload(newPower)
})

const chartPeriod = ref('week')
const showRecharge = ref(false)
const showRepair = ref(false)
const showApplyPower = ref(false)
const showDevices = ref(false)
const showBills = ref(false)
const showFeedback = ref(false)
const showAlertDetail = ref(false)
const rechargeAmount = ref(50)
const customAmount = ref(null)
const applying = ref(false)
const countdown = ref(0)

const feedbackForm = ref({ type: 'suggestion', content: '', contact: '' })
const myDevices = ref([])
const newDeviceName = ref('')
const newDevicePower = ref(0)

// 格式化时间（加 8 小时转北京时间）
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  date.setHours(date.getHours() + 8)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}
const todayPower = computed(() => {
  const power = currentDorm.value.power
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

const getAlertDetailType = (type) => {
  const types = { overload: 'danger', high_power: 'warning', low_balance: 'info', tripped: 'danger' }
  return types[type] || 'info'
}

const getAlertDetailName = (type) => {
  const names = { overload: '过载预警', high_power: '大功率电器预警', low_balance: '低电量预警', tripped: '跳闸预警' }
  return names[type] || type
}

const getAlertDescription = (type, power) => {
  if (type === 'overload') {
    return `检测到功率过高 (${power}W)，超过安全阈值 (2000W)，存在安全隐患。`
  } else if (type === 'high_power') {
    return `检测到大功率电器使用 (${power}W)，疑似违规电器，请及时处理。`
  } else if (type === 'low_balance') {
    return `电费余额不足，请及时充值避免断电影响正常用电。`
  } else if (type === 'tripped') {
    return `由于用电过载或违规电器使用，系统已自动跳闸断电保护。`
  }
  return '请及时处理预警信息。'
}

const getAlertSuggestion = (type) => {
  if (type === 'overload') {
    return '请关闭部分大功率电器，等待5分钟后系统自动恢复供电。'
  } else if (type === 'high_power') {
    return '请立即停止使用违规电器，移除后点击"自助合闸"申请恢复供电。'
  } else if (type === 'low_balance') {
    return '请点击"电费充值"按钮进行充值，避免断电影响正常用电。'
  } else if (type === 'tripped') {
    return '请移除违规电器后，点击"自助合闸"申请恢复供电。'
  }
  return '请联系管理员处理。'
}

const lowBalanceAlert = computed(() => {
  const check = store.checkLowBalance(currentDorm.value.balance)
  if (check.isLow) {
    return {
      show: true,
      message: check.message,
      type: check.level === 'danger' ? 'error' : 'warning'
    }
  }
  return { show: false, message: '', type: '' }
})

watch(() => currentDorm.value.balance, (newBalance, oldBalance) => {
  if (newBalance < 30 && newBalance !== oldBalance) {
    ElMessage.warning('电费余额不足30元,请及时充值避免断电！')
  }
  if (newBalance <= 0) {
    ElMessage.error('电费已欠费,请立即充值恢复供电！')
  }
})

const chartOption = computed(() => {
  let data = []
  if (chartPeriod.value === 'day') {
    const hourPattern = [280, 250, 230, 220, 240, 450, 680, 850, 920, 880, 780, 720, 
                   680, 650, 620, 650, 780, 950, 1150, 1250, 1180, 980, 750, 520]
    data = hourPattern.map(h => h + Math.floor(Math.random() * 60 - 30))
    return {
      tooltip: { trigger: 'axis' },
      grid: { left: '8%', right: '5%', top: '15%', bottom: '8%', containLabel: true },
      xAxis: { type: 'category', data: Array.from({ length: 24 }, (_, i) => `${i}:00`) },
      yAxis: { type: 'value', name: '用电量 (W)' },
      series: [{ data: data, type: 'line', smooth: true, areaStyle: { opacity: 0.3 } }]
    }
  } else if (chartPeriod.value === 'week') {
    data = [1250, 1320, 1480, 1350, 1520, 1680, 1450]
    return {
      tooltip: { trigger: 'axis' },
      grid: { left: '8%', right: '5%', top: '15%', bottom: '8%', containLabel: true },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
      yAxis: { type: 'value', name: '用电量 (kWh)' },
      series: [{ data: data, type: 'bar', itemStyle: { borderRadius: [6, 6, 0, 0] } }]
    }
  } else {
    for (let i = 1; i <= 30; i++) {
      let base = 800
      if (i < 7) base = 700 + i * 30
      if (i < 20) base = 900 + (i - 7) * 20
      else base = 1300 - (i - 20) * 40
      data.push(Math.floor(base + (Math.random() * 100 - 50)))
    }
    return {
      tooltip: { trigger: 'axis' },
      grid: { left: '8%', right: '5%', top: '15%', bottom: '8%', containLabel: true },
      xAxis: { type: 'category', data: Array.from({ length: 30 }, (_, i) => `${i + 1}日`) },
      yAxis: { type: 'value', name: '用电量 (kWh)' },
      series: [{ data: data, type: 'line', smooth: true, areaStyle: { opacity: 0.3 } }]
    }
  }
})

const getPowerColor = computed(() => {
  const percent = (currentDorm.value.power / 2000) * 100
  if (percent < 50) return '#67C23A'
  if (percent < 75) return '#E6A23C'
  return '#F56C6C'
})

const getRepairTypeName = (type) => {
  const types = { circuit: '电路故障', meter: '电表故障', socket: '插座损坏', light: '照明故障', other: '其他' }
  return types[type] || type
}

const getRepairStatusName = (status) => {
  const names = { pending: '待处理', processing: '处理中', completed: '已完成' }
  return names[status] || status
}

const getRepairStatusType = (status) => {
  const types = { pending: 'danger', processing: 'warning', completed: 'success' }
  return types[status] || 'info'
}

const submitRepair = async () => {
  await repairFormRef.value.validate(async (valid) => {
    if (valid) {
      repairSubmitting.value = true
      
      const userStr = localStorage.getItem('user')
      if (!userStr) {
        ElMessage.error('请重新登录')
        repairSubmitting.value = false
        return
      }
      const userInfo = JSON.parse(userStr)
      
      try {
        const repairData = {
          studentName: userInfo.name || userInfo.username,
          dormitoryNo: userInfo.dorm_id,
          description: repairForm.value.description,
          phone: repairForm.value.contact,
          type: repairForm.value.type,
          images: repairForm.value.images.length > 0 ? JSON.stringify(repairForm.value.images) : null,
          status: 'pending'
        }
        
        const res = await request.post('/repairs', repairData)
        
        if (res.code === 200) {
          ElMessage.success('报修提交成功！我们会尽快安排维修人员处理。')
          repairForm.value = { type: '', description: '', fileList: [], contact: '', images: [] }
          showRepair.value = false
          await fetchMyRepairs()
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (error) {
        console.error('提交报修失败:', error)
        ElMessage.error('提交失败，请稍后重试')
      } finally {
        repairSubmitting.value = false
      }
    }
  })
}

const myRepairsList = ref([])

const fetchMyRepairs = async () => {
  try {
    const userStr = localStorage.getItem('user')
    if (!userStr) return
    
    const userInfo = JSON.parse(userStr)
    const dormId = userInfo.dorm_id
    
    const res = await request.get('/repairs')
    if (res.code === 200) {
      myRepairsList.value = res.data.filter(r => r.dormitoryNo === dormId)
      console.log('报修记录:', myRepairsList.value)
    }
  } catch (error) {
    console.error('获取报修记录失败:', error)
  }
}

const handleRecharge = async () => {
  const amount = customAmount.value || rechargeAmount.value
  if (!amount || amount <= 0) {
    ElMessage.warning('请选择或输入充值金额')
    return
  }
  
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.error('请重新登录')
    return
  }
  const userInfo = JSON.parse(userStr)
  const dormId = userInfo.dorm_id
  
  try {
    const res = await request.post('/dormitory/recharge', {
      dormId: dormId,
      amount: amount
    })
    
    if (res.code === 200) {
      currentDorm.value.balance = res.data.balance
      ElMessage.success(`充值成功！到账 ¥${amount}，当前余额 ¥${res.data.balance}`)
      showRecharge.value = false
      customAmount.value = null
      rechargeAmount.value = 50
    } else {
      ElMessage.error(res.message || '充值失败')
    }
  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值失败，请稍后重试')
  }
}

const submitFeedback = async () => {
  if (!feedbackForm.value.content) {
    ElMessage.warning('请填写反馈内容')
    return
  }
  
  const userStr = localStorage.getItem('user')
  if (!userStr) {
    ElMessage.error('请重新登录')
    return
  }
  const userInfo = JSON.parse(userStr)
  
  try {
    const feedbackData = {
      dormitoryNo: userInfo.dorm_id,
      studentName: userInfo.name || userInfo.username,
      type: feedbackForm.value.type,
      content: feedbackForm.value.content,
      contact: feedbackForm.value.contact || ''
    }
    
    console.log('提交反馈数据:', feedbackData)
    
    const res = await request.post('/feedback', feedbackData)
    
    if (res.code === 200) {
      ElMessage.success('反馈提交成功，感谢您的建议！')
      showFeedback.value = false
      feedbackForm.value = { type: 'suggestion', content: '', contact: '' }
      await fetchMyFeedbacks()
    } else {
      ElMessage.error(res.message || '提交失败')
    }
  } catch (error) {
    console.error('提交反馈失败:', error)
    if (error.response) {
      console.error('后端返回:', error.response.data)
      ElMessage.error(error.response.data.message || '提交失败')
    } else {
      ElMessage.error('提交失败，请稍后重试')
    }
  }
}

const myFeedbacksList = ref([])

const fetchMyFeedbacks = async () => {
  try {
    const userStr = localStorage.getItem('user')
    if (!userStr) return
    
    const userInfo = JSON.parse(userStr)
    const dormId = userInfo.dorm_id
    
    const res = await request.get(`/feedback/dormitory/${dormId}`)
    if (res.code === 200) {
      myFeedbacksList.value = res.data
      console.log('反馈记录:', myFeedbacksList.value)
    }
  } catch (error) {
    console.error('获取反馈记录失败:', error)
  }
}

const addDevice = () => {
  if (newDeviceName.value && newDevicePower.value) {
    const newDevice = { 
      id: Date.now(), 
      name: newDeviceName.value, 
      power: newDevicePower.value,
      addedBy: `${currentDorm.value.building}${currentDorm.value.room}`
    }
    myDevices.value.push(newDevice)
    store.addDeviceToLibrary(newDevice)
    ElMessage.success('设备添加成功')
    newDeviceName.value = ''
    newDevicePower.value = 0
  }
}

const deleteDevice = (id) => {
  myDevices.value = myDevices.value.filter(d => d.id !== id)
  ElMessage.success('删除成功')
}

let powerInterval 

const fetchMonthlyBills = async () => {
  try {
    const userStr = localStorage.getItem('user')
    if (!userStr) return
    
    const userInfo = JSON.parse(userStr)
    const dormId = userInfo.dorm_id
    
    const res = await request.get(`/dormitory/bills`, {
      params: { dormitoryNo: dormId }
    })
    
    if (res.code === 200) {
      monthlyBills.value = res.data
      console.log('月度账单:', monthlyBills.value)
    }
  } catch (error) {
    console.error('获取月度账单失败:', error)
  }
}

onMounted(() => {
  fetchAlertsCount()
  fetchMonthlyBills()
  fetchMyFeedbacks()
  fetchMyRepairs()
  fetchDormData()
  store.initMockData()
  powerInterval = setInterval(simulatePower, 10000)
})

onUnmounted(() => {
  if (powerInterval) clearInterval(powerInterval)
})
</script>


<style scoped>
.stat-card {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.stat-card-warning:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-content {
  text-align: center;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
}

.stat-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 12px;
}

.alert-badge {
  margin-left: 5px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.stat-value.has-alert {
  color: #F56C6C;
  animation: pulse 1s ease-in-out infinite;
}

.stat-value.abnormal-power {
  color: #F56C6C;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

.stat-tip {
  font-size: 12px;
  margin-top: 5px;
}

.chart-card,
.action-card {
  height: 560px;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 14px;
  flex: 1;
  justify-content: center;
  padding: 16px 0;
}

.action-btn {
  width: 100%;
  height: 56px;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin: 0;
  border-radius: 14px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  letter-spacing: 0.3px;
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.25);
}

/* 按钮光效 */
.action-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.action-btn:hover::before {
  left: 100%;
}

.action-btn .el-icon {
  font-size: 18px;
  transition: all 0.25s ease;
}

.action-btn:hover .el-icon {
  transform: scale(1.05);
}

.action-btn span {
  transition: all 0.25s ease;
}

.action-btn:hover span {
  transform: translateX(2px);
}

/* 电费充值按钮 */
.action-btn:nth-child(1) {
  background: rgba(139, 92, 246, 0.2);
  border-color: rgba(139, 92, 246, 0.4);
  color: #7c3aed;
}

.action-btn:nth-child(1):hover {
  background: rgba(139, 92, 246, 0.3);
  border-color: rgba(139, 92, 246, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.2);
  color: #8b5cf6;
}

/* 在线报修按钮 */
.action-btn:nth-child(2) {
  background: rgba(236, 72, 154, 0.2);
  border-color: rgba(236, 72, 154, 0.4);
  color: #db2777;
}

.action-btn:nth-child(2):hover {
  background: rgba(236, 72, 154, 0.3);
  border-color: rgba(236, 72, 154, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(236, 72, 154, 0.2);
  color: #ec489a;
}

/* 自助合闸按钮 */
.action-btn:nth-child(3) {
  background: rgba(6, 182, 212, 0.2);
  border-color: rgba(6, 182, 212, 0.4);
  color: #0891b2;
}

.action-btn:nth-child(3):hover {
  background: rgba(6, 182, 212, 0.3);
  border-color: rgba(6, 182, 212, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(6, 182, 212, 0.2);
  color: #06b6d4;
}

/* 设备管理按钮 */
.action-btn:nth-child(4) {
  background: rgba(16, 185, 129, 0.2);
  border-color: rgba(16, 185, 129, 0.4);
  color: #059669;
}

.action-btn:nth-child(4):hover {
  background: rgba(16, 185, 129, 0.3);
  border-color: rgba(16, 185, 129, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.2);
  color: #10b981;
}

/* 月度账单按钮 */
.action-btn:nth-child(5) {
  background: rgba(245, 158, 11, 0.2);
  border-color: rgba(245, 158, 11, 0.4);
  color: #d97706;
}

.action-btn:nth-child(5):hover {
  background: rgba(245, 158, 11, 0.3);
  border-color: rgba(245, 158, 11, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.2);
  color: #f59e0b;
}

/* 意见反馈按钮 */
.action-btn:nth-child(6) {
  background: rgba(100, 116, 139, 0.2);
  border-color: rgba(100, 116, 139, 0.4);
  color: #475569;
}

.action-btn:nth-child(6):hover {
  background: rgba(100, 116, 139, 0.3);
  border-color: rgba(100, 116, 139, 0.6);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.2);
  color: #64748b;
}

/* 科技感提交按钮 */
.submit-btn {
  background: linear-gradient(135deg, #5ed390 0%, #397b5b 100%);
  border: none;
  color: white;
  padding: 8px 18px;
  border-radius: 24px;
  font-weight: 500;
  font-size: 13px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  gap: 6px;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.submit-btn:hover::before {
  left: 100%;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.submit-btn .el-icon {
  font-size: 14px;
  transition: transform 0.3s ease;
}

.submit-btn:hover .el-icon {
  transform: rotate(90deg);
}

/* 反馈按钮独特风格 */
.feedback-btn {
  background: linear-gradient(135deg, #8cc6d1 0%, #a1ebbb 100%);
}

.feedback-btn:hover {
  box-shadow: 0 6px 20px rgba(161, 140, 209, 0.4);
}

.recharge-amounts {
  display: flex;
  justify-content: space-around;
  margin: 20px 0;
}

.custom-amount {
  margin-top: 15px;
  text-align: center;
}

.balance-info {
  text-align: center;
  font-size: 18px;
  margin-bottom: 20px;
  color: #409EFF;
}

.faq-list {
  max-height: 400px;
  overflow-y: auto;
}

.alert-detail-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  background: #fafafa;
}

.alert-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.alert-detail-time {
  font-size: 12px;
  color: #909399;
}

.alert-detail-content {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
}

.alert-detail-content p {
  margin: 8px 0;
}

.no-alert {
  padding: 40px 0;
}

.abnormal-content {
  text-align: center;
  padding: 20px;
}

.abnormal-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.abnormal-icon.overload {
  color: #E6A23C;
}

.abnormal-icon.tripped {
  color: #F56C6C;
}

/* 日/周/月切换按钮 - 绿色科技风 */
.period-switch {
  background: rgba(16, 185, 129, 0.08);
  border-radius: 32px;
  padding: 3px;
  backdrop-filter: blur(4px);
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.period-switch :deep(.el-radio-button__inner) {
  background: transparent;
  border: none;
  color: #6b7280;
  font-weight: 500;
  font-size: 13px;
  padding: 6px 20px;
  border-radius: 28px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.period-switch :deep(.el-radio-button__inner::before) {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(16, 185, 129, 0.2);
  transform: translate(-50%, -50%);
  transition: width 0.4s ease, height 0.4s ease;
}

.period-switch :deep(.el-radio-button__inner:hover::before) {
  width: 100%;
  height: 100%;
}

.period-switch :deep(.el-radio-button__inner:hover) {
  color: #10b981;
}

.period-switch :deep(.el-radio-button.is-active .el-radio-button__inner) {
  background: linear-gradient(135deg, #10b981, #34d399);
  color: white;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.3);
}

.period-switch :deep(.el-radio-button.is-active .el-radio-button__inner::before) {
  display: none;
}

.period-switch :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: 28px 0 0 28px;
}

.period-switch :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 0 28px 28px 0;
}

.period-switch :deep(.el-radio-button:first-child.is-active .el-radio-button__inner) {
  border-radius: 28px 0 0 28px;
}

.period-switch :deep(.el-radio-button:last-child.is-active .el-radio-button__inner) {
  border-radius: 0 28px 28px 0;
}

/* 提交报修按钮颜色 */
.submit-repair-btn {
  background: linear-gradient(135deg, #5ed390 0%, #397b5b 100%) !important;
  border: none !important;
  transition: all 0.3s ease !important;
}

.submit-repair-btn:hover {
  background: linear-gradient(135deg, #8cc6d1 0%, #a1ebbb 100%) !important;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4) !important;
}

/* 提交反馈按钮颜色 */
.submit-feedback-btn {
  background: linear-gradient(135deg, #8cc6d1 0%, #a1ebbb 100%) !important;
  border: none !important;
  transition: all 0.3s ease !important;
}

.submit-feedback-btn:hover {
  background: linear-gradient(135deg, #5ed390 0%, #397b5b 100%) !important;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.4) !important;
}

.abnormal-message {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 15px;
}

.abnormal-detail {
  text-align: left;
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  margin-top: 15px;
}

.abnormal-detail p {
  margin: 8px 0;
  line-height: 1.6;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  margin-left: 2em;
}

.repair-images {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
}

.more-images {
  font-size: 12px;
  color: #909399;
}

.image-preview-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}
</style>
