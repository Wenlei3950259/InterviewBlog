<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { marked } from 'marked'
import { PostApi, CommentApi } from '../api'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const auth = useAuthStore()
const post = ref(null)
const comments = ref([])
const loading = ref(true)
const newComment = ref('')
const guestName = ref('')
const submitting = ref(false)
const liked = ref(false)

const html = computed(() => post.value ? marked.parse(post.value.content) : '')

async function load() {
  loading.value = true
  try {
    post.value = await PostApi.detail(route.params.id)
    comments.value = await CommentApi.listByPost(route.params.id)
  } finally {
    loading.value = false
  }
}

async function like() {
  if (liked.value) return
  await PostApi.like(post.value.id)
  post.value.likes++
  liked.value = true
}

async function submitComment() {
  if (!newComment.value.trim()) return
  submitting.value = true
  try {
    const body = { content: newComment.value }
    if (!auth.isLogin) body.guestName = guestName.value || '游客'
    await CommentApi.create(post.value.id, body)
    newComment.value = ''
    comments.value = await CommentApi.listByPost(post.value.id)
  } finally {
    submitting.value = false
  }
}

const fmt = d => new Date(d).toLocaleString('zh-CN')

onMounted(load)
</script>

<template>
  <div v-if="loading" class="loading container">加载中…</div>
  <div v-else-if="post" class="container">
    <article class="article card">
      <div v-if="post.coverImage" class="cover" :style="{ backgroundImage: `url(${post.coverImage})` }"></div>
      <div class="article-body">
        <div class="meta-top">
          <span v-if="post.category" class="tag">{{ post.category.name }}</span>
          <span v-for="t in post.tags" :key="t.id" class="tag" :style="t.color ? { color: t.color, background: t.color + '22' } : {}"># {{ t.name }}</span>
        </div>
        <h1 class="title">{{ post.title }}</h1>
        <div class="meta">
          <div class="author" v-if="post.author">
            <img :src="post.author.avatar" />
            <div>
              <div class="name">{{ post.author.nickname }}</div>
              <div class="date">{{ fmt(post.createdAt) }} · 👁 {{ post.views }}</div>
            </div>
          </div>
        </div>

        <div class="markdown-body" v-html="html"></div>

        <div class="like-wrap">
          <button class="like" :class="{ active: liked }" @click="like">
            <span>❤</span><span>{{ post.likes }}</span>
            <span class="lbl">{{ liked ? '已点赞' : '点个赞' }}</span>
          </button>
        </div>
      </div>
    </article>

    <!-- 评论区 -->
    <section class="comments card">
      <h2>💬 评论 ({{ comments.length }})</h2>
      <div class="comment-form">
        <input v-if="!auth.isLogin" v-model="guestName" placeholder="昵称（可选）" />
        <textarea v-model="newComment" rows="3" placeholder="留下你的想法…"></textarea>
        <div class="form-foot">
          <span class="hint">{{ auth.isLogin ? `以 ${auth.user.nickname} 身份发表` : '游客评论' }}</span>
          <button class="btn btn-primary" :disabled="submitting" @click="submitComment">发表评论</button>
        </div>
      </div>

      <div class="comment-list">
        <div v-if="comments.length === 0" class="empty">还没有评论，做第一个吧！</div>
        <div v-for="c in comments" :key="c.id" class="comment">
          <img :src="c.author.avatar" :alt="c.author.nickname" />
          <div class="c-body">
            <div class="c-head">
              <span class="c-name">{{ c.author.nickname }}</span>
              <span class="c-time">{{ fmt(c.createdAt) }}</span>
            </div>
            <div class="c-content">{{ c.content }}</div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.loading { padding: 80px; text-align: center; color: var(--text-mute); }
.article { overflow: hidden; }
.cover {
  height: 360px;
  background-size: cover;
  background-position: center;
}
.article-body { padding: 40px 48px; }
@media (max-width: 700px) { .article-body { padding: 24px; } .cover { height: 220px; } }
.meta-top { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 14px; }
.title {
  font-size: clamp(28px, 4vw, 40px);
  line-height: 1.2;
  font-weight: 800;
  margin: 0 0 20px;
  letter-spacing: -0.02em;
}
.meta { display: flex; align-items: center; padding-bottom: 24px; border-bottom: 1px solid var(--border); margin-bottom: 24px; }
.author { display: flex; gap: 12px; align-items: center; }
.author img { width: 44px; height: 44px; border-radius: 50%; }
.name { font-weight: 600; }
.date { color: var(--text-mute); font-size: 13px; }

.like-wrap { text-align: center; margin: 40px 0 0; }
.like {
  padding: 14px 32px;
  border-radius: 30px;
  border: 1px solid var(--border);
  background: var(--bg-elev);
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  transition: all .25s;
}
.like:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }
.like.active { background: var(--gradient); color: #fff; border-color: transparent; }
.like .lbl { font-size: 14px; opacity: .8; }

.comments { margin-top: 32px; padding: 32px; }
.comments h2 { margin: 0 0 20px; font-size: 22px; }
.comment-form { display: flex; flex-direction: column; gap: 10px; margin-bottom: 32px; }
.form-foot { display: flex; justify-content: space-between; align-items: center; }
.hint { color: var(--text-mute); font-size: 13px; }

.comment-list { display: flex; flex-direction: column; gap: 20px; }
.empty { color: var(--text-mute); text-align: center; padding: 30px; }
.comment { display: flex; gap: 12px; }
.comment img { width: 38px; height: 38px; border-radius: 50%; flex-shrink: 0; }
.c-body { flex: 1; background: var(--bg-soft); padding: 12px 16px; border-radius: 12px; }
.c-head { display: flex; gap: 10px; align-items: baseline; margin-bottom: 4px; }
.c-name { font-weight: 600; font-size: 14px; }
.c-time { color: var(--text-mute); font-size: 12px; }
.c-content { color: var(--text-soft); font-size: 14px; line-height: 1.6; }
</style>
