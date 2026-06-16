<template>
  <div class="category-manage-page">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog()">
        <SvgIcon name="add" size="16px" />
        <span>添加分类</span>
      </el-button>
    </div>
    
    <el-table :data="categoryList" v-loading="loading" border stripe row-key="id" default-expand-all>
      <el-table-column prop="name" label="分类名称" width="150" />
      <el-table-column label="父分类" width="120">
        <template #default="{ row }">
          {{ row.parentId === 0 ? '顶级分类' : getParentName(row.parentId) }}
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="description" label="描述" min-width="200" />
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
    
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '添加分类'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" placeholder="选择父分类" clearable style="width: 100%">
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="item in parentCategories" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { getAdminCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const categoryList = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const saveLoading = ref(false)

const form = reactive({
  id: null,
  name: '',
  parentId: 0,
  sortOrder: 0,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const parentCategories = computed(() => categoryList.value.filter(c => c.parentId === 0))

const getParentName = (parentId) => {
  const parent = categoryList.value.find(c => c.id === parentId)
  return parent?.name || '-'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminCategoryList()
    categoryList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDialog = (row = null) => {
  if (row) {
    Object.assign(form, { ...row })
  } else {
    Object.assign(form, { id: null, name: '', parentId: 0, sortOrder: 0, description: '' })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saveLoading.value = true
  try {
    if (form.id) {
      await updateCategory(form)
      ElMessage.success('更新成功')
    } else {
      await addCategory(form)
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
    await ElMessageBox.confirm('确定删除该分类吗？', '提示', { type: 'warning' })
    await deleteCategory(id)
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

.category-manage-page {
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
