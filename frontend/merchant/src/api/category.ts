import request from './request'

export const getCategoryList = () => {
  return request.get('/merchant/category/list')
}

export const addCategory = (data: {
  name: string
  sort?: number
}) => {
  return request.post('/merchant/category', data)
}

export const updateCategory = (data: {
  id: number
  name?: string
  sort?: number
}) => {
  return request.put('/merchant/category', data)
}

export const deleteCategory = (id: number) => {
  return request.delete(`/merchant/category/${id}`)
}

export const updateCategoryStatus = (id: number, status: number) => {
  return request.put(`/merchant/category/status/${id}`, null, {
    params: { status }
  })
}
