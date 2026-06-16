<template>
  <div class="poetry-manage-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="filters.dynastyId" placeholder="选择朝代" clearable style="width: 150px">
        <el-option v-for="item in dynastyList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="filters.categoryId" placeholder="选择分类" clearable style="width: 150px">
        <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索标题、内容..." clearable style="width: 250px" @keyup.enter="handleSearch">
        <template #prefix>
          <SvgIcon name="search" size="16px" />
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">
        <SvgIcon name="search" size="16px" />
        <span>搜索</span>
      </el-button>
      <el-button type="primary" @click="showDialog()">
        <SvgIcon name="add" size="16px" />
        <span>添加诗词</span>
      </el-button>
    </div>
    
    <!-- 诗词表格 -->
    <el-table :data="poetryList" v-loading="loading" border stripe>
      <el-table-column prop="title" label="标题" width="150" />
      <el-table-column prop="authorName" label="作者" width="100" />
      <el-table-column prop="dynastyName" label="朝代" width="80" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column label="内容" min-width="200">
        <template #default="{ row }">
          <span class="content-preview">{{ getExcerpt(row.content) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="80" />
      <el-table-column prop="likeCount" label="点赞" width="80" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">
            <SvgIcon name="edit" size="14px" />
            <span>编辑</span>
          </el-button>
          <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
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
    
    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑诗词' : '添加诗词'" width="800px" top="5vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者" prop="authorId">
              <el-select v-model="form.authorId" placeholder="选择作者" filterable style="width: 100%">
                <el-option v-for="item in authorList" :key="item.id" :label="`${item.name} (${item.dynastyName})`" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="朝代" prop="dynastyId">
              <el-select v-model="form.dynastyId" placeholder="选择朝代" style="width: 100%">
                <el-option v-for="item in dynastyList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入诗词内容" />
        </el-form-item>
        <el-form-item label="译文">
          <el-input v-model="form.translation" type="textarea" :rows="4" placeholder="请输入译文" />
        </el-form-item>
        <el-form-item label="注释">
          <el-input v-model="form.annotation" type="textarea" :rows="4" placeholder="请输入注释" />
        </el-form-item>
        <el-form-item label="赏析">
          <el-input v-model="form.appreciation" type="textarea" :rows="4" placeholder="请输入赏析" />
        </el-form-item>
        <el-form-item label="创作背景">
          <el-input v-model="form.background" type="textarea" :rows="3" placeholder="请输入创作背景" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tagIds" multiple placeholder="选择标签" style="width: 100%">
            <el-option v-for="item in tagList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminPoetryList, getAdminPoetryDetail, addPoetry, updatePoetry, deletePoetry, updatePoetryStatus, getAdminDynastyList, getAdminCategoryList, getAdminTagList, getAdminAuthorList } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const poetryList = ref([])
const dynastyList = ref([])
const categoryList = ref([])
const tagList = ref([])
const authorList = ref([])
const total = ref(0)

const filters = reactive({
  dynastyId: null,
  categoryId: null,
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10
})

const dialogVisible = ref(false)
const formRef = ref()
const saveLoading = ref(false)

const form = reactive({
  id: null,
  title: '',
  authorId: null,
  dynastyId: null,
  categoryId: null,
  content: '',
  translation: '',
  annotation: '',
  appreciation: '',
  background: '',
  tagIds: []
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  authorId: [{ required: true, message: '请选择作者', trigger: 'change' }],
  dynastyId: [{ required: true, message: '请选择朝代', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const getExcerpt = (content, maxLen = 50) => {
  if (!content) return ''
  const text = content.replace(/\n/g, ' ')
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminPoetryList({
      page: pagination.page,
      size: pagination.size,
      ...filters
    })
    poetryList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  try {
    const [dynastyRes, categoryRes, tagRes, authorRes] = await Promise.all([
      getAdminDynastyList(),
      getAdminCategoryList(),
      getAdminTagList(),
      getAdminAuthorList({ page: 1, size: 1000 })
    ])
    dynastyList.value = dynastyRes.data || []
    categoryList.value = categoryRes.data || []
    tagList.value = tagRes.data || []
    authorList.value = authorRes.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const showDialog = async (row = null) => {
  if (row) {
    try {
      const res = await getAdminPoetryDetail(row.id)
      const data = res.data
      // 从 tags 对象数组中提取 tagIds
      const tagIds = (data.tags || []).map(tag => typeof tag === 'object' ? tag.id : tag)
      Object.assign(form, {
        id: data.id,
        title: data.title,
        authorId: data.authorId,
        dynastyId: data.dynastyId,
        categoryId: data.categoryId,
        content: data.content,
        translation: data.translation || '',
        annotation: data.annotation || '',
        appreciation: data.appreciation || '',
        background: data.background || '',
        tagIds: tagIds
      })
    } catch (e) {
      console.error(e)
      return
    }
  } else {
    Object.assign(form, {
      id: null,
      title: '',
      authorId: null,
      dynastyId: null,
      categoryId: null,
      content: '',
      translation: '',
      annotation: '',
      appreciation: '',
      background: '',
      tagIds: []
    })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saveLoading.value = true
  try {
    if (form.id) {
      await updatePoetry(form)
      ElMessage.success('更新成功')
    } else {
      await addPoetry(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  } finally {
    saveLoading.value = false
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updatePoetryStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success('状态更新成功')
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该诗词吗？', '提示', { type: 'warning' })
    await deletePoetry(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadOptions()
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.poetry-manage-page {
  background: $bg-color;
  padding: 20px;
  border-radius: $border-radius-lg;
  min-height: calc(100vh - 120px);
  
  .search-bar {
    display: flex;
    gap: 15px;
    margin-bottom: 20px;
    flex-wrap: wrap;
    
    .el-button {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
  
  .el-table {
    margin-bottom: 20px;
    
    .content-preview {
      color: $text-light;
      font-size: 13px;
    }
    
    .el-button {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>
