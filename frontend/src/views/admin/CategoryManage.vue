<script setup>
import { ref, onMounted } from 'vue'
import { CategoryApi } from '../../api'

const list = ref([])
const form = ref({ name: '', description: '', icon: '📁' })

async function load() { list.value = await CategoryApi.list() }
async function add() {
  if (!form.value.name) return
  await CategoryApi.create(form.value)
  form.value = { name: '', description: '', icon: '📁' }
  load()
}
async function remove(id) {
  if (!confirm('确认删除？')) return
  await CategoryApi.delete(id)
  load()
}
onMounted(load)
</script>

<template>
  <div>
    <h2>分类管理</h2>
    <div class="card form">
      <input v-model="form.icon" placeholder="emoji" style="width:80px" />
      <input v-model="form.name" placeholder="分类名" />
      <input v-model="form.description" placeholder="描述" />
      <button class="btn btn-primary" @click="add">添加</button>
    </div>
    <div class="card list">
      <div v-for="c in list" :key="c.id" class="item">
        <span class="ic">{{ c.icon }}</span>
        <div class="info">
          <div class="n">{{ c.name }}</div>
          <div class="d">{{ c.description }}</div>
        </div>
        <button class="link danger" @click="remove(c.id)">删除</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
h2 { margin: 0 0 16px; }
.form { padding: 16px; display: flex; gap: 8px; margin-bottom: 16px; }
.list { padding: 8px; }
.item { display: flex; align-items: center; gap: 12px; padding: 12px; border-radius: 10px; }
.item:hover { background: var(--bg-soft); }
.ic { font-size: 24px; }
.info { flex: 1; }
.n { font-weight: 600; }
.d { color: var(--text-mute); font-size: 13px; }
.link { background: none; border: none; color: var(--accent); }
</style>
