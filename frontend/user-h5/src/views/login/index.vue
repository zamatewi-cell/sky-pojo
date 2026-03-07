<template>
  <div class="login-page" data-testid="login-page">
    <div class="login-header">
      <div class="logo">
        <el-icon size="48" color="#ff6b35"><Food /></el-icon>
      </div>
      <h1 class="title">欢迎回来</h1>
      <p class="subtitle">登录你的苍穹外卖账号</p>
    </div>

    <div class="login-form">
      <el-form ref="formRef" :model="form" :rules="rules">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名 / 手机号" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>

      <div class="login-options">
        <span class="forgot-password">忘记密码？</span>
        <span class="register-link" @click="goToRegister">还没有账号？<strong>立即注册</strong></span>
      </div>
    </div>

    <div class="login-footer">
      <p>登录即表示你同意我们的 <a href="#">服务条款</a> 和 <a href="#">隐私政策</a></p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Food, Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error: any) {
    showRequestError(error, '登录失败')
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff5f0 0%, $white 100%);
  display: flex;
  flex-direction: column;
  padding: 40px 24px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;

  .logo {
    margin-bottom: 24px;
  }

  .title {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8px;
  }

  .subtitle {
    font-size: 14px;
    color: $text-secondary;
  }
}

.login-form {
  flex: 1;

  .el-input {
    :deep(.el-input__wrapper) {
      border-radius: $border-radius-xl;
      box-shadow: 0 0 0 1px #dcdfe6 inset;
      padding: 4px 16px;

      &.is-focus {
        box-shadow: 0 0 0 1px $primary-color inset;
      }
    }
  }

  .login-btn {
    width: 100%;
    border-radius: $border-radius-xl;
    height: 48px;
    font-size: 16px;
    font-weight: 600;
    background: linear-gradient(135deg, $primary-color 0%, $primary-light 100%);
    border: none;
    margin-top: 16px;
  }
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 24px;
  font-size: 14px;

  .forgot-password {
    color: $text-tertiary;
    cursor: pointer;

    &:hover {
      color: $primary-color;
    }
  }

  .register-link {
    color: $text-secondary;
    cursor: pointer;

    strong {
      color: $primary-color;
    }

    &:hover strong {
      text-decoration: underline;
    }
  }
}

.login-footer {
  text-align: center;
  font-size: 12px;
  color: $text-tertiary;

  a {
    color: $primary-color;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>

