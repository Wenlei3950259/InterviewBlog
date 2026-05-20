<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CompanyApi } from '../api/company'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const data = ref(null)
const loading = ref(true)
const syncing = ref(false)
const error = ref('')

async function load() {
  loading.value = true
  try {
    data.value = await CompanyApi.detail(Number(route.params.id))
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function sync() {
  syncing.value = true
  try {
    await CompanyApi.sync(Number(route.params.id))
    await load()
  } catch (e) {
    alert(e.message)
  } finally {
    syncing.value = false
  }
}

function askAi() {
  if (!data.value) return
  const intro = data.value.description || ''
  const prompt = `请帮我分析这家公司：\n名称：${data.value.name}\n行业：${data.value.industry || '未知'}\n规模：${data.value.scale || '未知'}\n地点：${data.value.location || '未知'}\n简介：${intro}\n\n请从「业务亮点 / 潜在风险 / 适合人群」三个维度做分析。`
  window.dispatchEvent(new CustomEvent('open-ai-chat', { detail: { message: prompt, scene: 'COMPANY' } }))
}

const extra = computed(() => data.value?.extra || {})
const reg = computed(() => extra.value.registration || {})
const shareholders = computed(() => extra.value.shareholders || [])
const personnel = computed(() => extra.value.keyPersonnel || [])
const finance = computed(() => extra.value.finance || {})
const contact = computed(() => extra.value.contact || {})

onMounted(load)
</script>

<template>
  <div class="container detail-page">
    <div v-if="loading" class="hint">加载中…</div>
    <div v-else-if="error" class="hint error">{{ error }}</div>
    <article v-else-if="data">
      <button class="back" @click="router.back()">← 返回公司库</button>

      <header class="head">
        <div class="logo-box">{{ data.name.slice(0, 1) }}</div>
        <div class="head-info">
          <h1>{{ data.name }}</h1>
          <div class="head-meta">
            <span v-if="data.industry">{{ data.industry }}</span>
            <span v-if="data.scale"> · {{ data.scale }} 人</span>
            <span v-if="data.location"> · {{ data.location }}</span>
          </div>
          <div v-if="data.tags && data.tags.length" class="tag-row">
            <span v-for="t in data.tags" :key="t" class="tag">{{ t }}</span>
          </div>
        </div>
        <div class="head-actions">
          <button class="btn" @click="askAi">🤖 AI 分析</button>
          <button v-if="auth.isAdmin" class="btn" :disabled="syncing" @click="sync">
            {{ syncing ? '同步中…' : '🔄 同步数据' }}
          </button>
        </div>
      </header>

      <p v-if="data.description" class="description">{{ data.description }}</p>

      <p v-if="data.lastSyncAt" class="sync-info">
        数据同步于 {{ String(data.lastSyncAt).slice(0, 19).replace('T', ' ') }}
      </p>
      <p v-else class="sync-info empty-sync">
        ⚠ 该公司尚未拉取详细信息{{ auth.isAdmin ? '，点击右上角"同步数据"' : '' }}
      </p>

      <!-- 工商信息 -->
      <section class="section">
        <h2>工商登记</h2>
        <div class="kv-grid">
          <div class="kv"><span class="k">法人代表</span><span class="v">{{ reg.legalRepresentative || '—' }}</span></div>
          <div class="kv"><span class="k">注册资本</span><span class="v">{{ reg.registeredCapital || '—' }}</span></div>
          <div class="kv"><span class="k">成立日期</span><span class="v">{{ reg.establishedDate || '—' }}</span></div>
          <div class="kv"><span class="k">登记状态</span><span class="v">{{ reg.status || '—' }}</span></div>
          <div class="kv kv-wide"><span class="k">注册地址</span><span class="v">{{ reg.address || '—' }}</span></div>
          <div class="kv kv-wide"><span class="k">统一信用代码</span><span class="v code">{{ reg.creditCode || '—' }}</span></div>
        </div>
      </section>

      <!-- 股东 -->
      <section v-if="shareholders.length" class="section">
        <h2>股东构成</h2>
        <table class="data-table">
          <thead><tr><th>股东</th><th>持股比例</th><th>认缴出资</th></tr></thead>
          <tbody>
            <tr v-for="(s, i) in shareholders" :key="i">
              <td>{{ s.name }}</td>
              <td class="num">{{ s.ratio }}</td>
              <td class="num">{{ s.amount }}</td>
            </tr>
          </tbody>
        </table>
      </section>

      <!-- 主要人员 -->
      <section v-if="personnel.length" class="section">
        <h2>主要管理人员</h2>
        <ul class="people-list">
          <li v-for="(p, i) in personnel" :key="i">
            <span class="person-name">{{ p.name }}</span>
            <span class="person-title">{{ p.position }}</span>
          </li>
        </ul>
      </section>

      <!-- 财务 -->
      <section v-if="finance.note || finance.revenue" class="section">
        <h2>财务概况</h2>
        <div class="kv-grid">
          <div class="kv"><span class="k">营收</span><span class="v">{{ finance.revenue || '—' }}</span></div>
          <div class="kv"><span class="k">利润</span><span class="v">{{ finance.profit || '—' }}</span></div>
        </div>
        <p v-if="finance.note" class="finance-note">{{ finance.note }}</p>
      </section>

      <!-- 联系方式 -->
      <section v-if="contact.phone || contact.website" class="section">
        <h2>联系方式</h2>
        <div class="kv-grid">
          <div class="kv"><span class="k">电话</span><span class="v">{{ contact.phone || '—' }}</span></div>
          <div class="kv"><span class="k">邮箱</span><span class="v">{{ contact.email || '—' }}</span></div>
          <div class="kv kv-wide"><span class="k">官网</span><span class="v">{{ contact.website || '—' }}</span></div>
        </div>
      </section>

      <section class="section">
        <h2>面经聚合</h2>
        <p class="empty-section">
          这家公司目前有 <strong>{{ data.publicInterviewCount || 0 }}</strong> 条公开面经
          ·
          <router-link :to="`/interviews?company=${encodeURIComponent(data.name)}`">去查看 →</router-link>
        </p>
      </section>
    </article>
  </div>
</template>

<style scoped>
.detail-page { padding-top: 8px; max-width: 880px; }
.hint { text-align: center; padding: 80px 0; color: var(--text-mute); }
.error { color: #e11d48; }

.back {
  background: none;
  border: none;
  color: var(--text-mute);
  font-size: 13px;
  padding: 0;
  margin-bottom: 20px;
}
.back:hover { color: var(--primary); }

.head {
  display: flex;
  align-items: flex-start;
  gap: 20px;
  padding-bottom: 28px;
  margin-bottom: 28px;
  border-bottom: 1px solid var(--border);
  flex-wrap: wrap;
}
.logo-box {
  width: 72px; height: 72px;
  border-radius: 16px;
  background: var(--gradient);
  color: #fff;
  font-size: 36px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.head-info { flex: 1; min-width: 200px; }
.head-info h1 {
  margin: 0 0 8px;
  font-size: clamp(26px, 4vw, 36px);
  font-weight: 800;
  letter-spacing: -.02em;
}
.head-meta { color: var(--text-soft); font-size: 14px; margin-bottom: 12px; }
.tag-row { display: flex; gap: 6px; flex-wrap: wrap; }
.head-actions { display: flex; gap: 10px; flex-wrap: wrap; }

.description {
  font-size: 15px;
  color: var(--text-soft);
  line-height: 1.8;
  margin: 0 0 8px;
}
.sync-info {
  font-size: 12px;
  color: var(--text-mute);
  margin-bottom: 28px;
}
.empty-sync { color: #d97706; }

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

.kv-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1px;
  background: var(--border);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  overflow: hidden;
}
.kv {
  background: var(--bg-elev);
  padding: 14px 18px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.kv-wide { grid-column: 1 / -1; }
.k {
  font-size: 11px;
  color: var(--text-mute);
  text-transform: uppercase;
  letter-spacing: .1em;
}
.v { font-size: 14px; color: var(--text); font-weight: 500; }
.v.code { font-family: 'JetBrains Mono', monospace; font-size: 13px; }

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.data-table th {
  text-align: left;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: .12em;
  color: var(--text-mute);
  font-weight: 600;
  padding: 10px 12px;
  border-bottom: 1px solid var(--border);
}
.data-table td {
  padding: 12px;
  border-bottom: 1px solid var(--border);
}
.data-table .num { font-variant-numeric: tabular-nums; color: var(--text-soft); }

.people-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}
.people-list li {
  padding: 14px 16px;
  border: 1px solid var(--border);
  border-radius: 8px;
  background: var(--bg-elev);
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.person-name { font-weight: 600; color: var(--text); }
.person-title { font-size: 12px; color: var(--text-mute); }

.finance-note {
  font-size: 12px;
  color: var(--text-mute);
  margin-top: 12px;
  padding: 10px 14px;
  background: var(--bg-soft);
  border-radius: 8px;
}

.empty-section {
  font-size: 14px;
  color: var(--text-soft);
}
.empty-section a { color: var(--primary); margin-left: 4px; }
.empty-section a:hover { text-decoration: underline; }
</style>
