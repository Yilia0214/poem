import { getToken } from '@/utils/auth'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

/**
 * AI流式对话
 * @param {string} message 用户消息
 * @param {function} onMessage 接收消息的回调
 * @param {function} onError 错误回调
 * @param {function} onComplete 完成回调
 * @returns {AbortController} 用于取消请求
 */
export function chatStream(message, onMessage, onError, onComplete) {
  const controller = new AbortController()
  const token = getToken()
  
  fetch(`${BASE_URL}/ai/chat/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token ? `Bearer ${token}` : ''
    },
    body: JSON.stringify({ message }),
    signal: controller.signal
  })
  .then(response => {
    if (!response.ok) {
      if (response.status === 401) {
        throw new Error('请先登录后再使用AI助手')
      }
      throw new Error('请求失败')
    }
    
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let completed = false
    
    function doComplete() {
      if (completed) return
      completed = true
      onComplete && onComplete()
    }
    
    function read() {
      reader.read().then(({ done, value }) => {
        if (done) {
          // 处理缓冲区中剩余的数据
          if (buffer.trim()) {
            processLine(buffer)
          }
          doComplete()
          return
        }
        
        const text = decoder.decode(value, { stream: true })
        buffer += text
        
        // 按行处理数据
        const lines = buffer.split('\n')
        // 保留最后一个可能不完整的行
        buffer = lines.pop() || ''
        
        lines.forEach(line => {
          processLine(line)
        })
        
        read()
      }).catch(err => {
        if (err.name !== 'AbortError') {
          onError && onError(err)
        }
        doComplete()
      })
    }
    
    function processLine(line) {
      const trimmedLine = line.trim()
      if (!trimmedLine) return
      
      // SSE 格式: data:xxx
      if (trimmedLine.startsWith('data:')) {
        const data = trimmedLine.slice(5).trim()
        if (data === '[DONE]') {
          reader.cancel()
          doComplete()
          return
        }
        if (data) {
          onMessage && onMessage(data)
        }
      } else if (trimmedLine === '[DONE]') {
        reader.cancel()
        doComplete()
        return
      } else if (!trimmedLine.startsWith(':')) {
        // 非注释的直接文本内容
        onMessage && onMessage(trimmedLine)
      }
    }
    
    read()
  })
  .catch(err => {
    if (err.name !== 'AbortError') {
      onError && onError(err)
    }
    onComplete && onComplete()
  })
  
  return controller
}
