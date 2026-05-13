import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getRepairList, getRepairByStatus, addRepair, assignRepair, completeRepair } from '@/api/repair'
import request from '@/utils/request'

export const useDormitoryStore = defineStore('dormitory', () => {
  const repairs = ref([])
  const loading = ref(false)

  const loadRepairs = async () => {
    loading.value = true
    try {
      const res = await getRepairList()
      if (res.code === 200) {
        repairs.value = res.data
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

  const repairWorkers = ref([])

  // 从后端加载维修人员列表
  const loadWorkers = async () => {
    try {
      const res = await request.get('/dormitory/workers')
      if (res.code === 200) {
        repairWorkers.value = res.data
        console.log('维修人员数据加载成功:', repairWorkers.value)
      } else {
        console.error('加载维修人员失败:', res.message)
      }
    } catch (error) {
      console.error('加载维修人员失败:', error)
    }
  }

  // 更新维修人员状态
  const setWorkerStatus = async (workerId, status) => {
    try {
      const res = await request.put(`/dormitory/workers/${workerId}/status?status=${status}`)
      if (res.code === 200) {
        // 更新本地数据
        const worker = repairWorkers.value.find(w => w.id === workerId)
        if (worker) {
          worker.status = status
          if (status !== '忙碌') {
            worker.currentTask = null
          }
        }
        ElMessage.success(`已设置状态为${status}`)
      }
    } catch (error) {
      console.error('更新状态失败:', error)
    }
  }

  // 获取大屏数据
  function getScreenData() {
    return request.get('/repairs')
  }

  return {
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
    setWorkerStatus
  }
})