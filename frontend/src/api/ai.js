import http from './http'

export const AiApi = {
  conversations: () => http.get('/ai/conversations'),
  messages: id => http.get(`/ai/conversations/${id}/messages`),
  deleteConversation: id => http.delete(`/ai/conversations/${id}`)
}

/**
 * 流式聊天。原生 fetch 实现 SSE 消费（EventSource 不支持自定义 header / POST）。
 *
 * @param {object} payload   { message, conversationId, scene }
 * @param {object} handlers  { onMeta(meta), onDelta(text), onDone(), onError(msg) }
 * @returns {AbortController} 调用 .abort() 可中断
 */
export function streamChat(payload, handlers = {}) {
  const ctrl = new AbortController()
  const token = localStorage.getItem('token') || ''

  fetch('/api/ai/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: token ? `Bearer ${token}` : ''
    },
    body: JSON.stringify(payload),
    signal: ctrl.signal
  })
    .then(async res => {
      if (!res.ok) {
        const text = await res.text().catch(() => '')
        handlers.onError?.(`HTTP ${res.status}: ${text || '请求失败'}`)
        return
      }
      const reader = res.body.getReader()
      const decoder = new TextDecoder('utf-8')
      let buffer = ''
      // SSE 解析：以 "\n\n" 分隔事件，事件内多行 "key: value"
      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })
        let idx
        while ((idx = buffer.indexOf('\n\n')) !== -1) {
          const raw = buffer.slice(0, idx)
          buffer = buffer.slice(idx + 2)
          const event = parseEvent(raw)
          if (!event) continue
          if (event.name === 'meta') {
            try { handlers.onMeta?.(JSON.parse(event.data)) } catch { handlers.onMeta?.({}) }
          } else if (event.name === 'delta') {
            handlers.onDelta?.(event.data)
          } else if (event.name === 'done') {
            handlers.onDone?.()
          } else if (event.name === 'error') {
            handlers.onError?.(event.data)
          }
        }
      }
      handlers.onDone?.()
    })
    .catch(err => {
      if (err.name === 'AbortError') return
      handlers.onError?.(err.message || '网络错误')
    })

  return ctrl
}

function parseEvent(raw) {
  let name = 'message'
  const dataLines = []
  for (const line of raw.split('\n')) {
    if (line.startsWith('event:')) name = line.slice(6).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).replace(/^ /, ''))
  }
  if (dataLines.length === 0) return null
  return { name, data: dataLines.join('\n') }
}
