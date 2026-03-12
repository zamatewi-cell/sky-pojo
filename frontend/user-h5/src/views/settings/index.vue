<template>
  <div class="settings-page">
    <header class="settings-header">
      <el-button text @click="goBack">返回</el-button>
      <h1>设置</h1>
      <span />
    </header>

    <main class="settings-content">
      <section class="block">
        <div class="block-title">个人资料</div>

        <div class="avatar-row">
          <div class="avatar-preview">
            <img v-if="profileForm.avatar" :src="profileForm.avatar" alt="avatar" />
            <el-icon v-else size="26"><UserFilled /></el-icon>
          </div>
          <div class="avatar-actions">
            <el-button size="small" @click="triggerUpload">选择头像</el-button>
            <span>支持 JPG/PNG，建议小于 2MB</span>
          </div>
          <input
            ref="fileInputRef"
            class="hidden-input"
            type="file"
            accept="image/jpeg,image/png,image/webp,image/gif"
            @change="onAvatarFileChange"
          />
        </div>

        <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="profileForm.nickname" maxlength="20" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="profileForm.phone" maxlength="11" placeholder="请输入手机号" />
          </el-form-item>

          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="profileForm.gender">
              <el-radio :label="0">保密</el-radio>
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <el-button type="primary" :loading="updatingProfile" @click="saveProfile">保存资料</el-button>
      </section>

      <section class="block">
        <div class="block-title">修改密码</div>

        <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password maxlength="20" />
          </el-form-item>

          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password maxlength="20" />
          </el-form-item>

          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password maxlength="20" />
          </el-form-item>
        </el-form>

        <el-button type="warning" :loading="updatingPassword" @click="savePassword">确认修改密码</el-button>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules, UploadRawFile } from 'element-plus'
import { changePassword, updateUserInfo, uploadAvatar } from '@/api/user'
import { useUserStore } from '@/store/modules/user'
import { showRequestError } from '@/utils/request-error'

const router = useRouter()
const userStore = useUserStore()

const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const fileInputRef = ref<HTMLInputElement | null>(null)

const updatingProfile = ref(false)
const updatingPassword = ref(false)
const pendingAvatarBase64 = ref('')
const allowedAvatarTypes = new Set(['image/jpeg', 'image/png', 'image/webp', 'image/gif'])

const profileForm = reactive({
  avatar: '',
  nickname: '',
  phone: '',
  gender: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules: FormRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (!value) {
          callback(new Error('请确认新密码'))
          return
        }
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const fillProfileForm = () => {
  const user = userStore.userInfo
  profileForm.avatar = user?.avatar || ''
  profileForm.nickname = user?.nickname || ''
  profileForm.phone = user?.phone || ''
  profileForm.gender = Number(user?.gender ?? 0)
}

const loadProfile = async () => {
  try {
    if (!userStore.userInfo) {
      await userStore.fetchUserInfo()
    }
    fillProfileForm()
  } catch (error: any) {
    showRequestError(error, '加载用户信息失败')
  }
}

const toBase64 = (file: UploadRawFile) =>
  new Promise<string>((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => {
      resolve(String(reader.result || ''))
    }
    reader.onerror = () => reject(new Error('读取图片失败'))
    reader.readAsDataURL(file)
  })

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const onAvatarFileChange = async (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''

  if (!file) return
  if (!allowedAvatarTypes.has(file.type)) {
    ElMessage.warning('仅支持 JPG、PNG、WEBP、GIF 图片')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }

  try {
    const base64 = await toBase64(file as UploadRawFile)
    pendingAvatarBase64.value = base64
    profileForm.avatar = base64
  } catch (error: any) {
    showRequestError(error, '处理图片失败')
  }
}

const saveProfile = async () => {
  if (!profileFormRef.value) return
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return

  updatingProfile.value = true
  try {
    let avatarUrl = profileForm.avatar
    if (pendingAvatarBase64.value) {
      const uploadRes = await uploadAvatar(pendingAvatarBase64.value)
      avatarUrl = typeof uploadRes.data === 'string' ? uploadRes.data : profileForm.avatar
      pendingAvatarBase64.value = ''
    }

    await updateUserInfo({
      nickname: profileForm.nickname.trim(),
      phone: profileForm.phone.trim(),
      gender: Number(profileForm.gender),
      avatar: avatarUrl
    })

    await userStore.fetchUserInfo()
    fillProfileForm()
    ElMessage.success('资料更新成功')
  } catch (error: any) {
    showRequestError(error, '更新资料失败')
  } finally {
    updatingProfile.value = false
  }
}

const savePassword = async () => {
  if (!passwordFormRef.value) return
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  updatingPassword.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword,
      confirmPassword: passwordForm.confirmPassword
    })

    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordFormRef.value.resetFields()
    ElMessage.success('密码修改成功')
  } catch (error: any) {
    showRequestError(error, '修改密码失败')
  } finally {
    updatingPassword.value = false
  }
}

const goBack = () => router.push('/user')

onMounted(() => {
  loadProfile()
})
</script>

<style scoped lang="scss">
.settings-page {
  min-height: 100vh;
  background: $bg-color;
}

.settings-header {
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

.settings-content {
  padding: 12px;
}

.block {
  background: $white;
  border-radius: $border-radius-base;
  padding: 12px;
  margin-bottom: 12px;
}

.block-title {
  margin-bottom: 12px;
  color: $text-primary;
  font-size: 15px;
  font-weight: 600;
}

.avatar-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.avatar-preview {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  overflow: hidden;
  background: $bg-color;
  display: flex;
  align-items: center;
  justify-content: center;
  color: $text-tertiary;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;

  span {
    font-size: 12px;
    color: $text-tertiary;
  }
}

.hidden-input {
  display: none;
}
</style>

