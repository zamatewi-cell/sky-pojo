<template>
  <div class="users-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span class="title">用户管理</span>
          <div class="actions">
            <el-input
              v-model="searchKeyword"
              placeholder="按用户名/手机号搜索"
              clearable
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </div>
        </div>
      </template>

      <el-table :data="userList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="头像" width="90">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar || defaultAvatar" />
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="nickname" label="昵称" min-width="140" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="会员等级" width="120">
          <template #default="{ row }">
            <el-tag :type="levelType(row.level)">{{ levelText(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="100" />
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
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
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
          @current-change="loadUsers"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="用户详情" width="560px">
      <div v-if="currentUser">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">{{ currentUser.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ currentUser.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentUser.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="等级">{{ levelText(currentUser.level) }}</el-descriptions-item>
          <el-descriptions-item label="积分">{{ currentUser.points || 0 }}</el-descriptions-item>
          <el-descriptions-item label="余额">¥{{ Number(currentUser.balance || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ currentUser.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteUser, getUserDetail, getUserList, updateUserStatus } from '@/api/user'
import { showRequestError } from '@/utils/request-error'

interface UserItem {
  id: number
  username: string
  nickname?: string
  avatar?: string
  phone?: string
  level?: number
  points?: number
  balance?: number
  status: number
}

const loading = ref(false)
const searchKeyword = ref('')
const userList = ref<UserItem[]>([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentUser = ref<UserItem | null>(null)

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const normalizePage = (data: any) => {
  if (Array.isArray(data)) {
    return { list: data, total: data.length }
  }
  return {
    list: Array.isArray(data?.list) ? data.list : [],
    total: Number(data?.total || 0)
  }
}

const levelType = (level?: number) => {
  const map: Record<number, '' | 'success' | 'warning' | 'danger'> = {
    1: '',
    2: 'success',
    3: 'warning',
    4: 'danger'
  }
  return map[level || 1] || ''
}

const levelText = (level?: number) => {
  const map: Record<number, string> = {
    1: '普通会员',
    2: '黄金会员',
    3: '铂金会员',
    4: '黑钻会员'
  }
  return map[level || 1] || '普通会员'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      keyword: searchKeyword.value || undefined,
      page: page.value,
      pageSize: pageSize.value
    })

    const pageData = normalizePage(res.data)
    userList.value = pageData.list
    total.value = pageData.total
  } catch (error: any) {
    showRequestError(error, '加载用户失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.value = 1
  loadUsers()
}

const handleSizeChange = (nextSize: number) => {
  pageSize.value = nextSize
  page.value = 1
  loadUsers()
}

const handleStatusChange = async (row: UserItem, nextStatus: number) => {
  const previous = row.status === 1 ? 0 : 1
  try {
    await updateUserStatus(row.id, nextStatus)
    ElMessage.success('状态更新成功')
  } catch (error: any) {
    row.status = previous
    showRequestError(error, '状态更新失败')
  }
}

const handleView = async (row: UserItem) => {
  try {
    const res = await getUserDetail(row.id)
    currentUser.value = (res.data || null) as UserItem | null
    detailVisible.value = true
  } catch (error: any) {
    showRequestError(error, '加载用户详情失败')
  }
}

const handleDelete = async (row: UserItem) => {
  try {
    await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteUser(row.id)
    ElMessage.success('用户删除成功')
    await loadUsers()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, '用户删除失败')
    }
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped lang="scss">
.users-page {
  .header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .title {
      font-size: 16px;
      font-weight: 600;
    }

    .actions {
      display: flex;
      align-items: center;
      gap: 10px;

      .search-input {
        width: 260px;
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

