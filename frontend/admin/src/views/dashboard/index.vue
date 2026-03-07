<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #409EFF;">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">用户总数</div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              {{ stats.userGrowth }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #67C23A;">
            <el-icon size="28"><Shop /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.merchantCount }}</div>
            <div class="stat-label">商家总数</div>
            <div class="stat-trend up">
              <el-icon><ArrowUp /></el-icon>
              {{ stats.merchantGrowth }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #E6A23C;">
            <el-icon size="28"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayOrderCount }}</div>
            <div class="stat-label">今日订单</div>
            <div class="stat-trend" :class="stats.orderGrowth >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.orderGrowth >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.orderGrowth) }}%
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" style="background: #F56C6C;">
            <el-icon size="28"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ stats.todaySales.toFixed(2) }}</div>
            <div class="stat-label">今日销售额</div>
            <div class="stat-trend" :class="stats.salesGrowth >= 0 ? 'up' : 'down'">
              <el-icon><ArrowUp v-if="stats.salesGrowth >= 0" /><ArrowDown v-else /></el-icon>
              {{ Math.abs(stats.salesGrowth) }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>订单趋势</span>
              <el-radio-group v-model="timeRange" size="small" @change="loadOrderTrend">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="year">本年</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="orderChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>订单状态分布</span>
            </div>
          </template>
          <div ref="statusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格区域 -->
    <el-row :gutter="20" class="table-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新订单</span>
              <el-button type="primary" text @click="goToOrders">查看全部</el-button>
            </div>
          </template>
          <el-table :data="latestOrders" style="width: 100%" v-loading="loading">
            <el-table-column prop="orderNo" label="订单号" width="140" show-overflow-tooltip />
            <el-table-column prop="merchantName" label="商家" width="120" show-overflow-tooltip />
            <el-table-column prop="payAmount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #F56C6C; font-weight: bold;">¥{{ row.payAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>热门商家</span>
              <el-button type="primary" text @click="goToMerchants">查看全部</el-button>
            </div>
          </template>
          <el-table :data="topMerchants" style="width: 100%" v-loading="loading">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="商家名称" show-overflow-tooltip />
            <el-table-column prop="orderCount" label="订单数" width="80" />
            <el-table-column prop="sales" label="销售额" width="100">
              <template #default="{ row }">
                ¥{{ row.sales }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { init, use, type EChartsType } from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getOrderStats, getOrderList } from '@/api/order'
import { getMerchantList } from '@/api/merchant'

use([BarChart, LineChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

const router = useRouter()
const loading = ref(false)
const timeRange = ref('week')
const orderChartRef = ref<HTMLElement>()
const statusChartRef = ref<HTMLElement>()
let orderChart: EChartsType | null = null
let statusChart: EChartsType | null = null

const stats = reactive({
  userCount: 0,
  merchantCount: 0,
  todayOrderCount: 0,
  todaySales: 0,
  userGrowth: 12,
  merchantGrowth: 8,
  orderGrowth: 15,
  salesGrowth: 10
})

const latestOrders = ref<any[]>([])
const topMerchants = ref<any[]>([])

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'info',
    4: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    0: '待付款',
    1: '待处理',
    2: '配送中',
    3: '已完成',
    4: '已取消'
  }
  return texts[status] || '未知'
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await getOrderStats()
    if (res.data) {
      stats.userCount = res.data.userCount || 0
      stats.merchantCount = res.data.merchantCount || 0
      stats.todayOrderCount = res.data.todayOrderCount || 0
      stats.todaySales = res.data.todaySales || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载最新订单
const loadLatestOrders = async () => {
  try {
    const res = await getOrderList({ page: 1, pageSize: 5 })
    latestOrders.value = res.data?.list || []
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

// 加载热门商家
const loadTopMerchants = async () => {
  try {
    const res = await getMerchantList({ page: 1, pageSize: 5 })
    topMerchants.value = (res.data?.list || []).map((m: any, index: number) => ({
      ...m,
      orderCount: Math.floor(Math.random() * 100) + 50,
      sales: (Math.random() * 5000 + 1000).toFixed(2)
    }))
  } catch (error) {
    console.error('加载商家失败:', error)
  }
}

// 加载订单趋势
const loadOrderTrend = () => {
  if (!orderChart) return

  const days = timeRange.value === 'week' ? 7 : timeRange.value === 'month' ? 30 : 12
  const dates: string[] = []
  const orders: number[] = []
  const sales: number[] = []

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    if (timeRange.value === 'year') {
      date.setMonth(date.getMonth() - i)
      dates.push(`${date.getMonth() + 1}月`)
    } else {
      date.setDate(date.getDate() - i)
      dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    }
    orders.push(Math.floor(Math.random() * 200) + 50)
    sales.push(Math.floor(Math.random() * 5000) + 1000)
  }

  orderChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['订单数', '销售额']
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#E4E7ED' } },
      axisLabel: { color: '#606266' }
    },
    yAxis: [
      {
        type: 'value',
        name: '订单数',
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#E4E7ED' } },
        axisLabel: { color: '#606266' }
      },
      {
        type: 'value',
        name: '销售额',
        axisLine: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#606266', formatter: '¥{value}' }
      }
    ],
    series: [
      {
        name: '订单数',
        type: 'bar',
        data: orders,
        itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] }
      },
      {
        name: '销售额',
        type: 'line',
        yAxisIndex: 1,
        data: sales,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { color: '#67C23A', width: 3 },
        itemStyle: { color: '#67C23A' }
      }
    ],
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    }
  })
}

// 加载状态分布
const loadStatusDistribution = () => {
  if (!statusChart) return

  statusChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '10%',
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 1048, name: '待付款', itemStyle: { color: '#E6A23C' } },
          { value: 735, name: '待处理', itemStyle: { color: '#409EFF' } },
          { value: 580, name: '配送中', itemStyle: { color: '#67C23A' } },
          { value: 484, name: '已完成', itemStyle: { color: '#909399' } },
          { value: 300, name: '已取消', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  })
}

const goToOrders = () => router.push('/orders')
const goToMerchants = () => router.push('/merchants')

const handleResize = () => {
  orderChart?.resize()
  statusChart?.resize()
}

const initCharts = () => {
  if (orderChartRef.value && !orderChart) {
    orderChart = init(orderChartRef.value)
    loadOrderTrend()
  }

  if (statusChartRef.value && !statusChart) {
    statusChart = init(statusChartRef.value)
    loadStatusDistribution()
  }
}

onMounted(async () => {
  loadStats()
  loadLatestOrders()
  loadTopMerchants()
  initCharts()

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  orderChart?.dispose()
  statusChart?.dispose()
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

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-container {
      height: 350px;
    }
  }

  .table-row {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>
