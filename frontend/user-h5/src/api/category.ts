import request from './request'

export const getCategoryList = (merchantId: number) => {
  return request.get('/user/category/list', {
    params: { merchantId },
    silentError: true
  } as any)
}
