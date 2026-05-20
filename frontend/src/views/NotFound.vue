<template>
  <div class="container nf">
    <div class="big">404</div>
    <p>这个页面好像迷路了 🌌</p>
    <router-link class="btn btn-primary" to="/">回到首页</router-link>
  </div>
</template>

<style scoped>
.nf { text-align: center; padding: 100px 20px; }
.big {
  font-size: 120px;
  font-weight: 900;
  background: var(--gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  line-height: 1;
}
p { color: var(--text-mute); margin: 16px 0 28px; }
</style>
