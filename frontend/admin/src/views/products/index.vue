<template>
  <div class="products-page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span>平台商品管理</span>
          <div class="actions">
            <el-input
              v-model="searchKeyword"
              placeholder="按商品名搜索"
              clearable
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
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
        <el-table-column prop="merchantName" label="商家" min-width="160" />
        <el-table-column label="价格" width="120">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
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
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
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
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteProduct, getProductList, updateProductStatus } from '@/api/product'
import { showRequestError } from '@/utils/request-error'

interface ProductItem {
  id: number
  name: string
  merchantName?: string
  image?: string
  price?: number
  status: number
}

const loading = ref(false)
const productList = ref<ProductItem[]>([])
const searchKeyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const defaultImage = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200'

const normalizePage = (data: any) => {
  if (Array.isArray(data)) {
    return { list: data, total: data.length }
  }
  return {
    list: Array.isArray(data?.list) ? data.list : [],
    total: Number(data?.total || 0)
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      keyword: searchKeyword.value || undefined,
      page: page.value,
      pageSize: pageSize.value
    })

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

const handleSizeChange = (nextSize: number) => {
  pageSize.value = nextSize
  page.value = 1
  loadProducts()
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

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.products-page {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .actions {
      display: flex;
      align-items: center;
      gap: 10px;

      .search-input {
        width: 220px;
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

