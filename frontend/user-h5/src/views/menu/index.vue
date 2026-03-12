<template>
  <div class="menu-page" data-testid="menu-page">
    <div class="menu-header">
      <div class="search-bar" data-testid="menu-search-entry" @click="goToSearch">
        <el-icon size="20" color="#9a9ab0"><Search /></el-icon>
        <span class="placeholder">搜索美食...</span>
      </div>
    </div>

    <div class="menu-content">
      <aside class="category-list">
        <div
          v-for="item in categories"
          :key="item.id"
          class="category-item"
          :class="{ active: currentCategory === item.id }"
          @click="selectCategory(item.id)"
        >
          {{ item.name }}
        </div>
      </aside>

      <main class="product-list">
        <div v-if="loading" class="loading-box">
          <el-skeleton :rows="3" animated />
        </div>
        <el-empty v-else-if="products.length === 0" description="暂无商品" />
        <template v-else>
          <div v-if="useDemoData" class="demo-tip">当前为演示菜单，导入真实商品数据后可下单</div>
          <article v-for="item in products" :key="item.id" class="product-card">
            <img :src="item.image || defaultImage" :alt="item.name" class="product-image" @error="handleImageError" />
            <div class="product-info">
              <h3>{{ item.name }}</h3>
              <p>{{ item.description || '现做现卖，欢迎品尝' }}</p>
              <div class="meta">
                <span class="sales">月售 {{ item.sales || 0 }}</span>
                <span class="price">¥{{ Number(item.price || 0).toFixed(2) }}</span>
              </div>
              <div class="actions">
                <template v-if="getCartQuantity(item.id) > 0 && !useDemoData">
                  <el-button circle size="small" @click.stop="decreaseQuantity(item)">
                    <el-icon><Minus /></el-icon>
                  </el-button>
                  <span class="quantity">{{ getCartQuantity(item.id) }}</span>
                </template>
                <el-button type="primary" circle size="small" @click.stop="addToCart(item)">
                  <el-icon><Plus /></el-icon>
                </el-button>
              </div>
            </div>
          </article>
        </template>
      </main>
    </div>

    <div class="cart-bar" v-if="!useDemoData && cartTotalCount > 0" @click="goToCart">
      <div class="cart-left">
        <el-icon size="24"><ShoppingCart /></el-icon>
        <span class="badge">{{ cartTotalCount }}</span>
        <span class="total">¥{{ cartTotalAmount }}</span>
      </div>
      <el-button type="primary">去结算</el-button>
    </div>

    <nav class="bottom-nav safe-area-bottom" :class="{ raised: !useDemoData && cartTotalCount > 0 }">
      <div class="nav-item" @click="goToHome">
        <el-icon size="22"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="nav-item active">
        <el-icon size="22"><Food /></el-icon>
        <span>菜单</span>
      </div>
      <div class="nav-item" @click="goToCart">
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
import { ElMessage } from 'element-plus'
import { getCategoryList } from '@/api/category'
import { getProductsByCategory } from '@/api/product'
import { addToCart as addToCartApi, deleteCartItem, getCartList, updateCartQuantity } from '@/api/cart'
import { useUserStore } from '@/store/modules/user'
import { showRequestError } from '@/utils/request-error'
import productPlaceholder from '@/assets/images/product-placeholder.svg'

interface CategoryItem {
  id: number
  name: string
}

interface ProductItem {
  id: number
  name: string
  description?: string
  image?: string
  sales?: number
  price?: number
}

const router = useRouter()
const userStore = useUserStore()

const categories = ref<CategoryItem[]>([])
const currentCategory = ref<number>(0)
const products = ref<ProductItem[]>([])
const loading = ref(false)
const cartItems = ref<any[]>([])

const defaultImage = productPlaceholder
const useDemoData = ref(false)

const demoCategories: CategoryItem[] = [
  { id: 101, name: '招牌热销' },
  { id: 102, name: '盖饭套餐' },
  { id: 103, name: '粉面小吃' },
  { id: 104, name: '饮品甜点' }
]

const demoProducts: Record<number, ProductItem[]> = {
  101: [
    { id: 9101, name: '黑椒牛柳饭', description: '牛柳鲜嫩，黑椒浓香', price: 28, sales: 321, image: 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400&auto=format&fit=crop' },
    { id: 9102, name: '香辣鸡腿堡', description: '外酥里嫩，微辣过瘾', price: 19, sales: 218, image: 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&auto=format&fit=crop' }
  ],
  102: [
    { id: 9201, name: '香菇滑鸡饭', description: '鲜香菇配滑嫩鸡肉', price: 24, sales: 165, image: 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400&auto=format&fit=crop' },
    { id: 9202, name: '咖喱猪排饭', description: '浓郁咖喱，金黄猪排', price: 26, sales: 143, image: 'https://images.unsplash.com/photo-1515003197210-e0cd71810b5f?w=400&auto=format&fit=crop' }
  ],
  103: [
    { id: 9301, name: '鲜虾云吞面', description: '汤底清甜，云吞饱满', price: 22, sales: 257, image: 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=400&auto=format&fit=crop' },
    { id: 9302, name: '酸辣粉', description: '酸爽开胃，Q 弹劲道', price: 18, sales: 402, image: 'https://images.unsplash.com/photo-1626200419199-391ae4be7a41?w=400&auto=format&fit=crop' }
  ],
  104: [
    { id: 9401, name: '杨枝甘露', description: '芒果清甜，口感丰富', price: 14, sales: 188, image: 'https://images.unsplash.com/photo-1464306076886-da185f6a9d05?w=400&auto=format&fit=crop' },
    { id: 9402, name: '芝士奶盖茶', description: '茶香和奶香平衡', price: 16, sales: 267, image: 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&auto=format&fit=crop' }
  ]
}

const cartTotalCount = computed(() => cartItems.value.reduce((sum, item) => sum + Number(item.quantity || 0), 0))
const cartTotalAmount = computed(() => cartItems.value.reduce((sum, item) => sum + Number(item.productPrice || 0) * Number(item.quantity || 0), 0).toFixed(2))

const getCartQuantity = (productId: number) => {
  const target = cartItems.value.find((item) => item.productId === productId)
  return target ? Number(target.quantity || 0) : 0
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryList(1)
    const fetched = Array.isArray(res.data) ? res.data : []

    if (fetched.length > 0) {
      useDemoData.value = false
      categories.value = fetched
    } else {
      useDemoData.value = true
      categories.value = demoCategories
      ElMessage.info('当前后端分类为空，已展示演示菜单')
    }

    currentCategory.value = categories.value[0]?.id || 0
    await loadProducts()
  } catch (error: any) {
    useDemoData.value = true
    categories.value = demoCategories
    currentCategory.value = demoCategories[0].id
    products.value = demoProducts[currentCategory.value] || []
    showRequestError(error, '加载分类失败，已切换演示菜单')
  } finally {
    loading.value = false
  }
}

const loadProducts = async () => {
  if (!currentCategory.value) {
    products.value = []
    return
  }

  if (useDemoData.value) {
    products.value = demoProducts[currentCategory.value] || []
    return
  }

  loading.value = true
  try {
    const res = await getProductsByCategory(currentCategory.value)
    const fetched = Array.isArray(res.data) ? res.data : []

    if (fetched.length === 0) {
      useDemoData.value = true
      categories.value = demoCategories
      currentCategory.value = demoCategories[0].id
      products.value = demoProducts[currentCategory.value] || []
      ElMessage.info('当前分类暂无商品，已切换演示菜单')
    } else {
      products.value = fetched
    }
  } catch (error: any) {
    useDemoData.value = true
    categories.value = demoCategories
    currentCategory.value = demoCategories[0].id
    products.value = demoProducts[currentCategory.value] || []
    showRequestError(error, '加载商品失败，已切换演示菜单')
  } finally {
    loading.value = false
  }
}

const loadCart = async () => {
  if (!userStore.isLoggedIn || useDemoData.value) {
    cartItems.value = []
    return
  }

  try {
    const res = await getCartList()
    cartItems.value = Array.isArray(res.data) ? res.data : []
  } catch {
    cartItems.value = []
  }
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement | null
  if (!target || target.dataset.fallbackApplied === 'true') {
    return
  }

  target.dataset.fallbackApplied = 'true'
  target.src = defaultImage
}

const selectCategory = (categoryId: number) => {
  currentCategory.value = categoryId
  loadProducts()
}

const addToCart = async (item: ProductItem) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再加入购物车')
    router.push('/login')
    return
  }

  if (useDemoData.value || item.id >= 9000) {
    ElMessage.warning('演示商品不可下单，请导入真实商品数据')
    return
  }

  try {
    const target = cartItems.value.find((cartItem) => cartItem.productId === item.id)
    if (target) {
      await updateCartQuantity(target.id, Number(target.quantity || 0) + 1)
    } else {
      await addToCartApi({ merchantId: 1, productId: item.id, quantity: 1 })
    }

    ElMessage.success('已加入购物车')
    await loadCart()
  } catch (error: any) {
    showRequestError(error, '加入购物车失败')
  }
}

const decreaseQuantity = async (item: ProductItem) => {
  const target = cartItems.value.find((cartItem) => cartItem.productId === item.id)
  if (!target) return

  try {
    const current = Number(target.quantity || 0)
    if (current <= 1) {
      await deleteCartItem(target.id)
    } else {
      await updateCartQuantity(target.id, current - 1)
    }

    await loadCart()
  } catch (error: any) {
    showRequestError(error, '更新购物车失败')
  }
}

const goToSearch = () => router.push('/search')
const goToHome = () => router.push('/')
const goToCart = () => router.push('/cart')
const goToOrder = () => router.push('/order')
const goToUser = () => router.push('/user')

onMounted(async () => {
  await loadCategories()
  await loadCart()
})
</script>

<style scoped lang="scss">
.menu-page {
  min-height: 100vh;
  padding-bottom: 70px;
  background: $bg-color;
}

.menu-header {
  padding: 12px;
  background: $white;
  border-bottom: 1px solid $border-color;
}

.search-bar {
  height: 40px;
  border-radius: 20px;
  background: $bg-color;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 12px;
  cursor: pointer;

  .placeholder {
    color: $text-tertiary;
    font-size: 14px;
  }
}

.menu-content {
  display: flex;
  height: calc(100vh - 122px);
}

.category-list {
  width: 88px;
  background: $white;
  overflow-y: auto;
  border-right: 1px solid $border-color;
}

.category-item {
  padding: 14px 8px;
  text-align: center;
  font-size: 13px;
  color: $text-secondary;
  cursor: pointer;

  &.active {
    color: $primary-color;
    font-weight: 600;
    background: #fff5f0;
    border-left: 3px solid $primary-color;
  }
}

.product-list {
  flex: 1;
  padding: 10px;
  overflow-y: auto;
}

.loading-box {
  padding: 12px;
}

.demo-tip {
  margin-bottom: 10px;
  padding: 8px 10px;
  border-radius: 6px;
  background: #fff7e6;
  color: #d48806;
  font-size: 12px;
}

.product-card {
  display: flex;
  gap: 10px;
  background: $white;
  border-radius: $border-radius-base;
  padding: 10px;
  margin-bottom: 10px;
}

.product-image {
  width: 84px;
  height: 84px;
  box-sizing: border-box;
  padding: 6px;
  object-fit: contain;
  object-position: center;
  border-radius: 8px;
  background: linear-gradient(180deg, #fff9f2 0%, #fff4ea 100%);
  border: 1px solid #f4e4d2;
}

.product-info {
  flex: 1;

  h3 {
    margin: 0;
    font-size: 15px;
    color: $text-primary;
  }

  p {
    margin: 6px 0;
    min-height: 32px;
    font-size: 12px;
    color: $text-tertiary;
    line-height: 16px;
  }
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .sales {
    font-size: 12px;
    color: $text-tertiary;
  }

  .price {
    font-size: 16px;
    font-weight: 700;
    color: $primary-color;
  }
}

.actions {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;

  .quantity {
    min-width: 18px;
    text-align: center;
    font-size: 13px;
    font-weight: 600;
  }
}

.cart-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 60px;
  height: 52px;
  padding: 0 12px;
  background: $white;
  border-top: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  z-index: 99;

  .cart-left {
    display: flex;
    align-items: center;
    gap: 8px;
    position: relative;

    .badge {
      position: absolute;
      top: -7px;
      left: 16px;
      min-width: 16px;
      height: 16px;
      border-radius: 8px;
      background: #ff4d4f;
      color: $white;
      font-size: 10px;
      text-align: center;
      line-height: 16px;
      padding: 0 4px;
    }

    .total {
      font-size: 18px;
      font-weight: 700;
      color: $primary-color;
      margin-left: 8px;
    }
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

