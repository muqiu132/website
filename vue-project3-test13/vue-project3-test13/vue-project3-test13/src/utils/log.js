import request from '@/utils/request'

// 获取当前用户
const getCurrentUser = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      return user.name || user.username || '超级管理员'
    } catch (e) {
      return '超级管理员'
    }
  }
  return '超级管理员'
}

const getCurrentUserRole = () => {
  const userStr = localStorage.getItem('user')
  console.log('getCurrentUserRole - userStr:', userStr)  // 加这行
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      console.log('getCurrentUserRole - parsed user:', user)  // 加这行
      return user.role || 'student'
    } catch(e) { return 'student' }
  }
  return 'student'
}

// 记录操作日志（只记录管理员操作）
export const addLog = async (action, target, details) => {
   console.log('=== addLog 被调用了 ===', action, target, details) 
  // 只记录管理员的日志，学生不记录
  const role = getCurrentUserRole()
  console.log('当前角色:', role)
  if (role !== 'admin') {
    console.log('学生操作不记录日志:', action)
    return
  }
  
  try {
    await request.post('/operation-logs/add', {
      operator: getCurrentUser(),
      action: action,
      target: target,
      details: details,
      ip: '127.0.0.1'
    })
    console.log('日志记录成功:', action)
  } catch (error) {
    console.error('记录日志失败:', error)
  }
}