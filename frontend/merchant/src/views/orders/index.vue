<template>
  <div class="orders-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">订单管理</span>
          <div class="header-right">
            <el-radio-group v-model="orderStatus" size="small" @change="handleStatusChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="1">待处理</el-radio-button>
              <el-radio-button label="2">配送中</el-radio-button>
              <el-radio-button label="3">已完成</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" @click="viewDetail(row)">{{ row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="order-items">
              <div v-for="item in getOrderItems(row)" :key="item.id" class="order-item">
                <span class="item-name">{{ item.productName }}</span>
                <span class="item-quantity">x{{ item.quantity }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="{ row }">
            <span style="color: #F56C6C; font-weight: bold;">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" width="120">
          <template #default="{ row }">
            ¥{{ row.payAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button type="primary" size="small" @click="acceptOrder(row)">
                接单
              </el-button>
              <el-button type="danger" size="small" plain @click="rejectOrder(row)">
                拒单
              </el-button>
            </template>
            <template v-else-if="row.status === 2">
              <el-button type="success" size="small" @click="completeOrder(row)">
                完成配送
              </el-button>
            </template>
            <el-button type="primary" link size="small" @click="viewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="700px"
      destroy-on-close
    >
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <div class="section-title">订单信息</div>
          <div class="detail-row">
            <span class="label">订单号：</span>
            <span>{{ currentOrder.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">订单状态：</span>
            <el-tag :type="getStatusType(currentOrder.status)" effect="dark">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </div>
          <div class="detail-row">
            <span class="label">下单时间：</span>
            <span>{{ formatTime(currentOrder.createTime) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">备注：</span>
            <span>{{ currentOrder.remark || '无' }}</span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">收货信息</div>
          <div class="detail-row">
            <span class="label">联系人：</span>
            <span>{{ currentOrder.contactName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话：</span>
            <span>{{ currentOrder.contactPhone }}</span>
          </div>
          <div class="detail-row">
            <span class="label">收货地址：</span>
            <span>{{ currentOrder.address }}</span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">商品信息</div>
          <el-table :data="getOrderItems(currentOrder)" size="small" border>
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column label="单价" width="100">
              <template #default="{ row }">
                ¥{{ formatPrice(row) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="小计" width="100">
              <template #default="{ row }">
                ¥{{ calcItemAmount(row) }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="detail-section">
          <div class="section-title">金额明细</div>
          <div class="detail-row">
            <span class="label">商品总额：</span>
            <span>¥{{ currentOrder.totalAmount }}</span>
          </div>
          <div class="detail-row">
            <span class="label">配送费：</span>
            <span>¥{{ currentOrder.deliveryFee || 0 }}</span>
          </div>
          <div class="detail-row">
            <span class="label">优惠金额：</span>
            <span style="color: #67C23A;">-¥{{ currentOrder.discountAmount || 0 }}</span>
          </div>
          <div class="detail-row total">
            <span class="label">实付金额：</span>
            <span class="total-amount">¥{{ currentOrder.payAmount }}</span>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <template v-if="currentOrder?.status === 1">
          <el-button type="danger" @click="rejectOrder(currentOrder)">拒单</el-button>
          <el-button type="primary" @click="acceptOrder(currentOrder)">接单</el-button>
        </template>
        <template v-else-if="currentOrder?.status === 2">
          <el-button type="success" @click="completeOrder(currentOrder)">完成配送</el-button>
        </template>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { completeDelivery, getOrderDetail, getOrderList, rejectOrder as rejectOrderApi, startDelivery } from '@/api/order'
import { showRequestError } from '@/utils/request-error'

const loading = ref(false)
const orderStatus = ref('')
const orderList = ref<any[]>([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentOrder = ref<any>(null)

const getOrderItems = (order: any): any[] => {
  if (!order) return []
  if (Array.isArray(order.items)) return order.items
  if (Array.isArray(order.orderDetails)) return order.orderDetails
  return []
}

const getPriceNumber = (item: any) => Number(item?.productPrice ?? item?.price ?? 0)
const formatPrice = (item: any) => getPriceNumber(item).toFixed(2)
const calcItemAmount = (item: any) => (getPriceNumber(item) * Number(item?.quantity || 0)).toFixed(2)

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

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      status: orderStatus.value ? parseInt(orderStatus.value) : undefined,
      page: page.value,
      pageSize: pageSize.value
    })
    orderList.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error('加载订单失败:', error)
    showRequestError(error, '加载订单失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  page.value = 1
  loadOrders()
}

const handlePageChange = (val: number) => {
  page.value = val
  loadOrders()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  page.value = 1
  loadOrders()
}

const viewDetail = async (row: any) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('加载订单详情失败:', error)
    showRequestError(error, '加载订单详情失败')
  }
}

const acceptOrder = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认接收此订单？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await startDelivery(row.id)
    ElMessage.success('已接单，开始配送')
    detailVisible.value = false
    loadOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '操作失败')
    }
  }
}

const rejectOrder = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认拒绝此订单？', '警告', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await rejectOrderApi(row.id)
    ElMessage.success('已拒单')
    detailVisible.value = false
    loadOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '操作失败')
    }
  }
}

const completeOrder = async (row: any) => {
  try {
    await ElMessageBox.confirm('确认订单已完成配送？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await completeDelivery(row.id)
    ElMessage.success('订单已完成')
    detailVisible.value = false
    loadOrders()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '操作失败')
    }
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

    .title {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .order-items {
    .order-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 4px 0;

      .item-name {
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .item-quantity {
        color: #909399;
        margin-left: 8px;
      }
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .order-detail {
    .detail-section {
      margin-bottom: 24px;

      &:last-child {
        margin-bottom: 0;
      }

      .section-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 12px;
        padding-bottom: 8px;
        border-bottom: 1px solid #EBEEF5;
      }

      .detail-row {
        display: flex;
        margin-bottom: 8px;

        &:last-child {
          margin-bottom: 0;
        }

        .label {
          color: #909399;
          width: 80px;
          flex-shrink: 0;
        }

        &.total {
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px dashed #EBEEF5;

          .total-amount {
            font-size: 18px;
            font-weight: bold;
            color: #F56C6C;
          }
        }
      }
    }
  }
}
</style>

