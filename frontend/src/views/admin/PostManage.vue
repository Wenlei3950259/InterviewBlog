<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { PostApi } from '../../api'

const router = useRouter()
const posts = ref([])
const loading = ref(true)

async function load() {
  loading.value = true
  const data = await PostApi.list({ page: 1, size: 100 })
  posts.value = data.records
  loading.value = false
}

async function remove(id) {
  if (!confirm('确认删除该文章？')) return
  await PostApi.delete(id)
  load()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="head">
      <h2>文章管理</h2>
      <button class="btn btn-primary" @click="router.push('/admin/posts/new')">+ 写文章</button>
    </div>
    <div class="card table-wrap" v-if="!loading">
      <table>
        <thead>
          <tr>
            <th>标题</th>
            <th>分类</th>
            <th>👁</th>
            <th>❤</th>
            <th>时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in posts" :key="p.id">
            <td class="t">{{ p.title }}</td>
            <td>{{ p.category?.name }}</td>
            <td>{{ p.views }}</td>
            <td>{{ p.likes }}</td>
            <td>{{ new Date(p.createdAt).toLocaleDateString() }}</td>
            <td>
              <button class="link" @click="router.push(`/admin/posts/edit/${p.id}`)">编辑</button>
              <button class="link danger" @click="remove(p.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
h2 { margin: 0; }
.table-wrap { padding: 0; overflow-x: auto; }
table { width: 100%; border-collapse: collapse; font-size: 14px; }
th, td { padding: 14px 16px; text-align: left; }
thead th { background: var(--bg-soft); color: var(--text-soft); font-weight: 600; font-size: 13px; border-bottom: 1px solid var(--border); }
tbody tr { border-bottom: 1px solid var(--border); }
tbody tr:hover { background: var(--bg-soft); }
td.t { max-width: 320px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.link { background: none; border: none; color: var(--primary); margin-right: 8px; }
.link.danger { color: var(--accent); }
</style>
