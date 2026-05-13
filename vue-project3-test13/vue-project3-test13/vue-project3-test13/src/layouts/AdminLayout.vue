<template>
  <div class="admin-layout">
    <el-container class="admin-container">
      <el-header class="admin-header" height="64px">
        <div class="header-left">
          <div class="logo-area">
            <div class="logo-icon">
              <el-icon><DataAnalysis /></el-icon>
            </div>
            <div class="logo-text">
              <h2>智能用电管理平台</h2>
              <span>超级管理员</span>
            </div>
          </div>
        </div>
        <div class="header-right">
          <div class="header-actions">
            <el-button class="action-btn" text @click="goToBigScreen">
              <el-icon><Monitor /></el-icon>
              <span>数据大屏</span>
            </el-button>
            <div class="divider"></div>
            <el-button class="action-btn logout-btn" text @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </el-button>
          </div>
          <div class="user-info">
            <el-avatar :size="40" class="user-avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="user-detail">
              <span class="user-name">超级管理员</span>
            </div>
          </div>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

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
</script>

<style scoped>
/* 移除所有高度限制，让页面自然滚动 */
.admin-layout {
  height: 100vh;
  background: #f5f7fa;
  overflow: hidden;
}

.admin-container {
  display: flex;
  flex-direction: column;
  min-height: 100%;
}

.admin-header {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  position: relative;
  z-index: 10;
  height: 64px;
  flex-shrink: 0;
}

.admin-header::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, #409EFF, #66b1ff, #9099e0, #66b1ff, #409EFF);
  background-size: 200% auto;
  animation: borderGlow 3s ease infinite;
}

@keyframes borderGlow {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.header-left { display: flex; align-items: center; }
.logo-area { display: flex; align-items: center; gap: 16px; }
.logo-icon {
  width: 44px; height: 44px;
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.25);
  animation: iconFloat 3s ease-in-out infinite;
}
.logo-icon .el-icon { font-size: 26px; color: white; }
@keyframes iconFloat { 0%, 100% { transform: translateY(0); } 50% { transform: translateY(-3px); } }
.logo-text h2 {
  margin: 0; font-size: 20px; font-weight: 600;
  background: linear-gradient(135deg, #2c3e50, #409EFF, #2c3e50);
  background-size: 200% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: textShine 3s ease infinite;
}
@keyframes textShine { 0%, 100% { background-position: 0% 50%; } 50% { background-position: 100% 50%; } }
.logo-text span { font-size: 12px; color: #909399; letter-spacing: 1px; }

.header-right { display: flex; align-items: center; gap: 24px; }
.header-actions {
  display: flex; align-items: center; gap: 12px;
  padding: 6px 16px; background: rgba(64, 158, 255, 0.05);
  border-radius: 40px; transition: all 0.3s ease;
}
.header-actions:hover { background: rgba(64, 158, 255, 0.1); box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1); }
.action-btn {
  padding: 8px 16px; font-size: 14px; font-weight: 500;
  color: #5a6e8a; transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 30px; position: relative; overflow: hidden;
}
.action-btn::before {
  content: ''; position: absolute; top: 50%; left: 50%;
  width: 0; height: 0; border-radius: 50%;
  background: rgba(64, 158, 255, 0.2);
  transform: translate(-50%, -50%);
  transition: width 0.4s ease, height 0.4s ease;
}
.action-btn:hover::before { width: 100%; height: 100%; }
.action-btn:hover { color: #409EFF; transform: translateY(-2px); }
.action-btn .el-icon { margin-right: 6px; font-size: 16px; transition: transform 0.3s ease; }
.action-btn:hover .el-icon { transform: scale(1.1); }
.logout-btn:hover { color: #f56c6c; }
.logout-btn:hover .el-icon { color: #f56c6c; }
.divider { width: 1px; height: 24px; background: linear-gradient(180deg, transparent, #d0d7de, transparent); }
.user-info {
  display: flex; align-items: center; gap: 12px;
  padding: 4px 12px 4px 8px;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.05), rgba(102, 177, 255, 0.02));
  border-radius: 50px; cursor: pointer; transition: all 0.3s ease; position: relative;
}
.user-info::before {
  content: ''; position: absolute; inset: 0; border-radius: 50px; padding: 1px;
  background: linear-gradient(135deg, #409EFF, transparent);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude; -webkit-mask-composite: xor;
  opacity: 0; transition: opacity 0.3s ease;
}
.user-info:hover::before { opacity: 1; }
.user-info:hover { background: rgba(64, 158, 255, 0.08); transform: translateY(-1px); }
.user-avatar { background: linear-gradient(135deg, #409EFF, #66b1ff); box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2); }
.user-avatar .el-icon { font-size: 20px; color: white; }
.user-detail { display: flex; flex-direction: column; line-height: 1.3; }
.user-name { font-size: 14px; font-weight: 600; color: #2c3e50; }

.admin-main {
  flex: 1;
  background: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
  /* 添加以下两行 */
  height: 0;  /* 配合 flex: 1 使用，强制限制高度 */
  min-height: 0;  /* 确保 flex 子元素可以缩小 */
}

/* 全局样式覆盖 */
:deep(.logout-confirm) { border-radius: 16px; }
:deep(.logout-success) { border-radius: 12px; background: linear-gradient(135deg, #67C23A, #85CE4A); border: none; }
</style>