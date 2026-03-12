<template>
  <div class="user-page">
    <header class="user-header">
      <div class="avatar-wrap">
        <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" alt="avatar" />
        <el-icon v-else size="36" color="#fff"><UserFilled /></el-icon>
      </div>

      <div class="user-info">
        <h2>{{ displayName }}</h2>
        <p>{{ subText }}</p>
      </div>

      <el-button v-if="!isLoggedIn" type="primary" size="small" @click="goToLogin">登录</el-button>
    </header>

    <section v-if="isLoggedIn" class="stats">
      <div class="stat-card">
        <span class="value">{{ userStore.userInfo?.points || 0 }}</span>
        <span class="label">积分</span>
      </div>
      <div class="stat-card">
        <span class="value">¥{{ Number(userStore.userInfo?.totalAmount || 0).toFixed(2) }}</span>
        <span class="label">累计消费</span>
      </div>
      <div class="stat-card" @click="goToOrder">
        <span class="value">{{ orderCounts.pending }}</span>
        <span class="label">待支付</span>
      </div>
      <div class="stat-card" @click="goToOrder">
        <span class="value">{{ orderCounts.processing }}</span>
        <span class="label">进行中</span>
      </div>
    </section>

    <section class="action-list">
      <div class="action-item" @click="goToOrder">
        <span>我的订单</span>
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="goToAddress">
        <span>收货地址</span>
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="goToCoupon">
        <span>优惠券</span>
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="placeholder('客服中心')">
        <span>客服中心</span>
        <el-icon><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="goToSettings">
        <span>设置</span>
        <el-icon><ArrowRight /></el-icon>
      </div>
    </section>

    <div v-if="isLoggedIn" class="logout-wrap">
      <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
    </div>

    <nav class="bottom-nav safe-area-bottom">
      <div class="nav-item" @click="goToHome">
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
      <div class="nav-item active">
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
import { getOrderListByStatus } from '@/api/order'

const router = useRouter()
const userStore = useUserStore()

const orderCounts = ref({
  pending: 0,
  processing: 0
})

const isLoggedIn = computed(() => userStore.isLoggedIn)

const displayName = computed(() => {
  if (!isLoggedIn.value) return '请先登录'
  return userStore.userInfo?.nickname || userStore.userInfo?.username || '用户'
})

const subText = computed(() => {
  if (!isLoggedIn.value) return '登录后可查看订单、积分和会员信息'
  const levelMap = ['', '普通会员', '黄金会员', '铂金会员', '黑钻会员']
  const level = userStore.userLevel || 1
  return `会员等级：${levelMap[level] || '普通会员'}`
})

const loadOrderCounts = async () => {
  if (!isLoggedIn.value) {
    orderCounts.value = { pending: 0, processing: 0 }
    return
  }

  try {
    const [pendingRes, paidRes, deliveringRes] = await Promise.all([
      getOrderListByStatus(0),
      getOrderListByStatus(1),
      getOrderListByStatus(2)
    ])

    orderCounts.value.pending = Array.isArray(pendingRes.data) ? pendingRes.data.length : 0
    const paid = Array.isArray(paidRes.data) ? paidRes.data.length : 0
    const delivering = Array.isArray(deliveringRes.data) ? deliveringRes.data.length : 0
    orderCounts.value.processing = paid + delivering
  } catch {
    orderCounts.value = { pending: 0, processing: 0 }
  }
}

const ensureUserInfo = async () => {
  if (!isLoggedIn.value) return
  if (userStore.userInfo) return

  try {
    await userStore.fetchUserInfo()
  } catch {
    ElMessage.warning('登录状态已失效，请重新登录')
    router.push('/login')
  }
}

const placeholder = (name: string) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  ElMessage.info(`${name}功能建设中`)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      center: true,
      customClass: 'mobile-confirm-dialog'
    })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // 用户取消
  }
}

const goToHome = () => router.push('/')
const goToMenu = () => router.push('/menu')
const goToCart = () => router.push('/cart')
const goToOrder = () => router.push('/order')
const goToAddress = () => router.push('/address')
const goToCoupon = () => router.push('/coupon')
const goToSettings = () => router.push('/settings')
const goToLogin = () => router.push('/login')

onMounted(async () => {
  await ensureUserInfo()
  await loadOrderCounts()
})
</script>

<style scoped lang="scss">
.user-page {
  min-height: 100vh;
  background: $bg-color;
  padding-bottom: 72px;
}

.user-header {
  background: linear-gradient(135deg, #ff6b35 0%, #ff914d 100%);
  color: $white;
  padding: 20px 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar-wrap {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.user-info {
  flex: 1;

  h2 {
    margin: 0;
    font-size: 20px;
  }

  p {
    margin: 6px 0 0;
    font-size: 13px;
    opacity: 0.95;
  }
}

.stats {
  margin: 12px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.stat-card {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  box-shadow: $box-shadow-sm;
  display: flex;
  flex-direction: column;
  gap: 6px;

  .value {
    font-size: 18px;
    color: $text-primary;
    font-weight: 700;
  }

  .label {
    font-size: 12px;
    color: $text-tertiary;
  }
}

.action-list {
  margin: 12px;
  background: $white;
  border-radius: $border-radius-base;
  overflow: hidden;
}

.action-item {
  height: 48px;
  padding: 0 12px;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: $text-secondary;
  cursor: pointer;

  &:last-child {
    border-bottom: 0;
  }
}

.logout-wrap {
  margin: 16px 12px;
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
</style>
