<template>
  <div class="reservation-page">
    <div class="reservation-header">
      <h1>在线预订</h1>
    </div>
    
    <div class="reservation-form">
      <div class="form-item">
        <label>预订日期</label>
        <el-date-picker
          v-model="form.date"
          type="date"
          placeholder="选择日期"
          size="large"
          style="width: 100%"
        />
      </div>
      
      <div class="form-item">
        <label>预订时间</label>
        <el-time-picker
          v-model="form.time"
          placeholder="选择时间"
          size="large"
          style="width: 100%"
        />
      </div>
      
      <div class="form-item">
        <label>用餐人数</label>
        <el-input-number v-model="form.people" :min="1" :max="20" size="large" />
      </div>
      
      <div class="form-item">
        <label>联系人</label>
        <el-input v-model="form.name" placeholder="请输入联系人姓名" size="large" />
      </div>
      
      <div class="form-item">
        <label>联系电话</label>
        <el-input v-model="form.phone" placeholder="请输入联系电话" size="large" />
      </div>
      
      <div class="form-item">
        <label>特殊要求</label>
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="3"
          placeholder="如有特殊要求请在此填写"
        />
      </div>
      
      <el-button type="primary" size="large" class="submit-btn" @click="handleSubmit">
        确认预订
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const form = reactive({
  date: '',
  time: '',
  people: 2,
  name: '',
  phone: '',
  remark: ''
})

const handleSubmit = () => {
  ElMessage.success('预订成功！我们会尽快与您联系确认。')
}
</script>

<style scoped lang="scss">
.reservation-page {
  min-height: 100vh;
  background: $bg-color;
}

.reservation-header {
  background: linear-gradient(135deg, $primary-color 0%, $primary-light 100%);
  padding: 40px 24px 24px;
  text-align: center;
  color: $white;
  
  h1 {
    font-size: 24px;
    font-weight: 600;
  }
}

.reservation-form {
  padding: 24px;
}

.form-item {
  margin-bottom: 20px;
  
  label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    color: $text-primary;
    font-weight: 500;
  }
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, $primary-color 0%, $primary-light 100%);
  border: none;
  border-radius: $border-radius-xl;
  margin-top: 16px;
}
</style>
