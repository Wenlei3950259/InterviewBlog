<script setup>
import { ref, onMounted, computed } from 'vue'
import { PostApi } from '../api'

const posts = ref([])
onMounted(async () => { posts.value = await PostApi.archive() })

const grouped = computed(() => {
  const map = {}
  posts.value.forEach(p => {
    const ym = new Date(p.createdAt).toISOString().slice(0, 7)
    if (!map[ym]) map[ym] = []
    map[ym].push(p)
  })
  return Object.entries(map).sort(([a], [b]) => b.localeCompare(a))
})

const fmt = d => new Date(d).toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
</script>

<template>
  <div class="container">
    <h1>📅 归档</h1>
    <p class="sub">共 {{ posts.length }} 篇，按时间倒序</p>
    <div class="card archive">
      <div v-for="[ym, list] in grouped" :key="ym" class="group">
        <div class="ym">{{ ym }}</div>
        <ul>
          <li v-for="p in list" :key="p.id">
            <span class="date">{{ fmt(p.createdAt) }}</span>
            <router-link :to="`/post/${p.id}`" class="t">{{ p.title }}</router-link>
            <span class="views">👁 {{ p.views }}</span>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<style scoped>
h1 { font-size: 32px; margin-bottom: 4px; }
.sub { color: var(--text-mute); margin-bottom: 30px; }
.archive { padding: 28px 36px; }
.group { padding: 12px 0; border-bottom: 1px solid var(--border); }
.group:last-child { border-bottom: none; }
.ym {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 12px;
  background: var(--gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
ul { list-style: none; padding: 0; margin: 0; }
li {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
  font-size: 15px;
}
.date { color: var(--text-mute); font-family: 'JetBrains Mono', monospace; font-size: 13px; flex-shrink: 0; }
.t { flex: 1; }
.t:hover { color: var(--primary); }
.views { color: var(--text-mute); font-size: 12px; }
</style>
