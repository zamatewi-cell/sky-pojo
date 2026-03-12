<template>
  <div class="home-page">
    <section class="hero">
      <h1>今天吃点什么？</h1>
      <p>新鲜食材，30 分钟送达</p>
      <div class="hero-actions">
        <el-button type="primary" @click="goToMenu">立即点餐</el-button>
        <el-button @click="goToReservation">预约到店</el-button>
      </div>
    </section>

    <section class="coupon-hero">
      <div class="coupon-copy">
        <span class="eyebrow">福利中心</span>
        <h2>先领券，再下单更划算</h2>
        <p>新客券、满减券、夜宵折扣券都放在领券中心。领取后，满足门槛会在结算页自动可选。</p>
      </div>
      <div class="coupon-meta">
        <div class="coupon-tags">
          <span v-for="item in couponHighlights" :key="item" class="coupon-tag">{{ item }}</span>
        </div>
        <el-button type="primary" class="coupon-button" @click="goToCouponCenter">去领券</el-button>
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>推荐商品</h2>
        <span class="link" @click="goToMenu">查看全部</span>
      </div>
      <div v-if="recommendProducts.length > 0" class="product-grid">
        <div v-for="item in recommendProducts" :key="item.id" class="product-card">
          <img :src="item.image || defaultImage" :alt="item.name" @error="handleImageError" />
          <div class="content">
            <h3>{{ item.name }}</h3>
            <p>{{ item.description || '人气推荐，放心下单' }}</p>
            <div class="meta">
              <span class="price">¥{{ Number(item.price || 0).toFixed(2) }}</span>
              <el-button type="primary" size="small" @click="addToCart(item)">加入购物车</el-button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无推荐商品" />
    </section>

    <section class="section">
      <div class="section-head">
        <h2>新品尝鲜</h2>
        <span class="link" @click="goToMenu">查看全部</span>
      </div>
      <div v-if="newProducts.length > 0" class="product-grid small">
        <div v-for="item in newProducts" :key="item.id" class="product-card">
          <img :src="item.image || defaultImage" :alt="item.name" @error="handleImageError" />
          <div class="content">
            <h3>{{ item.name }}</h3>
            <div class="meta">
              <span class="price">¥{{ Number(item.price || 0).toFixed(2) }}</span>
              <el-button type="primary" size="small" plain @click="addToCart(item)">加购</el-button>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无新品" />
    </section>

    <nav class="bottom-nav safe-area-bottom">
      <div class="nav-item active">
        <el-icon size="22"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="nav-item" @click="goToMenu">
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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getNewProducts, getRecommendProducts } from '@/api/product'
import { addToCart as addToCartApi } from '@/api/cart'
import { useUserStore } from '@/store/modules/user'
import { showRequestError } from '@/utils/request-error'
import productPlaceholder from '@/assets/images/product-placeholder.svg'

interface ProductItem {
  id: number
  name: string
  description?: string
  image?: string
  price?: number
}

const router = useRouter()
const userStore = useUserStore()

const recommendProducts = ref<ProductItem[]>([])
const newProducts = ref<ProductItem[]>([])

const defaultImage = productPlaceholder
const couponHighlights = ['满39减6', '满59减12', '夜宵85折', '甜品满25减5']

const fallbackProducts: ProductItem[] = [
  { id: 9001, name: '黑椒牛肉饭', description: '牛肉嫩滑，酱香浓郁', price: 26, image: 'https://images.unsplash.com/photo-1512058564366-18510be2db19?w=400&auto=format&fit=crop' },
  { id: 9002, name: '鲜虾云吞面', description: '汤鲜味美，现煮现做', price: 22, image: 'https://images.unsplash.com/photo-1612929633738-8fe44f7ec841?w=400&auto=format&fit=crop' },
  { id: 9003, name: '柠檬鸡排套餐', description: '酥脆鸡排配爽口沙拉', price: 29, image: 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=400&auto=format&fit=crop' },
  { id: 9004, name: '番茄肉酱意面', description: '经典风味，酸甜开胃', price: 24, image: 'https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=400&auto=format&fit=crop' }
]

const loadProducts = async () => {
  try {
    const [recommendRes, newRes] = await Promise.all([
      getRecommendProducts(4),
      getNewProducts(4)
    ])

    recommendProducts.value = Array.isArray(recommendRes.data) ? recommendRes.data : []
    newProducts.value = Array.isArray(newRes.data) ? newRes.data : []

    if (recommendProducts.value.length === 0 && newProducts.value.length === 0) {
      recommendProducts.value = fallbackProducts.slice(0, 2)
      newProducts.value = fallbackProducts.slice(2, 4)
      ElMessage.info('当前接口暂无商品数据，已展示演示内容')
    }
  } catch (error: any) {
    recommendProducts.value = fallbackProducts.slice(0, 2)
    newProducts.value = fallbackProducts.slice(2, 4)
    showRequestError(error, '加载商品失败，已切换演示内容')
  }
}

const addToCart = async (item: ProductItem) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再加入购物车')
    router.push('/login')
    return
  }

  if (item.id >= 9000) {
    ElMessage.warning('演示商品不可下单，请先导入真实商品数据')
    return
  }

  try {
    await addToCartApi({ merchantId: 1, productId: item.id, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (error: any) {
    showRequestError(error, '加入购物车失败')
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

const goToReservation = () => router.push('/reservation')
const goToCouponCenter = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('登录后即可领取优惠券')
    router.push('/login')
    return
  }

  router.push('/coupon')
}
const goToMenu = () => router.push('/menu')
const goToCart = () => router.push('/cart')
const goToOrder = () => router.push('/order')
const goToUser = () => router.push('/user')

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.home-page {
  min-height: 100vh;
  padding-bottom: 80px;
  background: $bg-color;
}

.hero {
  padding: 36px 16px;
  background: linear-gradient(135deg, #ff6b35 0%, #ff914d 100%);
  color: $white;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    inset: auto -60px -70px auto;
    width: 180px;
    height: 180px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.14);
  }

  h1 {
    margin: 0;
    font-size: 28px;
    font-weight: 700;
  }

  p {
    margin: 10px 0 16px;
    opacity: 0.95;
  }

  .hero-actions {
    display: flex;
    gap: 10px;
  }
}

.coupon-hero {
  margin: -14px 12px 12px;
  padding: 16px;
  border-radius: 20px;
  background:
    linear-gradient(135deg, rgba(125, 76, 38, 0.96) 0%, rgba(198, 123, 92, 0.96) 58%, rgba(212, 196, 168, 0.96) 100%);
  box-shadow: 0 16px 36px rgba(112, 65, 35, 0.16);
  color: #fff7ef;
}

.coupon-copy {
  h2 {
    margin: 6px 0 8px;
    font-size: 22px;
    line-height: 1.2;
  }

  p {
    margin: 0;
    line-height: 1.6;
    color: rgba(255, 247, 239, 0.88);
  }
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 247, 239, 0.16);
  font-size: 12px;
  letter-spacing: 0.08em;
}

.coupon-meta {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
}

.coupon-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.coupon-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 72px;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 247, 239, 0.16);
  font-size: 12px;
  font-weight: 600;
}

.coupon-button {
  flex-shrink: 0;
  border: none;
  background: #fff7ef;
  color: #8b4513;
}

.section {
  margin: 12px;
  padding: 14px;
  background: $white;
  border-radius: $border-radius-lg;
  box-shadow: $box-shadow-sm;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;

  h2 {
    margin: 0;
    font-size: 18px;
  }

  .link {
    font-size: 13px;
    color: $text-tertiary;
    cursor: pointer;
  }
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;

  &.small .product-card img {
    height: 90px;
  }
}

.product-card {
  border: 1px solid $border-color;
  border-radius: $border-radius-base;
  overflow: hidden;
  background: $white;

  img {
    width: 100%;
    height: 110px;
    box-sizing: border-box;
    padding: 8px;
    object-fit: contain;
    object-position: center;
    background: linear-gradient(180deg, #fff9f2 0%, #fff4ea 100%);
    display: block;
  }

  .content {
    padding: 10px;

    h3 {
      margin: 0;
      font-size: 14px;
      color: $text-primary;
    }

    p {
      margin: 6px 0;
      font-size: 12px;
      color: $text-tertiary;
      min-height: 32px;
      line-height: 16px;
    }

    .meta {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }
}

.price {
  color: $primary-color;
  font-weight: 700;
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

@media (max-width: 640px) {
  .coupon-meta {
    flex-direction: column;
    align-items: stretch;
  }

  .coupon-button {
    width: 100%;
  }
}
</style>

