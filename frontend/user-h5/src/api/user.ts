import request from './request'

// 用户注册
export const register = (data: {
  username: string
  password: string
  phone: string
  nickname?: string
}) => {
  return request.post('/user/register', data)
}

// 用户登录
export const login = (data: {
  username: string
  password: string
}) => {
  return request.post('/user/login', data)
}

// 获取用户信息
export const getUserInfo = () => {
  return request.get('/user/center/info')
}

// 更新用户信息
export const updateUserInfo = (data: {
  nickname?: string
  avatar?: string
  phone?: string
  gender?: number
}) => {
  return request.put('/user/center/update', data)
}

// 修改密码
export const changePassword = (data: {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}) => {
  return request.put('/user/center/password', data)
}

// 上传头像
export const uploadAvatar = (base64Image: string) => {
  const formData = new URLSearchParams()
  formData.append('file', base64Image)
  return request.post('/user/center/avatar', formData, {
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}
