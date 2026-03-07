import request from './request'
import type { AddressFormPayload } from '@/types/address'

// 添加地址
export const addAddress = (data: AddressFormPayload) => {
  return request.post('/user/address', data)
}

// 更新地址
export const updateAddress = (data: {
  id: number
} & Partial<AddressFormPayload>) => {
  return request.put('/user/address', data)
}

// 删除地址
export const deleteAddress = (addressId: number) => {
  return request.delete(`/user/address/${addressId}`)
}

// 获取地址列表
export const getAddressList = () => {
  return request.get('/user/address/list')
}

// 获取默认地址
export const getDefaultAddress = () => {
  return request.get('/user/address/default')
}

// 设置默认地址
export const setDefaultAddress = (addressId: number) => {
  return request.put(`/user/address/default/${addressId}`)
}

// 获取地址详情
export const getAddressDetail = (addressId: number) => {
  return request.get(`/user/address/${addressId}`)
}
