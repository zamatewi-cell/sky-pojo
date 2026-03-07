import request from './request'

export const getProductList = (params?: {
  categoryId?: number
  page?: number
  pageSize?: number
}) => {
  return request.get('/merchant/product/list', { params })
}

export const getProductDetail = (id: number) => {
  return request.get(`/merchant/product/${id}`)
}

export const addProduct = (data: {
  name: string
  categoryId: number
  price: number
  originalPrice?: number
  stock: number
  description?: string
  image?: string
}) => {
  return request.post('/merchant/product', data)
}

export const updateProduct = (data: {
  id: number
  name?: string
  categoryId?: number
  price?: number
  originalPrice?: number
  stock?: number
  description?: string
  image?: string
}) => {
  return request.put('/merchant/product', data)
}

export const deleteProduct = (id: number) => {
  return request.delete(`/merchant/product/${id}`)
}

export const updateProductStatus = (id: number, status: number) => {
  return request.put(`/merchant/product/status/${id}`, null, {
    params: { status }
  })
}

export const setRecommend = (id: number, isRecommend: number) => {
  return request.put(`/merchant/product/recommend/${id}`, null, {
    params: { isRecommend }
  })
}
