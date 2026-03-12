<template>
  <div class="users-page">
    <el-card shadow="never">
      <template #header>
        <div class="header-row">
          <span class="title">User Management</span>
          <div class="actions">
            <el-input
              v-model="searchKeyword"
              placeholder="Search by username or phone"
              clearable
              class="search-input"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" @click="handleSearch">Search</el-button>
          </div>
        </div>
      </template>

      <el-table :data="userList" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="Avatar" width="90">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar || defaultAvatar" />
          </template>
        </el-table-column>
        <el-table-column prop="username" label="Username" min-width="140" />
        <el-table-column prop="nickname" label="Nickname" min-width="140" />
        <el-table-column prop="phone" label="Phone" width="140" />
        <el-table-column label="Level" width="120">
          <template #default="{ row }">
            <el-tag :type="levelType(row.level)">{{ levelText(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="Points" width="100" />
        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">View</el-button>
            <el-button type="danger" link @click="handleDelete(row)">Delete</el-button>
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

    <el-dialog v-model="detailVisible" title="User Detail" width="560px">
      <div v-if="currentUser">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="User ID">{{ currentUser.id }}</el-descriptions-item>
          <el-descriptions-item label="Username">{{ currentUser.username }}</el-descriptions-item>
          <el-descriptions-item label="Nickname">{{ currentUser.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Phone">{{ currentUser.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="Level">{{ levelText(currentUser.level) }}</el-descriptions-item>
          <el-descriptions-item label="Points">{{ currentUser.points || 0 }}</el-descriptions-item>
          <el-descriptions-item label="Total Spend">CNY {{ Number(currentUser.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="Status">{{ currentUser.status === 1 ? 'Active' : 'Disabled' }}</el-descriptions-item>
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
  totalAmount?: number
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
    1: 'Normal',
    2: 'Gold',
    3: 'Platinum',
    4: 'Diamond'
  }
  return map[level || 1] || 'Normal'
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
    showRequestError(error, 'Failed to load users')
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
    ElMessage.success('Status updated')
  } catch (error: any) {
    row.status = previous
    showRequestError(error, 'Failed to update status')
  }
}

const handleView = async (row: UserItem) => {
  try {
    const res = await getUserDetail(row.id)
    currentUser.value = (res.data || null) as UserItem | null
    detailVisible.value = true
  } catch (error: any) {
    showRequestError(error, 'Failed to load user detail')
  }
}

const handleDelete = async (row: UserItem) => {
  try {
    await ElMessageBox.confirm(`Delete user "${row.username}"?`, 'Confirm', {
      confirmButtonText: 'Delete',
      cancelButtonText: 'Cancel',
      type: 'warning'
    })

    await deleteUser(row.id)
    ElMessage.success('User deleted')
    await loadUsers()
  } catch (error: any) {
    if (error !== 'cancel') {
      showRequestError(error, 'Failed to delete user')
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

