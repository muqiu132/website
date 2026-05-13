<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="280px" class="admin-aside">
        <div class="logo">
          <h3>智能用电管理平台</h3>
          <p>超级管理员</p>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="admin-menu"
          @select="handleMenuSelect"
          background-color="#4a5b6e"
          text-color="#e8f0fe"
          active-text-color="#ffffff"
          :collapse-transition="false"
        >
          <el-menu-item index="overview" class="menu-item">
            <el-icon><DataBoard /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="building-chart" class="menu-item">
            <el-icon><PieChart /></el-icon>
            <span>各楼栋用电对比</span>
          </el-menu-item>
          <el-menu-item index="alert-top5" class="menu-item">
            <el-icon><Warning /></el-icon>
            <span>违规电器预警TOP5</span>
          </el-menu-item>
          <el-menu-item index="dormitory-list" class="menu-item">
            <el-icon><House /></el-icon>
            <span>宿舍用电列表</span>
          </el-menu-item>
          <el-menu-item index="repair-workers" class="menu-item">
            <el-icon><Tools /></el-icon>
            <span>报修工单 & 维修人员</span>
          </el-menu-item>
          <el-menu-item index="feedback" class="menu-item">
            <el-icon><ChatLineSquare /></el-icon>
            <span>意见反馈管理</span>
          </el-menu-item>
          <el-menu-item index="device-library" class="menu-item">
            <el-icon><Iphone /></el-icon>
            <span>设备库 & 违规电器库</span>
          </el-menu-item>
          <el-menu-item index="operation-logs" class="menu-item">
            <el-icon><Document /></el-icon>
            <span>操作日志审计</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="admin-main">
        <div class="page-header">
          <h2>{{ currentPageTitle }}</h2>
        </div>
        <div class="page-content">
          <component :is="currentComponent" />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, markRaw } from 'vue'
import Overview from './pages/Overview.vue'
import BuildingChart from './pages/BuildingChart.vue'
import AlertTop5 from './pages/AlertTop5.vue'
import DormitoryList from './pages/DormitoryList.vue'
import RepairWorkers from './pages/RepairWorkers.vue'
import Feedback from './pages/Feedback.vue'
import DeviceLibrary from './pages/DeviceLibrary.vue'
import OperationLogs from './OperationLogs.vue'
import { ElMessage } from 'element-plus'

const activeMenu = ref('overview')

const componentMap = {
  overview: markRaw(Overview),
  'building-chart': markRaw(BuildingChart),
  'alert-top5': markRaw(AlertTop5),
  'dormitory-list': markRaw(DormitoryList),
  'repair-workers': markRaw(RepairWorkers),
  feedback: markRaw(Feedback),
  'device-library': markRaw(DeviceLibrary),
  'operation-logs': markRaw(OperationLogs)
}

const pageTitles = {
  overview: '数据概览',
  'building-chart': '各楼栋用电对比',
  'alert-top5': '违规电器预警TOP5',
  'dormitory-list': '宿舍用电列表',
  'repair-workers': '报修工单 & 维修人员管理',
  feedback: '意见反馈管理',
  'device-library': '设备库 & 违规电器库',
  'operation-logs': '操作日志审计'
}

const currentComponent = computed(() => componentMap[activeMenu.value])
const currentPageTitle = computed(() => pageTitles[activeMenu.value])


const handleMenuSelect = (index) => {
  activeMenu.value = index
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  background: #f5f7fa;
  overflow: hidden;
}

.admin-aside {
  background: linear-gradient(135deg, #4a5b6e 0%, #3a4a5c 100%);
  border-right: none;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  position: relative;
}

.admin-aside::after {
  content: '';
  position: absolute;
  right: 0;
  top: 20px;
  bottom: 20px;
  width: 2px;
  background: linear-gradient(180deg, transparent, #409EFF, #66b1ff, #409EFF, transparent);
  opacity: 0.3;
}

.logo {
  height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-bottom: 2px solid rgba(64, 158, 255, 0.4);
  margin-bottom: 20px;
  position: relative;
  overflow: hidden;
  animation: logoPulse 2s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% {
    box-shadow: inset 0 0 0 0 rgba(64, 158, 255, 0);
    border-bottom-color: rgba(64, 158, 255, 0.3);
  }
  50% {
    box-shadow: inset 0 0 20px 2px rgba(64, 158, 255, 0.25);
    border-bottom-color: rgba(64, 158, 255, 0.7);
  }
}

.logo::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(64, 158, 255, 0.2) 0%, transparent 70%);
  animation: rotateSlow 12s linear infinite;
}

@keyframes rotateSlow {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.logo h3 {
  margin: 0;
  font-weight: 700;
  font-size: 20px;
  letter-spacing: 1.5px;
  position: relative;
  z-index: 1;
  background: linear-gradient(135deg, #ffffff, #a0d0ff, #ffffff);
  background-size: 200% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: logoShine 3s ease infinite;
  text-shadow: 0 0 15px rgba(64, 158, 255, 0.5);
}

@keyframes logoShine {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.logo p {
  margin: 8px 0 0;
  color: #c5e0ff;
  font-size: 12px;
  font-weight: 500;
  position: relative;
  z-index: 1;
  letter-spacing: 0.5px;
  text-shadow: 0 0 5px rgba(64, 158, 255, 0.3);
}

.admin-menu {
  border-right: none;
  background-color: transparent;
}

.menu-item {
  margin: 6px 16px;
  border-radius: 14px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 0;
  height: 100%;
  background: linear-gradient(90deg, rgba(64, 158, 255, 0.2), transparent);
  transition: width 0.4s ease;
  z-index: 0;
}

.menu-item:hover::before {
  width: 100%;
}

.menu-item::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 4px;
  height: 0;
  background: linear-gradient(180deg, #7bc5ff, #409EFF, #7bc5ff);
  border-radius: 2px;
  transform: translateY(-50%);
  transition: height 0.35s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  z-index: 1;
}

.menu-item:hover {
  background: rgba(64, 158, 255, 0.12) !important;
  transform: translateX(10px);
  box-shadow: -4px 0 12px rgba(64, 158, 255, 0.15);
}

.menu-item:hover::after {
  height: 70%;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.25) 0%, rgba(64, 158, 255, 0.1) 100%) !important;
  color: #ffffff !important;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.15);
  transform: translateX(10px);
  border-radius: 14px;
  position: relative;
}

:deep(.el-menu-item.is-active)::before {
  width: 100%;
}

:deep(.el-menu-item.is-active)::after {
  height: 80%;
  animation: glowLine 0.8s ease;
  background: linear-gradient(180deg, #fff, #409EFF, #fff);
}

@keyframes glowLine {
  0% {
    height: 0;
    opacity: 0;
  }
  50% {
    height: 80%;
    opacity: 1;
  }
  100% {
    height: 80%;
    opacity: 1;
  }
}

:deep(.el-menu-item.is-active) .el-icon {
  color: #ffffff;
  animation: iconBounce 0.6s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  filter: drop-shadow(0 0 10px rgba(255, 255, 255, 0.6));
}

@keyframes iconBounce {
  0% {
    transform: scale(1);
  }
  30% {
    transform: scale(1.25);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

:deep(.el-menu-item .el-icon) {
  font-size: 20px;
  transition: all 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  margin-right: 8px;
}

:deep(.el-menu-item:hover) .el-icon {
  transform: scale(1.2) rotate(5deg);
  color: #ffffff;
  filter: drop-shadow(0 0 12px rgba(255, 255, 255, 0.7));
}

:deep(.el-menu-item span) {
  margin-left: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  font-weight: 500;
  letter-spacing: 0.3px;
}

:deep(.el-menu-item:hover) span {
  transform: translateX(8px);
  letter-spacing: 1px;
}

:deep(.el-menu-item.is-active) span {
  font-weight: 600;
  text-shadow: 0 0 12px rgba(255, 255, 255, 0.6);
  letter-spacing: 0.5px;
}

.admin-main {
  background: #f5f7fa;
  padding: 24px;
  overflow-y: auto;
  height: calc(100vh - 64px);
}

@keyframes pageSlideIn {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.page-header {
  flex-shrink: 0;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e4e9f0;
  position: relative;
  animation: headerReveal 0.5s ease;
}

@keyframes headerReveal {
  from {
    opacity: 0;
    transform: translateY(-15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100px;
  height: 3px;
  background: linear-gradient(90deg, #ffffff, #409EFF, #66b1ff, #409EFF, #ffffff);
  background-size: 200% auto;
  border-radius: 3px;
  animation: lineGlow 1.5s ease-in-out infinite, lineExpand 0.6s cubic-bezier(0.34, 1.2, 0.64, 1);
}

@keyframes lineGlow {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

@keyframes lineExpand {
  from {
    width: 0;
    opacity: 0;
  }
  to {
    width: 100px;
    opacity: 1;
  }
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  background: linear-gradient(135deg, #2c3e50, #4a5b6e, #2c3e50);
  background-size: 200% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleGradient 3s ease infinite, titleFade 0.5s ease;
}

@keyframes titleGradient {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

@keyframes titleFade {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-content {
  overflow-y: auto;
  min-height: 0;
  background: #fff;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.05), 0 1px 3px rgba(0, 0, 0, 0.03);
  flex: 1;
  animation: contentScaleIn 0.5s cubic-bezier(0.2, 0.9, 0.4, 1.1);
  transition: box-shadow 0.3s ease;
}

.page-content:hover {
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.08);
}

@keyframes contentScaleIn {
  from {
    opacity: 0;
    transform: scale(0.96) translateY(15px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>
