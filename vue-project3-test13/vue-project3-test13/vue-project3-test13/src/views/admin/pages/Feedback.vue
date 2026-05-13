<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📝 意见反馈管理</span>
          <el-button type="primary" size="small" @click="fetchFeedbacks">刷新</el-button>
        </div>
      </template>
      <div class="feedback-table-container">
        <el-table 
          :data="feedbacks" 
          stripe 
          style="width: 100%" 
          :row-style="{ height: '70px' }"
          height="500px"
        >
          <el-table-column label="时间" min-width="160" align="center">
  <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
</el-table-column>
          <el-table-column prop="dormitoryNo" label="宿舍" min-width="100" align="center" />
          <el-table-column prop="type" label="反馈类型" min-width="110" align="center">
            <template #default="{ row }">
              <el-tag :type="getTypeTag(row.type)" size="small">
                {{ getTypeName(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="反馈内容" min-width="220" align="center" />
          <el-table-column prop="contact" label="联系方式" min-width="130" align="center">
            <template #default="{ row }">{{ row.contact || '-' }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" min-width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)" size="small">
                {{ getStatusName(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reply" label="回复内容" min-width="180" align="center">
            <template #default="{ row }">{{ row.reply || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" min-width="200" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-button 
                  v-if="row.status === 'pending'"
                  size="small" 
                  type="primary" 
                  @click="handleFeedback(row)"
                >
                  处理
                </el-button>
                <el-button 
                  v-if="row.status === 'processing'"
                  size="small" 
                  type="success" 
                  @click="resolveFeedback(row)"
                >
                  采纳/解决
                </el-button>
                <el-button 
                  size="small" 
                  type="danger" 
                  @click="deleteFeedback(row)"
                  :disabled="row.status !== 'resolved'"
                >
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 处理反馈对话框 -->
    <el-dialog v-model="showReplyDialog" title="处理反馈" width="500px">
      <el-form :model="replyForm">
        <el-form-item label="反馈内容">
          <div class="reply-content">{{ currentFeedback?.content }}</div>
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReplyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replying">确认回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { addLog } from '@/utils/log'

const feedbacks = ref([])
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
const showReplyDialog = ref(false)
const currentFeedback = ref(null)
const replyForm = ref({ reply: '' })
const replying = ref(false)

// 获取反馈列表
const fetchFeedbacks = async () => {
  try {
    const res = await request.get('/feedback')
    if (res.code === 200) {
      feedbacks.value = res.data
      console.log('反馈数据:', feedbacks.value)
    }
  } catch (error) {
    console.error('获取反馈列表失败:', error)
  }
}

// 处理反馈（弹出回复框）
const handleFeedback = (feedback) => {
  currentFeedback.value = feedback
  replyForm.value.reply = ''
  showReplyDialog.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyForm.value.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  replying.value = true
  try {
    const res = await request.put(`/feedback/${currentFeedback.value.id}/process`, {
      reply: replyForm.value.reply
    })
    if (res.code === 200) {
      await addLog('处理反馈', '意见反馈', `回复 ${currentFeedback.value.dormitoryNo} 的反馈：${replyForm.value.reply}`)
      ElMessage.success('回复成功，反馈状态已更新为"处理中"')
      showReplyDialog.value = false
      await fetchFeedbacks()
    }
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

// 采纳/解决
const resolveFeedback = async (feedback) => {
  try {
    const res = await request.put(`/feedback/${feedback.id}/resolve`)
    if (res.code === 200) {
      await addLog('采纳解决', '意见反馈', `采纳/解决了 ${feedback.dormitoryNo} 的反馈：${feedback.content.substring(0, 50)}`)
      ElMessage.success('已采纳/解决')
      await fetchFeedbacks()
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除反馈
const deleteFeedback = async (feedback) => {
  if (feedback.status !== 'resolved') {
    ElMessage.warning('只有已解决的反馈才能删除')
    return
  }
  
  ElMessageBox.confirm('确定删除这条反馈吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/feedback/${feedback.id}`)
      if (res.code === 200) {
        await addLog('删除反馈', '意见反馈', `删除 ${feedback.dormitoryNo} 的反馈：${feedback.content.substring(0, 50)}`)
        ElMessage.success('删除成功')
        await fetchFeedbacks()
      } else {
        ElMessage.error(res.data.message || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

// 辅助函数
const getTypeName = (type) => {
  const names = { suggestion: '功能建议', problem: '使用问题', complaint: '投诉建议', other: '其他' }
  return names[type] || type
}

const getTypeTag = (type) => {
  const tags = { suggestion: 'success', problem: 'warning', complaint: 'danger', other: 'info' }
  return tags[type] || 'info'
}

const getStatusName = (status) => {
  const names = { pending: '待处理', processing: '处理中', resolved: '已采纳/已解决' }
  return names[status] || status
}

const getStatusTag = (status) => {
  const tags = { pending: 'warning', processing: 'info', resolved: 'success' }
  return tags[status] || 'info'
}

onMounted(() => {
  fetchFeedbacks()
})
</script>

<style scoped>
/* 样式保持不变 */
.page-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.feedback-table-container {
  position: relative;
}

:deep(.el-table) {
  overflow: auto;
}

:deep(.el-table__header-wrapper) {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
}

:deep(.el-table__header) th,
:deep(.el-table__body) td {
  text-align: center;
}

.action-buttons {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: nowrap;
}

:deep(.el-table__row) {
  height: 70px !important;
}

.reply-content {
  background: #f8fafc;
  padding: 12px;
  border-radius: 8px;
  color: #475569;
  line-height: 1.5;
}

:deep(.el-table__body-wrapper)::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 10px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}
:deep(.el-table__body-wrapper)::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>