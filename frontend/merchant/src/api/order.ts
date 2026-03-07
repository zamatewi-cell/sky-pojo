import request from './request'

export const getOrderList = (params?: {
  status?: number
  page?: number
  pageSize?: number
}) => {
  return request.get('/merchant/order/list', { params })
}

export const getOrderDetail = (orderId: number) => {
  return request.get(`/merchant/order/${orderId}`)
}

export const startDelivery = (orderId: number) => {
  return request.put(`/merchant/order/delivery/${orderId}`)
}

export const completeDelivery = (orderId: number) => {
  return request.put(`/merchant/order/complete/${orderId}`)
}

export const rejectOrder = (orderId: number, reason?: string) => {
  return request.put(`/merchant/order/reject/${orderId}`, null, {
    params: { reason }
  })
}

export const getOrderStats = () => {
  return request.get('/merchant/order/stats')
}
