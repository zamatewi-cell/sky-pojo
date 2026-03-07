import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getAddressList } from '@/api/address'
import type { AddressItem } from '@/types/address'

const CACHE_TTL_MS = 60 * 1000

export const useAddressStore = defineStore('address', () => {
  const addressList = ref<AddressItem[]>([])
  const selectedAddressId = ref<number | null>(null)
  const lastLoadedAt = ref(0)

  const hasFreshCache = computed(() => {
    if (addressList.value.length === 0) return false
    return Date.now() - lastLoadedAt.value < CACHE_TTL_MS
  })

  const fetchAddressList = async (force = false) => {
    if (!force && hasFreshCache.value) {
      return addressList.value
    }

    const res = await getAddressList()
    const list = Array.isArray(res.data) ? (res.data as AddressItem[]) : []
    addressList.value = list
    lastLoadedAt.value = Date.now()
    return list
  }

  const refreshAddressList = async () => {
    return fetchAddressList(true)
  }

  const setSelectedAddressId = (addressId: number | null) => {
    selectedAddressId.value = addressId
  }

  const clearAddressCache = () => {
    addressList.value = []
    lastLoadedAt.value = 0
    selectedAddressId.value = null
  }

  return {
    addressList,
    selectedAddressId,
    hasFreshCache,
    fetchAddressList,
    refreshAddressList,
    setSelectedAddressId,
    clearAddressCache
  }
})
