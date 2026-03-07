<template>
  <div class="merchants-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span class="title">商家管理</span>
          <div class="actions">
            <el-input
              v-model="searchKeyword"
              placeholder="按商家名搜索"
              clearable
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button type="primary" plain @click="openCreateDialog">新增商家</el-button>
          </div>
        </div>
      </template>

      <el-table :data="merchantList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="Logo" width="90">
          <template #default="{ row }">
            <el-image :src="row.logo || defaultLogo" fit="cover" style="width: 56px; height: 56px; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商家名称" min-width="180" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="address" label="地址" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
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

      <div class="pagination-row">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadMerchants"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商家' : '新增商家'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="商家名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-input v-model="form.logo" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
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
import { addMerchant, deleteMerchant, getMerchantList, updateMerchant, updateMerchantStatus } from '@/api/merchant'
import { showRequestError } from '@/utils/request-error'

interface MerchantItem {
  id: number
  name: string
  phone: string
  address: string
  logo?: string
  description?: string
  status: number
}

const loading = ref(false)
const submitLoading = ref(false)
const merchantList = ref<MerchantItem[]>([])

const searchKeyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const defaultLogo = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  phone: '',
  address: '',
  logo: '',
  description: ''
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

const normalizePage = (data: any) => {
  if (Array.isArray(data)) {
    return { list: data, total: data.length }
  }
  return {
    list: Array.isArray(data?.list) ? data.list : [],
    total: Number(data?.total || 0)
  }
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.phone = ''
  form.address = ''
  form.logo = ''
  form.description = ''
}

const loadMerchants = async () => {
  loading.value = true
  try {
    const res = await getMerchantList({
      keyword: searchKeyword.value || undefined,
      page: page.value,
      pageSize: pageSize.value
    })

    const pageData = normalizePage(res.data)
    merchantList.value = pageData.list
    total.value = pageData.total
  } catch (error: any) {
    showRequestError(error, '加载商家失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadMerchants()
}

const handleSizeChange = (nextSize: number) => {
  pageSize.value = nextSize
  page.value = 1
  loadMerchants()
}

const openCreateDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: MerchantItem) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.phone = row.phone
  form.address = row.address
  form.logo = row.logo || ''
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value && form.id) {
      await updateMerchant({
        id: form.id,
        name: form.name,
        phone: form.phone,
        address: form.address,
        description: form.description
      })
      ElMessage.success('商家更新成功')
    } else {
      await addMerchant({
        name: form.name,
        phone: form.phone,
        address: form.address,
        description: form.description
      })
      ElMessage.success('商家创建成功')
    }

    dialogVisible.value = false
    await loadMerchants()
  } catch (error: any) {
    showRequestError(error, '保存商家失败')
  } finally {
    submitLoading.value = false
  }
}

const handleStatusChange = async (row: MerchantItem, nextStatus: number) => {
  const previous = row.status === 1 ? 0 : 1
  try {
    await updateMerchantStatus(row.id, nextStatus)
    ElMessage.success('状态更新成功')
  } catch (error: any) {
    row.status = previous
    showRequestError(error, '状态更新失败')
  }
}

const handleDelete = async (row: MerchantItem) => {
  try {
    await ElMessageBox.confirm(`确定删除商家「${row.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteMerchant(row.id)
    ElMessage.success('商家删除成功')
    await loadMerchants()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '商家删除失败')
    }
  }
}

onMounted(() => {
  loadMerchants()
})
</script>

<style scoped lang="scss">
.merchants-page {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;

    .title {
      font-size: 16px;
      font-weight: 600;
    }

    .actions {
      display: flex;
      align-items: center;
      gap: 10px;

      .search-input {
        width: 240px;
      }
    }
  }

  .pagination-row {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

