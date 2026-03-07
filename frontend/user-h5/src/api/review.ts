import request from './request'

// 提交评价
export const submitReview = (data: {
  orderId: number
  merchantId: number
  productId?: number
  rating: number
  content: string
  images?: string
}) => {
  return request.post('/user/review', data)
}

// 查询订单评价
export const getReviewByOrder = (orderId: number) => {
  return request.get(`/user/review/order/${orderId}`)
}

// 查询商品评价列表
export const getProductReviews = (productId: number) => {
  return request.get(`/user/review/product/${productId}`)
}

// 查询我的评价
export const getMyReviews = () => {
  return request.get('/user/review/my')
}
