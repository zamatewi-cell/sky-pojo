<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #409EFF;">
            <el-icon size="28"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayOrderCount }}</div>
            <div class="stat-label">今日订单</div>
            <div class="stat-trend" :class="stats.orderTrend >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.orderTrend >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.orderTrend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #67C23A;">
            <el-icon size="28"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ stats.todaySales.toFixed(2) }}</div>
            <div class="stat-label">今日销售额</div>
            <div class="stat-trend" :class="stats.salesTrend >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.salesTrend >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.salesTrend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #E6A23C;">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayUserCount }}</div>
            <div class="stat-label">今日新增用户</div>
            <div class="stat-trend" :class="stats.userTrend >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.userTrend >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.userTrend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #F56C6C;">
            <el-icon size="28"><Goods /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.productCount }}</div>
            <div class="stat-label">商品总数</div>
            <div class="stat-trend" :class="stats.productTrend >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.productTrend >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.productTrend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>销售趋势</span>
              <el-radio-group v-model="timeRange" size="small" @change="loadSalesTrend">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="salesChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>商品销量排行</span>
            </div>
          </template>
          <div class="rank-list">
            <div v-for="(item, index) in productRank" :key="index" class="rank-item">
              <div class="rank-number" :class="{ top: index < 3 }">{{ index + 1 }}</div>
              <div class="rank-info">
                <div class="rank-name">{{ item.name }}</div>
                <el-progress :percentage="item.percentage" :color="getRankColor(index)" :show-text="false" />
              </div>
              <div class="rank-value">{{ item.sales }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待处理订单 -->
    <el-card class="order-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <span>待处理订单</span>
            <el-tag v-if="pendingOrders.length > 0" type="danger" effect="dark" round>
              {{ pendingOrders.length }}
            </el-tag>
          </div>
          <el-button type="primary" text @click="goToOrders">查看全部</el-button>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="pendingOrders"
        style="width: 100%"
        :empty-text="loading ? '加载中...' : '暂无待处理订单'"
      >
        <el-table-column prop="orderNo" label="订单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="viewOrderDetail(row)">{{ row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="payAmount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #F56C6C; font-weight: bold;">¥{{ row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="acceptOrder(row)">接单</el-button>
            <el-button type="danger" size="small" plain @click="rejectOrder(row)">拒单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>快捷操作</span>
        </div>
      </template>
      <div class="action-list">
        <div class="action-item" @click="goToProducts">
          <div class="action-icon" style="background: #409EFF;">
            <el-icon size="24"><Plus /></el-icon>
          </div>
          <span>添加商品</span>
        </div>
        <div class="action-item" @click="goToCategories">
          <div class="action-icon" style="background: #67C23A;">
            <el-icon size="24"><FolderAdd /></el-icon>
          </div>
          <span>添加分类</span>
        </div>
        <div class="action-item" @click="goToSettings">
          <div class="action-icon" style="background: #E6A23C;">
            <el-icon size="24"><Setting /></el-icon>
          </div>
          <span>店铺设置</span>
        </div>
        <div class="action-item" @click="refreshData">
          <div class="action-icon" style="background: #909399;">
            <el-icon size="24"><Refresh /></el-icon>
          </div>
          <span>刷新数据</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { init, use, type EChartsType } from 'echarts/core'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getOrderList, getOrderStats } from '@/api/order'
import { getProductList } from '@/api/product'
import { showRequestError } from '@/utils/request-error'

use([LineChart, GridComponent, TooltipComponent, CanvasRenderer])

const router = useRouter()
const loading = ref(false)
const timeRange = ref('week')
const salesChartRef = ref<HTMLElement>()
let salesChart: EChartsType | null = null

const stats = reactive({
  todayOrderCount: 0,
  todaySales: 0,
  todayUserCount: 0,
  productCount: 0,
  orderTrend: 15,
  salesTrend: 8,
  userTrend: 23,
  productTrend: 5
})

const pendingOrders = ref<any[]>([])
const productRank = ref<any[]>([])

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getOrderStats()
    if (res.data) {
      stats.todayOrderCount = res.data.todayOrderCount || 0
      stats.todaySales = res.data.todaySales || 0
      stats.todayUserCount = res.data.todayUserCount || 0
      stats.productCount = res.data.productCount || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载待处理订单
const loadPendingOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({ status: 1, page: 1, pageSize: 10 })
    pendingOrders.value = res.data?.list || []
  } catch (error) {
    console.error('加载订单失败:', error)
    showRequestError(error, '加载订单失败')
  } finally {
    loading.value = false
  }
}

// 加载商品排行
const loadProductRank = async () => {
  try {
    const res = await getProductList({ page: 1, pageSize: 5 })
    const products = res.data?.list || []
    const maxSales = Math.max(...products.map((p: any) => p.sales || 0), 1)
    productRank.value = products.slice(0, 5).map((p: any, index: number) => ({
      name: p.name,
      sales: p.sales || 0,
      percentage: Math.round(((p.sales || 0) / maxSales) * 100)
    }))
  } catch (error) {
    console.error('加载商品排行失败:', error)
  }
}

// 加载销售趋势
const loadSalesTrend = () => {
  if (!salesChart) return

  const days = timeRange.value === 'week' ? 7 : 30
  const dates: string[] = []
  const data: number[] = []

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    data.push(Math.floor(Math.random() * 500) + 200)
  }

  salesChart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#E4E7ED' } },
      axisLabel: { color: '#606266' }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#E4E7ED' } },
      axisLabel: { color: '#606266' }
    },
    series: [{
      data,
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#FF6B35', width: 3 },
      itemStyle: { color: '#FF6B35', borderWidth: 2, borderColor: '#fff' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(255, 107, 53, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 53, 0.05)' }
          ]
        }
      }
    }],
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    }
  })
}

// 获取排行颜色
const getRankColor = (index: number) => {
  const colors = ['#F56C6C', '#E6A23C', '#409EFF', '#67C23A', '#909399']
  return colors[index] || '#909399'
}

// 格式化时间
const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

// 接单
const acceptOrder = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认接收此订单？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    // await acceptOrderApi(row.id)
    ElMessage.success('已接单')
    loadPendingOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '操作失败')
    }
  }
}

// 拒单
const rejectOrder = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认拒绝此订单？', '警告', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // await rejectOrderApi(row.id)
    ElMessage.success('已拒单')
    loadPendingOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '操作失败')
    }
  }
}

// 查看订单详情
const viewOrderDetail = (row: any) => {
  router.push(`/orders?id=${row.id}`)
}

// 页面跳转
const goToOrders = () => router.push('/orders')
const goToProducts = () => router.push('/products')
const goToCategories = () => router.push('/categories')
const goToSettings = () => router.push('/settings')

const handleResize = () => {
  salesChart?.resize()
}

const initCharts = () => {
  if (salesChartRef.value && !salesChart) {
    salesChart = init(salesChartRef.value)
    loadSalesTrend()
  }
}

// 刷新数据
const refreshData = () => {
  loadStats()
  loadPendingOrders()
  loadProductRank()
  loadSalesTrend()
  ElMessage.success('数据已刷新')
}

onMounted(async () => {
  loadStats()
  loadPendingOrders()
  loadProductRank()
  initCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  salesChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 20px;

  .stat-row {
    margin-bottom: 20px;
  }

  .stat-card {
    :deep(.el-card__body) {
      display: flex;
      align-items: center;
      padding: 20px;
    }

    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      margin-right: 16px;
      flex-shrink: 0;
    }

    .stat-info {
      flex: 1;

      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 4px;
      }

      .stat-trend {
        font-size: 12px;
        margin-top: 4px;
        display: flex;
        align-items: center;
        gap: 2px;

        &.up {
          color: #67C23A;
        }

        &.down {
          color: #F56C6C;
        }
      }
    }
  }

  .chart-row {
    margin-bottom: 20px;
  }

  .chart-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-container {
      height: 300px;
    }

    .rank-list {
      .rank-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #EBEEF5;

        &:last-child {
          border-bottom: none;
        }

        .rank-number {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          background: #F5F7FA;
          color: #606266;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          font-weight: bold;
          margin-right: 12px;

          &.top {
            background: #FF6B35;
            color: #fff;
          }
        }

        .rank-info {
          flex: 1;
          margin-right: 12px;

          .rank-name {
            font-size: 14px;
            color: #303133;
            margin-bottom: 6px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .rank-value {
          font-size: 14px;
          font-weight: bold;
          color: #606266;
        }
      }
    }
  }

  .order-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-title {
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }
  }

  .quick-actions {
    .action-list {
      display: flex;
      gap: 20px;
      flex-wrap: wrap;
    }

    .action-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 16px 24px;
      border-radius: 8px;
      transition: background 0.3s;

      &:hover {
        background: #F5F7FA;
      }

      .action-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      span {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}
</style>

