import request from './request'

export const addToCart = (data: {
  merchantId: number
  productId: number
  quantity: number
  selected?: number
}) => {
  return request.post('/user/cart/add', data)
}

export const getCartList = () => {
  return request.get('/user/cart/list')
}

export const updateCartQuantity = (cartId: number, quantity: number) => {
  return request.put(`/user/cart/quantity/${cartId}`, null, {
    params: { quantity }
  })
}

export const deleteCartItem = (cartId: number) => {
  return request.delete(`/user/cart/${cartId}`)
}

export const clearCart = () => {
  return request.delete('/user/cart/clear')
}

export const updateCartSelected = (cartId: number, selected: number) => {
  return request.put(`/user/cart/selected/${cartId}`, null, {
    params: { selected }
  })
}

export const updateAllSelected = (selected: number) => {
  return request.put('/user/cart/selected/all', null, {
    params: { selected }
  })
}

export const getCartCount = () => {
  return request.get('/user/cart/count')
}

export const getSelectedCart = () => {
  return request.get('/user/cart/selected')
}
