<template>
  <div class="products-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <div class="header-left">
            <span class="title">商品管理</span>
            <el-input
              v-model="searchKeyword"
              placeholder="按商品名搜索"
              clearable
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <el-select v-model="filterCategory" clearable placeholder="全部分类" @change="handleFilter">
              <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </div>
          <el-button type="primary" @click="openCreateDialog">新增商品</el-button>
        </div>
      </template>

      <el-table :data="productList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图片" width="90">
          <template #default="{ row }">
            <el-image :src="row.image || defaultImage" fit="cover" style="width: 56px; height: 56px; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="180" />
        <el-table-column prop="categoryName" label="分类" width="140" />
        <el-table-column label="价格" width="120">
          <template #default="{ row }">
            <span>¥{{ Number(row.price || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="sales" label="销量" width="90" />
        <el-table-column label="推荐" width="110">
          <template #default="{ row }">
            <el-switch
              v-model="row.isRecommend"
              :active-value="1"
              :inactive-value="0"
              @change="handleRecommendChange(row, $event)"
            />
          </template>
        </el-table-column>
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
          @current-change="loadProducts"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品名" prop="name">
              <el-input v-model="form.name" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="category in categoryList"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="图片链接">
          <el-input v-model="form.image" placeholder="https://..." />
        </el-form-item>

        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>

        <el-form-item label="推荐">
          <el-switch v-model="form.isRecommend" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { addProduct, deleteProduct, getProductList, setRecommend, updateProduct, updateProductStatus } from '@/api/product'
import { getCategoryList } from '@/api/category'
import { showRequestError } from '@/utils/request-error'

interface CategoryItem {
  id: number
  name: string
}

interface ProductItem {
  id: number
  name: string
  categoryId: number
  categoryName?: string
  price: number
  stock: number
  sales?: number
  image?: string
  description?: string
  isRecommend: number
  status: number
}

const loading = ref(false)
const submitLoading = ref(false)
const productList = ref<ProductItem[]>([])
const categoryList = ref<CategoryItem[]>([])

const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const filterCategory = ref<number | undefined>()

const defaultImage = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200'

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  categoryId: undefined as number | undefined,
  price: 0,
  stock: 0,
  image: '',
  description: '',
  isRecommend: 0,
  status: 1
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.categoryId = undefined
  form.price = 0
  form.stock = 0
  form.image = ''
  form.description = ''
  form.isRecommend = 0
  form.status = 1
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

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = Array.isArray(res.data) ? res.data : []
  } catch (error: any) {
    showRequestError(error, '加载分类失败')
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      categoryId: filterCategory.value,
      keyword: searchKeyword.value || undefined,
      page: page.value,
      pageSize: pageSize.value
    } as any)

    const pageData = normalizePage(res.data)
    productList.value = pageData.list
    total.value = pageData.total
  } catch (error: any) {
    showRequestError(error, '加载商品失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadProducts()
}

const handleFilter = () => {
  page.value = 1
  loadProducts()
}

const handleSizeChange = (nextSize: number) => {
  pageSize.value = nextSize
  page.value = 1
  loadProducts()
}

const openCreateDialog = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: ProductItem) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.categoryId = row.categoryId
  form.price = Number(row.price || 0)
  form.stock = Number(row.stock || 0)
  form.image = row.image || ''
  form.description = row.description || ''
  form.isRecommend = Number(row.isRecommend || 0)
  form.status = Number(row.status || 1)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value && form.id) {
      await updateProduct({
        id: form.id,
        name: form.name,
        categoryId: form.categoryId,
        price: form.price,
        stock: form.stock,
        image: form.image,
        description: form.description
      })
      await updateProductStatus(form.id, form.status)
      await setRecommend(form.id, form.isRecommend)
      ElMessage.success('商品更新成功')
    } else {
      await addProduct({
        name: form.name,
        categoryId: form.categoryId!,
        price: form.price,
        stock: form.stock,
        image: form.image,
        description: form.description
      })
      ElMessage.success('商品创建成功')
    }

    dialogVisible.value = false
    await loadProducts()
  } catch (error: any) {
    showRequestError(error, '保存商品失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row: ProductItem) => {
  try {
    await ElMessageBox.confirm(`确定删除商品「${row.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteProduct(row.id)
    ElMessage.success('商品删除成功')
    await loadProducts()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '商品删除失败')
    }
  }
}

const handleStatusChange = async (row: ProductItem, nextStatus: number) => {
  const previous = row.status === 1 ? 0 : 1
  try {
    await updateProductStatus(row.id, nextStatus)
    ElMessage.success('状态更新成功')
  } catch (error: any) {
    row.status = previous
    showRequestError(error, '状态更新失败')
  }
}

const handleRecommendChange = async (row: ProductItem, nextValue: number) => {
  const previous = row.isRecommend === 1 ? 0 : 1
  try {
    await setRecommend(row.id, nextValue)
    ElMessage.success('推荐状态更新成功')
  } catch (error: any) {
    row.isRecommend = previous
    showRequestError(error, '推荐状态更新失败')
  }
}

onMounted(async () => {
  await loadCategories()
  await loadProducts()
})
</script>

<style scoped lang="scss">
.products-page {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;

    .header-left {
      display: flex;
      align-items: center;
      gap: 12px;
      flex-wrap: wrap;

      .title {
        font-size: 16px;
        font-weight: 600;
      }

      .search-input {
        width: 240px;
      }
    }
  }

  .pagination-row {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }
}
</style>

