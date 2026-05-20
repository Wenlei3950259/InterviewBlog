<script setup>
import { ref, nextTick, onMounted, onUnmounted, watch } from 'vue'
import { marked } from 'marked'
import { useAuthStore } from '../stores/auth'
import { AiApi, streamChat } from '../api/ai'

const auth = useAuthStore()
const open = ref(false)
const minimized = ref(false)
const messages = ref([])              // {role, content}
const input = ref('')
const sending = ref(false)
const conversationId = ref(null)
const conversations = ref([])
const showHistory = ref(false)
const scene = ref('CHAT')
const error = ref('')
const scrollEl = ref(null)
let aborter = null

const SCENES = [
  { v: 'CHAT', l: '💬 闲聊问答', desc: '通用 AI 助手' },
  { v: 'INTERVIEW_MOCK', l: '🎙 模拟面试', desc: '逐题提问 + 评分' },
  { v: 'EXPLAIN', l: '📖 技术讲解', desc: '结构化讲解概念' },
  { v: 'RESUME', l: '📝 简历优化', desc: 'STAR 法则改写' }
]

const SCENE_INTRO = {
  CHAT: '你好！我可以帮你解答求职、编程、八股相关问题。',
  INTERVIEW_MOCK: '欢迎来到模拟面试。先告诉我：你想面什么岗位？什么级别？',
  EXPLAIN: '把你想搞懂的概念或代码片段发给我，我会从背景、原理、示例、易错点逐层讲解。',
  RESUME: '把你的简历段落粘给我，我会按 STAR 法则改写并标注修改要点。'
}

function openDock(opts = {}) {
  if (!auth.isLogin) {
    if (confirm('AI 助手需要登录后使用，去登录？')) {
      location.href = '/login?redirect=' + encodeURIComponent(location.pathname)
    }
    return
  }
  open.value = true
  minimized.value = false
  if (opts.scene) scene.value = opts.scene
  if (opts.message) {
    nextTick(() => {
      input.value = opts.message
    })
  }
}

function close() {
  open.value = false
  showHistory.value = false
  if (aborter) { aborter.abort(); aborter = null }
}

function newChat() {
  if (aborter) { aborter.abort(); aborter = null }
  conversationId.value = null
  messages.value = []
  error.value = ''
  showHistory.value = false
}

async function loadHistory() {
  if (!auth.isLogin) return
  try {
    conversations.value = await AiApi.conversations()
  } catch (e) {
    error.value = e.message
  }
}

async function openConversation(id) {
  if (aborter) { aborter.abort(); aborter = null }
  try {
    const msgs = await AiApi.messages(id)
    conversationId.value = id
    messages.value = msgs.map(m => ({ role: m.role, content: m.content }))
    showHistory.value = false
    scrollToBottom()
  } catch (e) {
    error.value = e.message
  }
}

async function deleteConversation(id, evt) {
  evt.stopPropagation()
  if (!confirm('删除这条对话？')) return
  try {
    await AiApi.deleteConversation(id)
    conversations.value = conversations.value.filter(c => c.id !== id)
    if (conversationId.value === id) newChat()
  } catch (e) {
    error.value = e.message
  }
}

function send() {
  const text = input.value.trim()
  if (!text || sending.value) return
  error.value = ''
  messages.value.push({ role: 'user', content: text })
  messages.value.push({ role: 'assistant', content: '' })
  input.value = ''
  sending.value = true
  scrollToBottom()

  aborter = streamChat(
    { message: text, conversationId: conversationId.value, scene: scene.value },
    {
      onMeta: meta => { conversationId.value = meta.conversationId },
      onDelta: chunk => {
        const last = messages.value[messages.value.length - 1]
        last.content += chunk
        scrollToBottom()
      },
      onDone: () => {
        sending.value = false
        aborter = null
        loadHistory()
      },
      onError: msg => {
        const last = messages.value[messages.value.length - 1]
        if (!last.content) last.content = `⚠️ ${msg}`
        else last.content += `\n\n⚠️ ${msg}`
        sending.value = false
        aborter = null
        error.value = msg
      }
    }
  )
}

function stop() {
  if (aborter) { aborter.abort(); aborter = null }
  sending.value = false
}

function scrollToBottom() {
  nextTick(() => {
    if (scrollEl.value) scrollEl.value.scrollTop = scrollEl.value.scrollHeight
  })
}

function render(content) {
  if (!content) return '<span class="cursor">▍</span>'
  return marked(content)
}

function handleKeydown(e) {
  if (e.key === 'Enter' && (e.metaKey || e.ctrlKey)) {
    e.preventDefault()
    send()
  }
}

// 全局事件：其他页面发起 AI 问答
function onExternalOpen(e) {
  openDock(e.detail || {})
}

onMounted(() => {
  window.addEventListener('open-ai-chat', onExternalOpen)
})
onUnmounted(() => {
  window.removeEventListener('open-ai-chat', onExternalOpen)
})

watch(open, v => { if (v) loadHistory() })
</script>

<template>
  <!-- 触发按钮（始终悬浮） -->
  <button v-if="!open" class="trigger" @click="openDock()" aria-label="打开 AI 助手">
    <span class="trigger-icon">✨</span>
    <span class="trigger-text">AI 助手</span>
    <span class="trigger-dot" />
  </button>

  <!-- 浮动面板 -->
  <div v-if="open" class="dock" :class="{ minimized }">
    <header class="dock-head">
      <button class="head-btn" @click="showHistory = !showHistory" title="历史会话">☰</button>
      <div class="head-title">
        <strong>AI 助手</strong>
        <select v-model="scene" class="scene-select" @change="newChat">
          <option v-for="s in SCENES" :key="s.v" :value="s.v">{{ s.l }}</option>
        </select>
      </div>
      <div class="head-actions">
        <button class="head-btn" @click="newChat" title="新对话">+</button>
        <button class="head-btn" @click="minimized = !minimized" :title="minimized ? '展开' : '收起'">
          {{ minimized ? '▴' : '▾' }}
        </button>
        <button class="head-btn" @click="close" title="关闭">×</button>
      </div>
    </header>

    <!-- 历史会话面板 -->
    <div v-if="showHistory && !minimized" class="history-panel">
      <p v-if="conversations.length === 0" class="empty">还没有历史会话</p>
      <ul v-else class="history-list">
        <li v-for="c in conversations" :key="c.id"
            :class="{ active: conversationId === c.id }"
            @click="openConversation(c.id)">
          <span class="h-title">{{ c.title }}</span>
          <span class="h-time">{{ String(c.updatedAt || '').slice(5, 16).replace('T', ' ') }}</span>
          <button class="h-del" @click="deleteConversation(c.id, $event)">×</button>
        </li>
      </ul>
    </div>

    <!-- 主对话区 -->
    <div v-show="!minimized && !showHistory" class="dock-body" ref="scrollEl">
      <div v-if="messages.length === 0" class="welcome">
        <p class="welcome-eyebrow">{{ SCENES.find(s => s.v === scene)?.l }}</p>
        <h3>{{ SCENE_INTRO[scene] }}</h3>
        <p class="welcome-tip">⌘ + Enter 发送</p>
      </div>

      <div v-for="(m, idx) in messages" :key="idx" :class="['msg', `msg-${m.role}`]">
        <div class="msg-role">{{ m.role === 'user' ? '你' : 'AI' }}</div>
        <div class="msg-content markdown-body" v-html="render(m.content)" />
      </div>
    </div>

    <!-- 输入区 -->
    <footer v-show="!minimized" class="dock-foot">
      <textarea
        v-model="input"
        :placeholder="sending ? 'AI 正在思考…' : '输入你的问题…（⌘+Enter 发送）'"
        rows="2"
        :disabled="sending"
        @keydown="handleKeydown"
      />
      <div class="foot-actions">
        <span class="foot-hint" :title="error">{{ error || '' }}</span>
        <button v-if="sending" class="btn" @click="stop">停止</button>
        <button v-else class="btn btn-primary" :disabled="!input.trim()" @click="send">发送 →</button>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* ===== 悬浮触发按钮 ===== */
.trigger {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 200;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 12px 18px 12px 14px;
  border-radius: 30px;
  border: none;
  background: var(--gradient);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  box-shadow: 0 10px 24px rgba(99, 102, 241, .35);
  transition: transform .2s, box-shadow .2s;
}
.trigger:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 30px rgba(99, 102, 241, .45);
}
.trigger-icon {
  display: inline-flex;
  width: 26px; height: 26px;
  background: rgba(255, 255, 255, .25);
  border-radius: 50%;
  align-items: center;
  justify-content: center;
}
.trigger-dot {
  width: 8px; height: 8px;
  background: #10b981;
  border-radius: 50%;
  box-shadow: 0 0 0 0 rgba(16, 185, 129, .6);
  animation: pulse 2s infinite;
}
@keyframes pulse {
  0%   { box-shadow: 0 0 0 0 rgba(16, 185, 129, .6); }
  70%  { box-shadow: 0 0 0 10px rgba(16, 185, 129, 0); }
  100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

/* ===== 浮动 Dock ===== */
.dock {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 200;
  width: 420px;
  max-width: calc(100vw - 32px);
  height: 600px;
  max-height: calc(100vh - 100px);
  background: var(--bg-elev);
  border: 1px solid var(--border);
  border-radius: 16px;
  box-shadow: 0 24px 60px rgba(15, 23, 42, .18);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: dockIn .25s ease-out;
}
.dock.minimized {
  height: auto;
}
[data-theme="dark"] .dock {
  box-shadow: 0 24px 60px rgba(0, 0, 0, .6);
}

@keyframes dockIn {
  from { opacity: 0; transform: translateY(20px) scale(.95); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

.dock-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-bottom: 1px solid var(--border);
  background: var(--bg-soft);
}
.head-title {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.head-title strong { font-size: 14px; font-weight: 700; }
.scene-select {
  width: auto;
  padding: 4px 8px;
  font-size: 12px;
  background: transparent;
  border: 1px solid var(--border);
  border-radius: 6px;
  cursor: pointer;
}
.head-actions { display: flex; gap: 4px; }
.head-btn {
  width: 28px; height: 28px;
  background: none;
  border: none;
  font-size: 16px;
  color: var(--text-soft);
  border-radius: 6px;
}
.head-btn:hover { background: var(--bg-elev); color: var(--text); }

/* 历史会话面板 */
.history-panel {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}
.history-list { list-style: none; margin: 0; padding: 0; }
.history-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
}
.history-list li:hover { background: var(--bg-soft); }
.history-list li.active { background: var(--primary-soft); color: var(--primary); }
.h-title { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.h-time { font-size: 11px; color: var(--text-mute); }
.h-del {
  width: 20px; height: 20px;
  border: none;
  background: none;
  color: var(--text-mute);
  font-size: 14px;
  opacity: 0;
}
.history-list li:hover .h-del { opacity: 1; }
.h-del:hover { color: #e11d48; }
.empty { text-align: center; color: var(--text-mute); padding: 40px 0; font-size: 13px; }

/* 主对话 */
.dock-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px 18px;
}
.welcome { text-align: center; padding: 40px 20px; }
.welcome-eyebrow {
  font-size: 11px;
  letter-spacing: .15em;
  text-transform: uppercase;
  color: var(--primary);
  margin: 0 0 10px;
  font-weight: 600;
}
.welcome h3 {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-soft);
  margin: 0 0 20px;
  line-height: 1.6;
}
.welcome-tip {
  font-size: 12px;
  color: var(--text-mute);
  margin: 0;
}

.msg {
  margin-bottom: 18px;
}
.msg-role {
  font-size: 11px;
  letter-spacing: .1em;
  text-transform: uppercase;
  color: var(--text-mute);
  margin-bottom: 6px;
  font-weight: 600;
}
.msg-content {
  font-size: 14px;
  line-height: 1.7;
}
.msg-user .msg-content {
  padding: 10px 14px;
  background: var(--primary-soft);
  border-radius: 10px 10px 2px 10px;
  color: var(--text);
}
.msg-assistant .msg-content {
  padding: 0 2px;
}
.msg-content :deep(p) { margin: .5em 0; }
.msg-content :deep(pre) {
  font-size: 12px;
  padding: 12px 14px;
  margin: 10px 0;
  border-radius: 8px;
}
.msg-content :deep(code) { font-size: 12px; }
.msg-content :deep(.cursor) {
  display: inline-block;
  animation: blink 1s infinite;
  color: var(--primary);
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

/* 输入 */
.dock-foot {
  border-top: 1px solid var(--border);
  padding: 12px 14px 14px;
  background: var(--bg-soft);
}
.dock-foot textarea {
  resize: none;
  font-family: inherit;
  font-size: 13px;
  background: var(--bg-elev);
  padding: 10px 12px;
}
.foot-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 8px;
}
.foot-hint {
  flex: 1;
  font-size: 11px;
  color: #e11d48;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.foot-actions .btn {
  padding: 6px 14px;
  font-size: 13px;
}

@media (max-width: 600px) {
  .dock {
    right: 8px;
    bottom: 8px;
    left: 8px;
    width: auto;
    height: calc(100vh - 80px);
  }
  .trigger-text { display: none; }
}
</style>
