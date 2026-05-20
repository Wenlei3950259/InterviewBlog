<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="admin-layout">
    <aside class="side">
      <div class="logo gradient-text">⚙️ 控制台</div>
      <nav>
        <router-link to="/admin/posts">📝 文章管理</router-link>
        <router-link to="/admin/posts/new">✏️ 写文章</router-link>
        <router-link to="/admin/categories">🗂 分类管理</router-link>
        <router-link to="/admin/tags">🏷 标签管理</router-link>
        <a @click="router.push('/')">← 返回前台</a>
      </nav>
    </aside>
    <section class="content">
      <router-view />
    </section>
  </div>
</template>

<style scoped>
.admin-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 24px;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}
.side {
  background: var(--bg-elev);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 20px;
  align-self: start;
  position: sticky;
  top: 88px;
}
.logo { font-weight: 800; font-size: 18px; margin-bottom: 16px; }
nav { display: flex; flex-direction: column; gap: 4px; }
nav a {
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-soft);
  cursor: pointer;
}
nav a:hover { background: var(--bg-soft); color: var(--text); }
nav a.router-link-active { background: var(--primary-soft); color: var(--primary); font-weight: 600; }
.content { min-width: 0; }
@media (max-width: 800px) {
  .admin-layout { grid-template-columns: 1fr; }
  .side { position: static; }
}
</style>
