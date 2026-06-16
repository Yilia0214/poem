<template>
  <div class="user-manage-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="searchKeyword" placeholder="搜索用户名、昵称..." clearable style="width: 300px" @keyup.enter="handleSearch">
        <template #prefix>
          <SvgIcon name="search" size="16px" />
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">
        <SvgIcon name="search" size="16px" />
        <span>搜索</span>
      </el-button>
    </div>
    
    <!-- 用户表格 -->
    <el-table :data="userList" v-loading="loading" border stripe>
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <el-avatar :size="40" :src="row.avatar">{{ row.nickname?.charAt(0) || 'U' }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column label="性别" width="70" align="center">
        <template #default="{ row }">
          {{ ['保密', '男', '女'][row.gender] || '保密' }}
        </template>
      </el-table-column>
      <el-table-column label="角色" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.role === 1 ? 'danger' : 'info'">
            {{ row.role === 1 ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-switch 
            v-model="row.status" 
            :active-value="1" 
            :inactive-value="0"
            @change="handleStatusChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" min-width="170" />
      <el-table-column label="操作" fixed="right" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="handleSetRole(row)">
            <SvgIcon name="setting" size="14px" />
            <span>设置角色</span>
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">
            <SvgIcon name="delete" size="14px" />
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-center">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @change="loadData"
      />
    </div>
    
    <!-- 角色设置弹窗 -->
    <el-dialog v-model="roleDialogVisible" title="设置角色" width="400px">
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ currentUser?.nickname }} (@{{ currentUser?.username }})</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-radio-group v-model="newRole">
            <el-radio :value="0">普通用户</el-radio>
            <el-radio :value="1">管理员</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSetRole" :loading="roleLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminUserList, updateUserStatus, updateUserRole, deleteUser } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const userList = ref([])
const total = ref(0)
const searchKeyword = ref('')

const pagination = reactive({
  page: 1,
  size: 10
})

const roleDialogVisible = ref(false)
const roleLoading = ref(false)
const currentUser = ref(null)
const newRole = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminUserList({
      page: pagination.page,
      size: pagination.size,
      keyword: searchKeyword.value || undefined
    })
    userList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleStatusChange = async (row) => {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
    console.error(e)
  }
}

const handleSetRole = (row) => {
  currentUser.value = row
  newRole.value = row.role
  roleDialogVisible.value = true
}

const confirmSetRole = async () => {
  roleLoading.value = true
  try {
    await updateUserRole(currentUser.value.id, newRole.value)
    currentUser.value.role = newRole.value
    ElMessage.success('角色设置成功')
    roleDialogVisible.value = false
  } catch (e) {
    console.error(e)
  } finally {
    roleLoading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？此操作不可恢复', '提示', { type: 'warning' })
    await deleteUser(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.user-manage-page {
  background: $bg-color;
  padding: 20px;
  border-radius: $border-radius-lg;
  min-height: calc(100vh - 120px);
  
  .search-bar {
    display: flex;
    gap: 15px;
    margin-bottom: 20px;
    
    .el-button {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
  
  .el-table {
    margin-bottom: 20px;
    
    .el-button {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>
