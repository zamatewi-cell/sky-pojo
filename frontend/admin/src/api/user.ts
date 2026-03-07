import request from './request'

export const getUserList = (params?: {
  keyword?: string
  page?: number
  pageSize?: number
}) => {
  return request.get('/admin/user/list', { params })
}

export const getUserDetail = (id: number) => {
  return request.get(`/admin/user/${id}`)
}

export const updateUserStatus = (id: number, status: number) => {
  return request.put(`/admin/user/status/${id}`, null, {
    params: { status }
  })
}

export const deleteUser = (id: number) => {
  return request.delete(`/admin/user/${id}`)
}
