<template>
  <div class="tracking-page">
    <header class="tracking-header">
      <el-button text @click="goToOrderList">返回</el-button>
      <h1>配送跟踪</h1>
      <el-button text :loading="refreshing" @click="refreshOrder">刷新</el-button>
    </header>

    <div v-if="loading" class="state-wrap">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="!order" class="state-wrap">
      <el-empty description="订单不存在或已删除" />
      <el-button type="primary" @click="goToOrderList">返回订单页</el-button>
    </div>

    <main v-else class="tracking-content">
      <section class="status-card">
        <h2>{{ statusTitle }}</h2>
        <p>{{ statusDescription }}</p>
        <el-steps :active="stepActive" finish-status="success" align-center>
          <el-step title="已下单" />
          <el-step title="已支付" />
          <el-step title="配送中" />
          <el-step title="已完成" />
        </el-steps>
        <div class="status-actions">
          <el-button v-if="Number(order.status) === 0" type="primary" @click="payNow">立即支付</el-button>
          <el-button v-if="Number(order.status) === 2" type="success" @click="confirmReceived">确认收货</el-button>
        </div>
      </section>

      <section class="route-card">
        <div class="route-title">骑手路线图（演示）</div>
        <div class="route-desc">{{ routeText }}</div>
        <div class="route-track">
          <div class="point start">商家</div>
          <div class="line">
            <div class="line-bg" />
            <div class="line-progress" :style="{ width: `${progressPercent}%` }" />
            <div class="rider" :style="{ left: `${progressPercent}%` }">骑手</div>
          </div>
          <div class="point end">您</div>
        </div>
      </section>

      <section class="order-card">
        <div class="title">订单信息</div>
        <div class="info-row">
          <span>订单号</span>
          <span>{{ order.orderNo }}</span>
        </div>
        <div class="info-row">
          <span>下单时间</span>
          <span>{{ formatTime(order.createTime) }}</span>
        </div>
        <div class="info-row">
          <span>收货人</span>
          <span>{{ order.contactName }} {{ order.contactPhone }}</span>
        </div>
        <div class="info-row">
          <span>收货地址</span>
          <span class="address">{{ order.address }}</span>
        </div>
        <div class="info-row">
          <span>支付方式</span>
          <span>{{ payment?.payTypeText || '-' }}</span>
        </div>

        <div class="items">
          <div v-for="item in orderItems" :key="item.id" class="item">
            <span>{{ item.productName }}</span>
            <span>x{{ item.quantity }}</span>
          </div>
        </div>

        <div class="amount-row">
          <span>实付金额</span>
          <strong>¥{{ Number(order.payAmount || 0).toFixed(2) }}</strong>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { completeOrder, getOrderDetail } from '@/api/order'
import { getPaymentStatus, mockPayment } from '@/api/payment'
import { showRequestError } from '@/utils/request-error'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const refreshing = ref(false)
const order = ref<any>(null)
const payment = ref<any>(null)
let timer: number | null = null

const orderId = computed(() => Number(route.params.orderId || route.query.orderId || 0))

const orderItems = computed(() => {
  if (!order.value) return []
  if (Array.isArray(order.value.orderDetails)) return order.value.orderDetails
  if (Array.isArray(order.value.items)) return order.value.items
  return []
})

const progressPercent = computed(() => {
  const status = Number(order.value?.status ?? -1)
  if (status <= 0) return 10
  if (status === 1) return 45
  if (status === 2) return 78
  if (status >= 3) return 100
  return 0
})

const stepActive = computed(() => {
  const status = Number(order.value?.status ?? -1)
  if (status <= 0) return 1
  if (status === 1) return 2
  if (status === 2) return 3
  return 4
})

const statusTitle = computed(() => {
  const status = Number(order.value?.status ?? -1)
  const map: Record<number, string> = {
    0: '订单待支付',
    1: '商家正在备餐',
    2: '骑手配送中',
    3: '订单已完成',
    4: '订单已取消',
    5: '退款处理中',
    6: '已退款'
  }
  return map[status] || '订单状态未知'
})

const statusDescription = computed(() => {
  const status = Number(order.value?.status ?? -1)
  if (status === 0) return '请尽快完成支付，超时后订单会自动取消'
  if (status === 1) return '商家已接单，骑手即将出发'
  if (status === 2) return '骑手正在赶往收货地址，请保持电话畅通'
  if (status === 3) return '感谢使用苍穹外卖，欢迎再次下单'
  if (status === 4) return '订单已取消'
  return '正在更新订单状态'
})

const routeText = computed(() => {
  const status = Number(order.value?.status ?? -1)
  if (status === 0) return '尚未支付，路线将在支付后生成'
  if (status === 1) return '骑手已分配，正在前往商家取餐'
  if (status === 2) return '骑手已取餐，正在送往您的地址'
  if (status >= 3) return '订单配送已完成'
  return '路线信息更新中'
})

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

const loadOrder = async (silent = false) => {
  if (!orderId.value) {
    order.value = null
    return
  }

  if (silent) {
    refreshing.value = true
  } else {
    loading.value = true
  }

  try {
    const [orderRes, paymentRes] = await Promise.allSettled([getOrderDetail(orderId.value), getPaymentStatus(orderId.value)])

    if (orderRes.status === 'fulfilled') {
      order.value = orderRes.value.data
    } else if (!silent) {
      throw orderRes.reason
    }

    if (paymentRes.status === 'fulfilled') {
      payment.value = paymentRes.value.data
    }
  } catch (error: any) {
    showRequestError(error, '加载订单失败')
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const refreshOrder = async () => {
  await loadOrder(true)
}

const payNow = async () => {
  try {
    await mockPayment({
      orderId: orderId.value,
      payType: 1
    })
    ElMessage.success('支付成功')
    await loadOrder(true)
  } catch (error: any) {
    showRequestError(error, '支付失败')
  }
}

const confirmReceived = async () => {
  try {
    await completeOrder(orderId.value)
    ElMessage.success('已确认收货')
    await loadOrder(true)
  } catch (error: any) {
    showRequestError(error, '确认收货失败')
  }
}

const goToOrderList = () => {
  router.push('/order')
}

const stopPolling = () => {
  if (timer) {
    window.clearInterval(timer)
    timer = null
  }
}

const startPolling = () => {
  stopPolling()
  timer = window.setInterval(async () => {
    const status = Number(order.value?.status ?? -1)
    if (status >= 3 || status === 4) {
      stopPolling()
      return
    }
    await loadOrder(true)
  }, 5000)
}

watch(
  () => Number(order.value?.status ?? -1),
  (status) => {
    if (status >= 3 || status === 4) {
      stopPolling()
    } else if (status !== -1) {
      startPolling()
    }
  }
)

onMounted(async () => {
  await loadOrder()
  if (order.value) {
    startPolling()
  }
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped lang="scss">
.tracking-page {
  min-height: 100vh;
  background: $bg-color;
}

.tracking-header {
  height: 52px;
  padding: 0 8px;
  background: $white;
  border-bottom: 1px solid $border-color;
  display: grid;
  grid-template-columns: 64px 1fr 64px;
  align-items: center;

  h1 {
    margin: 0;
    text-align: center;
    font-size: 18px;
  }
}

.state-wrap {
  padding: 30px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.tracking-content {
  padding: 12px;
}

.status-card,
.route-card,
.order-card {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  margin-bottom: 10px;
}

.status-card {
  h2 {
    margin: 0 0 6px;
    color: $text-primary;
    font-size: 18px;
  }

  p {
    margin: 0 0 14px;
    color: $text-secondary;
    font-size: 13px;
  }
}

.status-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.route-title {
  font-size: 14px;
  font-weight: 600;
  color: $text-primary;
}

.route-desc {
  margin-top: 6px;
  color: $text-secondary;
  font-size: 12px;
}

.route-track {
  margin-top: 12px;
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 10px;
}

.point {
  width: 40px;
  text-align: center;
  font-size: 12px;
  color: $text-secondary;
}

.line {
  position: relative;
  height: 12px;
}

.line-bg {
  position: absolute;
  left: 0;
  right: 0;
  top: 5px;
  height: 2px;
  background: #e6e8ee;
}

.line-progress {
  position: absolute;
  left: 0;
  top: 5px;
  height: 2px;
  background: $primary-color;
  transition: width 0.3s ease;
}

.rider {
  position: absolute;
  top: -8px;
  transform: translateX(-50%);
  background: $primary-color;
  color: $white;
  font-size: 10px;
  border-radius: 10px;
  padding: 2px 6px;
  transition: left 0.3s ease;
}

.title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  font-size: 13px;
  color: $text-secondary;
  margin-bottom: 6px;

  span:last-child {
    color: $text-primary;
    text-align: right;
  }

  .address {
    max-width: 68%;
    line-height: 1.5;
  }
}

.items {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid $border-color;
}

.item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  font-size: 13px;
  color: $text-secondary;

  &:last-child {
    margin-bottom: 0;
  }
}

.amount-row {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed $border-color;
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: $text-primary;

  strong {
    color: $primary-color;
    font-size: 18px;
  }
}
</style>

