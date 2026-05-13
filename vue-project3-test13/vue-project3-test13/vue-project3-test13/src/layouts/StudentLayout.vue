
<template>
  <div>
    <el-container>
      <el-header class="student-header">
        <div class="header-left">
          <div class="logo-area">
            <div class="logo-icon">
              <el-icon><Opportunity /></el-icon>
            </div>
            <div class="logo-text">
              <h2>智能用电管理平台</h2>
              <span>学生端</span>
            </div>
          </div>
        </div>
        <div class="header-right">
          <div class="header-actions">
            <el-button 
              class="action-btn" 
              text 
              @click="goToBigScreen"
            >
              <el-icon><Monitor /></el-icon>
              <span>数据大屏</span>
            </el-button>
            <div class="divider"></div>
            <el-button 
              class="action-btn logout-btn" 
              text 
              @click="handleLogout"
            >
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </el-button>
          </div>
          <div class="user-info">
            <el-avatar :size="40" class="user-avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="user-detail">
              <span class="user-name">{{ userName }}</span>
              <span class="user-role">学生</span>
            </div>
          </div>
        </div>
      </el-header>
      <el-main class="student-main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user.js'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const balance = ref(0)
const currentPower = ref(0)  
const router = useRouter()
const userName = ref('加载中...')

const goToBigScreen = () => {
  window.open('/#/bigscreen', '_blank')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'logout-confirm'
  }).then(() => {
    localStorage.removeItem('user')
    ElMessage({
      message: '已退出登录',
      type: 'success',
      duration: 2000,
      customClass: 'logout-success'
    })
    router.push('/login')
  })
}

onMounted(async () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      userName.value = user.name || user.username || '学生'
      console.log('用户名:', userName.value)
      const res = await request.get('/dormitory/electricity', {
        params: { dormId: user.dorm_id }
      })
      if (res.code === 200) {
        balance.value = res.data.balance
        currentPower.value = res.data.power
        console.log('余额:', balance.value, '功率:', currentPower.value)
      }
    } catch (e) {
      userName.value = '学生'
    }
  }
})
</script>

<style scoped>
.student-header {
  background: #ffffff;
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  position: relative;
  z-index: 10;
}

.student-header::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #10b981, #34d399, #6ee7b7, #34d399, #10b981);
  background-size: 200% auto;
  animation: borderGlow 3s ease infinite;
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.3);
}

@keyframes borderFlow {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
}

.logo-area::after {
  content: '';
  position: absolute;
  top: -10px;
  left: -10px;
  right: -10px;
  bottom: -10px;
  background: radial-gradient(circle, rgba(85, 247, 123, 0.2) 0%, transparent 70%);
  border-radius: 30px;
  filter: blur(8px);
  animation: glowPulse 2s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(0.95);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.05);
  }
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #10b981, #34d399, #059669);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
  animation: iconFloat 3s ease-in-out infinite;
  position: relative;
  overflow: hidden;
}

.logo-icon::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  transform: translateX(-100%);
  animation: shine 3s infinite;
}

.logo-icon::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.2) 0%, transparent 70%);
  animation: rotateGlow 6s linear infinite;
}

@keyframes shine {
  100% {
    transform: translateX(100%);
  }
}

@keyframes rotateGlow {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.logo-icon .el-icon {
  font-size: 28px;
  color: white;
  position: relative;
  z-index: 1;
}

.logo-text h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #10b981, #34d399, #059669);
  background-size: 200% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: textFlow 3s ease infinite;
  letter-spacing: 0.5px;
}

@keyframes textFlow {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.logo-text span {
  font-size: 12px;
  color: #2f3030;
  letter-spacing: 1.5px;
  font-weight: 600;
  text-transform: uppercase;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 20px;
  background: rgba(16, 185, 129, 0.08);
  border-radius: 50px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(5px);
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.header-actions:hover {
  background: rgba(16, 185, 129, 0.15);
  box-shadow: 0 0 20px rgba(16, 185, 129, 0.2);
  border-color: rgba(16, 185, 129, 0.4);
}

.action-btn {
  padding: 8px 18px;
  font-size: 14px;
  font-weight: 500;
  color: #5a6e8a;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 30px;
  position: relative;
  overflow: hidden;
  letter-spacing: 0.5px;
}

.action-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(16, 185, 129, 0.25), rgba(16, 185, 129, 0.1));
  transform: translate(-50%, -50%);
  transition: width 0.5s ease, height 0.5s ease;
}

.action-btn:hover::before {
  width: 200%;
  height: 200%;
}

.action-btn:hover {
  color: #10b981;
  transform: translateY(-2px);
  text-shadow: 0 0 6px rgba(16, 185, 129, 0.4);
}

.action-btn .el-icon {
  margin-right: 8px;
  font-size: 16px;
  transition: transform 0.3s ease;
}

.action-btn:hover .el-icon {
  transform: scale(1.1);
  filter: drop-shadow(0 0 4px rgba(16, 185, 129, 0.5));
}

.logout-btn:hover {
  color: #ef4444;
}

.logout-btn:hover .el-icon {
  color: #ef4444;
  filter: drop-shadow(0 0 4px rgba(239, 68, 68, 0.5));
}

.divider {
  width: 1px;
  height: 28px;
  background: linear-gradient(180deg, transparent, #10b981, #34d399, transparent);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 16px 6px 12px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.08), rgba(52, 211, 153, 0.05));
  border-radius: 60px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.user-info::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 60px;
  padding: 2px;
  background: linear-gradient(135deg, #10b981, #34d399, #6ee7b7);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  -webkit-mask-composite: xor;
  opacity: 0;
  transition: opacity 0.4s ease;
}

.user-info:hover::before {
  opacity: 1;
}

.user-info:hover {
  background: rgba(16, 185, 129, 0.12);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.2);
}

.user-avatar {
  background: linear-gradient(135deg, #10b981, #34d399, #059669);
  box-shadow: 0 2px 10px rgba(16, 185, 129, 0.25);
  position: relative;
  overflow: hidden;
  animation: avatarGlow 2s ease-in-out infinite;
}

@keyframes avatarGlow {
  0%, 100% {
    box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
  }
  50% {
    box-shadow: 0 4px 15px rgba(16, 185, 129, 0.45);
  }
}

.user-avatar::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.3) 0%, transparent 70%);
  animation: rotateGlow 8s linear infinite;
}

.user-avatar .el-icon {
  font-size: 20px;
  color: white;
  position: relative;
  z-index: 1;
}

.user-detail {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.user-name {
  font-size: 14px;
  font-weight: 700;
  background: linear-gradient(135deg, #2c3e50, #10b981);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.user-role {
  font-size: 11px;
  color: #10b981;
  font-weight: 600;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.student-main {
  background: #ffffff;
  padding: 20px;
  min-height: calc(100vh - 70px);
}

:deep(.logout-confirm) {
  border-radius: 20px;
  border: 1px solid rgba(85, 247, 209, 0.3);
}

:deep(.logout-success) {
  border-radius: 16px;
  background: linear-gradient(135deg, #55f7a1, #84fcee);
  border: none;
}
</style>