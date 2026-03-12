<template>
  <div class="coupon-page">
    <header class="coupon-header">
      <el-button text @click="goBack">返回</el-button>
      <h1>优惠券</h1>
      <span />
    </header>

    <section class="coupon-guide">
      <div class="guide-item">
        <strong>怎么领</strong>
        <span>登录后点“领取”，券会进入“我的券”</span>
      </div>
      <div class="guide-item">
        <strong>怎么用</strong>
        <span>下单达到门槛后，在结算页自动可选</span>
      </div>
    </section>

    <el-tabs v-model="activeTab" class="coupon-tabs">
      <el-tab-pane label="可领取" name="center">
        <div v-if="loadingCenter" class="state-wrap">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="centerList.length === 0" class="state-wrap">
          <el-empty description="暂无可领取优惠券" />
        </div>
        <main v-else class="coupon-list">
          <article v-for="item in centerList" :key="item.id" class="coupon-card">
            <div class="coupon-main">
              <h3>{{ item.name || '优惠券' }}</h3>
              <p>{{ formatRule(item) }}</p>
              <span class="time">{{ formatTimeRange(item.startTime, item.endTime) }}</span>
            </div>
            <el-button
              type="primary"
              size="small"
              :disabled="isReceived(item.id)"
              :loading="receivingId === item.id"
              @click="receive(item.id)"
            >
              {{ isReceived(item.id) ? '已领取' : '领取' }}
            </el-button>
          </article>
        </main>
      </el-tab-pane>

      <el-tab-pane label="我的券" name="mine">
        <div v-if="loadingMine" class="state-wrap">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="mineList.length === 0" class="state-wrap">
          <el-empty description="暂无可用优惠券" />
        </div>
        <main v-else class="coupon-list">
          <article v-for="item in mineList" :key="item.id" class="coupon-card">
            <div class="coupon-main">
              <h3>{{ item.name || '优惠券' }}</h3>
              <p>{{ formatRule(item) }}</p>
              <span class="time">{{ formatTimeRange(item.startTime, item.endTime) }}</span>
            </div>
            <el-tag type="success">可用</el-tag>
          </article>
        </main>
      </el-tab-pane>

      <el-tab-pane label="已使用" name="used">
        <div v-if="loadingUsed" class="state-wrap">
          <el-skeleton :rows="3" animated />
        </div>
        <div v-else-if="usedList.length === 0" class="state-wrap">
          <el-empty description="暂无已使用优惠券" />
        </div>
        <main v-else class="coupon-list">
          <article v-for="item in usedList" :key="item.id" class="coupon-card used">
            <div class="coupon-main">
              <h3>{{ item.name || '优惠券' }}</h3>
              <p>{{ formatRule(item) }}</p>
              <span class="time">{{ formatTimeRange(item.startTime, item.endTime) }}</span>
            </div>
            <el-tag type="info">已使用</el-tag>
          </article>
        </main>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getActiveCoupons, getMyCoupons, getUsedCoupons, receiveCoupon } from '@/api/coupon'
import { showRequestError } from '@/utils/request-error'

interface CouponItem {
  id: number
  couponId?: number
  name?: string
  type?: number
  amount?: number
  discountAmount?: number
  minAmount?: number
  startTime?: string
  endTime?: string
}

const router = useRouter()

const activeTab = ref('center')
const receivingId = ref<number | null>(null)
const loadingCenter = ref(false)
const loadingMine = ref(false)
const loadingUsed = ref(false)
const centerList = ref<CouponItem[]>([])
const mineList = ref<CouponItem[]>([])
const usedList = ref<CouponItem[]>([])

const receivedCouponIds = computed(() => {
  return new Set(mineList.value.map((item) => Number(item.couponId || item.id)))
})

const isReceived = (couponId: number) => receivedCouponIds.value.has(Number(couponId))

const formatCurrency = (value?: number) => Number(value || 0).toFixed(2)

const getDiscountValue = (item: CouponItem) => Number(item.discountAmount ?? item.amount ?? 0)

const formatRule = (item: CouponItem) => {
  const discountValue = getDiscountValue(item)
  const minAmount = Number(item.minAmount || 0)
  if (Number(item.type) === 2) {
    return `满${formatCurrency(minAmount)}元享${discountValue}折`
  }
  return `满${formatCurrency(minAmount)}元减${formatCurrency(discountValue)}元`
}

const formatTimeRange = (start?: string, end?: string) => {
  if (!start && !end) return '长期有效'
  const startText = start ? start.replace('T', ' ').slice(0, 16) : '--'
  const endText = end ? end.replace('T', ' ').slice(0, 16) : '--'
  return `${startText} - ${endText}`
}

const loadCenterCoupons = async () => {
  loadingCenter.value = true
  try {
    const res = await getActiveCoupons()
    centerList.value = Array.isArray(res.data) ? (res.data as CouponItem[]) : []
  } catch (error: any) {
    centerList.value = []
    showRequestError(error, '加载优惠券中心失败')
  } finally {
    loadingCenter.value = false
  }
}

const loadMyCoupons = async () => {
  loadingMine.value = true
  try {
    const res = await getMyCoupons()
    mineList.value = Array.isArray(res.data) ? (res.data as CouponItem[]) : []
  } catch (error: any) {
    mineList.value = []
    showRequestError(error, '加载我的优惠券失败')
  } finally {
    loadingMine.value = false
  }
}

const loadUsedCoupons = async () => {
  loadingUsed.value = true
  try {
    const res = await getUsedCoupons()
    usedList.value = Array.isArray(res.data) ? (res.data as CouponItem[]) : []
  } catch (error: any) {
    usedList.value = []
    showRequestError(error, '加载已使用优惠券失败')
  } finally {
    loadingUsed.value = false
  }
}

const receive = async (couponId: number) => {
  receivingId.value = couponId
  try {
    await receiveCoupon(couponId)
    ElMessage.success('领取成功')
    await Promise.all([loadCenterCoupons(), loadMyCoupons()])
  } catch (error: any) {
    showRequestError(error, '领取失败')
  } finally {
    receivingId.value = null
  }
}

const goBack = () => router.push('/user')

onMounted(() => {
  Promise.all([loadCenterCoupons(), loadMyCoupons(), loadUsedCoupons()])
})
</script>

<style scoped lang="scss">
.coupon-page {
  min-height: 100vh;
  background: $bg-color;
}

.coupon-header {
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

.coupon-tabs {
  padding: 8px 12px;
}

.coupon-guide {
  margin: 12px;
  padding: 14px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.14) 0%, rgba(255, 145, 77, 0.08) 100%);
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.guide-item {
  min-width: 0;

  strong {
    display: block;
    margin-bottom: 4px;
    color: $text-primary;
    font-size: 14px;
  }

  span {
    display: block;
    color: $text-secondary;
    font-size: 12px;
    line-height: 1.6;
  }
}

.state-wrap {
  background: $white;
  border-radius: $border-radius-base;
  padding: 24px 12px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.coupon-card {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  &.used {
    opacity: 0.72;
  }
}

.coupon-main {
  min-width: 0;

  h3 {
    margin: 0;
    color: $text-primary;
    font-size: 15px;
  }

  p {
    margin: 6px 0 4px;
    color: $primary-color;
    font-weight: 600;
    font-size: 14px;
  }

  .time {
    color: $text-tertiary;
    font-size: 12px;
  }
}

@media (max-width: 640px) {
  .coupon-guide {
    grid-template-columns: 1fr;
  }
}
</style>

