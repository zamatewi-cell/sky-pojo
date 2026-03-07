import request from './request'

export const getProductList = (params?: {
  keyword?: string
  merchantId?: number
  page?: number
  pageSize?: number
}) => {
  return request.get('/admin/product/list', { params })
}

export const getProductDetail = (id: number) => {
  return request.get(`/admin/product/${id}`)
}

export const deleteProduct = (id: number) => {
  return request.delete(`/admin/product/${id}`)
}

export const updateProductStatus = (id: number, status: number) => {
  return request.put(`/admin/product/status/${id}`, null, {
    params: { status }
  })
}
