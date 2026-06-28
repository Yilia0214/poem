<template>
  <div class="collection-page">
    <div class="container">
      <h1 class="page-title art-text">我的收藏</h1>
      
      <div class="collection-content">
        <!-- 收藏夹列表 -->
        <div class="folder-sidebar">
          <div class="folder-header">
            <h3>收藏夹</h3>
            <el-button type="primary" size="small" @click="showFolderDialog()">
              <SvgIcon name="add" size="14px" />
            </el-button>
          </div>
          
          <div class="folder-list">
            <div 
              class="folder-item" 
              :class="{ active: !currentFolderId }"
              @click="currentFolderId = null"
            >
              <SvgIcon name="folder" size="18px" />
              <span>全部收藏</span>
            </div>
            <div 
              v-for="folder in folderList" 
              :key="folder.id"
              class="folder-item"
              :class="{ active: currentFolderId === folder.id }"
              @click="currentFolderId = folder.id"
            >
              <SvgIcon name="folder" size="18px" />
              <span>{{ folder.name }}</span>
              <span class="folder-count">{{ folder.collectionCount || 0 }}</span>
              <div class="folder-actions" @click.stop>
                <el-button size="small" link @click="showFolderDialog(folder)">
                  <SvgIcon name="edit" size="14px" />
                </el-button>
                <el-button size="small" link type="danger" @click="handleDeleteFolder(folder.id)">
                  <SvgIcon name="delete" size="14px" />
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 收藏列表 -->
        <div class="collection-main">
          <div class="collection-toolbar">
            <span class="toolbar-count">共 {{ total }} 首</span>
            <el-button
              size="small"
              :type="batchMode ? 'warning' : 'default'"
              @click="toggleBatchMode"
            >
              <SvgIcon name="edit" size="14px" />
              <span>{{ batchMode ? '退出批量' : '批量管理' }}</span>
            </el-button>
          </div>

          <div class="collection-list" v-loading="loading">
            <div
              v-for="item in collectionList"
              :key="item.id"
              class="collection-item hover-card"
              :class="{ 'is-selected': selectedIds.includes(item.id) }"
            >
              <div
                v-if="batchMode"
                class="item-checkbox"
                @click="toggleSelect(item.id)"
              >
                <el-checkbox :model-value="selectedIds.includes(item.id)" @click.stop="toggleSelect(item.id)" />
              </div>
              <div class="item-body">
                <div class="item-content" @click="batchMode ? toggleSelect(item.id) : router.push(`/poetry/${item.poetryId}`)">
                  <h3 class="item-title art-text">{{ item.poetryTitle }}</h3>
                  <p class="item-author">{{ item.dynastyName }} · {{ item.authorName }}</p>
                  <p class="item-excerpt art-text">{{ getExcerpt(item.poetryContent) }}</p>
                </div>
                <div class="item-actions" v-if="!batchMode">
                  <span class="item-time">{{ formatTime(item.createTime) }}</span>
                  <el-button size="small" type="danger" plain @click="handleRemove(item.poetryId)">
                    <SvgIcon name="delete" size="14px" />
                    <span>取消收藏</span>
                  </el-button>
                </div>
              </div>
            </div>

            <div v-if="!loading && collectionList.length === 0" class="empty-state">
              <SvgIcon name="collect" size="64px" class="empty-icon" />
              <p>暂无收藏</p>
            </div>
          </div>

          <div class="pagination-center" v-if="total > 0">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :total="total"
              :page-sizes="[10, 20, 30]"
              layout="total, sizes, prev, pager, next"
              background
              @change="loadCollections"
            />
          </div>

          <!-- 批量操作栏 -->
          <transition name="slide-up">
            <div v-if="batchMode" class="batch-bar">
              <div class="batch-left">
                <el-checkbox
                  :model-value="isAllSelected"
                  @change="toggleSelectAll"
                >全选</el-checkbox>
                <span class="batch-count">已选 {{ selectedIds.length }} 项</span>
              </div>
              <div class="batch-right">
                <el-select
                  v-model="targetFolderId"
                  placeholder="移至收藏夹"
                  size="small"
                  clearable
                  style="width: 160px"
                >
                  <el-option
                    v-for="f in folderList"
                    :key="f.id"
                    :label="f.name"
                    :value="f.id"
                  />
                </el-select>
                <el-button
                  size="small"
                  type="primary"
                  :disabled="!selectedIds.length"
                  @click="handleBatchMove"
                >移动</el-button>
                <el-button
                  size="small"
                  type="danger"
                  :disabled="!selectedIds.length"
                  @click="handleBatchRemove"
                >批量删除</el-button>
                <el-button size="small" @click="toggleBatchMode">取消</el-button>
              </div>
            </div>
          </transition>
        </div>
      </div>
    </div>
    
    <!-- 收藏夹弹窗 -->
    <el-dialog v-model="folderDialogVisible" :title="folderForm.id ? '编辑收藏夹' : '新建收藏夹'" width="400px">
      <el-form ref="folderFormRef" :model="folderForm" :rules="folderRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="folderForm.name" placeholder="请输入收藏夹名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="folderForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="公开">
          <el-switch v-model="folderForm.isPublic" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="folderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveFolder" :loading="folderLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getCollectionList, removeCollection, getFolderList, addFolder, updateFolder, deleteFolder, batchRemoveCollections, batchMoveCollections } from '@/api/collection'
import { ElMessage, ElMessageBox } from 'element-plus'
import { timeAgo } from '@/utils/format'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()

const loading = ref(false)
const collectionList = ref([])
const folderList = ref([])
const total = ref(0)
const currentFolderId = ref(null)

// 批量管理
const batchMode = ref(false)
const selectedIds = ref([])
const targetFolderId = ref(null)

const isAllSelected = computed(() => {
  return collectionList.value.length > 0 && selectedIds.value.length === collectionList.value.length
})

const toggleBatchMode = () => {
  batchMode.value = !batchMode.value
  if (!batchMode.value) {
    selectedIds.value = []
  }
}

const toggleSelect = (id) => {
  const idx = selectedIds.value.indexOf(id)
  if (idx === -1) {
    selectedIds.value.push(id)
  } else {
    selectedIds.value.splice(idx, 1)
  }
}

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    selectedIds.value = []
  } else {
    selectedIds.value = collectionList.value.map(item => item.id)
  }
}

const handleBatchRemove = async () => {
  if (!selectedIds.value.length) return
  try {
    await ElMessageBox.confirm(`确定取消收藏选中的 ${selectedIds.value.length} 首诗词吗？`, '批量取消收藏', { type: 'warning' })
    await batchRemoveCollections({ collectionIds: selectedIds.value })
    ElMessage.success('批量取消收藏成功')
    selectedIds.value = []
    loadCollections()
    loadFolders()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const handleBatchMove = async () => {
  if (!selectedIds.value.length) return
  if (targetFolderId.value === null) {
    ElMessage.warning('请选择目标收藏夹')
    return
  }
  try {
    await batchMoveCollections({ collectionIds: selectedIds.value, folderId: targetFolderId.value })
    ElMessage.success('批量移动成功')
    selectedIds.value = []
    targetFolderId.value = null
    loadCollections()
    loadFolders()
  } catch (e) {
    console.error(e)
  }
}

const pagination = reactive({
  page: 1,
  size: 10
})

const folderDialogVisible = ref(false)
const folderFormRef = ref()
const folderLoading = ref(false)
const folderForm = reactive({
  id: null,
  name: '',
  description: '',
  isPublic: 0
})

const folderRules = {
  name: [{ required: true, message: '请输入收藏夹名称', trigger: 'blur' }]
}

const formatTime = (time) => timeAgo(time)

const getExcerpt = (content, maxLen = 50) => {
  if (!content) return ''
  const text = content.replace(/\n/g, '，')
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

const loadFolders = async () => {
  try {
    const res = await getFolderList()
    folderList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadCollections = async () => {
  loading.value = true
  try {
    const res = await getCollectionList({
      page: pagination.page,
      size: pagination.size,
      folderId: currentFolderId.value
    })
    collectionList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleRemove = async (poetryId) => {
  try {
    await ElMessageBox.confirm('确定取消收藏吗？', '提示', { type: 'warning' })
    await removeCollection(poetryId)
    ElMessage.success('已取消收藏')
    loadCollections()
    loadFolders()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const showFolderDialog = (folder = null) => {
  if (folder) {
    folderForm.id = folder.id
    folderForm.name = folder.name
    folderForm.description = folder.description || ''
    folderForm.isPublic = folder.isPublic || 0
  } else {
    folderForm.id = null
    folderForm.name = ''
    folderForm.description = ''
    folderForm.isPublic = 0
  }
  folderDialogVisible.value = true
}

const handleSaveFolder = async () => {
  const valid = await folderFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  folderLoading.value = true
  try {
    if (folderForm.id) {
      await updateFolder(folderForm)
      ElMessage.success('更新成功')
    } else {
      await addFolder(folderForm)
      ElMessage.success('创建成功')
    }
    folderDialogVisible.value = false
    loadFolders()
  } catch (e) {
    console.error(e)
  } finally {
    folderLoading.value = false
  }
}

const handleDeleteFolder = async (id) => {
  try {
    await ElMessageBox.confirm('删除收藏夹后，其中的收藏将移至默认收藏夹', '提示', { type: 'warning' })
    await deleteFolder(id)
    ElMessage.success('删除成功')
    if (currentFolderId.value === id) {
      currentFolderId.value = null
    }
    loadFolders()
    loadCollections()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

watch(currentFolderId, () => {
  pagination.page = 1
  loadCollections()
})

onMounted(() => {
  loadFolders()
  loadCollections()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.collection-page {
  padding: 20px 0 40px;
}

.collection-content {
  display: flex;
  gap: 30px;
}

.folder-sidebar {
  width: 260px;
  flex-shrink: 0;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 20px;
  
  .folder-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    h3 {
      font-size: 16px;
      color: $text-dark;
    }
  }
  
  .folder-list {
    .folder-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 12px 15px;
      border-radius: $border-radius;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        background: $bg-color;
        
        .folder-actions {
          opacity: 1;
        }
      }
      
      &.active {
        background: $primary-color;
        color: $bg-light;
      }
      
      .folder-count {
        margin-left: auto;
        font-size: 12px;
        color: $text-light;
      }
      
      .folder-actions {
        opacity: 0;
        display: flex;
        gap: 5px;
        margin-left: auto;
      }
    }
  }
}

.collection-main {
  flex: 1;
  position: relative;

  .collection-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .toolbar-count {
      font-size: 14px;
      color: $text-light;
    }
  }

  .collection-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
    min-height: 300px;
  }

  .collection-item {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius;
    padding: 20px;
    display: flex;
    align-items: flex-start;
    gap: 12px;
    transition: border-color 0.2s, box-shadow 0.2s;

    &.is-selected {
      border-color: $primary-color;
      box-shadow: 0 0 0 1px rgba($primary-color, 0.2);
    }

    .item-checkbox {
      padding-top: 4px;
      flex-shrink: 0;
      cursor: pointer;
    }

    .item-body {
      flex: 1;
      min-width: 0;
    }

    .item-content {
      cursor: pointer;

      .item-title {
        font-size: 18px;
        color: $text-dark;
        margin-bottom: 8px;
      }

      .item-author {
        font-size: 13px;
        color: $text-light;
        margin-bottom: 10px;
      }

      .item-excerpt {
        font-size: 14px;
        color: $text-color;
        line-height: 1.8;
      }
    }

    .item-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 15px;
      padding-top: 15px;
      border-top: 1px solid $border-color;

      .item-time {
        font-size: 12px;
        color: $text-light;
      }

      .el-button {
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }
  }

  .batch-bar {
    position: sticky;
    bottom: 0;
    left: 0;
    right: 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 20px;
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius;
    box-shadow: $box-shadow-lg;
    margin-top: 20px;
    z-index: 10;

    .batch-left {
      display: flex;
      align-items: center;
      gap: 12px;

      .batch-count {
        font-size: 13px;
        color: $text-light;
      }
    }

    .batch-right {
      display: flex;
      align-items: center;
      gap: 10px;
    }
  }
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.25s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
