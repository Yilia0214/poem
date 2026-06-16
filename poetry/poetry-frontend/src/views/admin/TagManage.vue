<template>
  <div class="tag-manage-page">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog()">
        <SvgIcon name="add" size="16px" />
        <span>添加标签</span>
      </el-button>
    </div>
    
    <el-table :data="tagList" v-loading="loading" border stripe>
      <el-table-column prop="name" label="标签名称" width="150" />
      <el-table-column label="颜色" width="120">
        <template #default="{ row }">
          <el-tag :color="row.color" style="color: #fff;">{{ row.color }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="useCount" label="使用次数" width="100" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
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
    
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑标签' : '添加标签'" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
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
import { getAdminTagList, addTag, updateTag, deleteTag } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const tagList = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const saveLoading = ref(false)

const form = reactive({
  id: null,
  name: '',
  color: '#409EFF'
})

const rules = {
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminTagList()
    tagList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDialog = (row = null) => {
  if (row) {
    Object.assign(form, { id: row.id, name: row.name, color: row.color || '#409EFF' })
  } else {
    Object.assign(form, { id: null, name: '', color: '#409EFF' })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saveLoading.value = true
  try {
    if (form.id) {
      await updateTag(form)
      ElMessage.success('更新成功')
    } else {
      await addTag(form)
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
    await ElMessageBox.confirm('确定删除该标签吗？', '提示', { type: 'warning' })
    await deleteTag(id)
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

.tag-manage-page {
  background: $bg-color;
  padding: 20px;
  border-radius: $border-radius-lg;
  min-height: calc(100vh - 120px);
  
  .toolbar {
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
