<template>
  <div class="search-page" data-testid="search-page">
    <header class="search-header">
      <el-button text @click="goBack">返回</el-button>
      <el-input v-model="keyword" data-testid="search-input" placeholder="输入菜名搜索" clearable @input="filterProducts" />
    </header>

    <main class="search-content">
      <div v-if="loading" class="loading-wrap">
        <el-skeleton :rows="3" animated />
      </div>

      <el-empty v-else-if="filteredProducts.length === 0" description="没有找到匹配商品" />

      <div v-else class="result-list">
        <article v-for="item in filteredProducts" :key="item.id" class="result-item">
          <img :src="item.image || defaultImage" :alt="item.name" />
          <div class="info">
            <h3>{{ item.name }}</h3>
            <p>{{ item.description || '新鲜现做，欢迎下单' }}</p>
            <div class="meta">
              <span class="price">¥{{ Number(item.price || 0).toFixed(2) }}</span>
              <el-button type="primary" size="small" @click="goToMenu">去点餐</el-button>
            </div>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategoryList } from '@/api/category'
import { getProductsByCategory } from '@/api/product'
import { showRequestError } from '@/utils/request-error'

interface ProductItem {
  id: number
  name: string
  description?: string
  image?: string
  price?: number
}

const router = useRouter()

const loading = ref(false)
const keyword = ref('')
const allProducts = ref<ProductItem[]>([])
const filteredProducts = ref<ProductItem[]>([])

const defaultImage = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&auto=format&fit=crop'

const fallbackProducts: ProductItem[] = [
  { id: 9101, name: '黑椒牛柳饭', description: '牛柳鲜嫩，黑椒浓香', price: 28, image: 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400&auto=format&fit=crop' },
  { id: 9201, name: '香菇滑鸡饭', description: '鲜香菇配滑嫩鸡肉', price: 24, image: 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400&auto=format&fit=crop' },
  { id: 9301, name: '鲜虾云吞面', description: '汤底清甜，云吞饱满', price: 22, image: 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=400&auto=format&fit=crop' },
  { id: 9401, name: '杨枝甘露', description: '芒果清甜，口感丰富', price: 14, image: 'https://images.unsplash.com/photo-1464306076886-da185f6a9d05?w=400&auto=format&fit=crop' }
]

const filterProducts = () => {
  const query = keyword.value.trim().toLowerCase()
  if (!query) {
    filteredProducts.value = [...allProducts.value]
    return
  }

  filteredProducts.value = allProducts.value.filter((item) => {
    return `${item.name || ''} ${item.description || ''}`.toLowerCase().includes(query)
  })
}

const loadProducts = async () => {
  loading.value = true
  try {
    const categoryRes = await getCategoryList(1)
    const categories = Array.isArray(categoryRes.data) ? categoryRes.data : []

    if (categories.length === 0) {
      allProducts.value = fallbackProducts
      filteredProducts.value = [...fallbackProducts]
      return
    }

    const result: ProductItem[] = []
    for (const category of categories) {
      const productRes = await getProductsByCategory(category.id)
      const products = Array.isArray(productRes.data) ? productRes.data : []
      products.forEach((item: ProductItem) => result.push(item))
    }

    const unique = new Map<number, ProductItem>()
    result.forEach((item) => unique.set(item.id, item))

    allProducts.value = Array.from(unique.values())
    if (allProducts.value.length === 0) {
      allProducts.value = fallbackProducts
      ElMessage.info('当前暂无可搜索商品，已展示演示数据')
    }

    filteredProducts.value = [...allProducts.value]
  } catch (error: any) {
    allProducts.value = fallbackProducts
    filteredProducts.value = [...fallbackProducts]
    showRequestError(error, '加载搜索数据失败，已切换演示数据')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.back()
const goToMenu = () => router.push('/menu')

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.search-page {
  min-height: 100vh;
  background: $bg-color;
}

.search-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: $white;
  border-bottom: 1px solid $border-color;
}

.search-content {
  padding: 12px;
}

.loading-wrap {
  padding: 12px;
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.result-item {
  display: flex;
  gap: 10px;
  background: $white;
  padding: 10px;
  border-radius: $border-radius-base;

  img {
    width: 88px;
    height: 88px;
    object-fit: cover;
    border-radius: 8px;
  }
}

.info {
  flex: 1;

  h3 {
    margin: 0;
    font-size: 15px;
    color: $text-primary;
  }

  p {
    margin: 6px 0;
    font-size: 12px;
    color: $text-tertiary;
    min-height: 32px;
  }

  .meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.price {
  color: $primary-color;
  font-size: 16px;
  font-weight: 700;
}
</style>

