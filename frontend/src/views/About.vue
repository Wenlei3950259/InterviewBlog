<template>
  <div class="container about">
    <div class="hero card">
      <div class="avatar">
        <img src="https://api.dicebear.com/7.x/avataaars/svg?seed=gcode" />
      </div>
      <h1 class="gradient-text">G·Code Blog</h1>
      <p class="tag-line">一个摩登、克制、专注内容的开发者博客</p>
      <div class="links">
        <a href="https://github.com" target="_blank">GitHub</a>
        <a href="mailto:hello@gcode.dev">Email</a>
        <a href="#">RSS</a>
      </div>
    </div>

    <div class="grid">
      <div class="card box">
        <div class="ico">⚡</div>
        <h3>技术栈</h3>
        <p>前端 Vue 3 + Vite + Pinia + Vue Router；后端 Spring Boot 3 + Spring Security + JPA + JWT。</p>
      </div>
      <div class="card box">
        <div class="ico">🎨</div>
        <h3>设计</h3>
        <p>克制的色彩、舒适的排版、流畅的交互。深色模式、磨砂导航、渐变高光，一个都不能少。</p>
      </div>
      <div class="card box">
        <div class="ico">🛠</div>
        <h3>功能</h3>
        <p>文章 / 分类 / 标签 / 归档 / 评论 / 搜索 / 点赞 / 用户体系 / 后台管理 / Markdown 渲染。</p>
      </div>
      <div class="card box">
        <div class="ico">💖</div>
        <h3>初衷</h3>
        <p>记录、分享、被看见。<br/>愿你也能写下属于自己的代码与思考。</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.about { max-width: 900px; }
.hero {
  text-align: center;
  padding: 50px 30px;
  margin-bottom: 28px;
  background: var(--gradient-soft);
}
.avatar img { width: 96px; height: 96px; border-radius: 50%; border: 4px solid var(--bg-elev); box-shadow: var(--shadow-md); }
.hero h1 { font-size: 40px; margin: 16px 0 4px; }
.tag-line { color: var(--text-soft); font-size: 16px; }
.links { margin-top: 20px; display: flex; justify-content: center; gap: 18px; }
.links a {
  padding: 8px 16px;
  border-radius: 20px;
  background: var(--bg-elev);
  border: 1px solid var(--border);
  font-size: 14px;
}
.links a:hover { color: var(--primary); }

.grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 18px; }
@media (max-width: 700px) { .grid { grid-template-columns: 1fr; } }
.box { padding: 24px; }
.ico { font-size: 28px; margin-bottom: 8px; }
.box h3 { margin: 0 0 8px; font-size: 18px; }
.box p { color: var(--text-soft); font-size: 14px; line-height: 1.7; margin: 0; }
</style>
