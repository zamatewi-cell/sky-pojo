import request from './request'

export const mockPayment = (data: {
  orderId: number
  payType: number
}) => {
  return request.post('/user/payment/mock', data)
}

export const getPaymentStatus = (orderId: number) => {
  return request.get(`/user/payment/status/${orderId}`)
}
