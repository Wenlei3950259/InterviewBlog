<script setup>
import { ref, onMounted } from 'vue'
import { CategoryApi } from '../api'

const cats = ref([])
onMounted(async () => { cats.value = await CategoryApi.list() })
</script>

<template>
  <div class="container">
    <h1>🗂 分类</h1>
    <p class="sub">浏览所有分类，找到你感兴趣的内容</p>
    <div class="grid">
      <router-link v-for="c in cats" :key="c.id" :to="`/posts?categoryId=${c.id}`" class="card item">
        <div class="icon">{{ c.icon || '📁' }}</div>
        <div class="name">{{ c.name }}</div>
        <div class="desc">{{ c.description }}</div>
      </router-link>
    </div>
  </div>
</template>

<style scoped>
h1 { font-size: 32px; margin-bottom: 4px; }
.sub { color: var(--text-mute); margin-bottom: 30px; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 18px; }
.item { padding: 28px; text-align: center; }
.icon { font-size: 44px; margin-bottom: 12px; }
.name { font-size: 18px; font-weight: 600; margin-bottom: 4px; }
.desc { color: var(--text-mute); font-size: 13px; }
</style>
