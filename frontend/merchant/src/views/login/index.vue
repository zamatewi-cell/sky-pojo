<template>
  <div class="login-container">
    <el-card class="login-box">
      <template #header>
        <div class="login-header">
          <h2>苍穹外卖商家端</h2>
          <p>商家管理系统</p>
        </div>
      </template>

      <div v-if="showDemoHint" class="account-hint">
        <div class="account-hint__title">本地测试账号</div>
        <div class="account-hint__row">
          <span>商家：`1 / merchant123456`</span>
          <el-button link type="primary" @click="fillDemoAccount('1')">填入账号</el-button>
        </div>
        <div class="account-hint__meta">也可使用 `Sky Demo Kitchen` 或 `13800000001` 登录</div>
      </div>

      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入商家ID/名称/手机号" size="large">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useMerchantStore } from '@/stores/merchant'
import { getMerchantInfo, login as loginApi } from '@/api/auth'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const merchantStore = useMerchantStore()
const showDemoHint = import.meta.env.DEV

const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入商家账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ]
}

const fillDemoAccount = (username = '1') => {
  loginForm.username = username
  loginForm.password = 'merchant123456'
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await loginApi({
      username: loginForm.username.trim(),
      password: loginForm.password
    })
    const loginData = res.data
    if (!loginData?.token) {
      throw new Error('登录返回数据异常')
    }

    merchantStore.setToken(loginData.token)

    try {
      const infoRes = await getMerchantInfo()
      merchantStore.setMerchantInfo(infoRes.data || { name: loginData.nickname || loginData.username })
    } catch {
      merchantStore.setMerchantInfo({ name: loginData.nickname || loginData.username })
    }

    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error: any) {
    showRequestError(error, '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c42 50%, #ffb347 100%);
}

.login-box {
  width: 440px;

  .login-header {
    text-align: center;

    h2 {
      margin: 0;
      color: #ff6b35;
      font-size: 24px;
    }

    p {
      margin: 10px 0 0;
      color: #909399;
      font-size: 14px;
    }
  }

  .account-hint {
    margin-bottom: 16px;
    padding: 12px 14px;
    border-radius: 12px;
    background: #fff5f0;
    border: 1px solid rgba(255, 107, 53, 0.24);

    &__title {
      margin-bottom: 8px;
      font-size: 13px;
      font-weight: 600;
      color: #c2410c;
    }

    &__row {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      font-size: 13px;
      color: #7c2d12;
    }

    &__meta {
      margin-top: 8px;
      font-size: 12px;
      color: #9a3412;
      line-height: 1.5;
    }
  }

  .login-form {
    margin-top: 8px;

    .login-btn {
      width: 100%;
    }
  }
}
</style>

