<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { AuthApi } from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const tab = ref('login')
const form = ref({ username: '', password: '', nickname: '' })
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    if (tab.value === 'login') {
      const data = await AuthApi.login({ username: form.value.username, password: form.value.password })
      auth.setAuth(data.token, data.user)
      router.push(route.query.redirect || '/')
    } else {
      await AuthApi.register(form.value)
      tab.value = 'login'
      error.value = '注册成功，请登录'
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-wrap">
    <div class="card box">
      <h1 class="gradient-text">{{ tab === 'login' ? '欢迎回来' : '加入我们' }}</h1>
      <p class="sub">{{ tab === 'login' ? '登录后可点赞、评论与管理内容' : '注册一个账号，开始你的旅程' }}</p>

      <div class="tabs">
        <button :class="{ active: tab==='login' }" @click="tab='login'">登录</button>
        <button :class="{ active: tab==='register' }" @click="tab='register'">注册</button>
      </div>

      <div class="form">
        <input v-model="form.username" placeholder="用户名" />
        <input v-if="tab==='register'" v-model="form.nickname" placeholder="昵称（可选）" />
        <input v-model="form.password" type="password" placeholder="密码" @keyup.enter="submit" />
        <div v-if="error" class="error">{{ error }}</div>
        <button class="btn btn-primary submit" :disabled="loading" @click="submit">
          {{ loading ? '处理中…' : (tab==='login' ? '登录' : '注册') }}
        </button>
      </div>

      <div class="hint">
        <strong>试用账号：</strong>
        admin / admin123（管理员） · user / user123（普通用户）
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-wrap {
  display: flex;
  justify-content: center;
  padding: 40px 20px;
}
.box {
  width: 100%;
  max-width: 420px;
  padding: 36px 32px;
}
h1 { font-size: 28px; margin: 0 0 6px; }
.sub { color: var(--text-soft); margin-bottom: 20px; font-size: 14px; }

.tabs {
  display: flex;
  background: var(--bg-soft);
  border-radius: 10px;
  padding: 4px;
  margin-bottom: 20px;
}
.tabs button {
  flex: 1;
  padding: 8px;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: var(--text-mute);
  font-weight: 500;
  font-size: 14px;
}
.tabs button.active {
  background: var(--bg-elev);
  color: var(--text);
  box-shadow: var(--shadow-sm);
}

.form { display: flex; flex-direction: column; gap: 12px; }
.error { color: var(--accent); font-size: 13px; padding: 8px 12px; background: #fee2e2; border-radius: 8px; }
[data-theme="dark"] .error { background: #3f1d1d; }
.submit { justify-content: center; padding: 12px; font-size: 15px; }

.hint {
  margin-top: 22px;
  padding: 12px;
  background: var(--primary-soft);
  border-radius: 10px;
  font-size: 12px;
  color: var(--text-soft);
  line-height: 1.6;
}
</style>
