import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getRepairList, getRepairByStatus, addRepair, assignRepair, completeRepair } from '@/api/repair'
import request from '@/utils/request'

export const useDormitoryStore = defineStore('dormitory', () => {
  // ========== 报修相关 ==========
  const repairs = ref([])
  const loading = ref(false)

  const loadRepairs = async () => {
    loading.value = true
    try {
      const res = await getRepairList()
      if (res.code === 200) {
        repairs.value = res.data
        console.log('报修数据加载成功:', repairs.value)
      }
    } catch (error) {
      console.error('加载报修列表失败:', error)
    } finally {
      loading.value = false
    }
  }

  const loadRepairsByStatus = async (status) => {
    loading.value = true
    try {
      const res = await getRepairByStatus(status)
      if (res.code === 200) {
        repairs.value = res.data
      }
    } catch (error) {
      console.error('筛选失败:', error)
    } finally {
      loading.value = false
    }
  }

  const addRepairApi = async (repairData) => {
    try {
      const res = await addRepair(repairData)
      if (res.code === 200) {
        await loadRepairs()
        return res.data
      }
    } catch (error) {
      console.error('提交报修失败:', error)
    }
    return null
  }

  const assignRepairApi = async (id, assignData) => {
    try {
      const res = await assignRepair(id, assignData)
      if (res.code === 200) {
        await loadRepairs()
        return true
      }
    } catch (error) {
      console.error('派单失败:', error)
    }
    return false
  }

  const completeRepairApi = async (id, completeData) => {
    try {
      const res = await completeRepair(id, completeData)
      if (res.code === 200) {
        await loadRepairs()
        return true
      }
    } catch (error) {
      console.error('完成报修失败:', error)
    }
    return false
  }

  // ========== 维修人员相关 ==========
  const repairWorkers = ref([])

  const loadWorkers = async () => {
    try {
      const res = await request.get('/dormitory/workers')
      if (res.code === 200) {
        repairWorkers.value = res.data
        console.log('维修人员数据加载成功:', repairWorkers.value)
      }
    } catch (error) {
      console.error('加载维修人员失败:', error)
      // 使用模拟数据
      repairWorkers.value = [
        { id: 1, name: '张师傅', phone: '138****1234', status: '空闲', specialty: '电路维修', currentTask: null },
        { id: 2, name: '李师傅', phone: '139****5678', status: '空闲', specialty: '电表维修', currentTask: null },
        { id: 3, name: '王师傅', phone: '136****9012', status: '空闲', specialty: '照明维修', currentTask: null },
        { id: 4, name: '陈师傅', phone: '159****3456', status: '忙碌', specialty: '综合维修', currentTask: 'A栋301' },
        { id: 5, name: '刘师傅', phone: '187****7890', status: '休息', specialty: '电路维修', currentTask: null }
      ]
    }
  }

  const loadDormitories = async () => {
    try {
      const res = await request.get('/dormitory')
      if (res.code === 200) {
        dormitories.value = res.data
        console.log('宿舍数据加载成功:', dormitories.value)
      }
    } catch (error) {
      console.error('加载宿舍数据失败:', error)
    }
  }

  const setWorkerStatus = async (workerId, status) => {
    // 更新本地数据
    const worker = repairWorkers.value.find(w => w.id === workerId)
    if (worker) {
      worker.status = status
      if (status !== '忙碌') {
        worker.currentTask = null
      }
    }
    // 更新数据库
    try {
      await request.put(`/dormitory/workers/${workerId}/status?status=${status}`)
    } catch (error) {
      console.error('更新状态失败:', error)
    }
  }

  const getDormitoryStatistics = async () => {
    try {
      const res = await request.get('/dormitory/statistics')
      return res.data
    } catch (error) {
      console.error('获取统计数据失败:', error)
    }
  }

  // ========== 原有的模拟数据（保留） ==========
  const dormitories = ref([
    // A栋 - 1楼
    { id: 1, building: 'A栋', floor: 1, room: '101', power: 1250, balance: 45.8, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科1班', counselor: '张明' },
    { id: 2, building: 'A栋', floor: 1, room: '102', power: 890, balance: 23.5, status: 'low',
      college: '电子信息工程学院', class: '2023级物联网工程本科1班', counselor: '张明' },
    { id: 3, building: 'A栋', floor: 1, room: '103', power: 560, balance: 78.2, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科1班', counselor: '张明' },
    { id: 4, building: 'A栋', floor: 1, room: '104', power: 430, balance: 92.5, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科1班', counselor: '张明' },
    // A栋 - 2楼
    { id: 5, building: 'A栋', floor: 2, room: '201', power: 1560, balance: 67.2, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科2班', counselor: '张明' },
    { id: 6, building: 'A栋', floor: 2, room: '202', power: 890, balance: 45.3, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科2班', counselor: '张明' },
    { id: 7, building: 'A栋', floor: 2, room: '203', power: 1200, balance: 34.2, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科2班', counselor: '张明' },
    { id: 8, building: 'A栋', floor: 2, room: '204', power: 980, balance: 56.8, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程本科2班', counselor: '张明' },
    // A栋 - 3楼
    { id: 9, building: 'A栋', floor: 3, room: '301', power: 2100, balance: 12.3, status: 'warning',
      college: '电子信息工程学院', class: '2023级物联网工程专升本2班', counselor: '李华' },
    { id: 10, building: 'A栋', floor: 3, room: '302', power: 1850, balance: 18.5, status: 'warning',
      college: '电子信息工程学院', class: '2023级物联网工程专升本2班', counselor: '李华' },
    { id: 11, building: 'A栋', floor: 3, room: '303', power: 430, balance: 89.5, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程专升本2班', counselor: '李华' },
    { id: 12, building: 'A栋', floor: 3, room: '304', power: 670, balance: 72.3, status: 'normal',
      college: '电子信息工程学院', class: '2023级物联网工程专升本2班', counselor: '李华' },
    
    // B栋 - 1楼
    { id: 13, building: 'B栋', floor: 1, room: '101', power: 1560, balance: 67.2, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科1班', counselor: '王芳' },
    { id: 14, building: 'B栋', floor: 1, room: '102', power: 430, balance: 89.5, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科1班', counselor: '王芳' },
    { id: 15, building: 'B栋', floor: 1, room: '103', power: 780, balance: 56.2, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科1班', counselor: '王芳' },
    { id: 16, building: 'B栋', floor: 1, room: '104', power: 650, balance: 63.8, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科1班', counselor: '王芳' },
    // B栋 - 2楼
    { id: 17, building: 'B栋', floor: 2, room: '201', power: 1120, balance: 45.6, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科2班', counselor: '王芳' },
    { id: 18, building: 'B栋', floor: 2, room: '202', power: 890, balance: 67.3, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科2班', counselor: '王芳' },
    { id: 19, building: 'B栋', floor: 2, room: '203', power: 1560, balance: 34.5, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科2班', counselor: '王芳' },
    { id: 20, building: 'B栋', floor: 2, room: '204', power: 430, balance: 92.1, status: 'normal',
      college: '语言与传播学院', class: '2025级商务英语本科2班', counselor: '王芳' },
    
    // C栋 - 1楼
    { id: 21, building: 'C栋', floor: 1, room: '101', power: 980, balance: 56.3, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科1班', counselor: '陈强' },
    { id: 22, building: 'C栋', floor: 1, room: '102', power: 670, balance: 78.4, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科1班', counselor: '陈强' },
    { id: 23, building: 'C栋', floor: 1, room: '103', power: 890, balance: 45.2, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科1班', counselor: '陈强' },
    { id: 24, building: 'C栋', floor: 1, room: '104', power: 560, balance: 89.5, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科1班', counselor: '陈强' },
    // C栋 - 2楼
    { id: 25, building: 'C栋', floor: 2, room: '201', power: 3450, balance: 5.2, status: 'danger',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科3班', counselor: '陈强' },
    { id: 26, building: 'C栋', floor: 2, room: '202', power: 980, balance: 56.3, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科3班', counselor: '陈强' },
    { id: 27, building: 'C栋', floor: 2, room: '203', power: 1560, balance: 34.2, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科3班', counselor: '陈强' },
    { id: 28, building: 'C栋', floor: 2, room: '204', power: 1120, balance: 45.8, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科3班', counselor: '陈强' },
    // C栋 - 3楼
    { id: 29, building: 'C栋', floor: 3, room: '301', power: 890, balance: 67.2, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科2班', counselor: '陈强' },
    { id: 30, building: 'C栋', floor: 3, room: '302', power: 670, balance: 78.9, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科2班', counselor: '陈强' },
    { id: 31, building: 'C栋', floor: 3, room: '303', power: 1250, balance: 43.5, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科2班', counselor: '陈强' },
    { id: 32, building: 'C栋', floor: 3, room: '304', power: 560, balance: 92.3, status: 'normal',
      college: '人工智能与数据科学学院', class: '2024级网络工程本科2班', counselor: '陈强' },
    
    // D栋 - 1楼
    { id: 33, building: 'D栋', floor: 1, room: '101', power: 1120, balance: 34.8, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科1班', counselor: '刘丽' },
    { id: 34, building: 'D栋', floor: 1, room: '102', power: 890, balance: 56.2, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科1班', counselor: '刘丽' },
    { id: 35, building: 'D栋', floor: 1, room: '103', power: 670, balance: 78.5, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科1班', counselor: '刘丽' },
    { id: 36, building: 'D栋', floor: 1, room: '104', power: 430, balance: 95.6, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科1班', counselor: '刘丽' },
    // D栋 - 2楼
    { id: 37, building: 'D栋', floor: 2, room: '201', power: 1560, balance: 45.2, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科2班', counselor: '刘丽' },
    { id: 38, building: 'D栋', floor: 2, room: '202', power: 1250, balance: 56.8, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科2班', counselor: '刘丽' },
    { id: 39, building: 'D栋', floor: 2, room: '203', power: 890, balance: 67.3, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科2班', counselor: '刘丽' },
    { id: 40, building: 'D栋', floor: 2, room: '204', power: 560, balance: 89.1, status: 'normal',
      college: '经济管理学院', class: '2024级工商管理本科2班', counselor: '刘丽' }
  ])
  
  const alerts = ref([
    { id: 1, dormitory: 'A栋301', type: 'overload', power: 2100, time: new Date().toLocaleString() },
    { id: 2, dormitory: 'C栋201', type: 'high_power', power: 3450, time: new Date().toLocaleString() }
  ])
  
  const devices = ref([
    { id: 1, name: '电热水壶', power: 1500, type: 'high_power', risk: 'high' },
    { id: 2, name: '电饭煲', power: 800, type: 'cooking', risk: 'high' },
    { id: 3, name: '电暖器', power: 2000, type: 'heating', risk: 'critical' },
    { id: 4, name: '电磁炉', power: 2100, type: 'cooking', risk: 'critical' },
    { id: 5, name: '电吹风', power: 1800, type: 'personal', risk: 'medium' }
  ])
  
  const monthlyBills = ref([
    { month: '2024年1月', totalPower: 356, totalCost: 213.6, avgDaily: 11.5, days: 31 },
    { month: '2024年2月', totalPower: 298, totalCost: 178.8, avgDaily: 10.6, days: 28 },
    { month: '2024年3月', totalPower: 412, totalCost: 247.2, avgDaily: 13.3, days: 31 }
  ])
  
  const faqs = ref([
    { id: 1, question: '如何查询实时用电量？', answer: '登录平台后，在首页即可查看当前功率和今日用电量。' },
    { id: 2, question: '电费余额不足怎么办？', answer: '点击"电费充值"按钮，选择充值金额即可在线充值。' },
    { id: 3, question: '充值后电费余额未到账怎么办？', answer:'充值完成后通常实时到账，若未到账可等待5-10分钟刷新页面；仍未到账请联系超级管理员提供充值订单号核实。'},
    { id: 4, question: '用电数据异常该怎么处理？', answer: '若发现用电量远高于正常水平，可先检查是否有设备异常耗电；确认无误后超级管理员申请数据核查。' }
  ])
  
  const feedbacks = ref([])
  
  const operationLogs = ref([
    { id: 1, operator: '超级管理员', action: '登录系统', target: '系统', details: '超级管理员登录成功，IP: 192.168.1.100', ip: '192.168.1.100', time: '2024-03-20 08:30:25' },
    { id: 2, operator: '超级管理员', action: '处理预警', target: 'A栋303', details: '处理过载预警，功率2100W，已通知学生整改', ip: '192.168.1.100', time: '2024-03-20 09:15:30' },
    { id: 3, operator: '超级管理员', action: '派单维修', target: 'B栋102', details: '派单给张师傅处理插座故障', ip: '192.168.1.101', time: '2024-03-20 10:00:12' }
  ])

  const deviceLibrary = ref([])
  
  const addDeviceToLibrary = (device) => {
    deviceLibrary.value.push(device)
  }
  
  const removeDeviceFromLibrary = (id) => {
    const index = deviceLibrary.value.findIndex(d => d.id === id)
    if (index !== -1) deviceLibrary.value.splice(index, 1)
  }

  const initMockData = () => {
    console.log('数据初始化完成')
  }
  
  const getElectricityHistory = () => {
    return [
      { date: '2024-01-10', power: 850 },
      { date: '2024-01-11', power: 920 },
      { date: '2024-01-12', power: 780 }
    ]
  }
  
  const addRepair = (repair) => {
    repair.id = repairs.value.length + 1
    repair.status = 'pending'
    repair.createTime = repair.createTime || new Date().toLocaleString()
    repair.images = repair.images || []
    repairs.value.unshift(repair)
    return repair
  }
  
  const addFeedback = (feedback) => {
    feedback.id = feedbacks.value.length + 1
    feedback.status = feedback.status || 'pending'
    feedback.createTime = new Date().toLocaleString()
    feedback.reply = feedback.reply || null
    feedback.replyTime = feedback.replyTime || null
    feedbacks.value.unshift(feedback)
    return feedback
  }
  
  const checkLowBalance = (balance) => {
    if (balance < 30 && balance > 0) {
      return { isLow: true, level: 'warning', message: '电费余额不足30元，请及时充值！' }
    } else if (balance <= 0) {
      return { isLow: true, level: 'danger', message: '电费已欠费，请立即充值！' }
    }
    return { isLow: false, message: '' }
  }
  
  const addOperationLog = (log) => {
    const newLog = {
      id: operationLogs.value.length + 1,
      ...log,
      time: new Date().toLocaleString(),
      ip: log.ip || '127.0.0.1'
    }
    operationLogs.value.unshift(newLog)
    return newLog
  }
  
  const getOperationLogs = (filters = {}) => {
    let logs = [...operationLogs.value]
    if (filters.operator) {
      logs = logs.filter(log => log.operator.includes(filters.operator))
    }
    if (filters.action) {
      logs = logs.filter(log => log.action.includes(filters.action))
    }
    return logs
  }

  const addAlert = (alert) => {
    alerts.value.unshift({
      ...alert,
      id: Date.now(),
      time: alert.time || new Date().toLocaleString()
    })
    return alert
  }

  // ========== 返回所有方法 ==========
  return {
    loadDormitories,
    // 报修相关
    repairs,
    loading,
    loadRepairs,
    loadRepairsByStatus,
    addRepairApi,
    assignRepairApi,
    completeRepairApi,
    // 维修人员相关
    repairWorkers,
    loadWorkers,
    setWorkerStatus,
    getDormitoryStatistics,
    // 原有的数据和方法
    dormitories,
    alerts,
    devices,
    monthlyBills,
    faqs,
    feedbacks,
    operationLogs,
    deviceLibrary,
    addDeviceToLibrary,
    removeDeviceFromLibrary,
    initMockData,
    getElectricityHistory,
    addRepair,
    addFeedback,
    checkLowBalance,
    addOperationLog,
    getOperationLogs,
    addAlert
  }
})