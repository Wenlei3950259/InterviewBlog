<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { marked } from 'marked'
import { InterviewApi } from '../api/interview'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const data = ref(null)
const loading = ref(true)
const error = ref('')

const RESULT_MAP = {
  PENDING:  { label: '等通知', color: 'amber' },
  PASSED:   { label: '通过',   color: 'emerald' },
  FAILED:   { label: '挂了',   color: 'rose' },
  OFFER:    { label: 'Offer',  color: 'sky' },
  WITHDRAW: { label: '撤回',   color: 'slate' }
}

const isOwner = computed(() => data.value && auth.user && data.value.author?.id === auth.user.id)

const renderedQuestions = computed(() => data.value?.questions ? marked(data.value.questions) : '')
const renderedSummary = computed(() => data.value?.summary ? marked(data.value.summary) : '')
const renderedFeedback = computed(() => data.value?.feedback ? marked(data.value.feedback) : '')

async function load() {
  loading.value = true
  try {
    data.value = await InterviewApi.detail(Number(route.params.id))
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function remove() {
  if (!confirm('确认删除这条记录？此操作不可恢复。')) return
  try {
    await InterviewApi.delete(Number(route.params.id))
    router.push('/interviews')
  } catch (e) {
    alert(e.message)
  }
}

function askAi() {
  if (!data.value) return
  const prompt = `请帮我复盘一次面试：\n公司：${data.value.company}\n岗位：${data.value.position}\n题目：\n${data.value.questions || '（无）'}\n请给出每道题的标准答案、我的薄弱点分析，以及推荐复习路径。`
  window.dispatchEvent(new CustomEvent('open-ai-chat', { detail: { message: prompt, scene: 'EXPLAIN' } }))
}

onMounted(load)
</script>

<template>
  <div class="container detail-page">
    <div v-if="loading" class="hint">加载中…</div>
    <div v-else-if="error" class="hint error">{{ error }}</div>
    <article v-else-if="data">
      <header class="head">
        <div class="head-meta">
          <button class="back" @click="router.back()">← 返回</button>
          <span :class="['chip', `chip-${RESULT_MAP[data.result]?.color}`]">
            {{ RESULT_MAP[data.result]?.label }}
          </span>
          <span v-if="data.isPublic" class="public-flag">公开面经</span>
        </div>
        <h1>{{ data.company }} · {{ data.position }}</h1>
        <div class="head-sub">
          <span v-if="data.level">{{ data.level }}</span>
          <span v-if="data.round"> · {{ data.round }}</span>
          <span v-if="data.interviewDate"> · {{ String(data.interviewDate).slice(0, 10) }}</span>
          <span v-if="data.duration"> · {{ data.duration }} 分钟</span>
          <span v-if="data.channel"> · 来自{{ data.channel }}</span>
        </div>

        <div class="head-actions">
          <button class="btn" @click="askAi">🤖 让 AI 帮我复盘</button>
          <template v-if="isOwner">
            <button class="btn" @click="router.push(`/interviews/edit/${data.id}`)">编辑</button>
            <button class="btn btn-danger" @click="remove">删除</button>
          </template>
        </div>
      </header>

      <div class="key-grid">
        <div class="key-item">
          <span class="key-label">难度</span>
          <span class="key-value">
            <span v-if="data.difficulty">
              <span style="color:#f59e0b">{{ '★'.repeat(data.difficulty) }}</span><span style="color:var(--border)">{{ '★'.repeat(5 - data.difficulty) }}</span>
            </span>
            <span v-else>—</span>
          </span>
        </div>
        <div class="key-item">
          <span class="key-label">心情</span>
          <span class="key-value">{{ data.mood || '—' }}</span>
        </div>
        <div class="key-item">
          <span class="key-label">创建</span>
          <span class="key-value">{{ String(data.createdAt || '').slice(0, 10) }}</span>
        </div>
      </div>

      <section v-if="data.questions" class="section">
        <h2>题目记录</h2>
        <div class="markdown-body" v-html="renderedQuestions" />
      </section>

      <section v-if="data.feedback" class="section">
        <h2>面试官反馈</h2>
        <div class="markdown-body" v-html="renderedFeedback" />
      </section>

      <section v-if="data.summary" class="section">
        <h2>个人复盘</h2>
        <div class="markdown-body" v-html="renderedSummary" />
      </section>
    </article>
  </div>
</template>

<style scoped>
.detail-page { padding-top: 8px; max-width: 820px; }
.hint { text-align: center; padding: 80px 0; color: var(--text-mute); }
.error { color: #e11d48; }

.head {
  padding-bottom: 24px;
  margin-bottom: 28px;
  border-bottom: 1px solid var(--border);
}
.head-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.back {
  background: none;
  border: none;
  color: var(--text-mute);
  font-size: 13px;
  padding: 0;
  margin-right: 8px;
}
.back:hover { color: var(--primary); }

.head h1 {
  margin: 0 0 12px;
  font-size: clamp(26px, 4vw, 38px);
  font-weight: 800;
  letter-spacing: -.02em;
  line-height: 1.2;
}
.head-sub {
  color: var(--text-soft);
  font-size: 14px;
  margin-bottom: 18px;
}
.head-actions { display: flex; gap: 10px; flex-wrap: wrap; }

.btn-danger {
  border-color: rgba(244, 63, 94, .3);
  color: #e11d48;
}
.btn-danger:hover {
  background: rgba(244, 63, 94, .08);
  border-color: #e11d48;
}

.chip {
  font-size: 12px;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: 4px;
}
.chip-emerald { background: rgba(16, 185, 129, .12); color: #059669; }
.chip-rose    { background: rgba(244, 63, 94, .12);  color: #e11d48; }
.chip-amber   { background: rgba(245, 158, 11, .12); color: #d97706; }
.chip-sky     { background: rgba(14, 165, 233, .12); color: #0284c7; }
.chip-slate   { background: var(--bg-soft); color: var(--text-soft); }
[data-theme="dark"] .chip-emerald { background: rgba(16, 185, 129, .18); color: #34d399; }
[data-theme="dark"] .chip-rose    { background: rgba(244, 63, 94, .18);  color: #fb7185; }
[data-theme="dark"] .chip-amber   { background: rgba(245, 158, 11, .18); color: #fbbf24; }
[data-theme="dark"] .chip-sky     { background: rgba(14, 165, 233, .18); color: #38bdf8; }

.public-flag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
}

.key-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 0;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  margin-bottom: 32px;
  overflow: hidden;
}
.key-item {
  padding: 18px 20px;
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.key-item:last-child { border-right: none; }
.key-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: .12em;
  color: var(--text-mute);
}
.key-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--text);
}

.section { margin-bottom: 36px; }
.section h2 {
  font-size: 13px;
  letter-spacing: .15em;
  text-transform: uppercase;
  color: var(--text-mute);
  font-weight: 600;
  margin: 0 0 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border);
}
</style>
