<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { CompanyApi } from '../api/company'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const keyword = ref('')
const loading = ref(false)

const showCreate = ref(false)
const newCo = ref({ name: '', industry: '', scale: '', location: '', tags: '' })
const creating = ref(false)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size)))

async function load() {
  loading.value = true
  try {
    const data = await CompanyApi.list({
      page: page.value, size,
      keyword: keyword.value || undefined
    })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() { page.value = 1; load() }
function go(p) { page.value = p; load(); window.scrollTo({ top: 0, behavior: 'smooth' }) }

async function createCompany() {
  if (!newCo.value.name.trim()) return
  creating.value = true
  try {
    await CompanyApi.create(newCo.value)
    showCreate.value = false
    newCo.value = { name: '', industry: '', scale: '', location: '', tags: '' }
    load()
  } catch (e) {
    alert(e.message)
  } finally {
    creating.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="container companies-page">
    <header class="page-head">
      <div>
        <p class="eyebrow">公司情报</p>
        <h1>看清你要去的公司</h1>
        <p class="lead">公司档案 + 面经聚合 + AI 分析，做出更聪明的求职决策。</p>
      </div>
      <button v-if="auth.isAdmin" class="btn btn-primary" @click="showCreate = true">+ 添加公司</button>
    </header>

    <div class="search-bar">
      <input v-model="keyword" placeholder="搜索公司名 / 行业 / 别名…" @keyup.enter="search" />
      <button class="btn" @click="search">搜索</button>
    </div>

    <div v-if="loading" class="hint">加载中…</div>
    <div v-else-if="list.length === 0" class="hint">还没有公司，先添加一个吧</div>
    <div v-else class="grid">
      <article v-for="c in list" :key="c.id" class="card" @click="router.push(`/companies/${c.id}`)">
        <div class="card-head">
          <div class="logo-box">{{ c.name.slice(0, 1) }}</div>
          <div class="title-box">
            <h3>{{ c.name }}</h3>
            <p class="industry">{{ c.industry || '未分类' }}</p>
          </div>
        </div>
        <div class="meta">
          <span v-if="c.scale" class="meta-item">👥 {{ c.scale }}</span>
          <span v-if="c.location" class="meta-item">📍 {{ c.location }}</span>
        </div>
        <div class="tag-row" v-if="c.tags && c.tags.length">
          <span v-for="t in c.tags.slice(0, 3)" :key="t" class="tag">{{ t }}</span>
        </div>
      </article>
    </div>

    <nav class="pager" v-if="total > size">
      <button :disabled="page <= 1" @click="go(page - 1)">← 上一页</button>
      <span class="pager-info">{{ page }} / {{ totalPages }}</span>
      <button :disabled="page >= totalPages" @click="go(page + 1)">下一页 →</button>
    </nav>

    <!-- 添加弹窗 -->
    <div v-if="showCreate" class="modal-overlay" @click.self="showCreate = false">
      <div class="modal">
        <h3>添加公司</h3>
        <div class="field"><label>公司名称 *</label><input v-model="newCo.name" placeholder="如 字节跳动" /></div>
        <div class="field"><label>行业</label><input v-model="newCo.industry" placeholder="互联网/金融/游戏..." /></div>
        <div class="field"><label>规模</label>
          <select v-model="newCo.scale">
            <option value="">未填写</option>
            <option>1-50</option><option>51-200</option><option>201-500</option>
            <option>501-1000</option><option>1001-5000</option><option>5000+</option>
          </select>
        </div>
        <div class="field"><label>地点</label><input v-model="newCo.location" placeholder="北京 / 上海 / 远程..." /></div>
        <div class="field"><label>标签（逗号分隔）</label><input v-model="newCo.tags" placeholder="外企,扁平,996" /></div>
        <div class="modal-actions">
          <button class="btn" @click="showCreate = false">取消</button>
          <button class="btn btn-primary" :disabled="creating" @click="createCompany">
            {{ creating ? '创建中…' : '创建' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.companies-page { padding-top: 8px; }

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
.lead { margin: 8px 0 0; color: var(--text-soft); max-width: 520px; }

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}
.search-bar input { flex: 1; max-width: 480px; }

.hint { text-align: center; color: var(--text-mute); padding: 60px 0; }

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.card {
  cursor: pointer;
  padding: 22px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  transition: all .25s;
}
.card:hover {
  transform: translateY(-3px);
  border-color: var(--primary);
  box-shadow: var(--shadow-md);
}
.card-head {
  display: flex;
  gap: 14px;
  margin-bottom: 16px;
}
.logo-box {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--gradient);
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.title-box { min-width: 0; flex: 1; }
.title-box h3 {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.industry { margin: 0; font-size: 12px; color: var(--text-mute); }

.meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: var(--text-soft);
  margin-bottom: 12px;
}
.meta-item { display: inline-flex; align-items: center; gap: 4px; }

.tag-row { display: flex; gap: 6px; flex-wrap: wrap; }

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

/* Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, .5);
  backdrop-filter: blur(4px);
  z-index: 300;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal {
  background: var(--bg-elev);
  padding: 28px;
  border-radius: var(--radius);
  width: 100%;
  max-width: 440px;
  box-shadow: var(--shadow-lg);
}
.modal h3 {
  margin: 0 0 20px;
  font-size: 18px;
  font-weight: 700;
}
.field { margin-bottom: 14px; }
.field label {
  display: block;
  font-size: 12px;
  color: var(--text-soft);
  margin-bottom: 6px;
  font-weight: 500;
}
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
</style>
