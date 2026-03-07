// 用户类型定义

export interface UserLoginDTO {
  username: string
  password: string
}

export interface UserRegisterDTO {
  username: string
  password: string
  phone: string
  nickname?: string
}

export interface UserLoginVO {
  id: number
  username: string
  nickname: string
  avatar: string
  token: string
  level: number
}

export interface UserVO {
  id: number
  username: string
  phone: string
  avatar: string
  nickname: string
  email: string
  gender: number
  birthday: string
  level: number
  points: number
  totalAmount: number
}
