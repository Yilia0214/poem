<template>
  <div class="dynasty-manage-page">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog()">
        <SvgIcon name="add" size="16px" />
        <span>添加朝代</span>
      </el-button>
    </div>
    
    <el-table :data="dynastyList" v-loading="loading" border stripe>
      <el-table-column prop="name" label="朝代名称" width="120" />
      <el-table-column prop="startYear" label="起始年份" width="100" />
      <el-table-column prop="endYear" label="结束年份" width="100" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="description" label="简介" min-width="300" />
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
    
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑朝代' : '添加朝代'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="朝代名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入朝代名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="起始年份" prop="startYear">
              <el-input-number v-model="form.startYear" :min="-3000" :max="2000" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束年份" prop="endYear">
              <el-input-number v-model="form.endYear" :min="-3000" :max="2000" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入朝代简介" />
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
import { getAdminDynastyList, addDynasty, updateDynasty, deleteDynasty } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const loading = ref(false)
const dynastyList = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const saveLoading = ref(false)

const form = reactive({
  id: null,
  name: '',
  startYear: null,
  endYear: null,
  sortOrder: 0,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入朝代名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminDynastyList()
    dynastyList.value = res.data || []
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
    Object.assign(form, { id: null, name: '', startYear: null, endYear: null, sortOrder: 0, description: '' })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  saveLoading.value = true
  try {
    if (form.id) {
      await updateDynasty(form)
      ElMessage.success('更新成功')
    } else {
      await addDynasty(form)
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
    await ElMessageBox.confirm('确定删除该朝代吗？', '提示', { type: 'warning' })
    await deleteDynasty(id)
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

.dynasty-manage-page {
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
