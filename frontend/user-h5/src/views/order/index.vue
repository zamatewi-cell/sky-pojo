<template>
  <div class="order-page">
    <header class="order-header">
      <h1>我的订单</h1>
    </header>

    <div v-if="isLoggedIn" class="tabs">
      <div v-for="tab in tabs" :key="tab.value" class="tab" :class="{ active: currentTab === tab.value }" @click="switchTab(tab.value)">
        {{ tab.label }}
      </div>
    </div>

    <div v-if="!isLoggedIn" class="state-wrap">
      <el-empty description="登录后查看订单" />
      <el-button type="primary" @click="goToLogin">立即登录</el-button>
    </div>

    <div v-else-if="loading" class="state-wrap">
      <el-skeleton :rows="4" animated />
    </div>

    <div v-else-if="orders.length === 0" class="state-wrap">
      <el-empty description="暂无订单" />
      <el-button type="primary" @click="goToMenu">去下单</el-button>
    </div>

    <main v-else class="order-list">
      <article v-for="order in orders" :key="order.id" class="order-card">
        <div class="top-row">
          <div class="merchant">{{ order.merchantName || '默认商家' }}</div>
          <div class="status">{{ getStatusText(order.status) }}</div>
        </div>

        <div class="items">
          <div v-for="item in getOrderItems(order)" :key="item.id" class="item-row">
            <span class="name">{{ item.productName }}</span>
            <span class="count">x{{ item.quantity }}</span>
          </div>
        </div>

        <div class="bottom-row">
          <span>{{ formatTime(order.createTime) }}</span>
          <span class="amount">合计 ¥{{ Number(order.payAmount ?? order.totalAmount ?? 0).toFixed(2) }}</span>
        </div>

        <div class="actions">
          <el-button v-if="Number(order.status) === 0" size="small" @click="cancel(order)">取消订单</el-button>
          <el-button v-if="Number(order.status) === 0" type="primary" size="small" @click="pay(order)">立即支付</el-button>
          <el-button v-if="[1, 2].includes(Number(order.status))" type="primary" size="small" @click="track(order)">查看配送</el-button>
          <el-button v-if="Number(order.status) === 2" size="small" @click="confirm(order)">确认收货</el-button>
          <el-button v-if="Number(order.status) >= 3" size="small" @click="reorderOrder(order)">再来一单</el-button>
        </div>
      </article>
    </main>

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
      <div class="nav-item active">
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
import { cancelOrder, completeOrder, getOrderList, getOrderListByStatus, reorder as reorderApi } from '@/api/order'
import { mockPayment } from '@/api/payment'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const userStore = useUserStore()

const tabs = [
  { label: '全部', value: -1 },
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '配送中', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 }
]

const currentTab = ref(-1)
const orders = ref<any[]>([])
const loading = ref(false)

const isLoggedIn = computed(() => userStore.isLoggedIn)

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '配送中',
    3: '已完成',
    4: '已取消',
    5: '退款中',
    6: '已退款'
  }
  return map[Number(status)] || '未知状态'
}

const getOrderItems = (order: any) => {
  if (!order) return []
  if (Array.isArray(order.orderDetails)) return order.orderDetails
  if (Array.isArray(order.items)) return order.items
  return []
}

const formatTime = (raw?: string) => {
  if (!raw) return '--'
  const date = new Date(raw)
  if (Number.isNaN(date.getTime())) return raw
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${m}-${d} ${h}:${min}`
}

const loadOrders = async () => {
  if (!isLoggedIn.value) return

  loading.value = true
  try {
    const res = currentTab.value === -1 ? await getOrderList() : await getOrderListByStatus(currentTab.value)
    orders.value = Array.isArray(res.data) ? res.data : []
  } catch (error: any) {
    orders.value = []
    showRequestError(error, '加载订单失败')
  } finally {
    loading.value = false
  }
}

const switchTab = (value: number) => {
  currentTab.value = value
  loadOrders()
}

const cancel = async (order: any) => {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(order.id, '用户取消')
    ElMessage.success('订单已取消')
    await loadOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '取消失败')
    }
  }
}

const pay = async (order: any) => {
  try {
    await mockPayment({
      orderId: order.id,
      payType: 1
    })
    ElMessage.success('模拟支付成功')
    router.push(`/order/tracking/${order.id}`)
  } catch (error: any) {
    showRequestError(error, '支付失败')
  }
}

const track = (order: any) => {
  router.push(`/order/tracking/${order.id}`)
}

const confirm = async (order: any) => {
  try {
    await completeOrder(order.id)
    ElMessage.success('确认收货成功')
    await loadOrders()
  } catch (error: any) {
    showRequestError(error, '确认失败')
  }
}

const reorderOrder = async (order: any) => {
  try {
    await reorderApi(order.id)
    ElMessage.success('已加入购物车')
    router.push('/cart')
  } catch (error: any) {
    showRequestError(error, '操作失败')
  }
}

const goToHome = () => router.push('/')
const goToMenu = () => router.push('/menu')
const goToCart = () => router.push('/cart')
const goToUser = () => router.push('/user')
const goToLogin = () => router.push('/login')

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.order-page {
  min-height: 100vh;
  background: $bg-color;
  padding-bottom: 70px;
}

.order-header {
  background: $white;
  padding: 14px 16px;

  h1 {
    margin: 0;
    font-size: 20px;
  }
}

.tabs {
  display: flex;
  background: $white;
  border-top: 1px solid $border-color;
  border-bottom: 1px solid $border-color;
  overflow-x: auto;

  .tab {
    flex: 1;
    min-width: 70px;
    text-align: center;
    padding: 10px 0;
    font-size: 13px;
    color: $text-secondary;
    cursor: pointer;

    &.active {
      color: $primary-color;
      font-weight: 600;
      border-bottom: 2px solid $primary-color;
    }
  }
}

.state-wrap {
  padding: 40px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.order-list {
  padding: 12px;
}

.order-card {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  margin-bottom: 10px;
}

.top-row,
.bottom-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.merchant {
  font-size: 15px;
  font-weight: 600;
}

.status {
  font-size: 13px;
  color: $primary-color;
}

.items {
  padding: 10px 0;
}

.item-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: $text-secondary;
  font-size: 13px;
  margin-bottom: 4px;
}

.bottom-row {
  padding-top: 8px;
  border-top: 1px solid $border-color;
  font-size: 12px;
  color: $text-tertiary;

  .amount {
    color: $text-primary;
    font-weight: 600;
  }
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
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

