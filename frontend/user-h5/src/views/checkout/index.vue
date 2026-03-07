<template>
  <div class="checkout-page">
    <header class="checkout-header">
      <el-button text @click="goBack">返回</el-button>
      <h1>确认订单</h1>
      <span />
    </header>

    <div v-if="loading" class="state-wrap">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="selectedItems.length === 0" class="state-wrap">
      <el-empty description="暂无可结算商品" />
      <el-button type="primary" @click="goToCart">返回购物车</el-button>
    </div>

    <main v-else class="checkout-content">
      <section class="block">
        <div class="address-title-row">
          <div class="block-title">收货地址</div>
          <el-button text @click="goToAddressManager">管理</el-button>
        </div>
        <div v-if="selectedAddress" class="address-card" @click="goToAddressManager">
          <div class="contact">
            <span>{{ selectedAddress.contactName }}</span>
            <span>{{ selectedAddress.contactPhone }}</span>
          </div>
          <div class="address-tags">
            <el-tag v-if="Number(selectedAddress.isDefault) === 1" type="success" size="small">默认</el-tag>
            <el-tag v-if="selectedAddress.label" type="info" size="small">{{ selectedAddress.label }}</el-tag>
          </div>
          <p>{{ fullAddress }}</p>
          <div class="address-arrow">点击切换</div>
        </div>
        <div v-else class="address-empty">
          <el-empty description="暂未配置地址" :image-size="68" />
          <div class="empty-actions">
            <el-button size="small" @click="goToAddressManager">选择已有地址</el-button>
            <el-button size="small" type="primary" @click="goToCreateAddress">新增地址</el-button>
          </div>
        </div>
      </section>

      <section class="block">
        <div class="block-title">商品信息</div>
        <div class="merchant-name">{{ merchantName || '默认商家' }}</div>
        <article v-for="item in selectedItems" :key="item.id" class="item-row">
          <img :src="item.productImage || defaultImage" :alt="item.productName || '商品'" />
          <div class="item-main">
            <h3>{{ item.productName || '商品' }}</h3>
            <span>×{{ item.quantity }}</span>
          </div>
          <div class="item-price">¥{{ formatPrice(Number(item.productPrice || 0) * Number(item.quantity || 0)) }}</div>
        </article>
      </section>

      <section class="block">
        <div class="block-title">优惠券</div>
        <el-select
          v-model="selectedCouponId"
          class="coupon-select"
          clearable
          placeholder="请选择可用优惠券"
          :disabled="usableCoupons.length === 0"
        >
          <el-option
            v-for="item in usableCoupons"
            :key="item.id"
            :label="`${item.name || '优惠券'} · ${formatCouponRule(item)}`"
            :value="item.id"
          />
        </el-select>
        <p v-if="usableCoupons.length === 0" class="coupon-tip">当前订单暂无可用优惠券</p>
        <p v-else-if="selectedCoupon" class="coupon-tip selected">
          已选：{{ selectedCoupon.name || '优惠券' }}，优惠 ¥{{ formatPrice(discountAmount) }}
        </p>
      </section>

      <section class="block">
        <div class="block-title">支付方式</div>
        <el-radio-group v-model="payType" class="pay-group">
          <el-radio :label="1">微信支付（模拟）</el-radio>
          <el-radio :label="2">支付宝（模拟）</el-radio>
          <el-radio :label="3">余额支付（模拟）</el-radio>
        </el-radio-group>
      </section>

      <section class="block">
        <div class="block-title">订单备注</div>
        <el-input v-model="remark" type="textarea" :rows="3" maxlength="120" show-word-limit placeholder="请输入备注（可选）" />
      </section>

      <section class="block amount-block">
        <div class="amount-row">
          <span>商品金额</span>
          <span>¥{{ formatPrice(subtotal) }}</span>
        </div>
        <div class="amount-row">
          <span>配送费</span>
          <span>¥{{ formatPrice(deliveryFee) }}</span>
        </div>
        <div class="amount-row">
          <span>优惠</span>
          <span class="discount">-¥{{ formatPrice(discountAmount) }}</span>
        </div>
        <div class="amount-row total">
          <span>实付</span>
          <span>¥{{ formatPrice(payAmount) }}</span>
        </div>
      </section>
    </main>

    <footer v-if="selectedItems.length > 0" class="pay-footer">
      <div class="pay-amount">
        待支付 <strong>¥{{ formatPrice(payAmount) }}</strong>
      </div>
      <el-button type="primary" :loading="submitting" @click="submitAndPay">提交并模拟支付</el-button>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSelectedCart } from '@/api/cart'
import { submitOrder } from '@/api/order'
import { mockPayment } from '@/api/payment'
import { getMyCoupons } from '@/api/coupon'
import { useUserStore } from '@/store/modules/user'
import { useAddressStore } from '@/store/modules/address'
import type { AddressItem } from '@/types/address'
import { showRequestError } from '@/utils/request-error'

interface CartItem {
  id: number
  merchantId: number
  merchantName?: string
  productId: number
  productName?: string
  productImage?: string
  productPrice?: number
  quantity: number
  selected?: number
}

interface CouponItem {
  id: number
  couponId?: number
  name?: string
  type?: number
  amount?: number
  discountAmount?: number
  minAmount?: number
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const addressStore = useAddressStore()

const loading = ref(false)
const submitting = ref(false)
const remark = ref('')
const payType = ref(1)
const deliveryFee = ref(4)
const discountAmount = ref(0)
const selectedCouponId = ref<number | null>(null)
const cartItems = ref<CartItem[]>([])
const selectedAddress = ref<AddressItem | null>(null)
const myCoupons = ref<CouponItem[]>([])

const defaultImage = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=240&auto=format&fit=crop'

const selectedItems = computed(() => {
  return cartItems.value.filter((item) => Number(item.selected ?? 1) === 1)
})

const merchantIds = computed(() => {
  const ids = selectedItems.value
    .map((item) => Number(item.merchantId || 0))
    .filter((id) => id > 0)
  return Array.from(new Set(ids))
})

const merchantId = computed(() => merchantIds.value[0] || 1)

const merchantName = computed(() => selectedItems.value[0]?.merchantName || '')

const subtotal = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + Number(item.productPrice || 0) * Number(item.quantity || 0)
  }, 0)
})

const payAmount = computed(() => {
  const total = subtotal.value + Number(deliveryFee.value || 0) - Number(discountAmount.value || 0)
  return total > 0 ? total : 0
})

const usableCoupons = computed(() => {
  return myCoupons.value.filter((item) => subtotal.value >= Number(item.minAmount || 0))
})

const selectedCoupon = computed(() => {
  if (!selectedCouponId.value) return null
  return usableCoupons.value.find((item) => Number(item.id) === Number(selectedCouponId.value)) || null
})

const fullAddress = computed(() => {
  if (!selectedAddress.value) return ''
  const addr = selectedAddress.value
  return `${addr.province}${addr.city}${addr.district}${addr.detailAddress}`
})

const formatPrice = (value: number) => Number(value || 0).toFixed(2)

const formatCouponRule = (item: CouponItem) => {
  const couponDiscount = Number(item.discountAmount ?? item.amount ?? 0)
  const minAmount = Number(item.minAmount || 0)
  if (Number(item.type) === 2) {
    return `满${formatPrice(minAmount)}元享${couponDiscount}折`
  }
  return `满${formatPrice(minAmount)}元减${formatPrice(couponDiscount)}元`
}

const calculateDiscountAmount = () => {
  const coupon = selectedCoupon.value
  if (!coupon) {
    discountAmount.value = 0
    return
  }

  const couponDiscount = Number(coupon.discountAmount ?? coupon.amount ?? 0)
  let nextDiscount = 0
  if (Number(coupon.type) === 2) {
    const rate = couponDiscount / 10
    nextDiscount = subtotal.value * (1 - rate)
  } else {
    nextDiscount = couponDiscount
  }

  if (nextDiscount < 0) {
    nextDiscount = 0
  }
  discountAmount.value = Math.min(Number(nextDiscount.toFixed(2)), subtotal.value)
}

const resolveSelectedAddress = (addressList: AddressItem[]) => {
  if (!Array.isArray(addressList) || addressList.length === 0) {
    return null
  }

  const queryAddressId = Number(route.query.addressId || 0)
  if (queryAddressId > 0) {
    const fromQuery = addressList.find((item) => Number(item.id) === queryAddressId)
    if (fromQuery) {
      return fromQuery
    }
  }

  if (addressStore.selectedAddressId) {
    const fromStore = addressList.find((item) => Number(item.id) === Number(addressStore.selectedAddressId))
    if (fromStore) {
      return fromStore
    }
  }

  const defaultAddress = addressList.find((item) => Number(item.isDefault) === 1)
  return defaultAddress || addressList[0]
}

const loadCheckoutData = async (forceAddressRefresh = false) => {
  if (!userStore.isLoggedIn) {
    router.replace('/login')
    return
  }

  loading.value = true
  try {
    const [cartRes, addressListRes, couponRes] = await Promise.allSettled([
      getSelectedCart(),
      addressStore.fetchAddressList(forceAddressRefresh),
      getMyCoupons()
    ])

    const selectedCart =
      cartRes.status === 'fulfilled' && Array.isArray(cartRes.value.data) ? (cartRes.value.data as CartItem[]) : []
    cartItems.value = selectedCart

    const addressList = addressListRes.status === 'fulfilled' ? addressListRes.value : []
    selectedAddress.value = resolveSelectedAddress(addressList)
    addressStore.setSelectedAddressId(selectedAddress.value ? Number(selectedAddress.value.id) : null)

    myCoupons.value =
      couponRes.status === 'fulfilled' && Array.isArray(couponRes.value.data) ? (couponRes.value.data as CouponItem[]) : []

    if (!usableCoupons.value.some((item) => Number(item.id) === Number(selectedCouponId.value || 0))) {
      selectedCouponId.value = null
    }
    calculateDiscountAmount()
  } catch (error: any) {
    cartItems.value = []
    selectedAddress.value = null
    myCoupons.value = []
    selectedCouponId.value = null
    discountAmount.value = 0
    addressStore.setSelectedAddressId(null)
    showRequestError(error, '加载结算数据失败')
  } finally {
    loading.value = false
  }
}

const goToAddressManager = () => {
  router.push({
    path: '/address',
    query: {
      from: 'checkout',
      ...(selectedAddress.value ? { addressId: String(selectedAddress.value.id) } : {})
    }
  })
}

const goToCreateAddress = () => {
  router.push('/address/edit?from=checkout')
}

const submitAndPay = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('没有可结算商品')
    return
  }

  if (!selectedAddress.value) {
    ElMessage.warning('请先配置收货地址')
    return
  }

  if (merchantIds.value.length !== 1) {
    ElMessage.warning('暂不支持跨商家合并结算，请按商家分别下单')
    return
  }

  submitting.value = true
  try {
    const submitRes = await submitOrder({
      addressId: selectedAddress.value.id,
      merchantId: merchantId.value,
      couponId: selectedCoupon.value?.id,
      remark: remark.value || undefined,
      deliveryFee: deliveryFee.value,
      discountAmount: discountAmount.value
    })

    const orderId = Number(submitRes.data?.orderId || 0)
    if (!orderId) {
      throw new Error('下单成功但未返回订单号')
    }

    await mockPayment({
      orderId,
      payType: payType.value
    })

    ElMessage.success('支付成功，已进入骑手配送跟踪')
    router.replace(`/order/tracking/${orderId}`)
  } catch (error: any) {
    showRequestError(error, '下单失败')
  } finally {
    submitting.value = false
  }
}

const goToCart = () => router.push('/cart')
const goBack = () => router.back()

onMounted(() => {
  loadCheckoutData(Boolean(route.query.refreshAddress))
})

watch(
  () => [route.query.addressId, route.query.refreshAddress] as const,
  ([nextAddressId, nextRefresh], [prevAddressId, prevRefresh]) => {
    if (nextAddressId === prevAddressId && nextRefresh === prevRefresh) {
      return
    }
    loadCheckoutData(Boolean(nextRefresh))
  }
)

watch(
  () => [selectedCouponId.value, subtotal.value] as const,
  () => {
    if (!usableCoupons.value.some((item) => Number(item.id) === Number(selectedCouponId.value || 0))) {
      selectedCouponId.value = null
    }
    calculateDiscountAmount()
  }
)
</script>

<style scoped lang="scss">
.checkout-page {
  min-height: 100vh;
  background: $bg-color;
  padding-bottom: 74px;
}

.checkout-header {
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

.checkout-content {
  padding: 12px;
}

.state-wrap {
  padding: 30px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.block {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  margin-bottom: 10px;
}

.block-title {
  font-size: 14px;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 10px;
}

.address-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;

  .block-title {
    margin-bottom: 0;
  }
}

.address-card {
  cursor: pointer;

  .contact {
    display: flex;
    gap: 10px;
    color: $text-primary;
    font-weight: 600;
    margin-bottom: 6px;
  }

  .address-tags {
    margin-bottom: 6px;
    display: flex;
    gap: 6px;
  }

  p {
    margin: 0;
    color: $text-secondary;
    line-height: 1.5;
    font-size: 13px;
  }

  .address-arrow {
    margin-top: 8px;
    color: $text-tertiary;
    font-size: 12px;
  }
}

.address-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;

  .empty-actions {
    display: flex;
    gap: 8px;
  }
}

.merchant-name {
  color: $text-secondary;
  font-size: 13px;
  margin-bottom: 8px;
}

.item-row {
  display: grid;
  grid-template-columns: 54px 1fr auto;
  gap: 10px;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid $border-color;

  &:last-child {
    border-bottom: 0;
  }

  img {
    width: 54px;
    height: 54px;
    border-radius: 6px;
    object-fit: cover;
  }
}

.item-main {
  min-width: 0;

  h3 {
    margin: 0 0 6px;
    font-size: 14px;
    color: $text-primary;
  }

  span {
    font-size: 12px;
    color: $text-tertiary;
  }
}

.item-price {
  color: $primary-color;
  font-weight: 700;
  font-size: 14px;
}

.pay-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.coupon-select {
  width: 100%;
}

.coupon-tip {
  margin: 8px 0 0;
  color: $text-tertiary;
  font-size: 12px;

  &.selected {
    color: $success-color;
  }
}

.amount-block {
  .amount-row {
    display: flex;
    justify-content: space-between;
    color: $text-secondary;
    font-size: 14px;
    margin-bottom: 6px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .discount {
    color: $success-color;
  }

  .total {
    margin-top: 8px;
    padding-top: 8px;
    border-top: 1px dashed $border-color;
    font-size: 16px;
    font-weight: 700;
    color: $text-primary;
  }
}

.pay-footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 64px;
  background: $white;
  border-top: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  z-index: 10;
}

.pay-amount {
  color: $text-secondary;
  font-size: 13px;

  strong {
    margin-left: 4px;
    font-size: 18px;
    color: $primary-color;
  }
}
</style>

