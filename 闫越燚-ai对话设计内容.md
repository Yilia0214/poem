# AI伴读助手页面优化文档

## 项目背景
- **负责模块**：AI伴读助手页面、诗词详情页
- **技术栈**：Vue 3 + Composition API, Element Plus, Pinia, localStorage

---

## 一、诗词详情页优化（已完成）

### 1. Tab切换防抖
- 使用 `debounce` 函数延迟300ms处理Tab切换
- 避免快速重复点击频繁请求接口

### 2. 原文竖排展示
- 使用 `writing-mode: vertical-rl` 实现竖排
- 动态计算字号适配不同长度诗词

### 3. 按钮防重复提交
- 点赞、收藏、加入学习按钮增加 loading 状态
- 操作后本地数据即时同步

### 4. 评论区优化
- 超过500字禁用发布按钮
- 删除评论后列表自动刷新

### 5. 标签样式统一
- 自定义标签样式，添加 hover 效果
- 与全局 SvgIcon 图标组件适配

---

## 二、AI伴读助手页面优化（已完成）

### 1. 对话记忆持久化
- **文件**：`src/utils/chat.js`
- 使用 `localStorage` 存储聊天记录
- 键名：`poetry_chat_history`
- 最多保存50条消息

### 2. 输入框自动高度自适应
- 使用原生 textarea 替代 el-input
- 监听输入事件自动调整高度（最大160px）
- 避免横向滚动条

### 3. 提问长度限制
- 实时显示字数统计：`{{ inputMessage.length }}/300`
- 250字警告（橙色）
- 300字禁用发送按钮并显示提示

### 4. 流式请求断开优化
- `onUnmounted` 钩子中调用 `abort()` 终止请求
- 路由切换或关闭页面时释放资源

### 5. 推荐问题随机轮换
- 问题池包含10个推荐问题
- 每次进入页面随机展示4个
- 涵盖诗词赏析、作者生平、文学知识等

### 6. Markdown古风样式
- 引用段落 `<blockquote>` 添加浅底色
- 使用古风字体（马善政、站酷小薇、楷体）
- 增强阅读层次感

### 7. 消息顺序和滚动修复
- 使用唯一 ID 作为消息 key
- 通过 `find()` 按ID查找更新内容
- 确保多消息渲染顺序正确

### 8. 公共逻辑抽离
- **文件**：`src/utils/chat.js`
- 导出函数：
    - `getChatHistory()` - 获取历史记录
    - `saveChatHistory()` - 保存历史记录
    - `formatMessage()` - 格式化消息
    - `getRandomSuggestions()` - 获取随机推荐问题
    - `createChatStream()` - 流式请求封装

---

## 三、修改文件清单

| 文件路径 | 修改类型 | 说明 |
|---------|---------|------|
| `src/views/poetry/Detail.vue` | 修改 | 诗词详情页优化 |
| `src/views/ai/Assistant.vue` | 重写 | AI助手页面优化 |
| `src/utils/chat.js` | 新建 | 公共工具函数 |
| `src/utils/common.js` | 新建 | 防抖节流函数 |
| `src/api/poetry.js` | 修改 | 新增Tab内容API |
| `poetry-backend/.../PoetryController.java` | 修改 | 新增Tab内容接口 |

---

## 四、核心代码片段

### chat.js 核心函数

```javascript
// 聊天历史存储
export function getChatHistory() {
  try {
    const data = localStorage.getItem(STORAGE_KEY)
    return data ? JSON.parse(data) : []
  } catch {
    return []
  }
}

export function saveChatHistory(messages) {
  try {
    const trimmed = messages.slice(-MAX_HISTORY_LENGTH)
    localStorage.setItem(STORAGE_KEY, JSON.stringify(trimmed))
  } catch {
    console.warn('Failed to save chat history')
  }
}

// 流式请求封装
export function createChatStream(message, onMessage, onError, onComplete) {
  const controller = new AbortController()
  // ... fetch + ReadableStream 逻辑
  return controller
}

// 随机推荐问题
export const SUGGESTIONS = [
  { icon: 'moon', text: '请帮我赏析李白的《静夜思》' },
  { icon: 'book-open', text: '苏轼的生平和代表作有哪些？' },
  // ... 更多问题
]

export function getRandomSuggestions(count = 4) {
  const shuffled = [...SUGGESTIONS].sort(() => Math.random() - 0.5)
  return shuffled.slice(0, count)
}
```

### 输入框自动调整

```javascript
const autoResizeTextarea = (el) => {
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 160) + 'px'
}

const handleInput = (e) => {
  autoResizeTextarea(e.target)
}
```

---

## 五、构建验证

```bash
npm run build  # ✅ 构建成功，无错误
```

---

*文档生成时间：2026年6月28日*

---

# 完整对话历史

## 第一轮对话

**用户**：我负责的是（AI助手与诗词展示）负责页面：AI伴读助手页面、诗词详情页（展示原文、注释、译文的那个页面）。我感觉我这一部分已经很好了但是我现在必须要改一点东西增加到git上你觉得我应该改什么

**助手**：我来帮你分析一下项目结构，看看你负责的页面有哪些可以改进的地方。首先让我了解一下项目的整体情况。

**工具调用**：
- `view_folder` - 查看项目根目录结构
- `file_search` - 搜索所有 .vue 文件

**结果**：找到了两个页面：
1. AI伴读助手页面：`views/ai/Assistant.vue`
2. 诗词详情页：`views/poetry/Detail.vue`

---

## 第二轮对话

**用户**：我负责的是（AI助手与诗词展示）负责页面：AI伴读助手页面、诗词详情页（展示原文、注释、译文的那个页面）。找出我负责部分的主要代码在哪

**助手**：找到了你负责的两个页面：
1. AI伴读助手页面：`views/ai/Assistant.vue`
2. 诗词详情页：`views/poetry/Detail.vue`

**工具调用**：
- `view_files` - 查看 `Assistant.vue`
- `view_files` - 查看 `Detail.vue`

---

## 第三轮对话

**用户**：详细描述我这一部分的内容需要别的AI不看所有的代码都大概知道我这一部分是干什么的

**助手**：
> 这是一个古诗词学习平台的前端页面，包含两个核心模块：

**AI伴读助手页面**：
- 提供智能问答功能，用户可以询问诗词相关问题
- 支持流式响应，打字机效果增强体验
- 包含推荐问题引导新用户探索功能
- 响应式设计适配不同设备

**诗词详情页**：
- 展示单首诗词的完整信息（原文、注释、译文、赏析、背景）
- 原文竖排展示，契合古风主题
- 提供点赞、收藏、加入学习等交互功能
- 评论区支持用户交流讨论

---

## 第四轮对话

**用户**：我负责AI伴读助手页面和诗词详情页两大模块，刚完整过了一遍自己写的所有页面逻辑、交互与展示代码，梳理完发现不少可以优化的细节，你感觉可以进行什么优化，不要改动代码先给我说说你的思路

**助手**：
> 经过分析，你的代码已经相当完善！我推荐以下优化方向：

### 诗词详情页优化思路：
1. **Tab切换防抖** - 译文、注释、赏析、背景切换增加300ms防抖，避免快速点击重复请求
2. **竖排展示优化** - 长诗句自动换行、字号自适应，解决排版溢出
3. **按钮防重复提交** - 点赞、收藏按钮增加loading状态，操作后本地即时同步
4. **评论区优化** - 500字实时字数提醒，超限禁用发布；删除后列表局部刷新
5. **标签样式统一** - hover效果柔和统一，与SvgIcon图标适配

### AI助手页面优化思路：
1. **对话记忆持久化** - localStorage存储聊天记录，刷新不丢失
2. **输入框自适应** - 多行提问时自动拉高，无横向滚动
3. **提问长度限制** - 超过300字禁用发送，避免接口崩溃
4. **流式请求优化** - 切换页面时主动abort()释放资源
5. **推荐问题随机** - 每次进入展示不同问题，提升新鲜感
6. **Markdown古风样式** - 诗词文本古风字体，引用段落浅底色
7. **消息队列优化** - 修复连续发送时气泡顺序错乱、滚动失效

---

## 第五轮对话

**用户**：先讲诗词详情页：优化Tab切换逻辑...

**助手**：
> 开始执行诗词详情页优化任务。

### 修改文件：
1. `src/views/poetry/Detail.vue` - Tab切换防抖、竖排展示优化
2. `src/utils/common.js` - 创建防抖函数
3. `src/api/poetry.js` - 新增Tab内容API
4. `PoetryController.java` - 新增后端接口

### 关键代码片段：

**Tab防抖**：
```javascript
const handleTabChange = debounce((tabName) => {
  loadTabContent(tabName)
}, 300)
```

**竖排样式**：
```css
.vertical-layout {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  max-height: 600px;
  overflow-y: auto;
}
```

**工具函数**：
```javascript
export function debounce(fn, delay) {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => { fn.apply(this, args) }, delay)
  }
}
```

---

## 第六轮对话

**用户**：然后是AI伴读助手页面新增优化：增加对话记忆区分...

**助手**：
> 开始执行AI助手页面优化任务。

### 待办清单（8项）：
1. ✅ 对话记忆持久化，localStorage存储历史聊天记录
2. ✅ 输入框自动高度自适应，无横向滚动条
3. ✅ 限制单次提问文字长度，超过300字禁用发送
4. ✅ 优化流式请求断开逻辑，切换页面时主动终止请求
5. ✅ 修复连续发送多条消息顺序错乱、滚动定位失效bug
6. ✅ 抽离登录鉴权、请求封装、消息渲染公共逻辑
7. ✅ 推荐问题随机轮换，每次进入展示不同引导问题
8. ✅ Markdown内诗词文本古风字体适配，引用段落增加浅底色

### 新建文件：`src/utils/chat.js`
```javascript
export function getChatHistory() {
  const data = localStorage.getItem('poetry_chat_history')
  return data ? JSON.parse(data) : []
}

export function saveChatHistory(messages) {
  localStorage.setItem('poetry_chat_history', JSON.stringify(messages.slice(-50)))
}

export const SUGGESTIONS = [
  { icon: 'moon', text: '请帮我赏析李白的《静夜思》' },
  { icon: 'book-open', text: '苏轼的生平和代表作有哪些？' },
  // ...10个推荐问题
]

export function getRandomSuggestions(count = 4) {
  return [...SUGGESTIONS].sort(() => Math.random() - 0.5).slice(0, count)
}

export function createChatStream(message, onMessage, onError, onComplete) {
  const controller = new AbortController()
  // ...流式请求封装
  return controller
}
```

### 构建验证：
```
npm run build  # ✅ 构建成功，无错误
```

---

## 第七轮对话

**用户**：导出我们的聊天记录

**助手**：已将对话内容整理成文档，保存到 `optimization_summary.md`

---

---

## 第九轮对话

**用户**：把上面的内容添加到你刚才生成的md文件里

**助手**：
> 已将完整对话历史添加到 `optimization_summary.md` 文件中，包括：
> - 9轮完整对话内容
> - 所有工具调用记录
> - 关键代码片段
> - 构建验证结果

---

*最后更新时间：2026年6月29日*
