<template>
  <div class="categories-page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span>分类管理</span>
          <el-button type="primary" @click="openCreateDialog">新增分类</el-button>
        </div>
      </template>

      <el-table :data="categoryList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" min-width="180" />
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { addCategory, deleteCategory, getCategoryList, updateCategory, updateCategoryStatus } from '@/api/category'
import { showRequestError } from '@/utils/request-error'

interface CategoryItem {
  id: number
  name: string
  sort: number
  status: number
}

const loading = ref(false)
const submitLoading = ref(false)
const categoryList = ref<CategoryItem[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  sort: 0
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'blur' }]
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.sort = 0
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryList()
    categoryList.value = Array.isArray(res.data) ? res.data : []
  } catch (error: any) {
    showRequestError(error, '加载分类失败')
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: CategoryItem) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.sort = row.sort
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value && form.id) {
      await updateCategory({ id: form.id, name: form.name, sort: form.sort })
      ElMessage.success('分类更新成功')
    } else {
      await addCategory({ name: form.name, sort: form.sort })
      ElMessage.success('分类创建成功')
    }

    dialogVisible.value = false
    await loadCategories()
  } catch (error: any) {
    showRequestError(error, '保存分类失败')
  } finally {
    submitLoading.value = false
  }
}

const handleStatusChange = async (row: CategoryItem, nextStatus: number) => {
  const prevStatus = row.status === 1 ? 0 : 1
  try {
    await updateCategoryStatus(row.id, nextStatus)
    ElMessage.success('状态更新成功')
  } catch (error: any) {
    row.status = prevStatus
    showRequestError(error, '状态更新失败')
  }
}

const handleDelete = async (row: CategoryItem) => {
  try {
    await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteCategory(row.id)
    ElMessage.success('分类删除成功')
    await loadCategories()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '分类删除失败')
    }
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped lang="scss">
.categories-page {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>

