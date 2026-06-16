<template>
  <div class="category-list-page">
    <div class="container">
      <h1 class="page-title art-text">分类浏览</h1>
      
      <div class="category-grid" v-loading="loading">
        <div 
          v-for="item in categoryTree" 
          :key="item.id" 
          class="category-group"
        >
          <div class="category-parent hover-card" @click="viewCategory(item.id)">
            <SvgIcon name="category" size="32px" />
            <h2 class="category-name art-text">{{ item.name }}</h2>
            <p class="category-desc" v-if="item.description">{{ item.description }}</p>
          </div>
          
          <div class="category-children" v-if="item.children?.length">
            <div 
              v-for="child in item.children" 
              :key="child.id" 
              class="category-child hover-card"
              @click="viewCategory(child.id)"
            >
              <span class="child-name">{{ child.name }}</span>
              <span class="child-desc" v-if="child.description">{{ child.description }}</span>
            </div>
          </div>
        </div>
        
        <div v-if="!loading && categoryTree.length === 0" class="empty-state" style="grid-column: 1/-1;">
          <SvgIcon name="category" size="64px" class="empty-icon" />
          <p>暂无分类数据</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCategoryTree } from '@/api/category'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()

const loading = ref(false)
const categoryTree = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const viewCategory = (categoryId) => {
  router.push({ path: '/poetry', query: { categoryId } })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.category-list-page {
  padding: 20px 0 40px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  min-height: 300px;
}

.category-group {
  .category-parent {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius-lg;
    padding: 30px;
    text-align: center;
    cursor: pointer;
    margin-bottom: 15px;
    
    .category-name {
      font-size: 24px;
      color: $text-dark;
      margin: 15px 0 10px;
    }
    
    .category-desc {
      font-size: 14px;
      color: $text-light;
    }
  }
  
  .category-children {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    
    .category-child {
      background: $bg-light;
      border: 1px solid $border-color;
      border-radius: $border-radius;
      padding: 15px;
      cursor: pointer;
      
      .child-name {
        display: block;
        font-size: 16px;
        color: $text-dark;
        margin-bottom: 5px;
      }
      
      .child-desc {
        font-size: 12px;
        color: $text-light;
      }
    }
  }
}

@media (max-width: 768px) {
  .category-grid {
    grid-template-columns: 1fr;
  }
}
</style>
