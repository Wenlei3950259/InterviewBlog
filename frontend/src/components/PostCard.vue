<script setup>
import { useRouter } from 'vue-router'
const props = defineProps({ post: Object })
const router = useRouter()
const fmt = (d) => new Date(d).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
</script>

<template>
  <article class="post-card card" @click="router.push(`/post/${post.id}`)">
    <div class="cover" :style="{ backgroundImage: `url(${post.coverImage})` }">
      <div class="cat" v-if="post.category">{{ post.category.name }}</div>
    </div>
    <div class="body">
      <h3 class="title">{{ post.title }}</h3>
      <p class="summary">{{ post.summary }}</p>
      <div class="tags">
        <span v-for="t in post.tags" :key="t.id" class="tag" :style="t.color ? { color: t.color, background: t.color + '22' } : {}">
          # {{ t.name }}
        </span>
      </div>
      <div class="meta">
        <div class="author" v-if="post.author">
          <img :src="post.author.avatar" :alt="post.author.nickname" />
          <span>{{ post.author.nickname }}</span>
        </div>
        <div class="info">
          <span>{{ fmt(post.createdAt) }}</span>
          <span>· 👁 {{ post.views }}</span>
          <span>· ❤ {{ post.likes }}</span>
        </div>
      </div>
    </div>
  </article>
</template>

<style scoped>
.post-card {
  cursor: pointer;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.cover {
  height: 180px;
  background-size: cover;
  background-position: center;
  position: relative;
}
.cat {
  position: absolute;
  top: 12px; left: 12px;
  padding: 4px 12px;
  background: rgba(255,255,255,.92);
  color: #0f172a;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}
.body { padding: 18px 18px 16px; flex: 1; display: flex; flex-direction: column; }
.title {
  margin: 0 0 8px;
  font-size: 18px;
  line-height: 1.4;
  font-weight: 700;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.summary {
  color: var(--text-soft);
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.tags { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 14px; }
.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid var(--border);
  font-size: 12px;
  color: var(--text-mute);
}
.author { display: flex; align-items: center; gap: 6px; }
.author img { width: 22px; height: 22px; border-radius: 50%; }
.info { display: flex; gap: 4px; }
</style>
