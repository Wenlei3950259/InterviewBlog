<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { PostApi, CategoryApi } from '../api'
import PostCard from '../components/PostCard.vue'

const route = useRoute()
const router = useRouter()
const posts = ref([])
const total = ref(0)
const page = ref(1)
const size = 9
const keyword = ref(route.query.keyword || '')
const categoryId = ref(route.query.categoryId ? Number(route.query.categoryId) : null)
const tagId = ref(route.query.tagId ? Number(route.query.tagId) : null)
const categories = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await PostApi.list({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      tagId: tagId.value || undefined
    })
    posts.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  categories.value = await CategoryApi.list()
  load()
})

watch(() => route.query, () => {
  keyword.value = route.query.keyword || ''
  categoryId.value = route.query.categoryId ? Number(route.query.categoryId) : null
  tagId.value = route.query.tagId ? Number(route.query.tagId) : null
  page.value = 1
  load()
})

function search() {
  page.value = 1
  router.push({ path: '/posts', query: { keyword: keyword.value || undefined, categoryId: categoryId.value || undefined } })
}

function pickCat(id) {
  categoryId.value = categoryId.value === id ? null : id
  router.push({ path: '/posts', query: { categoryId: categoryId.value || undefined } })
}

function go(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<template>
  <div class="container">
    <div class="head">
      <h1>📚 全部文章</h1>
      <div class="search">
        <input v-model="keyword" placeholder="搜索文章标题或摘要…" @keyup.enter="search" />
        <button class="btn btn-primary" @click="search">搜索</button>
      </div>
    </div>

    <div class="filter">
      <button class="chip" :class="{ active: !categoryId }" @click="pickCat(null)">全部</button>
      <button v-for="c in categories" :key="c.id" class="chip" :class="{ active: categoryId === c.id }" @click="pickCat(c.id)">
        {{ c.icon }} {{ c.name }}
      </button>
    </div>

    <div v-if="loading" class="loading">加载中…</div>
    <div v-else-if="posts.length === 0" class="empty">没有找到匹配的文章 🤔</div>
    <div v-else class="grid">
      <PostCard v-for="p in posts" :key="p.id" :post="p" />
    </div>

    <div class="pager" v-if="total > size">
      <button :disabled="page<=1" @click="go(page-1)">上一页</button>
      <span>第 {{ page }} / {{ Math.ceil(total/size) }} 页</span>
      <button :disabled="page>=Math.ceil(total/size)" @click="go(page+1)">下一页</button>
    </div>
  </div>
</template>

<style scoped>
.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 20px;
}
.head h1 { margin: 0; font-size: 32px; }
.search { display: flex; gap: 8px; }
.search input { width: 300px; }
@media (max-width: 600px) { .search input { width: 100%; } }

.filter { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 24px; }
.chip {
  padding: 8px 16px;
  border-radius: 30px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  font-size: 13px;
  color: var(--text-soft);
  transition: all .2s;
}
.chip:hover { color: var(--text); }
.chip.active {
  background: var(--gradient);
  border-color: transparent;
  color: #fff;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}
.loading, .empty { text-align: center; color: var(--text-mute); padding: 60px; }

.pager {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 20px 0;
}
.pager button {
  padding: 8px 18px;
  border-radius: 8px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  color: var(--text);
}
.pager button:disabled { opacity: .4; cursor: not-allowed; }
</style>
