import request from './request'

// 商家登录
export const login = (data: {
  username: string
  password: string
}) => {
  return request.post('/merchant/login', data)
}

// 获取商家信息
export const getMerchantInfo = () => {
  return request.get('/merchant/info')
}

// 更新商家信息
export const updateMerchantInfo = (data: {
  name?: string
  phone?: string
  address?: string
  description?: string
  logo?: string
  openTime?: string
  closeTime?: string
  deliveryFee?: number
  minDeliveryAmount?: number
}) => {
  return request.put('/merchant/info', data)
}
