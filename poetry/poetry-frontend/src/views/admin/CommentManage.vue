<template>
  <div class="comment-manage-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="filters.keyword" placeholder="搜索评论内容..." clearable style="width: 300px" @keyup.enter="handleSearch">
        <template #prefix>
          <SvgIcon name="search" size="16px" />
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">
        <SvgIcon name="search" size="16px" />
        <span>搜索</span>
      </el-button>
      <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
        <SvgIcon name="delete" size="16px" />
        <span>批量删除</span>
      </el-button>
    </div>
    
    <!-- 评论表格 -->
    <el-table :data="commentList" v-loading="loading" border stripe @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" />
      <el-table-column label="用户" width="120">
        <template #default="{ row }">
          <div class="user-cell">
            <el-avatar :size="30" :src="row.avatar">{{ row.nickname?.charAt(0) }}</el-avatar>
            <span>{{ row.nickname || row.username }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="poetryTitle" label="诗词" width="150" show-overflow-tooltip />
      <el-table-column prop="content" label="评论内容" min-width="230" show-overflow-tooltip />
      <el-table-column prop="likeCount" label="点赞" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '已删除' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="170" />
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="{ row }">
          <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '隐藏' : '显示' }}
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminCommentList, adminDeleteComment, batchDeleteComment, updateCommentStatus } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const commentList = ref([])
const total = ref(0)
const selectedIds = ref([])

const filters = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminCommentList({
      page: pagination.page,
      size: pagination.size,
      keyword: filters.keyword || undefined
    })
    commentList.value = res.data?.records || []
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

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateCommentStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success('状态更新成功')
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该评论吗？', '提示', { type: 'warning' })
    await adminDeleteComment(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 条评论吗？`, '提示', { type: 'warning' })
    await batchDeleteComment(selectedIds.value)
    ElMessage.success('批量删除成功')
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

.comment-manage-page {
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
    
    .user-cell {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    .el-button {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>
