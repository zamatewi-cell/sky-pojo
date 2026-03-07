import request from './request'

export const getMerchantList = (params?: {
  keyword?: string
  page?: number
  pageSize?: number
}) => {
  return request.get('/admin/merchant/list', { params })
}

export const getMerchantDetail = (id: number) => {
  return request.get(`/admin/merchant/${id}`)
}

export const addMerchant = (data: {
  name: string
  phone: string
  address: string
  description?: string
}) => {
  return request.post('/admin/merchant', data)
}

export const updateMerchant = (data: {
  id: number
  name?: string
  phone?: string
  address?: string
  description?: string
}) => {
  return request.put('/admin/merchant', data)
}

export const deleteMerchant = (id: number) => {
  return request.delete(`/admin/merchant/${id}`)
}

export const updateMerchantStatus = (id: number, status: number) => {
  return request.put(`/admin/merchant/status/${id}`, null, {
    params: { status }
  })
}
