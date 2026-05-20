<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useThemeStore } from '../stores/theme'

const router = useRouter()
const auth = useAuthStore()
const theme = useThemeStore()

const scrolled = ref(false)
const menuOpen = ref(false)

const onScroll = () => { scrolled.value = window.scrollY > 10 }
onMounted(() => window.addEventListener('scroll', onScroll))
onUnmounted(() => window.removeEventListener('scroll', onScroll))

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <header class="header" :class="{ scrolled }">
    <div class="container nav">
      <router-link to="/" class="brand">
        <span class="logo">📝</span>
        <span class="brand-text gradient-text">G·Code</span>
      </router-link>

      <nav class="links" :class="{ open: menuOpen }">
        <router-link to="/" @click="menuOpen=false">首页</router-link>
        <router-link to="/posts" @click="menuOpen=false">文章</router-link>
        <router-link to="/interviews" @click="menuOpen=false">面试</router-link>
        <router-link to="/companies" @click="menuOpen=false">公司</router-link>
        <router-link to="/categories" @click="menuOpen=false">分类</router-link>
        <router-link to="/archive" @click="menuOpen=false">归档</router-link>
        <router-link to="/about" @click="menuOpen=false">关于</router-link>
      </nav>

      <div class="actions">
        <button class="icon-btn" @click="theme.toggle()" :title="theme.mode==='dark' ? '切到浅色' : '切到深色'">
          {{ theme.mode === 'dark' ? '☀️' : '🌙' }}
        </button>
        <template v-if="auth.isLogin">
          <router-link v-if="auth.isAdmin" to="/admin" class="btn btn-ghost">控制台</router-link>
          <div class="user">
            <img :src="auth.user.avatar" :alt="auth.user.nickname" />
            <span>{{ auth.user.nickname }}</span>
            <button class="link" @click="logout">退出</button>
          </div>
        </template>
        <router-link v-else to="/login" class="btn btn-primary">登录</router-link>
        <button class="icon-btn mobile" @click="menuOpen = !menuOpen">☰</button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255,255,255,.7);
  backdrop-filter: saturate(180%) blur(16px);
  -webkit-backdrop-filter: saturate(180%) blur(16px);
  border-bottom: 1px solid transparent;
  transition: all .25s;
}
[data-theme="dark"] .header { background: rgba(11,16,32,.7); }
.header.scrolled { border-color: var(--border); box-shadow: var(--shadow-sm); }

.nav {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 32px;
}
.brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 800;
  font-size: 20px;
}
.logo { font-size: 22px; }

.links {
  display: flex;
  gap: 24px;
  flex: 1;
}
.links a {
  font-size: 15px;
  color: var(--text-soft);
  font-weight: 500;
  position: relative;
  padding: 4px 0;
}
.links a:hover { color: var(--text); }
.links a.router-link-exact-active {
  color: var(--text);
}
.links a.router-link-exact-active::after {
  content: '';
  position: absolute;
  left: 0; right: 0; bottom: -4px;
  height: 2px;
  background: var(--gradient);
  border-radius: 2px;
}

.actions { display: flex; align-items: center; gap: 12px; margin-left: auto; }

.icon-btn {
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: var(--bg-elev);
  font-size: 16px;
}
.icon-btn:hover { background: var(--bg-soft); }
.icon-btn.mobile { display: none; }

.user {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 30px;
  border: 1px solid var(--border);
}
.user img { width: 30px; height: 30px; border-radius: 50%; }
.user span { font-size: 14px; }

.link {
  background: none; border: none;
  color: var(--text-mute);
  font-size: 13px;
}
.link:hover { color: var(--accent); }

@media (max-width: 768px) {
  .links {
    display: none;
    position: absolute;
    top: 64px; left: 0; right: 0;
    flex-direction: column;
    background: var(--bg-elev);
    padding: 16px 24px;
    border-bottom: 1px solid var(--border);
  }
  .links.open { display: flex; }
  .icon-btn.mobile { display: inline-flex; }
}
</style>
