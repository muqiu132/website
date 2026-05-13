import request from '@/utils/request'

// 获取所有报修
export const getRepairList = () => {
  return request.get('/repairs')
}

// 按状态筛选
export const getRepairByStatus = (status) => {
  return request.get(`/repairs/status/${status}`)
}

// 提交报修
export const addRepair = (data) => {
  return request.post('/repairs', data)
}

// 派单
export const assignRepair = (id, data) => {
  return request.put(`/repairs/${id}/assign`, data)
}

// 完成报修
export const completeRepair = (id, data) => {
  return request.put(`/repairs/${id}/complete`, data)
}