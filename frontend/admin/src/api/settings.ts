import request from './request'

// 获取系统设置
export const getSettings = () => {
  return request.get('/admin/settings')
}

// 保存基础设置
export const saveBasicSettings = (data: {
  systemName?: string
  logo?: string
  servicePhone?: string
  copyright?: string
}) => {
  return request.put('/admin/settings/basic', data)
}

// 保存订单设置
export const saveOrderSettings = (data: {
  timeout?: number
  autoComplete?: number
}) => {
  return request.put('/admin/settings/order', data)
}

// 保存支付设置
export const savePaymentSettings = (data: {
  wechatPay?: boolean
  alipay?: boolean
  balancePay?: boolean
}) => {
  return request.put('/admin/settings/payment', data)
}
