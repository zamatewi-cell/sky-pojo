import request from './request'

export const getActiveCoupons = () => {
  return request.get('/user/coupon/list')
}

export const receiveCoupon = (couponId: number) => {
  return request.post(`/user/coupon/receive/${couponId}`)
}

export const getMyCoupons = () => {
  return request.get('/user/coupon/my')
}

export const getUsedCoupons = () => {
  return request.get('/user/coupon/my/used')
}
