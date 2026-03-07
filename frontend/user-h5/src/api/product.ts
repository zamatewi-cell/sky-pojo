import request from './request'

export const getProductDetail = (id: number) => {
  return request.get(`/user/product/${id}`)
}

export const getProductsByCategory = (categoryId: number) => {
  return request.get('/user/product/list', {
    params: { categoryId },
    silentError: true
  } as any)
}

export const getRecommendProducts = (limit = 6) => {
  return request.get('/user/product/recommend', {
    params: { limit },
    silentError: true
  } as any)
}

export const getNewProducts = (limit = 6) => {
  return request.get('/user/product/new', {
    params: { limit },
    silentError: true
  } as any)
}

export const getHotProducts = (limit = 6) => {
  return request.get('/user/product/hot', {
    params: { limit },
    silentError: true
  } as any)
}
