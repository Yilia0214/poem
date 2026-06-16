<template>
  <footer class="footer">
    <div class="footer-container">
      <div class="footer-content">
        <div class="footer-brand">
          <span class="brand-name art-text">古诗词学习网</span>
          <p class="brand-desc">传承中华文化，品味诗词之美</p>
        </div>
        <div class="footer-links">
          <div class="link-group">
            <h4>快速导航</h4>
            <router-link to="/poetry">诗词鉴赏</router-link>
            <router-link to="/author">诗人介绍</router-link>
            <router-link to="/dynasty">朝代浏览</router-link>
          </div>
          <div class="link-group">
            <h4>个人中心</h4>
            <router-link to="/user/collection">我的收藏</router-link>
            <router-link to="/user/study">学习记录</router-link>
            <router-link to="/user/profile">个人设置</router-link>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>古诗词学习交流平台 - 让诗词走进生活</p>
      </div>
    </div>
  </footer>
</template>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.footer {
  background: $text-dark;
  color: $bg-color;
  padding: 40px 0 20px;
  margin-top: auto;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-content {
  display: flex;
  justify-content: space-between;
  padding-bottom: 30px;
  border-bottom: 1px solid rgba(242, 232, 198, 0.2);
}

.footer-brand {
  .brand-name {
    font-size: 24px;
    color: $bg-color;
  }
  
  .brand-desc {
    margin-top: 10px;
    color: rgba(242, 232, 198, 0.7);
    font-size: 14px;
  }
}

.footer-links {
  display: flex;
  gap: 60px;
  
  .link-group {
    h4 {
      font-size: 16px;
      margin-bottom: 15px;
      color: $bg-color;
    }
    
    a {
      display: block;
      color: rgba(242, 232, 198, 0.7);
      font-size: 14px;
      margin-bottom: 10px;
      transition: color 0.3s;
      
      &:hover {
        color: $bg-color;
      }
    }
  }
}

.footer-bottom {
  padding-top: 20px;
  text-align: center;
  
  p {
    font-size: 13px;
    color: rgba(242, 232, 198, 0.5);
  }
}
</style>
