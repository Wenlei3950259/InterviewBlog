<script setup>
import { ref, onMounted } from 'vue'
import { TagApi } from '../api'

const tags = ref([])
onMounted(async () => { tags.value = await TagApi.list() })
</script>

<template>
  <div class="container">
    <h1>🏷 标签云</h1>
    <p class="sub">点击标签，过滤相关文章</p>
    <div class="cloud card">
      <router-link v-for="t in tags" :key="t.id" :to="`/posts?tagId=${t.id}`" class="tag-big" :style="{ background: (t.color || '#6366f1') + '22', color: t.color || '#6366f1' }">
        # {{ t.name }}
      </router-link>
    </div>
  </div>
</template>

<style scoped>
h1 { font-size: 32px; margin-bottom: 4px; }
.sub { color: var(--text-mute); margin-bottom: 30px; }
.cloud { padding: 32px; display: flex; flex-wrap: wrap; gap: 12px; }
.tag-big {
  padding: 8px 18px;
  border-radius: 30px;
  font-size: 15px;
  font-weight: 600;
  transition: transform .2s;
}
.tag-big:hover { transform: translateY(-2px) scale(1.05); }
</style>
