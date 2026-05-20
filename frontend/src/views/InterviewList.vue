<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { InterviewApi } from '../api/interview'

const router = useRouter()
const auth = useAuthStore()

const tab = ref('mine')   // mine | public
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const result = ref('')
const stats = ref(null)
const loading = ref(false)

const RESULT_MAP = {
  PENDING:  { label: '等通知', color: 'amber' },
  PASSED:   { label: '通过',   color: 'emerald' },
  FAILED:   { label: '挂了',   color: 'rose' },
  OFFER:    { label: 'Offer',  color: 'sky' },
  WITHDRAW: { label: '撤回',   color: 'slate' }
}

async function load() {
  if (tab.value === 'mine' && !auth.isLogin) return
  loading.value = true
  try {
    if (tab.value === 'mine') {
      const data = await InterviewApi.mine({
        page: page.value, size,
        keyword: keyword.value || undefined,
        result: result.value || undefined
      })
      list.value = data.records
      total.value = data.total
      stats.value = await InterviewApi.myStats()
    } else {
      const data = await InterviewApi.publicList({
        page: page.value, size,
        company: keyword.value || undefined
      })
      list.value = data.records
      total.value = data.total
    }
  } catch (e) {
    console.warn(e)
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function switchTab(t) {
  tab.value = t
  page.value = 1
  keyword.value = ''
  result.value = ''
  load()
}

function go(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

const topCompanies = computed(() => {
  if (!stats.value?.byCompany) return []
  return Object.entries(stats.value.byCompany)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 5)
})

function formatDate(d) {
  if (!d) return '—'
  return String(d).slice(0, 10)
}

onMounted(load)
</script>

<template>
  <div class="container interview-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">求职追踪</p>
        <h1>面试记录</h1>
        <p class="lead">私密 timeline + 公开面经聚合，把每次面试都变成可复盘的资产。</p>
      </div>
      <button v-if="auth.isLogin && tab === 'mine'" class="btn btn-primary" @click="router.push('/interviews/new')">
        + 新建记录
      </button>
    </header>

    <div class="tabs">
      <button class="tab" :class="{ active: tab === 'mine' }" @click="switchTab('mine')">
        我的记录
        <span v-if="stats" class="badge">{{ stats.total }}</span>
      </button>
      <button class="tab" :class="{ active: tab === 'public' }" @click="switchTab('public')">公开面经</button>
    </div>

    <!-- 未登录提示 -->
    <div v-if="tab === 'mine' && !auth.isLogin" class="empty-state">
      <p>登录后即可创建你的私密面试记录</p>
      <button class="btn btn-primary" @click="router.push('/login?redirect=/interviews')">去登录</button>
    </div>

    <div v-else class="layout">
      <!-- 主列表 -->
      <main class="main-col">
        <div class="filter-bar">
          <input v-model="keyword"
                 :placeholder="tab === 'mine' ? '搜索公司或岗位…' : '按公司名筛选…'"
                 @keyup.enter="() => { page = 1; load() }" />
          <select v-if="tab === 'mine'" v-model="result" @change="() => { page = 1; load() }">
            <option value="">全部结果</option>
            <option v-for="(v, k) in RESULT_MAP" :key="k" :value="k">{{ v.label }}</option>
          </select>
        </div>

        <div v-if="loading" class="hint">加载中…</div>
        <div v-else-if="list.length === 0" class="hint">
          {{ tab === 'mine' ? '还没有记录，点击右上角创建第一条' : '暂无公开面经' }}
        </div>

        <ol v-else class="timeline">
          <li v-for="i in list" :key="i.id" class="entry" @click="router.push(`/interviews/${i.id}`)">
            <div class="date-col">
              <span class="day">{{ formatDate(i.interviewDate).slice(8, 10) || '—' }}</span>
              <span class="month">{{ formatDate(i.interviewDate).slice(0, 7) }}</span>
            </div>
            <div class="body">
              <div class="row1">
                <span class="company">{{ i.company }}</span>
                <span class="round" v-if="i.round">{{ i.round }}</span>
                <span :class="['chip', `chip-${RESULT_MAP[i.result]?.color || 'slate'}`]">
                  {{ RESULT_MAP[i.result]?.label || i.result }}
                </span>
                <span v-if="i.isPublic" class="public-flag">公开</span>
              </div>
              <div class="row2">
                <span>{{ i.position }}</span>
                <span v-if="i.level"> · {{ i.level }}</span>
                <span v-if="i.difficulty" class="diff">{{ '★'.repeat(i.difficulty) }}<span class="diff-mute">{{ '★'.repeat(5 - i.difficulty) }}</span></span>
              </div>
              <div v-if="tab === 'public' && i.author" class="row3">
                <img v-if="i.author.avatar" :src="i.author.avatar" :alt="i.author.nickname" />
                <span>{{ i.author.nickname }}</span>
              </div>
            </div>
            <span class="arrow">→</span>
          </li>
        </ol>

        <nav class="pager" v-if="total > size">
          <button :disabled="page <= 1" @click="go(page - 1)">← 上一页</button>
          <span class="pager-info">{{ page }} / {{ totalPages }}</span>
          <button :disabled="page >= totalPages" @click="go(page + 1)">下一页 →</button>
        </nav>
      </main>

      <!-- 侧栏统计 -->
      <aside v-if="tab === 'mine' && stats" class="side-col">
        <section class="stat-card">
          <h3>战绩</h3>
          <div class="big-number">
            <span class="num">{{ stats.total }}</span>
            <span class="unit">次面试</span>
          </div>
          <div class="bar-grid">
            <div class="bar-item">
              <span class="bar-label">通过率</span>
              <span class="bar-value bar-emerald">{{ stats.passRate }}%</span>
            </div>
            <div class="bar-item">
              <span class="bar-label">失败率</span>
              <span class="bar-value bar-rose">{{ stats.failRate }}%</span>
            </div>
          </div>
        </section>

        <section v-if="topCompanies.length" class="stat-card">
          <h3>面得最多的公司</h3>
          <ul class="rank-list">
            <li v-for="([name, n], idx) in topCompanies" :key="name">
              <span class="rank">{{ String(idx + 1).padStart(2, '0') }}</span>
              <span class="name">{{ name }}</span>
              <span class="count">{{ n }}</span>
            </li>
          </ul>
        </section>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.interview-page { padding-top: 8px; }

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border);
}
.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: .18em;
  text-transform: uppercase;
  color: var(--primary);
  font-weight: 600;
}
.page-head h1 {
  margin: 0;
  font-size: clamp(28px, 4vw, 40px);
  font-weight: 800;
  letter-spacing: -.02em;
}
.lead {
  margin: 8px 0 0;
  color: var(--text-soft);
  max-width: 520px;
}

.tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  border-bottom: 1px solid var(--border);
}
.tab {
  background: none;
  border: none;
  padding: 12px 4px;
  margin-right: 28px;
  font-size: 15px;
  color: var(--text-mute);
  font-weight: 500;
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.tab:hover { color: var(--text-soft); }
.tab.active { color: var(--text); }
.tab.active::after {
  content: '';
  position: absolute;
  left: 0; right: 0; bottom: -1px;
  height: 2px;
  background: var(--gradient);
}
.badge {
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 10px;
  background: var(--bg-soft);
  color: var(--text-soft);
  font-weight: 600;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-mute);
}
.empty-state p { margin-bottom: 16px; }

.layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 40px;
}
@media (max-width: 900px) {
  .layout { grid-template-columns: 1fr; }
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}
.filter-bar input { flex: 1; }
.filter-bar select { width: 140px; }

.hint {
  text-align: center;
  color: var(--text-mute);
  padding: 60px 0;
}

/* ===== Timeline ===== */
.timeline {
  list-style: none;
  padding: 0;
  margin: 0;
}
.entry {
  display: grid;
  grid-template-columns: 64px 1fr auto;
  align-items: center;
  gap: 20px;
  padding: 18px 16px;
  border-bottom: 1px solid var(--border);
  cursor: pointer;
  transition: background .15s, transform .15s;
}
.entry:hover {
  background: var(--bg-soft);
  transform: translateX(2px);
}
.entry:hover .arrow { color: var(--primary); transform: translateX(4px); }

.date-col {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  line-height: 1;
}
.day {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -.02em;
  color: var(--text);
}
.month {
  font-size: 11px;
  color: var(--text-mute);
  margin-top: 4px;
  font-variant-numeric: tabular-nums;
}

.body { min-width: 0; }
.row1 {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}
.company {
  font-size: 17px;
  font-weight: 700;
  color: var(--text);
}
.round {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: var(--bg-soft);
  color: var(--text-soft);
}
.row2 {
  font-size: 13px;
  color: var(--text-soft);
  display: flex;
  align-items: center;
  gap: 10px;
}
.diff {
  color: #f59e0b;
  letter-spacing: 2px;
  font-size: 12px;
}
.diff-mute { color: var(--border); }

.row3 {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
  font-size: 12px;
  color: var(--text-mute);
}
.row3 img { width: 18px; height: 18px; border-radius: 50%; }

.public-flag {
  font-size: 11px;
  padding: 2px 7px;
  border-radius: 4px;
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
}

.arrow {
  color: var(--text-mute);
  font-size: 18px;
  transition: all .2s;
}

/* ===== Chips ===== */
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

/* ===== Pager ===== */
.pager {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  padding: 32px 0;
}
.pager button {
  background: none;
  border: none;
  font-size: 14px;
  color: var(--text-soft);
  font-weight: 500;
}
.pager button:hover:not(:disabled) { color: var(--primary); }
.pager button:disabled { opacity: .3; cursor: not-allowed; }
.pager-info { font-variant-numeric: tabular-nums; color: var(--text-mute); font-size: 13px; }

/* ===== 侧栏统计 ===== */
.stat-card {
  padding: 24px 22px;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  background: var(--bg-elev);
  margin-bottom: 20px;
}
.stat-card h3 {
  margin: 0 0 16px;
  font-size: 12px;
  letter-spacing: .15em;
  text-transform: uppercase;
  color: var(--text-mute);
  font-weight: 600;
}

.big-number {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 20px;
}
.big-number .num {
  font-size: 48px;
  font-weight: 800;
  letter-spacing: -.04em;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}
.big-number .unit {
  font-size: 13px;
  color: var(--text-mute);
}

.bar-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.bar-item {
  padding: 10px 12px;
  background: var(--bg-soft);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.bar-label {
  font-size: 11px;
  color: var(--text-mute);
}
.bar-value {
  font-size: 18px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
.bar-emerald { color: #059669; }
.bar-rose    { color: #e11d48; }
[data-theme="dark"] .bar-emerald { color: #34d399; }
[data-theme="dark"] .bar-rose    { color: #fb7185; }

.rank-list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.rank-list li {
  display: grid;
  grid-template-columns: 28px 1fr auto;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  border-bottom: 1px solid var(--border);
}
.rank-list li:last-child { border-bottom: none; }
.rank {
  color: var(--text-mute);
  font-variant-numeric: tabular-nums;
  font-size: 12px;
  font-weight: 600;
}
.name { color: var(--text); }
.count {
  color: var(--text-mute);
  font-variant-numeric: tabular-nums;
  font-size: 13px;
}
</style>
