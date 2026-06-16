<template>
  <svg xmlns="http://www.w3.org/2000/svg" style="display: none;">
    <!-- 书籍图标 -->
    <symbol id="icon-book" viewBox="0 0 24 24">
      <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 诗词图标 -->
    <symbol id="icon-poetry" viewBox="0 0 24 24">
      <path d="M12 2L2 7l10 5 10-5-10-5z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M2 17l10 5 10-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M2 12l10 5 10-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 诗人图标 -->
    <symbol id="icon-author" viewBox="0 0 24 24">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 朝代图标 -->
    <symbol id="icon-dynasty" viewBox="0 0 24 24">
      <path d="M3 21h18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M5 21V7l7-4 7 4v14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M9 21v-6h6v6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 分类图标 -->
    <symbol id="icon-category" viewBox="0 0 24 24">
      <rect x="3" y="3" width="7" height="7" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="14" y="3" width="7" height="7" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="3" y="14" width="7" height="7" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="14" y="14" width="7" height="7" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 收藏图标 -->
    <symbol id="icon-collect" viewBox="0 0 24 24">
      <path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 已收藏图标 -->
    <symbol id="icon-collected" viewBox="0 0 24 24">
      <path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z" fill="currentColor"/>
    </symbol>
    
    <!-- 点赞图标 -->
    <symbol id="icon-like" viewBox="0 0 24 24">
      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 已点赞图标 -->
    <symbol id="icon-liked" viewBox="0 0 24 24">
      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" fill="currentColor"/>
    </symbol>
    
    <!-- 学习图标 -->
    <symbol id="icon-study" viewBox="0 0 24 24">
      <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 评论图标 -->
    <symbol id="icon-comment" viewBox="0 0 24 24">
      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 搜索图标 -->
    <symbol id="icon-search" viewBox="0 0 24 24">
      <circle cx="11" cy="11" r="8" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M21 21l-4.35-4.35" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
    </symbol>
    
    <!-- 用户图标 -->
    <symbol id="icon-user" viewBox="0 0 24 24">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 设置图标 -->
    <symbol id="icon-setting" viewBox="0 0 24 24">
      <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 首页图标 -->
    <symbol id="icon-home" viewBox="0 0 24 24">
      <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <polyline points="9,22 9,12 15,12 15,22" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 退出图标 -->
    <symbol id="icon-logout" viewBox="0 0 24 24">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <polyline points="16,17 21,12 16,7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <line x1="21" y1="12" x2="9" y2="12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
    </symbol>
    
    <!-- 浏览图标 -->
    <symbol id="icon-view" viewBox="0 0 24 24">
      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 标签图标 -->
    <symbol id="icon-tag" viewBox="0 0 24 24">
      <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <line x1="7" y1="7" x2="7.01" y2="7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
    </symbol>
    
    <!-- 仪表盘图标 -->
    <symbol id="icon-dashboard" viewBox="0 0 24 24">
      <rect x="3" y="3" width="7" height="9" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="14" y="3" width="7" height="5" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="14" y="12" width="7" height="9" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
      <rect x="3" y="16" width="7" height="5" rx="1" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 编辑图标 -->
    <symbol id="icon-edit" viewBox="0 0 24 24">
      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 删除图标 -->
    <symbol id="icon-delete" viewBox="0 0 24 24">
      <polyline points="3,6 5,6 21,6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 添加图标 -->
    <symbol id="icon-add" viewBox="0 0 24 24">
      <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2" fill="none"/>
      <line x1="12" y1="8" x2="12" y2="16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <line x1="8" y1="12" x2="16" y2="12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
    </symbol>
    
    <!-- 锁图标 -->
    <symbol id="icon-lock" viewBox="0 0 24 24">
      <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M7 11V7a5 5 0 0 1 10 0v4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 邮箱图标 -->
    <symbol id="icon-email" viewBox="0 0 24 24">
      <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <polyline points="22,6 12,13 2,6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 手机图标 -->
    <symbol id="icon-phone" viewBox="0 0 24 24">
      <rect x="5" y="2" width="14" height="20" rx="2" ry="2" stroke="currentColor" stroke-width="2" fill="none"/>
      <line x1="12" y1="18" x2="12.01" y2="18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
    </symbol>
    
    <!-- 日历图标 -->
    <symbol id="icon-calendar" viewBox="0 0 24 24">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" stroke="currentColor" stroke-width="2" fill="none"/>
      <line x1="16" y1="2" x2="16" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <line x1="8" y1="2" x2="8" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <line x1="3" y1="10" x2="21" y2="10" stroke="currentColor" stroke-width="2"/>
    </symbol>
    
    <!-- 火焰图标(热门) -->
    <symbol id="icon-fire" viewBox="0 0 24 24">
      <path d="M12 2c0 4-4 6-4 10a4 4 0 0 0 8 0c0-4-4-6-4-10z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M12 22c-4 0-6-3-6-6 0-2 2-4 2-6 0 2 2 3 4 3s4-1 4-3c0 2 2 4 2 6 0 3-2 6-6 6z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 刷新图标 -->
    <symbol id="icon-refresh" viewBox="0 0 24 24">
      <polyline points="23,4 23,10 17,10" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <polyline points="1,20 1,14 7,14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 文件夹图标 -->
    <symbol id="icon-folder" viewBox="0 0 24 24">
      <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 统计图标 -->
    <symbol id="icon-chart" viewBox="0 0 24 24">
      <line x1="18" y1="20" x2="18" y2="10" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <line x1="12" y1="20" x2="12" y2="4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <line x1="6" y1="20" x2="6" y2="14" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
    </symbol>
    
    <!-- 装饰性图标 - 梅花 -->
    <symbol id="icon-plum" viewBox="0 0 100 100">
      <circle cx="50" cy="25" r="12" fill="currentColor" opacity="0.8"/>
      <circle cx="30" cy="40" r="12" fill="currentColor" opacity="0.8"/>
      <circle cx="70" cy="40" r="12" fill="currentColor" opacity="0.8"/>
      <circle cx="35" cy="62" r="12" fill="currentColor" opacity="0.8"/>
      <circle cx="65" cy="62" r="12" fill="currentColor" opacity="0.8"/>
      <circle cx="50" cy="45" r="8" fill="currentColor"/>
      <path d="M50 55 Q50 80 50 95" stroke="currentColor" stroke-width="3" fill="none"/>
      <path d="M50 70 Q35 65 25 75" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 装饰性图标 - 竹子 -->
    <symbol id="icon-bamboo" viewBox="0 0 100 100">
      <path d="M30 95 L30 5" stroke="currentColor" stroke-width="4" fill="none"/>
      <path d="M30 20 L30 25" stroke="currentColor" stroke-width="6"/>
      <path d="M30 45 L30 50" stroke="currentColor" stroke-width="6"/>
      <path d="M30 70 L30 75" stroke="currentColor" stroke-width="6"/>
      <path d="M30 25 Q45 15 55 20" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M55 20 L65 10" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M30 50 Q50 40 60 45" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M60 45 L75 35" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M30 75 Q45 70 55 72" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 装饰性图标 - 云纹 -->
    <symbol id="icon-cloud-pattern" viewBox="0 0 100 100">
      <path d="M20 60 Q10 60 10 50 Q10 40 20 40 Q20 30 30 30 Q40 30 45 40 Q50 30 60 30 Q70 30 75 40 Q85 35 90 45 Q95 55 85 60 Q90 70 80 75 Q70 80 60 75 Q50 85 40 75 Q30 80 20 75 Q10 70 20 60" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 装饰性图标 - 山水 -->
    <symbol id="icon-mountain" viewBox="0 0 100 100">
      <path d="M5 80 L30 40 L45 55 L60 30 L80 60 L95 80" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M10 80 Q25 75 40 80 Q55 85 70 80 Q85 75 95 80" stroke="currentColor" stroke-width="2" fill="none"/>
      <circle cx="80" cy="25" r="10" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 装饰性图标 - 兰花 -->
    <symbol id="icon-orchid" viewBox="0 0 100 100">
      <path d="M50 90 Q50 60 45 40" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M45 40 Q30 20 20 25" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M45 40 Q40 15 50 10" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M45 40 Q55 20 70 25" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M50 70 Q65 60 80 65" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M50 80 Q30 75 15 80" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 装饰性图标 - 印章 -->
    <symbol id="icon-seal" viewBox="0 0 100 100">
      <rect x="15" y="15" width="70" height="70" stroke="currentColor" stroke-width="4" fill="none"/>
      <rect x="22" y="22" width="56" height="56" stroke="currentColor" stroke-width="2" fill="none"/>
      <text x="50" y="62" font-size="28" fill="currentColor" text-anchor="middle" font-family="serif">诗</text>
    </symbol>
    
    <!-- 装饰性图标 - 毛笔 -->
    <symbol id="icon-brush" viewBox="0 0 100 100">
      <path d="M70 10 L85 25 L35 75 L20 90 L25 75 L75 25 Z" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M20 90 Q15 85 25 75" stroke="currentColor" stroke-width="2" fill="none"/>
      <line x1="35" y1="35" x2="65" y2="65" stroke="currentColor" stroke-width="1" opacity="0.5"/>
    </symbol>
    
    <!-- 装饰性图标 - 卷轴 -->
    <symbol id="icon-scroll" viewBox="0 0 100 100">
      <rect x="20" y="20" width="60" height="60" stroke="currentColor" stroke-width="2" fill="none"/>
      <ellipse cx="20" cy="50" rx="5" ry="30" stroke="currentColor" stroke-width="2" fill="none"/>
      <ellipse cx="80" cy="50" rx="5" ry="30" stroke="currentColor" stroke-width="2" fill="none"/>
      <line x1="30" y1="35" x2="70" y2="35" stroke="currentColor" stroke-width="1.5"/>
      <line x1="30" y1="50" x2="70" y2="50" stroke="currentColor" stroke-width="1.5"/>
      <line x1="30" y1="65" x2="70" y2="65" stroke="currentColor" stroke-width="1.5"/>
    </symbol>
    
    <!-- 月亮图标 -->
    <symbol id="icon-moon" viewBox="0 0 24 24">
      <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 书本打开图标 -->
    <symbol id="icon-book-open" viewBox="0 0 24 24">
      <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 音乐/词牌图标 -->
    <symbol id="icon-music" viewBox="0 0 24 24">
      <path d="M9 18V5l12-2v13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
      <circle cx="6" cy="18" r="3" stroke="currentColor" stroke-width="2" fill="none"/>
      <circle cx="18" cy="16" r="3" stroke="currentColor" stroke-width="2" fill="none"/>
    </symbol>
    
    <!-- 星星/推荐图标 -->
    <symbol id="icon-star" viewBox="0 0 24 24">
      <polygon points="12,2 15.09,8.26 22,9.27 17,14.14 18.18,21.02 12,17.77 5.82,21.02 7,14.14 2,9.27 8.91,8.26" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- 灯泡/提示图标 -->
    <symbol id="icon-bulb" viewBox="0 0 24 24">
      <path d="M9 18h6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <path d="M10 22h4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <path d="M12 2a7 7 0 0 0-4 12.7V16a1 1 0 0 0 1 1h6a1 1 0 0 0 1-1v-1.3A7 7 0 0 0 12 2z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
    
    <!-- AI助手图标 -->
    <symbol id="icon-ai" viewBox="0 0 24 24">
      <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2" fill="none"/>
      <path d="M8 14s1.5 2 4 2 4-2 4-2" stroke="currentColor" stroke-width="2" stroke-linecap="round" fill="none"/>
      <circle cx="9" cy="9" r="1.5" fill="currentColor"/>
      <circle cx="15" cy="9" r="1.5" fill="currentColor"/>
      <path d="M12 2v2M12 20v2M2 12h2M20 12h2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
    </symbol>
    
    <!-- 发送图标 -->
    <symbol id="icon-send" viewBox="0 0 24 24">
      <line x1="22" y1="2" x2="11" y2="13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      <polygon points="22,2 15,22 11,13 2,9 22,2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    </symbol>
  </svg>
</template>
