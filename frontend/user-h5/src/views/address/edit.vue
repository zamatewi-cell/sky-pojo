<template>
  <div class="address-edit-page">
    <header class="edit-header">
      <el-button text @click="goBack">返回</el-button>
      <h1>{{ isEdit ? '编辑地址' : '新增地址' }}</h1>
      <span />
    </header>

    <main class="edit-content">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" maxlength="20" placeholder="请输入联系人姓名" />
        </el-form-item>

        <el-form-item label="手机号" prop="contactPhone">
          <el-input v-model="form.contactPhone" maxlength="11" placeholder="请输入手机号" />
        </el-form-item>

        <el-form-item label="省份" prop="province">
          <el-input v-model="form.province" maxlength="20" placeholder="例如：上海市" />
        </el-form-item>

        <el-form-item label="城市" prop="city">
          <el-input v-model="form.city" maxlength="20" placeholder="例如：上海市" />
        </el-form-item>

        <el-form-item label="区县" prop="district">
          <el-input v-model="form.district" maxlength="20" placeholder="例如：浦东新区" />
        </el-form-item>

        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="form.detailAddress"
            type="textarea"
            :rows="3"
            maxlength="120"
            show-word-limit
            placeholder="请输入楼栋门牌等详细地址"
          />
        </el-form-item>

        <el-form-item label="地址标签">
          <el-input v-model="form.label" maxlength="10" placeholder="例如：家、公司（可选）" />
        </el-form-item>

        <el-form-item label="设为默认地址">
          <el-switch v-model="isDefaultBool" />
        </el-form-item>
      </el-form>
    </main>

    <footer class="edit-footer">
      <el-button :loading="submitting" type="primary" @click="submit">
        {{ isEdit ? '保存修改' : '新增地址' }}
      </el-button>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { addAddress, getAddressDetail, updateAddress } from '@/api/address'
import { useAddressStore } from '@/store/modules/address'
import type { AddressFormPayload } from '@/types/address'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const route = useRoute()
const addressStore = useAddressStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const id = computed(() => Number(route.params.id || 0))
const isEdit = computed(() => id.value > 0)

const form = reactive({
  id: 0,
  contactName: '',
  contactPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  label: '',
  isDefault: 1
})

const isDefaultBool = computed({
  get: () => Number(form.isDefault) === 1,
  set: (value: boolean) => {
    form.isDefault = value ? 1 : 0
  }
})

const rules: FormRules = {
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const loadDetail = async () => {
  if (!isEdit.value) return

  try {
    const res = await getAddressDetail(id.value)
    const data = res.data || {}
    form.id = Number(data.id || 0)
    form.contactName = data.contactName || ''
    form.contactPhone = data.contactPhone || ''
    form.province = data.province || ''
    form.city = data.city || ''
    form.district = data.district || ''
    form.detailAddress = data.detailAddress || ''
    form.label = data.label || ''
    form.isDefault = Number(data.isDefault ?? 0)
  } catch (error: any) {
    showRequestError(error, '加载地址详情失败')
  }
}

const submit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload: AddressFormPayload = {
      contactName: form.contactName.trim(),
      contactPhone: form.contactPhone.trim(),
      province: form.province.trim(),
      city: form.city.trim(),
      district: form.district.trim(),
      detailAddress: form.detailAddress.trim(),
      isDefault: Number(form.isDefault),
      label: form.label.trim() || undefined
    }

    if (isEdit.value) {
      await updateAddress({
        id: id.value,
        ...payload
      })
      ElMessage.success('地址修改成功')
    } else {
      await addAddress(payload)
      ElMessage.success('地址新增成功')
    }

    await addressStore.refreshAddressList()
    const backTo = route.query.from === 'checkout' ? '/address?from=checkout' : '/address'
    router.replace(backTo)
  } catch (error: any) {
    showRequestError(error, '保存失败')
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  const backTo = route.query.from === 'checkout' ? '/address?from=checkout' : '/address'
  router.push(backTo)
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
.address-edit-page {
  min-height: 100vh;
  background: $bg-color;
  padding-bottom: 70px;
}

.edit-header {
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

.edit-content {
  margin-top: 10px;
  padding: 12px;
  background: $white;
}

.edit-footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 60px;
  padding: 0 12px;
  background: $white;
  border-top: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: flex-end;

  .el-button {
    min-width: 120px;
  }
}
</style>

