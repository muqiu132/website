
<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <img src="/123.png" alt="logo" class="logo" />
        <h1>校园宿舍智能用电管理平台</h1>
        <p>智慧用电 · 安全节能</p>
      </div>

      <el-tabs v-model="activeTab" class="login-tabs">
        <el-tab-pane name="student">
          <template #label>
            <span class="tab-label">
              <el-icon><User /></el-icon>
              学生端登录
            </span>
          </template>
          <el-form :model="studentForm" :rules="studentRules" ref="studentFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="studentForm.username" placeholder="请输入学号" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="studentForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item prop="dorm_id">
              <el-input v-model="studentForm.dorm_id" placeholder="请输入宿舍（如：A栋101）" prefix-icon="House" size="large" />
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="studentLoading"
                @click="handleStudentLogin"
                class="login-btn student-btn"
              >
                学生登录
              </el-button>
            </el-form-item>
          </el-form>
          <div class="login-tips">测试账号: 2023001 / 123456 / A栋101</div>
        </el-tab-pane>
        
        <el-tab-pane name="admin">
          <template #label>
            <span class="tab-label">
              <el-icon><Management /></el-icon>
              管理员端 
            </span>
          </template>
          <el-form :model="adminForm" :rules="adminRules" ref="adminFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="adminForm.username" placeholder="请输入管理员账号" prefix-icon="User" size="large" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="adminForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
            </el-form-item>
            <el-form-item>
              <el-button
                size="large"
                :loading="adminLoading"
                @click="handleAdminLogin"
                class="login-btn admin-btn"
              >
                管理员登录
              </el-button>
            </el-form-item>
          </el-form>
          <div class="login-tips">测试账号: admin / 123456</div>
        </el-tab-pane>
      </el-tabs>

      <div class="login-footer">
        <el-divider><el-text size="small">智慧校园 · 绿色用电</el-text></el-divider>
        <div class="features">
          <span>实时监控</span>
          <span>智能预警</span>
          <span>节能分析</span>
          <span>在线报修</span>
        </div>
      </div>
    </div>
  </div>
</template> 

 <script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { addLog } from '@/utils/log'

const router = useRouter()

// --- 全局状态 ---
const activeTab = ref('student')

// --- 学生端逻辑 ---
const studentFormRef = ref()
const studentForm = reactive({
  username: '', 
  password: '',
  dorm_id: ''
})

const studentRules = {
  username: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  dorm_id: [{ required: true, message: '请输入宿舍', trigger: 'blur' }]
}

const studentLoading = ref(false)

const handleStudentLogin = async () => {
  try {
    // 1. 表单验证
    await studentFormRef.value.validate()
    studentLoading.value = true
    
    const res = await request.post('http://106.12.190.147:8021/api/auth/login', {
      username: studentForm.username,
      password: studentForm.password,
      dorm_id: studentForm.dorm_id
    })

    // 2. 处理登录成功
    if (res.code === 200) {
      // 从后端返回的数据中获取用户信息
      const userData = res.data
      const userInfo = {
        id: userData.id,
        username: userData.username,
        name: userData.name,
        role: userData.role,
        dorm_id: userData.dorm_id
      }
      
      
      localStorage.setItem('user', JSON.stringify(userInfo))
      ElMessage.success('登录成功！')
      
      // 跳转到学生端首页
      router.push('/student/dashboard')
    } else {
      ElMessage.error(res.data.message || '登录失败')
    }
  } catch (error) {
    // 3. 处理错误
    if (error.response) {
      console.error('后端错误:', error.response.data)
      ElMessage.error('登录失败：' + (error.response.data.message || '服务器错误'))
    } else if (error.request) {
      console.error('请求失败:', error.request)
      ElMessage.error('网络请求失败，请检查后端服务是否启动')
    } else {
      console.error('验证失败:', error.message)
      ElMessage.error('登录失败：' + error.message)
    }
  } finally {
    studentLoading.value = false
  }
}

// --- 管理员端逻辑 ---
const adminFormRef = ref()
const adminForm = reactive({
  username: '',
  password: ''
})

const adminRules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const adminLoading = ref(false)

const handleAdminLogin = async () => {
  try {
    await adminFormRef.value.validate()
    adminLoading.value = true

    if (adminForm.username === 'admin' && adminForm.password === '123456') {
      const userInfo = { username: 'admin', role: 'admin', name: '超级管理员' }
      
      // 先存 localStorage，再记录日志
      localStorage.setItem('user', JSON.stringify(userInfo))
      await addLog('登录系统', '系统', '超级管理员 登录成功')
      
      ElMessage.success('管理员登录成功！')
      router.push('/admin/dashboard')
    } else {
      ElMessage.error('账号或密码错误')
    }
  } catch (error) {
    console.log('验证未通过')
  } finally {
    adminLoading.value = false
  }
}
</script> 

 <style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('/1.png') no-repeat center center fixed;
  background-size: cover;
  position: relative;
  overflow: hidden;
}

.login-box {
  width: 480px;
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(15px);
  border-radius: 28px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  z-index: 1;
  animation: fadeInUp 0.6s ease;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  width: 70px;
  height: 70px;
  margin-bottom: 15px;
  border-radius: 18px;
  box-shadow: 0 8px 20px rgba(163, 157, 157, 0.15);
  object-fit: cover;
}

.login-header h1 {
  font-size: 24px;
  color: #383b3ede;
  margin-bottom: 8px;
  font-weight: 700;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.5);
}

.login-header p {
  color: #4a5568;
  font-size: 14px;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.4);
  font-weight: 500;
}

.login-tabs {
  margin-bottom: 20px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #656a70;
}

.login-form {
  margin-top: 20px;
}

.login-btn {
  width: 100%;
  font-size: 16px;
  height: 48px;
  font-weight: 500;
  border-radius: 24px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s ease, height 0.6s ease;
}

.login-btn:hover::before {
  width: 300%;
  height: 300%;
}

/* 学生端按钮 - 绿色渐变 */
.student-btn {
  background: linear-gradient(135deg, #0b9a6a, #34d399) !important;
  border: none !important;
  color: white;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.3);
}

.student-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.45);
  background: linear-gradient(135deg, #059669, #10b981) !important;
}

.student-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s ease, height 0.6s ease;
}

.student-btn:hover::before {
  width: 300%;
  height: 300%;
}

/* 管理员按钮 */
.admin-btn {
  background: linear-gradient(135deg, #84c2ff, #3d99f0);
  border: none;
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.admin-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(64, 158, 255, 0.45);
  background: linear-gradient(135deg, #f0f8ff, #66b1ff, #2c7bc0);
  color: #1a4d6e;
}

.login-tips {
  text-align: center;
  margin-top: 15px;
  padding: 10px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 12px;
  font-size: 12px;
  color: #505254;
  font-weight: 600;
}

.login-footer {
  margin-top: 30px;
}

/* 分割线文字颜色 - 在这里修改 */
.login-footer :deep(.el-divider__text) {
  background-color: transparent;
  color: #2c3e50;
  font-size: 12px;
  font-weight: 500;
}

.login-footer :deep(.el-divider) {
  border-top-color: rgba(0, 0, 0, 0.1);
}

.features {
  display: flex;
  justify-content: space-around;
  margin-top: 15px;
}

.features span {
  font-size: 12px;
  color: #414243;
  cursor: pointer;
  transition: all 0.3s;
  padding: 4px 12px;
  border-radius: 20px;
  background: rgba(0, 0, 0, 0.03);
  font-weight: 600;
}

.features span:hover {
  color: #409EFF;
  background: rgba(64, 158, 255, 0.1);
  transform: translateY(-2px);
}

:deep(.el-tabs__item) {
  font-size: 16px;
  height: 50px;
  line-height: 50px;
  color: #1a2a3a;
  font-weight: 600;
}

:deep(.el-tabs__item.is-active) {
  color: #409EFF;
}

:deep(.el-tabs__active-bar) {
  background-color: #409EFF;
}

:deep(.el-tabs__nav-wrap::after) {
  background-color: rgba(0, 0, 0, 0.1);
}

:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(0, 0, 0, 0.05);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border-radius: 16px;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: #409EFF;
  background: #fff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #409EFF;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

:deep(.el-input__inner) {
  color: #1a2a3a;
  font-weight: 500;
}

:deep(.el-input__inner::placeholder) {
  color: #a0b3c9;
}
</style>
