<template>
  <div class="cart-page">
    <header class="cart-header">
      <h1>购物车</h1>
      <el-button v-if="isLoggedIn && cartItems.length > 0" text @click="clearAll">清空</el-button>
    </header>

    <div v-if="!isLoggedIn" class="state-wrap">
      <el-empty description="登录后查看购物车" />
      <el-button type="primary" @click="goToLogin">立即登录</el-button>
    </div>

    <div v-else-if="loading" class="state-wrap">
      <el-skeleton :rows="4" animated />
    </div>

    <div v-else-if="cartItems.length === 0" class="state-wrap">
      <el-empty description="购物车还是空的" />
      <el-button type="primary" @click="goToMenu">去点餐</el-button>
    </div>

    <main v-else class="cart-content">
      <article v-for="item in cartItems" :key="item.id" class="cart-item">
        <el-checkbox
          :model-value="Number(item.selected) === 1"
          @change="(val: boolean) => toggleItemSelected(item, val)"
        />

        <img class="item-image" :src="item.productImage || defaultImage" :alt="item.productName || '商品'" />

        <div class="item-info">
          <h3>{{ item.productName || '商品' }}</h3>
          <p v-if="item.productSpec">{{ item.productSpec }}</p>
          <div class="item-meta">
            <span class="price">¥{{ formatPrice(item.productPrice) }}</span>
            <div class="quantity-box">
              <el-button size="small" @click="changeQuantity(item, -1)">-</el-button>
              <span class="quantity">{{ item.quantity }}</span>
              <el-button size="small" type="primary" @click="changeQuantity(item, 1)">+</el-button>
            </div>
          </div>
        </div>

        <el-button text type="danger" @click="removeItem(item)">删除</el-button>
      </article>
    </main>

    <div v-if="isLoggedIn && cartItems.length > 0" class="checkout-bar">
      <el-checkbox :model-value="allSelected" @change="(val: boolean) => toggleAll(val)">全选</el-checkbox>
      <div class="summary">
        <span>已选 {{ selectedCount }} 件</span>
        <span class="amount">合计 ¥{{ selectedTotal }}</span>
      </div>
      <el-button type="primary" :disabled="selectedCount === 0" @click="goToCheckout">去结算</el-button>
    </div>

    <nav class="bottom-nav safe-area-bottom" :class="{ raised: isLoggedIn && cartItems.length > 0 }">
      <div class="nav-item" @click="goToHome">
        <el-icon size="22"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="goToMenu">
        <el-icon size="22"><Food /></el-icon>
        <span>菜单</span>
      </div>
      <div class="nav-item active">
        <el-icon size="22"><ShoppingCart /></el-icon>
        <span>购物车</span>
      </div>
      <div class="nav-item" @click="goToOrder">
        <el-icon size="22"><List /></el-icon>
        <span>订单</span>
      </div>
      <div class="nav-item" @click="goToUser">
        <el-icon size="22"><User /></el-icon>
        <span>我的</span>
      </div>
    </nav>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import {
  getCartList,
  updateCartQuantity,
  deleteCartItem,
  clearCart,
  updateCartSelected,
  updateAllSelected
} from '@/api/cart'
import { showRequestError } from '@/utils/request-error'

interface CartItem {
  id: number
  productId: number
  productName?: string
  productSpec?: string
  productImage?: string
  productPrice?: number
  quantity: number
  selected?: number
}

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const cartItems = ref<CartItem[]>([])
const defaultImage = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=300&auto=format&fit=crop'

const isLoggedIn = computed(() => userStore.isLoggedIn)

const allSelected = computed(() => {
  return cartItems.value.length > 0 && cartItems.value.every((item) => Number(item.selected) === 1)
})

const selectedCount = computed(() => {
  return cartItems.value
    .filter((item) => Number(item.selected) === 1)
    .reduce((sum, item) => sum + Number(item.quantity || 0), 0)
})

const selectedTotal = computed(() => {
  const total = cartItems.value
    .filter((item) => Number(item.selected) === 1)
    .reduce((sum, item) => sum + Number(item.productPrice || 0) * Number(item.quantity || 0), 0)
  return total.toFixed(2)
})

const formatPrice = (value?: number) => Number(value || 0).toFixed(2)

const loadCart = async () => {
  if (!isLoggedIn.value) {
    cartItems.value = []
    return
  }

  loading.value = true
  try {
    const res = await getCartList()
    const list = Array.isArray(res.data) ? res.data : []
    cartItems.value = list.map((item: CartItem) => ({
      ...item,
      selected: Number(item.selected ?? 1)
    }))
  } catch (error: any) {
    cartItems.value = []
    showRequestError(error, '加载购物车失败')
  } finally {
    loading.value = false
  }
}

const changeQuantity = async (item: CartItem, delta: number) => {
  try {
    const next = Number(item.quantity || 0) + delta
    if (next <= 0) {
      await deleteCartItem(item.id)
    } else {
      await updateCartQuantity(item.id, next)
    }
    await loadCart()
  } catch (error: any) {
    showRequestError(error, '更新数量失败')
  }
}

const toggleItemSelected = async (item: CartItem, checked: boolean) => {
  try {
    await updateCartSelected(item.id, checked ? 1 : 0)
    item.selected = checked ? 1 : 0
  } catch (error: any) {
    showRequestError(error, '更新选中状态失败')
  }
}

const toggleAll = async (checked: boolean) => {
  try {
    await updateAllSelected(checked ? 1 : 0)
    await loadCart()
  } catch (error: any) {
    showRequestError(error, '更新全选状态失败')
  }
}

const removeItem = async (item: CartItem) => {
  try {
    await deleteCartItem(item.id)
    ElMessage.success('商品已移除')
    await loadCart()
  } catch (error: any) {
    showRequestError(error, '删除失败')
  }
}

const clearAll = async () => {
  try {
    await ElMessageBox.confirm('确定清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await clearCart()
    ElMessage.success('购物车已清空')
    await loadCart()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '清空失败')
    }
  }
}

const goToCheckout = () => router.push('/checkout')
const goToHome = () => router.push('/')
const goToMenu = () => router.push('/menu')
const goToOrder = () => router.push('/order')
const goToUser = () => router.push('/user')
const goToLogin = () => router.push('/login')

onMounted(() => {
  loadCart()
})
</script>

<style scoped lang="scss">
.cart-page {
  min-height: 100vh;
  background: $bg-color;
  padding-bottom: 70px;
}

.cart-header {
  padding: 12px 16px;
  background: $white;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;

  h1 {
    margin: 0;
    font-size: 20px;
  }
}

.state-wrap {
  padding: 36px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.cart-content {
  padding: 12px;
}

.cart-item {
  background: $white;
  border-radius: $border-radius-base;
  margin-bottom: 10px;
  padding: 10px;
  display: grid;
  grid-template-columns: auto 78px 1fr auto;
  gap: 10px;
  align-items: center;
}

.item-image {
  width: 78px;
  height: 78px;
  border-radius: 8px;
  object-fit: cover;
}

.item-info {
  min-width: 0;

  h3 {
    margin: 0;
    font-size: 14px;
    color: $text-primary;
  }

  p {
    margin: 4px 0 8px;
    font-size: 12px;
    color: $text-tertiary;
  }
}

.item-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price {
  color: $primary-color;
  font-size: 16px;
  font-weight: 700;
}

.quantity-box {
  display: flex;
  align-items: center;
  gap: 8px;
}

.quantity {
  min-width: 20px;
  text-align: center;
  font-size: 13px;
}

.checkout-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 60px;
  height: 56px;
  background: $white;
  border-top: 1px solid $border-color;
  padding: 0 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 99;
}

.summary {
  flex: 1;
  display: flex;
  flex-direction: column;
  font-size: 12px;
  color: $text-secondary;

  .amount {
    color: $primary-color;
    font-size: 16px;
    font-weight: 700;
  }
}

.bottom-nav {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: $white;
  border-top: 1px solid $border-color;
  z-index: 100;

  &.raised {
    box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.08);
  }
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: $text-tertiary;
  cursor: pointer;

  span {
    font-size: 12px;
  }

  &.active,
  &:hover {
    color: $primary-color;
  }
}
</style>

