<template>
  <div class="settings-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>店铺设置</span>
        </div>
      </template>
      
      <el-form :model="settingsForm" label-width="120px" class="settings-form">
        <el-form-item label="店铺名称">
          <el-input v-model="settingsForm.name" placeholder="请输入店铺名称" />
        </el-form-item>
        
        <el-form-item label="店铺Logo">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="settingsForm.logo" :src="settingsForm.logo" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="联系电话">
          <el-input v-model="settingsForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        
        <el-form-item label="店铺地址">
          <el-input v-model="settingsForm.address" placeholder="请输入店铺地址" />
        </el-form-item>
        
        <el-form-item label="营业时间">
          <el-time-picker
            v-model="settingsForm.openTime"
            placeholder="开始时间"
            format="HH:mm"
          />
          <span style="margin: 0 10px;">至</span>
          <el-time-picker
            v-model="settingsForm.closeTime"
            placeholder="结束时间"
            format="HH:mm"
          />
        </el-form-item>
        
        <el-form-item label="店铺简介">
          <el-input
            v-model="settingsForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入店铺简介"
          />
        </el-form-item>
        
        <el-form-item label="配送费">
          <el-input-number v-model="settingsForm.deliveryFee" :min="0" :precision="2" />
          <span style="margin-left: 10px; color: #909399;">元</span>
        </el-form-item>
        
        <el-form-item label="起送价">
          <el-input-number v-model="settingsForm.minDeliveryAmount" :min="0" :precision="2" />
          <span style="margin-left: 10px; color: #909399;">元</span>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存设置</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantInfo, updateMerchantInfo } from '@/api/auth'
import { uploadImage } from '@/api/upload'
import { showRequestError } from '@/utils/request-error'

const settingsForm = reactive({
  name: '',
  logo: '',
  phone: '',
  address: '',
  openTime: '',
  closeTime: '',
  description: '',
  deliveryFee: 0,
  minDeliveryAmount: 0
})

const parseBusinessHours = (businessHours?: string) => {
  if (!businessHours || !businessHours.includes('-')) {
    return { openTime: '', closeTime: '' }
  }
  const [openTime, closeTime] = businessHours.split('-', 2)
  return { openTime: openTime || '', closeTime: closeTime || '' }
}

const loadSettings = async () => {
  const res = await getMerchantInfo()
  const merchantInfo = res.data || {}
  const { openTime, closeTime } = parseBusinessHours(merchantInfo.businessHours)
  settingsForm.name = merchantInfo.name || ''
  settingsForm.logo = merchantInfo.logo || ''
  settingsForm.phone = merchantInfo.phone || ''
  settingsForm.address = merchantInfo.address || ''
  settingsForm.description = merchantInfo.description || ''
  settingsForm.openTime = openTime
  settingsForm.closeTime = closeTime
  settingsForm.deliveryFee = Number(merchantInfo.deliveryFee || 0)
  settingsForm.minDeliveryAmount = Number(merchantInfo.minDeliveryAmount || 0)
}

const beforeAvatarUpload = async (file: File) => {
  try {
    const res = await uploadImage(file)
    settingsForm.logo = res.data || ''
    ElMessage.success('图片上传成功')
  } catch (error: any) {
    showRequestError(error, '图片上传失败')
  }
  return false
}

const handleSave = async () => {
  try {
    await updateMerchantInfo({
      name: settingsForm.name,
      logo: settingsForm.logo,
      phone: settingsForm.phone,
      address: settingsForm.address,
      description: settingsForm.description,
      openTime: settingsForm.openTime,
      closeTime: settingsForm.closeTime,
      deliveryFee: settingsForm.deliveryFee,
      minDeliveryAmount: settingsForm.minDeliveryAmount
    })
    ElMessage.success('保存成功')
    await loadSettings()
  } catch (error: any) {
    showRequestError(error, '保存失败')
  }
}

const handleReset = async () => {
  try {
    await loadSettings()
    ElMessage.info('已重置')
  } catch (error: any) {
    showRequestError(error, '重置失败')
  }
}

onMounted(() => {
  loadSettings().catch((error: any) => {
    showRequestError(error, '加载店铺设置失败')
  })
})
</script>

<style scoped lang="scss">
.settings-container {
  .settings-form {
    max-width: 600px;
  }
  
  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed var(--el-border-color);
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);
      
      &:hover {
        border-color: var(--el-color-primary);
      }
    }
  }
  
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 120px;
    height: 120px;
    text-align: center;
    line-height: 120px;
  }
  
  .avatar {
    width: 120px;
    height: 120px;
    display: block;
    object-fit: cover;
  }
}
</style>

