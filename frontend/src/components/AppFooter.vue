<template>
  <footer class="footer">
    <div class="container inner">
      <div>
        <div class="brand gradient-text">G·Code Blog</div>
        <div class="desc">一个摩登的开发者博客 — 分享代码与生活</div>
      </div>
      <div class="meta">
        <span>© {{ new Date().getFullYear() }} G·Code</span>
        <span>·</span>
        <span>Built with Vue 3 + Spring Boot</span>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  background: var(--bg-soft);
  border-top: 1px solid var(--border);
  padding: 40px 0;
  margin-top: auto;
}
.inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}
.brand { font-size: 22px; font-weight: 800; }
.desc { color: var(--text-mute); margin-top: 4px; font-size: 14px; }
.meta { display: flex; gap: 8px; color: var(--text-mute); font-size: 13px; }
</style>
