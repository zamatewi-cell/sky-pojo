<template>
  <div class="orders-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="header-right">
            <el-radio-group v-model="orderStatus" @change="handleStatusChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="0">待付款</el-radio-button>
              <el-radio-button label="1">待发货</el-radio-button>
              <el-radio-button label="2">配送中</el-radio-button>
              <el-radio-button label="3">已完成</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>
      
      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="merchantName" label="商家" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="payAmount" label="实付金额" width="120">
          <template #default="{ row }">
            ¥{{ row.payAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrderDetail, getOrderList } from '@/api/order'
import { showRequestError } from '@/utils/request-error'

const loading = ref(false)
const orderStatus = ref('')
const orderList = ref<any[]>([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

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
    1: '待发货',
    2: '配送中',
    3: '已完成',
    4: '已取消'
  }
  return texts[status] || '未知'
}

const handleStatusChange = () => {
  page.value = 1
  loadOrders()
}

const handlePageChange = (val: number) => {
  page.value = val
  loadOrders()
}

const viewDetail = async (row: any) => {
  try {
    await getOrderDetail(row.id)
    ElMessage.success(`订单 ${row.orderNo} 详情接口调用成功`)
  } catch (error: any) {
    showRequestError(error, '加载订单详情失败')
  }
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      status: orderStatus.value ? Number(orderStatus.value) : undefined,
      page: page.value,
      pageSize: pageSize.value
    })
    const pageData = res.data
    orderList.value = Array.isArray(pageData?.list) ? pageData.list : []
    total.value = Number(pageData?.total || 0)
  } catch (error: any) {
    orderList.value = []
    total.value = 0
    showRequestError(error, '加载订单失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.orders-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

