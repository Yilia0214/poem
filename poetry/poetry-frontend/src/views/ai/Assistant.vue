<template>
  <div class="ai-assistant">
    <div class="assistant-header">
      <div class="header-info">
        <div class="avatar">
          <SvgIcon name="ai" size="32px" />
        </div>
        <div class="info">
          <h2 class="title art-text">诗韵 · AI学习助手</h2>
          <p class="desc">博古通今，与您共赏诗词之美</p>
        </div>
      </div>
      <div class="header-tips">
        <SvgIcon name="bulb" size="16px" />
        <span class="tip-item">可以问我诗词的含义、背景、赏析等问题</span>
      </div>
    </div>
    
    <div class="chat-container" ref="chatContainer">
      <div class="welcome-message" v-if="messages.length === 0">
        <div class="welcome-icon">
          <SvgIcon name="scroll" size="48px" />
        </div>
        <h3 class="art-text">欢迎来到诗词学习助手</h3>
        <p>我是诗韵，您的古诗词学习伙伴。您可以向我询问：</p>
        <div class="suggestion-list">
          <div class="suggestion-item" @click="sendSuggestion('请帮我赏析李白的《静夜思》')">
            <SvgIcon name="moon" size="20px" class="suggestion-icon" />
            <span>请帮我赏析李白的《静夜思》</span>
          </div>
          <div class="suggestion-item" @click="sendSuggestion('苏轼的生平和代表作有哪些？')">
            <SvgIcon name="book-open" size="20px" class="suggestion-icon" />
            <span>苏轼的生平和代表作有哪些？</span>
          </div>
          <div class="suggestion-item" @click="sendSuggestion('什么是词牌名？常见的词牌有哪些？')">
            <SvgIcon name="music" size="20px" class="suggestion-icon" />
            <span>什么是词牌名？常见的词牌有哪些？</span>
          </div>
          <div class="suggestion-item" @click="sendSuggestion('推荐一些适合初学者的唐诗')">
            <SvgIcon name="star" size="20px" class="suggestion-icon" />
            <span>推荐一些适合初学者的唐诗</span>
          </div>
        </div>
      </div>
      
      <div class="message-list" v-else>
        <div 
          v-for="(msg, index) in messages" 
          :key="index" 
          class="message-item"
          :class="msg.role"
        >
          <div class="message-avatar">
            <template v-if="msg.role === 'user'">
              <el-avatar :size="36" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
            </template>
            <template v-else>
              <div class="ai-avatar">
                <SvgIcon name="ai" size="24px" />
              </div>
            </template>
          </div>
          <div class="message-content">
            <div class="message-text markdown-body" v-html="formatMessage(msg.content, msg.role)"></div>
          </div>
        </div>
        
        <div class="message-item assistant" v-if="isLoading && (!messages.length || !messages[messages.length - 1].content)">
          <div class="message-avatar">
            <div class="ai-avatar">
              <SvgIcon name="ai" size="24px" />
            </div>
          </div>
          <div class="message-content">
            <div class="message-text typing">
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="input-container">
      <div class="input-wrapper">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="1"
          :autosize="{ minRows: 1, maxRows: 4 }"
          placeholder="请输入您想了解的诗词问题..."
          @keydown.enter.exact.prevent="sendMessage"
          :disabled="isLoading"
        />
        <button 
          class="send-btn" 
          @click="sendMessage" 
          :disabled="!inputMessage.trim() || isLoading"
        >
          <SvgIcon name="send" size="20px" v-if="!isLoading" />
          <el-icon v-else class="is-loading"><Loading /></el-icon>
        </button>
      </div>
      <p class="input-tip">按 Enter 发送，Shift + Enter 换行</p>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { chatStream } from '@/api/ai'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import SvgIcon from '@/components/icons/SvgIcon.vue'
import { marked } from 'marked'

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true
})

const userStore = useUserStore()
const chatContainer = ref(null)
const inputMessage = ref('')
const messages = ref([])
const isLoading = ref(false)
let currentController = null

const formatMessage = (text, role) => {
  if (!text) return ''
  // 用户消息只做简单换行处理
  if (role === 'user') {
    return text.replace(/\n/g, '<br>')
  }
  // AI消息使用 marked 渲染 Markdown
  return marked.parse(text)
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

const sendSuggestion = (text) => {
  inputMessage.value = text
  sendMessage()
}

const sendMessage = async () => {
  const message = inputMessage.value.trim()
  if (!message || isLoading.value) return
  
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再使用AI助手')
    return
  }
  
  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: message
  })
  inputMessage.value = ''
  scrollToBottom()
  
  // 添加AI消息占位
  const aiMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: ''
  })
  
  isLoading.value = true
  
  currentController = chatStream(
    message,
    // onMessage
    (text) => {
      messages.value[aiMessageIndex].content += text
      scrollToBottom()
    },
    // onError
    (error) => {
      isLoading.value = false
      ElMessage.error(error.message || '请求失败，请稍后重试')
      // 移除空的AI消息
      if (!messages.value[aiMessageIndex].content) {
        messages.value.splice(aiMessageIndex, 1)
      }
    },
    // onComplete
    () => {
      isLoading.value = false
      scrollToBottom()
    }
  )
}

onUnmounted(() => {
  if (currentController) {
    currentController.abort()
  }
})
</script>


<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.ai-assistant {
  max-width: 900px;
  margin: 0 auto;
  height: calc(100vh - 150px);
  display: flex;
  flex-direction: column;
  background: $bg-light;
  border-radius: $border-radius-lg;
  box-shadow: $box-shadow-lg;
  overflow: hidden;
}

.assistant-header {
  padding: 20px 24px;
  background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
  color: $bg-light;
  
  .header-info {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .avatar {
      width: 56px;
      height: 56px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      :deep(svg) {
        color: $bg-light;
      }
    }
    
    .info {
      .title {
        font-size: 22px;
        margin: 0 0 4px 0;
        letter-spacing: 2px;
      }
      
      .desc {
        font-size: 14px;
        opacity: 0.9;
        margin: 0;
      }
    }
  }
  
  .header-tips {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid rgba(255, 255, 255, 0.2);
    display: flex;
    align-items: center;
    gap: 8px;
    
    :deep(svg) {
      color: $bg-light;
      opacity: 0.9;
    }
    
    .tip-item {
      font-size: 13px;
      opacity: 0.85;
    }
  }
}

.chat-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: $border-color;
    border-radius: 3px;
  }
}

.welcome-message {
  text-align: center;
  padding: 40px 20px;
  
  .welcome-icon {
    margin-bottom: 16px;
    color: $primary-color;
    
    :deep(svg) {
      width: 48px;
      height: 48px;
    }
  }
  
  h3 {
    font-size: 24px;
    color: $primary-color;
    margin: 0 0 12px 0;
  }
  
  p {
    color: $text-light;
    margin: 0 0 24px 0;
  }
  
  .suggestion-list {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    max-width: 600px;
    margin: 0 auto;
    
    .suggestion-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px 18px;
      background: $bg-color;
      border: 1px solid $border-color;
      border-radius: $border-radius;
      cursor: pointer;
      transition: all 0.3s;
      text-align: left;
      
      &:hover {
        background: $bg-dark;
        border-color: $primary-color;
        transform: translateY(-2px);
      }
      
      .suggestion-icon {
        flex-shrink: 0;
        color: $primary-color;
      }
      
      span:last-child {
        color: $text-color;
        font-size: 14px;
        line-height: 1.4;
      }
    }
  }
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
  
  &.user {
    flex-direction: row-reverse;
    
    .message-content {
      background: $primary-color;
      color: $bg-light;
      border-radius: $border-radius $border-radius 4px $border-radius;
    }
  }
  
  &.assistant {
    .message-content {
      background: $bg-color;
      border: 1px solid $border-color;
      border-radius: $border-radius $border-radius $border-radius 4px;
    }
  }
  
  .message-avatar {
    flex-shrink: 0;
    
    .ai-avatar {
      width: 36px;
      height: 36px;
      background: linear-gradient(135deg, $primary-color 0%, $text-dark 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      :deep(svg) {
        color: $bg-light;
      }
    }
  }
  
  .message-content {
    max-width: 70%;
    padding: 12px 16px;
    
    .message-text {
      font-size: 15px;
      line-height: 1.7;
      word-break: break-word;
      
      // Markdown 样式
      &.markdown-body {
        :deep(p) {
          margin: 0 0 10px 0;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
        
        :deep(h1), :deep(h2), :deep(h3), :deep(h4) {
          margin: 16px 0 8px 0;
          font-weight: 600;
          color: $text-dark;
          
          &:first-child {
            margin-top: 0;
          }
        }
        
        :deep(h1) { font-size: 1.4em; }
        :deep(h2) { font-size: 1.25em; }
        :deep(h3) { font-size: 1.1em; }
        
        :deep(ul), :deep(ol) {
          margin: 8px 0;
          padding-left: 20px;
        }
        
        :deep(li) {
          margin: 4px 0;
        }
        
        :deep(blockquote) {
          margin: 10px 0;
          padding: 8px 12px;
          border-left: 3px solid $primary-color;
          background: rgba(92, 64, 51, 0.05);
          color: $text-light;
        }
        
        :deep(code) {
          background: rgba(92, 64, 51, 0.1);
          padding: 2px 6px;
          border-radius: 4px;
          font-family: Consolas, Monaco, monospace;
          font-size: 0.9em;
        }
        
        :deep(pre) {
          background: rgba(92, 64, 51, 0.08);
          padding: 12px;
          border-radius: $border-radius;
          overflow-x: auto;
          margin: 10px 0;
          
          code {
            background: none;
            padding: 0;
          }
        }
        
        :deep(strong) {
          font-weight: 600;
          color: $text-dark;
        }
        
        :deep(em) {
          font-style: italic;
        }
        
        :deep(hr) {
          border: none;
          border-top: 1px solid $border-color;
          margin: 16px 0;
        }
      }
      
      &.typing {
        display: flex;
        gap: 4px;
        padding: 4px 0;
        
        .dot {
          width: 8px;
          height: 8px;
          background: $text-light;
          border-radius: 50%;
          animation: typing 1.4s infinite ease-in-out;
          
          &:nth-child(2) {
            animation-delay: 0.2s;
          }
          
          &:nth-child(3) {
            animation-delay: 0.4s;
          }
        }
      }
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

.input-container {
  padding: 16px 24px 20px;
  background: $bg-color;
  border-top: 1px solid $border-color;
  
  .input-wrapper {
    display: flex;
    gap: 12px;
    align-items: flex-end;
    
    :deep(.el-textarea__inner) {
      border-radius: $border-radius;
      padding: 12px 16px;
      font-size: 15px;
      resize: none;
      
      &:focus {
        border-color: $primary-color;
        box-shadow: 0 0 0 2px rgba(92, 64, 51, 0.1);
      }
    }
    
    .send-btn {
      flex-shrink: 0;
      width: 44px;
      height: 44px;
      background: $primary-color;
      color: $bg-light;
      border: none;
      border-radius: $border-radius;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s;
      
      &:hover:not(:disabled) {
        background: $text-dark;
      }
      
      &:disabled {
        background: $border-color;
        cursor: not-allowed;
      }
      
      .is-loading {
        animation: rotate 1s linear infinite;
      }
    }
  }
  
  .input-tip {
    font-size: 12px;
    color: $text-light;
    margin: 8px 0 0 0;
    text-align: center;
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
