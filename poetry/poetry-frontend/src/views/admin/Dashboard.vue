<template>
  <div class="dashboard-page">
    <!-- 统计卡片 -->
    <div class="stat-cards" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon user">
          <SvgIcon name="user" size="32px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.userCount || 0 }}</span>
          <span class="stat-label">用户总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon poetry">
          <SvgIcon name="poetry" size="32px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.poetryCount || 0 }}</span>
          <span class="stat-label">诗词总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon author">
          <SvgIcon name="author" size="32px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.authorCount || 0 }}</span>
          <span class="stat-label">诗人总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon comment">
          <SvgIcon name="comment" size="32px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.commentCount || 0 }}</span>
          <span class="stat-label">评论总数</span>
        </div>
      </div>
    </div>
    
    <!-- 更多统计 -->
    <div class="stat-row">
      <div class="stat-card small">
        <div class="stat-icon collect">
          <SvgIcon name="collect" size="24px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.collectionCount || 0 }}</span>
          <span class="stat-label">收藏总数</span>
        </div>
      </div>
      <div class="stat-card small">
        <div class="stat-icon like">
          <SvgIcon name="like" size="24px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.likeCount || 0 }}</span>
          <span class="stat-label">点赞总数</span>
        </div>
      </div>
      <div class="stat-card small">
        <div class="stat-icon dynasty">
          <SvgIcon name="dynasty" size="24px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.dynastyCount || 0 }}</span>
          <span class="stat-label">朝代数量</span>
        </div>
      </div>
      <div class="stat-card small">
        <div class="stat-icon category">
          <SvgIcon name="category" size="24px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.categoryCount || 0 }}</span>
          <span class="stat-label">分类数量</span>
        </div>
      </div>
      <div class="stat-card small">
        <div class="stat-icon tag">
          <SvgIcon name="tag" size="24px" />
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ statistics.tagCount || 0 }}</span>
          <span class="stat-label">标签数量</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <div class="chart-container">
        <h3 class="chart-title">
          <SvgIcon name="chart" size="20px" />
          <span>各朝代诗词数量统计</span>
        </h3>
        <div ref="barChartRef" class="chart-box"></div>
      </div>
      <div class="chart-container">
        <h3 class="chart-title">
          <SvgIcon name="chart" size="20px" />
          <span>诗词分类占比</span>
        </h3>
        <div ref="pieChartRef" class="chart-box"></div>
      </div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h3 class="section-title">
        <SvgIcon name="setting" size="20px" />
        <span>快捷操作</span>
      </h3>
      <div class="action-grid">
        <div class="action-item" @click="router.push('/admin/poetry')">
          <SvgIcon name="add" size="24px" />
          <span>添加诗词</span>
        </div>
        <div class="action-item" @click="router.push('/admin/author')">
          <SvgIcon name="add" size="24px" />
          <span>添加诗人</span>
        </div>
        <div class="action-item" @click="router.push('/admin/user')">
          <SvgIcon name="user" size="24px" />
          <span>用户管理</span>
        </div>
        <div class="action-item" @click="router.push('/admin/comment')">
          <SvgIcon name="comment" size="24px" />
          <span>评论审核</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { getStatistics } from '@/api/admin'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import * as echarts from 'echarts'

const router = useRouter()

const loading = ref(false)
const statistics = ref({})
const barChartRef = ref(null)
const pieChartRef = ref(null)

let barChart = null
let pieChart = null

const loadStatistics = async () => {
  loading.value = true
  try {
    const res = await getStatistics()
    statistics.value = res.data || {}
    
    await nextTick()
    initCharts()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const initCharts = () => {
  initBarChart()
  initPieChart()
}

const initBarChart = () => {
  if (!barChartRef.value) return
  
  barChart = echarts.init(barChartRef.value)
  
  const dynastyStats = statistics.value.dynastyPoetryStats || []
  const xAxisData = dynastyStats.map(item => item.name)
  const seriesData = dynastyStats.map(item => item.count)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: '{b}: {c}首'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: xAxisData,
      axisLabel: { interval: 0, rotate: 30, color: '#666' },
      axisLine: { lineStyle: { color: '#ddd' } }
    },
    yAxis: {
      type: 'value',
      name: '诗词数量',
      axisLabel: { color: '#666' },
      axisLine: { lineStyle: { color: '#ddd' } },
      splitLine: { lineStyle: { color: '#eee' } }
    },
    series: [{
      name: '诗词数量',
      type: 'bar',
      data: seriesData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#8B7355' },
          { offset: 1, color: '#D4C4A8' }
        ]),
        borderRadius: [4, 4, 0, 0]
      },
      emphasis: {
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#6B5344' },
            { offset: 1, color: '#B4A488' }
          ])
        }
      },
      barWidth: '60%'
    }]
  }
  
  barChart.setOption(option)
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  
  pieChart = echarts.init(pieChartRef.value)
  
  const categoryStats = statistics.value.categoryPoetryStats || []
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}首 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#666' }
    },
    series: [{
      name: '诗词分类',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['40%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false, position: 'center' },
      emphasis: {
        label: {
          show: true,
          fontSize: 18,
          fontWeight: 'bold',
          formatter: '{b}\n{c}首'
        }
      },
      labelLine: { show: false },
      data: categoryStats,
      color: ['#8B7355', '#D4C4A8', '#A89070', '#C4B498', '#6B5344', '#E4D4B8']
    }]
  }
  
  pieChart.setOption(option)
}

const handleResize = () => {
  barChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  barChart?.dispose()
  pieChart?.dispose()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.dashboard-page {
  background: $bg-color;
  padding: 20px;
  border-radius: $border-radius-lg;
  min-height: calc(100vh - 120px);
  
  .stat-cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 20px;
  }
  
  .stat-row {
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    gap: 15px;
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
    
    &.small {
      padding: 20px;
      gap: 15px;
      
      .stat-icon {
        width: 50px;
        height: 50px;
      }
      
      .stat-value {
        font-size: 22px;
      }
    }
    
    .stat-icon {
      width: 70px;
      height: 70px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      
      &.user { background: rgba(#409EFF, 0.1); color: #409EFF; }
      &.poetry { background: rgba($primary-color, 0.1); color: $primary-color; }
      &.author { background: rgba($success-color, 0.1); color: $success-color; }
      &.comment { background: rgba($warning-color, 0.1); color: $warning-color; }
      &.collect { background: rgba(#E6A23C, 0.1); color: #E6A23C; }
      &.like { background: rgba(#F56C6C, 0.1); color: #F56C6C; }
      &.dynasty { background: rgba(#909399, 0.1); color: #909399; }
      &.category { background: rgba(#67C23A, 0.1); color: #67C23A; }
      &.tag { background: rgba(#409EFF, 0.1); color: #409EFF; }
    }
    
    .stat-info {
      .stat-value {
        display: block;
        font-size: 32px;
        font-weight: bold;
        color: $text-dark;
      }
      
      .stat-label {
        font-size: 14px;
        color: $text-light;
      }
    }
  }
  
  .charts-section {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 30px;
    
    .chart-container {
      background: $bg-light;
      border: 1px solid $border-color;
      border-radius: $border-radius-lg;
      padding: 20px;
      
      .chart-title {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 16px;
        color: $text-dark;
        margin-bottom: 15px;
        padding-bottom: 15px;
        border-bottom: 1px solid $border-color;
      }
      
      .chart-box {
        height: 300px;
      }
    }
  }
  
  .quick-actions {
    background: $bg-light;
    border: 1px solid $border-color;
    border-radius: $border-radius-lg;
    padding: 25px;
    
    .section-title {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 18px;
      color: $text-dark;
      margin-bottom: 20px;
    }
    
    .action-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 15px;
    }
    
    .action-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10px;
      padding: 25px;
      background: $bg-color;
      border: 1px solid $border-color;
      border-radius: $border-radius;
      cursor: pointer;
      transition: all 0.3s;
      color: $text-color;
      
      &:hover {
        background: $primary-color;
        color: $bg-light;
        border-color: $primary-color;
      }
    }
  }
}

@media (max-width: 1200px) {
  .dashboard-page {
    .stat-cards { grid-template-columns: repeat(2, 1fr); }
    .stat-row { grid-template-columns: repeat(3, 1fr); }
    .charts-section { grid-template-columns: 1fr; }
  }
}
</style>
