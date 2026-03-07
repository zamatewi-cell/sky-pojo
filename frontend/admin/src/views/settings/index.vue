<template>
  <div class="settings-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基础设置" name="basic">
          <el-form :model="basicSettings" label-width="120px" class="settings-form">
            <el-form-item label="系统名称">
              <el-input v-model="basicSettings.systemName" placeholder="请输入系统名称" />
            </el-form-item>
            
            <el-form-item label="系统Logo">
              <el-upload
                class="avatar-uploader"
                action="#"
                :show-file-list="false"
              >
                <img v-if="basicSettings.logo" :src="basicSettings.logo" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
            
            <el-form-item label="客服电话">
              <el-input v-model="basicSettings.servicePhone" placeholder="请输入客服电话" />
            </el-form-item>
            
            <el-form-item label="版权信息">
              <el-input v-model="basicSettings.copyright" placeholder="请输入版权信息" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveBasicSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="订单设置" name="order">
          <el-form :model="orderSettings" label-width="120px" class="settings-form">
            <el-form-item label="订单超时时间">
              <el-input-number v-model="orderSettings.timeout" :min="5" :max="60" />
              <span style="margin-left: 10px; color: #909399;">分钟</span>
            </el-form-item>
            
            <el-form-item label="自动确认收货">
              <el-input-number v-model="orderSettings.autoComplete" :min="1" :max="30" />
              <span style="margin-left: 10px; color: #909399;">天</span>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="saveOrderSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="支付设置" name="payment">
          <el-form :model="paymentSettings" label-width="120px" class="settings-form">
            <el-form-item label="微信支付">
              <el-switch v-model="paymentSettings.wechatPay" />
            </el-form-item>
            
            <el-form-item label="支付宝">
              <el-switch v-model="paymentSettings.alipay" />
            </el-form-item>
            
            <el-form-item label="余额支付">
              <el-switch v-model="paymentSettings.balancePay" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="savePaymentSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('basic')

const basicSettings = reactive({
  systemName: '苍穹外卖',
  logo: '',
  servicePhone: '',
  copyright: ''
})

const orderSettings = reactive({
  timeout: 30,
  autoComplete: 7
})

const paymentSettings = reactive({
  wechatPay: true,
  alipay: true,
  balancePay: true
})

const saveBasicSettings = () => {
  ElMessage.success('基础设置保存成功')
}

const saveOrderSettings = () => {
  ElMessage.success('订单设置保存成功')
}

const savePaymentSettings = () => {
  ElMessage.success('支付设置保存成功')
}
</script>

<style scoped lang="scss">
.settings-container {
  .settings-form {
    max-width: 600px;
    margin-top: 20px;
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
