<template>
  <div class="register-page">
    <div class="register-header">
      <div class="logo">
        <el-icon size="48" color="#ff6b35"><Food /></el-icon>
      </div>
      <h1 class="title">创建账号</h1>
      <p class="subtitle">加入苍穹外卖，开启美食之旅</p>
    </div>

    <div class="register-form">
      <el-form ref="formRef" :model="form" :rules="rules">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" size="large" :prefix-icon="Phone" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" :prefix-icon="Lock" show-password />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称（可选）" size="large" :prefix-icon="Avatar" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" class="register-btn" :loading="loading" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>

      <div class="login-link">已有账号？<span @click="goToLogin"><strong>立即登录</strong></span></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Avatar, Food, Lock, Phone, User } from '@element-plus/icons-vue'
import { register } from '@/api/user'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  phone: '',
  nickname: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleRegister = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功')
    router.push('/login')
  } catch (error: any) {
    showRequestError(error, '注册失败')
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped lang="scss">
.register-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff5f0 0%, $white 100%);
  display: flex;
  flex-direction: column;
  padding: 40px 24px;
}

.register-header {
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

.register-form {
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

  .register-btn {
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

.login-link {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: $text-secondary;

  span {
    color: $primary-color;
    cursor: pointer;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>

