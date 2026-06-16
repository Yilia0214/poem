<template>
  <div class="dynasty-list-page">
    <div class="container">
      <h1 class="page-title art-text">朝代浏览</h1>
      
      <div class="dynasty-timeline" v-loading="loading">
        <div 
          v-for="(item, index) in dynastyList" 
          :key="item.id" 
          class="dynasty-item"
          :class="{ 'item-right': index % 2 === 1 }"
        >
          <div class="timeline-dot"></div>
          <div class="dynasty-card hover-card" @click="handleClick(item)">
            <div class="dynasty-header">
              <h2 class="dynasty-name art-text">{{ item.name }}</h2>
              <span class="dynasty-years">{{ item.startYear }}年 - {{ item.endYear }}年</span>
            </div>
            <p class="dynasty-desc" v-if="item.description">{{ item.description }}</p>
            <div class="dynasty-actions">
              <button class="action-btn action-btn-primary" @click.stop="viewPoetry(item.id)">
                <SvgIcon name="poetry" size="14px" />
                <span>查看诗词</span>
              </button>
              <button class="action-btn action-btn-outline" @click.stop="viewAuthors(item.id)">
                <SvgIcon name="author" size="14px" />
                <span>查看诗人</span>
              </button>
            </div>
          </div>
        </div>
        
        <div v-if="!loading && dynastyList.length === 0" class="empty-state">
          <SvgIcon name="dynasty" size="64px" class="empty-icon" />
          <p>暂无朝代数据</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDynastyList } from '@/api/dynasty'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()

const loading = ref(false)
const dynastyList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDynastyList()
    dynastyList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleClick = (item) => {
  viewPoetry(item.id)
}

const viewPoetry = (dynastyId) => {
  router.push({ path: '/poetry', query: { dynastyId } })
}

const viewAuthors = (dynastyId) => {
  router.push({ path: '/author', query: { dynastyId } })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.dynasty-list-page {
  padding: 20px 0 40px;
}

.dynasty-timeline {
  position: relative;
  padding: 20px 0;
  min-height: 300px;
  
  &::before {
    content: '';
    position: absolute;
    left: 50%;
    top: 0;
    bottom: 0;
    width: 4px;
    background: linear-gradient(to bottom, $primary-color, $text-dark);
    transform: translateX(-50%);
    border-radius: 2px;
  }
}

.dynasty-item {
  position: relative;
  width: 50%;
  padding-right: 50px;
  padding-bottom: 30px;
  
  &.item-right {
    margin-left: 50%;
    padding-right: 0;
    padding-left: 50px;
    
    .timeline-dot {
      left: -8px;
      right: auto;
    }
  }
  
  .timeline-dot {
    position: absolute;
    right: -8px;
    top: 30px;
    width: 16px;
    height: 16px;
    background: $primary-color;
    border: 3px solid $bg-light;
    border-radius: 50%;
    box-shadow: 0 0 0 4px rgba($primary-color, 0.2);
    z-index: 1;
  }
}

.dynasty-card {
  background: $bg-light;
  border: 1px solid $border-color;
  border-radius: $border-radius-lg;
  padding: 25px;
  cursor: pointer;
  
  .dynasty-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .dynasty-name {
      font-size: 24px;
      color: $text-dark;
    }
    
    .dynasty-years {
      font-size: 14px;
      color: $text-light;
      background: $bg-color;
      padding: 4px 12px;
      border-radius: 4px;
    }
  }
  
  .dynasty-desc {
    color: $text-color;
    line-height: 1.8;
    margin-bottom: 20px;
  }
  
  .dynasty-actions {
    display: flex;
    gap: 10px;
    
    .action-btn {
      display: inline-flex;
      align-items: center;
      gap: 5px;
      padding: 8px 16px;
      border-radius: 6px;
      font-size: 13px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &.action-btn-primary {
        background: $primary-color;
        color: $bg-light;
        border: none;
        
        &:hover {
          background: $text-dark;
          transform: translateY(-1px);
        }
      }
      
      &.action-btn-outline {
        background: transparent;
        color: $primary-color;
        border: 1px solid $border-color;
        
        &:hover {
          border-color: $primary-color;
          background: rgba($primary-color, 0.05);
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .dynasty-timeline::before {
    left: 20px;
  }
  
  .dynasty-item {
    width: 100%;
    padding-left: 50px;
    padding-right: 0;
    
    &.item-right {
      margin-left: 0;
      padding-left: 50px;
      
      .timeline-dot {
        left: 12px;
      }
    }
    
    .timeline-dot {
      left: 12px;
      right: auto;
    }
  }
}
</style>
