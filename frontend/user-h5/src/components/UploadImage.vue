<template>
  <el-upload
    class="upload-image"
    action="#"
    :auto-upload="false"
    :show-file-list="false"
    :on-change="handleChange"
    accept="image/*"
  >
    <img v-if="modelValue" :src="modelValue" class="preview-image" />
    <div v-else class="upload-placeholder">
      <el-icon><Plus /></el-icon>
      <span>{{ placeholder }}</span>
    </div>
  </el-upload>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/upload'

const props = defineProps<{
  modelValue: string
  placeholder?: string
}>()

const emit = defineEmits<['update:modelValue']>()

const loading = ref(false)

const handleChange = async (file: any) => {
  const rawFile = file.raw
  
  // 校验文件类型
  const validTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!validTypes.includes(rawFile.type)) {
    ElMessage.error('只支持jpg、png、gif、webp格式的图片')
    return
  }
  
  // 校验文件大小（5MB）
  const maxSize = 5 * 1024 * 1024
  if (rawFile.size > maxSize) {
    ElMessage.error('图片大小不能超过5MB')
    return
  }
  
  loading.value = true
  try {
    const res = await uploadImage(rawFile)
    emit('update:modelValue', res.data)
    ElMessage.success('上传成功')
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.upload-image {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
    width: 120px;
    height: 120px;
    
    &:hover {
      border-color: var(--el-color-primary);
    }
  }
  
  .preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .upload-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #8c939d;
    
    .el-icon {
      font-size: 28px;
      margin-bottom: 8px;
    }
    
    span {
      font-size: 12px;
    }
  }
}
</style>
