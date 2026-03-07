<template>
  <div class="address-page">
    <header class="address-header">
      <el-button text @click="goBack">返回</el-button>
      <h1>{{ isCheckoutMode ? '选择收货地址' : '收货地址' }}</h1>
      <el-button text @click="goToCreate">新增</el-button>
    </header>

    <div v-if="loading" class="state-wrap">
      <el-skeleton :rows="4" animated />
    </div>

    <div v-else-if="addressList.length === 0" class="state-wrap">
      <el-empty description="暂无收货地址" />
      <el-button type="primary" @click="goToCreate">新增地址</el-button>
    </div>

    <main v-else class="address-list">
      <article
        v-for="item in addressList"
        :key="item.id"
        class="address-card"
        :class="{
          selectable: isCheckoutMode,
          selected: isCheckoutMode && Number(item.id) === selectedAddressId
        }"
        @click="handleCardClick(item)"
      >
        <div class="top-row">
          <div class="contact">
            <span class="name">{{ item.contactName }}</span>
            <span class="phone">{{ item.contactPhone }}</span>
          </div>
          <div class="tags">
            <el-tag v-if="Number(item.isDefault) === 1" type="success" size="small">默认</el-tag>
            <el-tag v-if="item.label" type="info" size="small">{{ item.label }}</el-tag>
            <el-tag v-if="isCheckoutMode && Number(item.id) === selectedAddressId" type="warning" size="small">已选中</el-tag>
          </div>
        </div>

        <p class="full-address">{{ fullAddress(item) }}</p>

        <div class="actions" @click.stop>
          <el-button v-if="Number(item.isDefault) !== 1" size="small" @click="setDefault(item)">
            设为默认
          </el-button>
          <el-button size="small" @click="edit(item)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(item)">删除</el-button>
        </div>
      </article>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteAddress, setDefaultAddress } from '@/api/address'
import { useAddressStore } from '@/store/modules/address'
import type { AddressItem } from '@/types/address'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const route = useRoute()
const addressStore = useAddressStore()
const loading = ref(false)
const addressList = ref<AddressItem[]>([])

const isCheckoutMode = computed(() => route.query.from === 'checkout')
const selectedAddressId = computed(() => {
  const queryAddressId = Number(route.query.addressId || 0)
  if (queryAddressId > 0) return queryAddressId
  return Number(addressStore.selectedAddressId || 0)
})

const loadAddressList = async (force = false) => {
  loading.value = true
  try {
    const list = await addressStore.fetchAddressList(force)
    addressList.value = Array.isArray(list) ? list : []
  } catch (error: any) {
    addressList.value = []
    showRequestError(error, '加载地址失败')
  } finally {
    loading.value = false
  }
}

const fullAddress = (item: AddressItem) => `${item.province}${item.city}${item.district}${item.detailAddress}`

const setDefault = async (item: AddressItem) => {
  try {
    await setDefaultAddress(item.id)
    addressStore.setSelectedAddressId(item.id)
    ElMessage.success('默认地址已更新')
    await loadAddressList(true)
  } catch (error: any) {
    showRequestError(error, '设置默认地址失败')
  }
}

const edit = (item: AddressItem) => {
  if (isCheckoutMode.value) {
    router.push(`/address/edit/${item.id}?from=checkout`)
    return
  }
  router.push(`/address/edit/${item.id}`)
}

const remove = async (item: AddressItem) => {
  try {
    await ElMessageBox.confirm('确定删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(item.id)
    if (Number(item.id) === selectedAddressId.value) {
      addressStore.setSelectedAddressId(null)
    }
    ElMessage.success('地址已删除')
    await loadAddressList(true)
  } catch (error: any) {
    if (error !== 'cancel' && error !== 'close') {
      showRequestError(error, '删除失败')
    }
  }
}

const handleCardClick = (item: AddressItem) => {
  if (!isCheckoutMode.value) return

  addressStore.setSelectedAddressId(item.id)
  router.replace({
    path: '/checkout',
    query: {
      addressId: String(item.id),
      refreshAddress: String(Date.now())
    }
  })
}

const goToCreate = () => {
  if (isCheckoutMode.value) {
    router.push('/address/edit?from=checkout')
    return
  }
  router.push('/address/edit')
}

const goBack = () => {
  if (isCheckoutMode.value) {
    router.push('/checkout')
    return
  }
  router.push('/user')
}

onMounted(() => {
  loadAddressList(Boolean(route.query.refresh))
})
</script>

<style scoped lang="scss">
.address-page {
  min-height: 100vh;
  background: $bg-color;
}

.address-header {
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

.address-list {
  padding: 12px;
}

.address-card {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  margin-bottom: 10px;
  border: 1px solid transparent;

  &.selectable {
    cursor: pointer;
  }

  &.selected {
    border-color: $primary-color;
    box-shadow: 0 0 0 2px rgba(255, 107, 53, 0.12);
  }
}

.top-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.tags {
  display: flex;
  align-items: center;
  gap: 6px;
}

.contact {
  display: flex;
  align-items: center;
  gap: 10px;

  .name {
    color: $text-primary;
    font-weight: 600;
  }

  .phone {
    color: $text-secondary;
    font-size: 13px;
  }
}

.full-address {
  margin: 8px 0 0;
  color: $text-secondary;
  font-size: 13px;
  line-height: 1.5;
}

.actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>

