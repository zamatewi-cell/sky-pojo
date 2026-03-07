export interface AddressItem {
  id: number
  userId?: number
  contactName: string
  contactPhone: string
  province: string
  city: string
  district: string
  detailAddress: string
  longitude?: number
  latitude?: number
  isDefault?: number
  label?: string
}

export interface AddressFormPayload {
  contactName: string
  contactPhone: string
  province: string
  city: string
  district: string
  detailAddress: string
  isDefault?: number
  label?: string
  longitude?: number
  latitude?: number
}
