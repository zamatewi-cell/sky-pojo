import request from './request'

// 获取订单列表
export const getOrderList = (params?: {
  status?: number
  keyword?: string
  page?: number
  pageSize?: number
}) => {
  return request.get('/admin/order/list', { params })
}

// 获取订单详情
export const getOrderDetail = (id: number) => {
  return request.get(`/admin/order/${id}`)
}

// 获取订单统计
export const getOrderStats = () => {
  return request.get('/admin/order/stats')
}
