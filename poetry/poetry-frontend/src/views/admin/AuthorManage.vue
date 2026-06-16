<template>
  <div class="author-manage-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="filters.dynastyId" placeholder="选择朝代" clearable style="width: 150px">
        <el-option v-for="item in dynastyList" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input v-model="filters.keyword" placeholder="搜索诗人姓名..." clearable style="width: 250px" @keyup.enter="handleSearch">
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
        <span>添加诗人</span>
      </el-button>
    </div>
    
    <!-- 诗人表格 -->
    <el-table :data="authorList" v-loading="loading" border stripe>
      <el-table-column label="画像" width="80">
        <template #default="{ row }">
          <el-avatar :size="50" :src="row.portrait">{{ row.name?.charAt(0) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="dynastyName" label="朝代" width="80" />
      <el-table-column prop="courtesyName" label="字" width="100" />
      <el-table-column prop="pseudonym" label="号" width="100" />
      <el-table-column label="生卒年" width="150">
        <template #default="{ row }">
          {{ row.birthYear || '?' }} - {{ row.deathYear || '?' }}
        </template>
      </el-table-column>
      <el-table-column prop="poemCount" label="作品数" width="80" />
      <el-table-column label="简介" min-width="200">
        <template #default="{ row }">
          <span class="bio-preview">{{ getExcerpt(row.biography) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="showDialog(row)">
            <SvgIcon name="edit" size="14px" />
            <span>编辑</span>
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑诗人' : '添加诗人'" width="650px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="画像" v-if="form.id">
          <div class="portrait-upload">
            <el-avatar :size="80" :src="form.portrait">{{ form.name?.charAt(0) }}</el-avatar>
            <el-upload
              class="upload-btn"
              :show-file-list="false"
              :before-upload="beforePortraitUpload"
              :http-request="handlePortraitUpload"
            >
              <el-button size="small" type="primary">
                <SvgIcon name="edit" size="14px" />
                <span>上传画像</span>
              </el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="朝代" prop="dynastyId">
          <el-select v-model="form.dynastyId" placeholder="选择朝代" style="width: 100%">
            <el-option v-for="item in dynastyList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="字">
              <el-input v-model="form.courtesyName" placeholder="请输入字" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="号">
              <el-input v-model="form.pseudonym" placeholder="请输入号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生年份">
              <el-input v-model="form.birthYear" placeholder="如：701" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="逝世年份">
              <el-input v-model="form.deathYear" placeholder="如：762" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="生平简介">
          <el-input v-model="form.biography" type="textarea" :rows="5" placeholder="请输入生平简介" />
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
import { getAdminAuthorList, getAdminAuthorDetail, addAuthor, updateAuthor, deleteAuthor, getAdminDynastyList, uploadAuthorPortrait } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const authorList = ref([])
const dynastyList = ref([])
const total = ref(0)

const filters = reactive({
  dynastyId: null,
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
  name: '',
  dynastyId: null,
  courtesyName: '',
  pseudonym: '',
  birthYear: '',
  deathYear: '',
  biography: '',
  portrait: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  dynastyId: [{ required: true, message: '请选择朝代', trigger: 'change' }]
}

const getExcerpt = (text, maxLen = 50) => {
  if (!text) return ''
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminAuthorList({
      page: pagination.page,
      size: pagination.size,
      ...filters
    })
    authorList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadDynasties = async () => {
  try {
    const res = await getAdminDynastyList()
    dynastyList.value = res.data || []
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
      const res = await getAdminAuthorDetail(row.id)
      const data = res.data
      Object.assign(form, {
        id: data.id,
        name: data.name,
        dynastyId: data.dynastyId,
        courtesyName: data.courtesyName || '',
        pseudonym: data.pseudonym || '',
        birthYear: data.birthYear || '',
        deathYear: data.deathYear || '',
        biography: data.biography || '',
        portrait: data.portrait || ''
      })
    } catch (e) {
      console.error(e)
      return
    }
  } else {
    Object.assign(form, {
      id: null,
      name: '',
      dynastyId: null,
      courtesyName: '',
      pseudonym: '',
      birthYear: '',
      deathYear: '',
      biography: '',
      portrait: ''
    })
  }
  dialogVisible.value = true
}

const beforePortraitUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handlePortraitUpload = async ({ file }) => {
  try {
    const res = await uploadAuthorPortrait(form.id, file)
    form.portrait = res.data
    // 更新列表中的数据
    const item = authorList.value.find(a => a.id === form.id)
    if (item) item.portrait = res.data
    ElMessage.success('画像上传成功')
  } catch (e) {
    console.error(e)
  }
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saveLoading.value = true
  try {
    if (form.id) {
      await updateAuthor(form)
      ElMessage.success('更新成功')
    } else {
      await addAuthor(form)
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

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该诗人吗？', '提示', { type: 'warning' })
    await deleteAuthor(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(() => {
  loadDynasties()
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.author-manage-page {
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
    
    .bio-preview {
      color: $text-light;
      font-size: 13px;
    }
    
    .el-button {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
  }
  
  .portrait-upload {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .upload-btn .el-button {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}
</style>
