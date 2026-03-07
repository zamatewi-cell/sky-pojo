import request from './request'

export const submitOrder = (data: {
  addressId: number
  merchantId: number
  couponId?: number
  remark?: string
  deliveryFee?: number
  discountAmount?: number
}) => {
  return request.post('/user/order/submit', data)
}

export const getOrderDetail = (orderId: number) => {
  return request.get(`/user/order/${orderId}`)
}

export const getOrderList = () => {
  return request.get('/user/order/list')
}

export const getOrderListByStatus = (status: number) => {
  return request.get(`/user/order/list/${status}`)
}

export const cancelOrder = (orderId: number, reason?: string) => {
  return request.put(`/user/order/cancel/${orderId}`, null, {
    params: { reason }
  })
}

export const completeOrder = (orderId: number) => {
  return request.put(`/user/order/complete/${orderId}`)
}

export const deleteOrder = (orderId: number) => {
  return request.delete(`/user/order/${orderId}`)
}

export const reorder = (orderId: number) => {
  return request.post(`/user/order/reorder/${orderId}`)
}
