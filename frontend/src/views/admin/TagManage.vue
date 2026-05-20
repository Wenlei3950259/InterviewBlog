<script setup>
import { ref, onMounted } from 'vue'
import { TagApi } from '../../api'

const list = ref([])
const form = ref({ name: '', color: '#6366f1' })

async function load() { list.value = await TagApi.list() }
async function add() {
  if (!form.value.name) return
  await TagApi.create(form.value)
  form.value = { name: '', color: '#6366f1' }
  load()
}
async function remove(id) {
  if (!confirm('确认删除？')) return
  await TagApi.delete(id)
  load()
}
onMounted(load)
</script>

<template>
  <div>
    <h2>标签管理</h2>
    <div class="card form">
      <input v-model="form.name" placeholder="标签名" />
      <input v-model="form.color" type="color" style="width:60px;padding:4px" />
      <button class="btn btn-primary" @click="add">添加</button>
    </div>
    <div class="card cloud">
      <div v-for="t in list" :key="t.id" class="tag-item" :style="{ background: (t.color || '#6366f1') + '22', color: t.color || '#6366f1' }">
        # {{ t.name }}
        <button class="x" @click="remove(t.id)">×</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
h2 { margin: 0 0 16px; }
.form { padding: 16px; display: flex; gap: 8px; margin-bottom: 16px; }
.cloud { padding: 24px; display: flex; flex-wrap: wrap; gap: 10px; }
.tag-item {
  padding: 6px 8px 6px 14px;
  border-radius: 30px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.x {
  background: rgba(0,0,0,.1);
  border: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  font-size: 14px;
  line-height: 1;
}
</style>
