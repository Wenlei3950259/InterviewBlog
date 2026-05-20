<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { marked } from 'marked'
import { PostApi, CategoryApi, TagApi } from '../../api'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)

const form = ref({
  title: '',
  summary: '',
  coverImage: '',
  content: '# 在这里开始写作...\n\n用 Markdown 让你的内容会发光 ✨',
  categoryId: null,
  tagIds: []
})
const cats = ref([])
const tags = ref([])
const saving = ref(false)
const html = computed(() => marked.parse(form.value.content || ''))

onMounted(async () => {
  cats.value = await CategoryApi.list()
  tags.value = await TagApi.list()
  if (isEdit.value) {
    const p = await PostApi.detail(route.params.id)
    form.value.title = p.title
    form.value.summary = p.summary
    form.value.coverImage = p.coverImage
    form.value.content = p.content
    form.value.categoryId = p.category?.id || null
    form.value.tagIds = p.tags.map(t => t.id)
  }
})

function toggleTag(id) {
  const i = form.value.tagIds.indexOf(id)
  if (i >= 0) form.value.tagIds.splice(i, 1)
  else form.value.tagIds.push(id)
}

async function save() {
  if (!form.value.title) return alert('请填写标题')
  saving.value = true
  try {
    if (isEdit.value) await PostApi.update(route.params.id, form.value)
    else await PostApi.create(form.value)
    router.push('/admin/posts')
  } catch (e) {
    alert(e.message)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div>
    <div class="head">
      <h2>{{ isEdit ? '编辑文章' : '写文章' }}</h2>
      <div>
        <button class="btn" @click="router.push('/admin/posts')">取消</button>
        <button class="btn btn-primary" :disabled="saving" @click="save">{{ saving ? '保存中…' : '保存' }}</button>
      </div>
    </div>

    <div class="grid">
      <div class="card pane">
        <input v-model="form.title" placeholder="文章标题" class="title-input" />
        <input v-model="form.summary" placeholder="摘要（一句话介绍）" />
        <input v-model="form.coverImage" placeholder="封面图 URL（可选）" />

        <div class="row">
          <label>分类：</label>
          <select v-model="form.categoryId">
            <option :value="null">— 选择分类 —</option>
            <option v-for="c in cats" :key="c.id" :value="c.id">{{ c.icon }} {{ c.name }}</option>
          </select>
        </div>

        <div>
          <label>标签：</label>
          <div class="tags">
            <button v-for="t in tags" :key="t.id" type="button"
                    class="tag-btn" :class="{ active: form.tagIds.includes(t.id) }"
                    :style="form.tagIds.includes(t.id) ? { background: t.color || '#6366f1', color: '#fff', borderColor: 'transparent' } : {}"
                    @click="toggleTag(t.id)">
              # {{ t.name }}
            </button>
          </div>
        </div>

        <textarea v-model="form.content" rows="20" placeholder="支持 Markdown" class="md"></textarea>
      </div>

      <div class="card pane preview">
        <div class="preview-head">实时预览</div>
        <div class="markdown-body" v-html="html"></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.head h2 { margin: 0; }
.head .btn { margin-left: 8px; }
.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
@media (max-width: 1100px) { .grid { grid-template-columns: 1fr; } }
.pane { padding: 20px; display: flex; flex-direction: column; gap: 12px; }
.title-input { font-size: 20px; font-weight: 600; }
.row { display: flex; align-items: center; gap: 8px; }
.row label { white-space: nowrap; color: var(--text-soft); font-size: 14px; }
.tags { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 6px; }
.tag-btn {
  padding: 5px 12px;
  border-radius: 20px;
  border: 1px solid var(--border);
  background: var(--bg-elev);
  font-size: 12px;
  color: var(--text-soft);
}
.md { font-family: 'JetBrains Mono', monospace; font-size: 14px; line-height: 1.7; resize: vertical; }
.preview { background: var(--bg-soft); }
.preview-head { font-size: 13px; color: var(--text-mute); margin-bottom: 6px; }
</style>
