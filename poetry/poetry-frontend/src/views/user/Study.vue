<template>
  <div class="study-page">
    <div class="container">
      <h1 class="page-title art-text">学习记录</h1>
      
      <!-- 学习统计 -->
      <div class="study-stats" v-loading="statsLoading">
        <div class="stat-card">
          <div class="stat-icon">
            <SvgIcon name="book" size="32px" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.totalCount || 0 }}</span>
            <span class="stat-label">学习总数</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon learning">
            <SvgIcon name="study" size="32px" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.learningCount || 0 }}</span>
            <span class="stat-label">学习中</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon mastered">
            <SvgIcon name="like" size="32px" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.masteredCount || 0 }}</span>
            <span class="stat-label">已掌握</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon today">
            <SvgIcon name="calendar" size="32px" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ statistics.todayCount || 0 }}</span>
            <span class="stat-label">今日学习</span>
          </div>
        </div>
      </div>
      
      <!-- 筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="filters.studyStatus" @change="handleFilterChange">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button :value="0">未学习</el-radio-button>
          <el-radio-button :value="1">学习中</el-radio-button>
          <el-radio-button :value="2">已掌握</el-radio-button>
        </el-radio-group>
      </div>
      
      <!-- 学习列表 -->
      <div class="study-list" v-loading="loading">
        <div 
          v-for="item in studyList" 
          :key="item.id" 
          class="study-item hover-card"
        >
          <div class="item-content" @click="router.push(`/poetry/${item.poetryId}`)">
            <h3 class="item-title art-text">{{ item.poetryTitle }}</h3>
            <p class="item-author">{{ item.dynastyName }} · {{ item.authorName }}</p>
          </div>
          <div class="item-meta">
            <span class="study-count">
              <SvgIcon name="refresh" size="14px" />
              学习 {{ item.studyCount || 0 }} 次
            </span>
            <span class="last-time" v-if="item.lastStudyTime">
              <SvgIcon name="calendar" size="14px" />
              {{ formatTime(item.lastStudyTime) }}
            </span>
          </div>
          <div class="item-actions">
            <el-select v-model="item.studyStatus" size="small" @change="handleStatusChange(item)">
              <el-option :value="0" label="未学习" />
              <el-option :value="1" label="学习中" />
              <el-option :value="2" label="已掌握" />
            </el-select>
            <el-button type="primary" size="small" @click="handleStudy(item)">
              <SvgIcon name="study" size="14px" />
              <span>继续学习</span>
            </el-button>
          </div>
        </div>
        
        <div v-if="!loading && studyList.length === 0" class="empty-state">
          <SvgIcon name="study" size="64px" class="empty-icon" />
          <p>暂无学习记录</p>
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
          @change="loadStudyList"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getStudyList, getStudyStatistics, updateStudyStatus, recordStudy } from '@/api/study'
import { ElMessage } from 'element-plus'
import { timeAgo } from '@/utils/format'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()

const loading = ref(false)
const statsLoading = ref(false)
const studyList = ref([])
const statistics = ref({})
const total = ref(0)

const filters = reactive({
  studyStatus: null
})

const pagination = reactive({
  page: 1,
  size: 10
})

const formatTime = (time) => timeAgo(time)

const loadStatistics = async () => {
  statsLoading.value = true
  try {
    const res = await getStudyStatistics()
    statistics.value = res.data || {}
  } catch (e) {
    console.error(e)
  } finally {
    statsLoading.value = false
  }
}

const loadStudyList = async () => {
  loading.value = true
  try {
    const res = await getStudyList({
      page: pagination.page,
      size: pagination.size,
      studyStatus: filters.studyStatus
    })
    studyList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  pagination.page = 1
  loadStudyList()
}

const handleStatusChange = async (item) => {
  try {
    await updateStudyStatus(item.poetryId, item.studyStatus)
    ElMessage.success('状态更新成功')
    loadStatistics()
  } catch (e) {
    console.error(e)
  }
}

const handleStudy = async (item) => {
  try {
    await recordStudy({ poetryId: item.poetryId })
    router.push(`/poetry/${item.poetryId}`)
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadStatistics()
  loadStudyList()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.study-page {
  padding: 20px 0 40px;
}

.study-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 25px;
  
  .stat-icon {
    width: 60px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba($primary-color, 0.1);
    color: $primary-color;
    border-radius: 50%;
    
    &.learning {
      background: rgba($warning-color, 0.1);
      color: $warning-color;
    }
    
    &.mastered {
      background: rgba($success-color, 0.1);
      color: $success-color;
    }
    
    &.today {
      background: rgba($info-color, 0.1);
      color: $info-color;
    }
  }
  
  .stat-info {
    .stat-value {
      display: block;
      font-size: 28px;
      font-weight: bold;
      color: $text-dark;
    }
    
    .stat-label {
      font-size: 14px;
      color: $text-light;
    }
  }
}

.filter-bar {
  margin-bottom: 20px;
  
  :deep(.el-radio-group) {
    .el-radio-button__inner {
      background: transparent;
      border-color: $border-color;
      color: $text-color;
    }
    
    .el-radio-button__original-radio:checked + .el-radio-button__inner {
      background-color: $primary-color;
      border-color: $primary-color;
      color: #fff;
      box-shadow: -1px 0 0 0 $primary-color;
    }
    
    .el-radio-button:first-child .el-radio-button__inner {
      border-left-color: $border-color;
    }
    
    .el-radio-button__original-radio:checked + .el-radio-button__inner:hover {
      color: #fff;
    }
  }
}

.study-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  min-height: 300px;
}

.study-item {
  display: flex;
  align-items: center;
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius;
  padding: 20px;
  
  .item-content {
    flex: 1;
    cursor: pointer;
    
    .item-title {
      font-size: 18px;
      color: $text-dark;
      margin-bottom: 5px;
    }
    
    .item-author {
      font-size: 13px;
      color: $text-light;
    }
  }
  
  .item-meta {
    display: flex;
    flex-direction: column;
    gap: 5px;
    margin: 0 30px;
    font-size: 13px;
    color: $text-light;
    
    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
  
  .item-actions {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .el-select {
      width: 100px;
    }
    
    .el-button {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }
}

@media (max-width: 1200px) {
  .study-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .study-stats {
    grid-template-columns: 1fr;
  }
  
  .study-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
    
    .item-meta {
      margin: 0;
      flex-direction: row;
      gap: 20px;
    }
  }
}
</style>
