<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { PostApi, CategoryApi, TagApi, StatsApi } from '../api'
import PostCard from '../components/PostCard.vue'

const router = useRouter()
const posts = ref([])
const hot = ref([])
const categories = ref([])
const tags = ref([])
const stats = ref({})
const loading = ref(true)

function openAi() {
  window.dispatchEvent(new CustomEvent('open-ai-chat', { detail: { scene: 'CHAT' } }))
}

onMounted(async () => {
  try {
    const [list, hotList, cats, tagList, st] = await Promise.all([
      PostApi.list({ page: 1, size: 6 }),
      PostApi.hot(),
      CategoryApi.list(),
      TagApi.list(),
      StatsApi.get()
    ])
    posts.value = list.records
    hot.value = hotList
    categories.value = cats
    tags.value = tagList
    stats.value = st
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <!-- Hero -->
  <section class="hero">
    <div class="container hero-inner">
      <div class="badge">✨ 开发者的求职博客 + AI 助手</div>
      <h1 class="title">
        把每一次面试，<br/>
        <span class="gradient-text">变成可复盘的资产</span>
      </h1>
      <p class="subtitle">写技术博客 · 记录面经 · AI 模拟面试 · 公司情报 — 一个开源的求职 ALL-IN-ONE 平台。</p>
      <div class="cta">
        <button class="btn btn-primary" @click="router.push('/interviews')">📝 记录面试 →</button>
        <button class="btn" @click="router.push('/posts')">阅读文章</button>
      </div>
      <div class="stats">
        <div class="stat"><div class="num">{{ stats.posts || 0 }}</div><div class="lbl">文章</div></div>
        <div class="stat"><div class="num">{{ stats.categories || 0 }}</div><div class="lbl">分类</div></div>
        <div class="stat"><div class="num">{{ stats.tags || 0 }}</div><div class="lbl">标签</div></div>
        <div class="stat"><div class="num">{{ stats.views || 0 }}</div><div class="lbl">阅读</div></div>
      </div>
    </div>
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
  </section>

  <!-- 功能入口 -->
  <section class="container section feature-section">
    <div class="feature-grid">
      <router-link to="/interviews" class="feature-card">
        <div class="feat-num">01</div>
        <h3>面试记录</h3>
        <p>私密 timeline 记录每次面试，统计通过率、复用题目</p>
        <span class="feat-link">开始记录 →</span>
      </router-link>
      <button class="feature-card feature-ai" @click="openAi">
        <div class="feat-num">02</div>
        <h3>AI 求职助手</h3>
        <p>DeepSeek 驱动 · 模拟面试 · 技术讲解 · 简历优化</p>
        <span class="feat-link">立即使用 →</span>
      </button>
      <router-link to="/companies" class="feature-card">
        <div class="feat-num">03</div>
        <h3>公司情报</h3>
        <p>工商档案 + 面经聚合 + AI 分析，看清你要去的公司</p>
        <span class="feat-link">浏览公司 →</span>
      </router-link>
    </div>
  </section>

  <!-- 最新文章 -->
  <section class="container section">
    <div class="section-head">
      <h2>📝 最新文章</h2>
      <router-link to="/posts" class="more">查看全部 →</router-link>
    </div>
    <div v-if="loading" class="loading">加载中…</div>
    <div v-else class="grid">
      <PostCard v-for="p in posts" :key="p.id" :post="p" class="fade-enter" />
    </div>
  </section>

  <!-- 热门 + 分类 -->
  <section class="container section two-col">
    <div>
      <div class="section-head"><h2>🔥 热门阅读</h2></div>
      <div class="hot-list card">
        <router-link v-for="(p,i) in hot" :key="p.id" :to="`/post/${p.id}`" class="hot-item">
          <span class="rank" :class="'rank-'+(i+1)">{{ i+1 }}</span>
          <div class="hot-body">
            <div class="hot-title">{{ p.title }}</div>
            <div class="hot-meta">👁 {{ p.views }} · ❤ {{ p.likes }}</div>
          </div>
        </router-link>
      </div>
    </div>

    <div>
      <div class="section-head"><h2>🗂 分类导览</h2></div>
      <div class="cat-grid">
        <router-link v-for="c in categories" :key="c.id" :to="`/posts?categoryId=${c.id}`" class="cat-card card">
          <div class="cat-icon">{{ c.icon || '📁' }}</div>
          <div class="cat-name">{{ c.name }}</div>
          <div class="cat-desc">{{ c.description }}</div>
        </router-link>
      </div>
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  margin: -32px 0 40px;
  padding: 80px 0 100px;
  background: var(--gradient-soft);
  overflow: hidden;
}
.hero-inner { position: relative; z-index: 2; text-align: center; }
.badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  font-size: 13px;
  color: var(--text-soft);
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}
.title {
  font-size: clamp(32px, 5vw, 56px);
  line-height: 1.2;
  font-weight: 800;
  margin: 0 0 20px;
  letter-spacing: -0.02em;
}
.subtitle {
  color: var(--text-soft);
  font-size: 17px;
  margin: 0 auto 32px;
  max-width: 640px;
}
.cta { display: flex; gap: 12px; justify-content: center; flex-wrap: wrap; }
.stats {
  margin-top: 56px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  max-width: 720px;
  margin-left: auto;
  margin-right: auto;
}
.stat {
  background: var(--bg-elev);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 16px;
  box-shadow: var(--shadow-sm);
}
.num {
  font-size: 28px;
  font-weight: 800;
  background: var(--gradient);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.lbl { color: var(--text-mute); font-size: 13px; }

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: .4;
  pointer-events: none;
}
.orb-1 { width: 380px; height: 380px; background: #6366f1; top: -120px; left: -100px; }
.orb-2 { width: 380px; height: 380px; background: #ec4899; bottom: -120px; right: -100px; }

.section { margin-bottom: 64px; }
.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.section-head h2 { margin: 0; font-size: 24px; font-weight: 700; }
.more { color: var(--primary); font-size: 14px; font-weight: 500; }
.loading { color: var(--text-mute); padding: 40px; text-align: center; }

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}
@media (max-width: 900px) {
  .two-col { grid-template-columns: 1fr; }
  .stats { grid-template-columns: repeat(2, 1fr); }
}

.hot-list { padding: 8px; }
.hot-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border-radius: 10px;
  transition: background .2s;
}
.hot-item:hover { background: var(--bg-soft); }
.rank {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  background: var(--bg-soft);
  color: var(--text-mute);
  font-size: 13px;
  flex-shrink: 0;
}
.rank-1 { background: linear-gradient(135deg, #ff6b6b, #ee5a52); color: #fff; }
.rank-2 { background: linear-gradient(135deg, #f59e0b, #d97706); color: #fff; }
.rank-3 { background: linear-gradient(135deg, #6366f1, #4f46e5); color: #fff; }
.hot-title {
  font-weight: 500;
  font-size: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.hot-meta { color: var(--text-mute); font-size: 12px; margin-top: 4px; }

.cat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}
.cat-card { padding: 20px; text-align: center; }
.cat-icon { font-size: 36px; margin-bottom: 8px; }
.cat-name { font-weight: 600; margin-bottom: 4px; }
.cat-desc { color: var(--text-mute); font-size: 12px; }

/* ===== 功能入口 ===== */
.feature-section { margin-bottom: 56px; }
.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
@media (max-width: 800px) {
  .feature-grid { grid-template-columns: 1fr; }
}
.feature-card {
  position: relative;
  text-align: left;
  display: block;
  padding: 28px 26px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  cursor: pointer;
  transition: all .25s ease-out;
  overflow: hidden;
  width: 100%;
  font-family: inherit;
  color: var(--text);
}
.feature-card:hover {
  transform: translateY(-4px);
  border-color: var(--primary);
  box-shadow: 0 12px 28px rgba(99, 102, 241, .12);
}
.feature-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background: var(--gradient);
  opacity: 0;
  transition: opacity .25s;
  pointer-events: none;
}
.feature-card:hover::before { opacity: .03; }

.feat-num {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: .2em;
  color: var(--text-mute);
  margin-bottom: 14px;
}
.feature-card h3 {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: -.01em;
}
.feature-card p {
  margin: 0 0 18px;
  font-size: 13px;
  color: var(--text-soft);
  line-height: 1.65;
}
.feat-link {
  display: inline-block;
  font-size: 13px;
  color: var(--primary);
  font-weight: 600;
  transition: transform .2s;
}
.feature-card:hover .feat-link { transform: translateX(4px); }
.feature-ai {
  background: var(--gradient-soft);
}
[data-theme="dark"] .feature-ai {
  background: var(--gradient-soft);
}
</style>
