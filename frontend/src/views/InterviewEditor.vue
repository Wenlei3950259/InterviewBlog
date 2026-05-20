<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { InterviewApi } from '../api/interview'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const isEdit = computed(() => !!route.params.id)
const saving = ref(false)
const error = ref('')

const form = ref({
  company: '',
  position: '',
  level: '',
  round: '一面',
  interviewDate: new Date().toISOString().slice(0, 10),
  duration: 60,
  channel: '官网',
  result: 'PENDING',
  difficulty: 3,
  mood: '',
  feedback: '',
  questions: '',
  summary: '',
  isPublic: false
})

const ROUND_OPTIONS = ['一面', '二面', '三面', '四面', 'HR面', '终面', '加面']
const CHANNEL_OPTIONS = ['内推', '官网', '猎头', '招聘网站', '校招', '其他']
const RESULT_OPTIONS = [
  { v: 'PENDING',  l: '等通知' },
  { v: 'PASSED',   l: '通过' },
  { v: 'FAILED',   l: '挂了' },
  { v: 'OFFER',    l: 'Offer' },
  { v: 'WITHDRAW', l: '撤回' }
]
const MOOD_OPTIONS = ['🚀 顺利', '😐 一般', '😅 紧张', '😩 翻车', '🤔 复杂']

onMounted(async () => {
  if (!auth.isLogin) {
    router.replace('/login?redirect=' + route.fullPath)
    return
  }
  if (isEdit.value) {
    try {
      const data = await InterviewApi.detail(Number(route.params.id))
      form.value = {
        ...form.value,
        ...data,
        interviewDate: data.interviewDate ? String(data.interviewDate).slice(0, 10) : ''
      }
    } catch (e) {
      error.value = e.message
    }
  }
})

async function save() {
  if (!form.value.company.trim()) { error.value = '请填写公司名称'; return }
  if (!form.value.position.trim()) { error.value = '请填写岗位'; return }
  saving.value = true
  error.value = ''
  try {
    if (isEdit.value) {
      await InterviewApi.update(Number(route.params.id), form.value)
      router.push(`/interviews/${route.params.id}`)
    } else {
      const id = await InterviewApi.create(form.value)
      router.push(`/interviews/${id}`)
    }
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="container editor-page">
    <div class="editor-head">
      <p class="eyebrow">{{ isEdit ? '编辑记录' : '新建记录' }}</p>
      <h1>{{ form.company || '一次新的面试' }}</h1>
      <p class="lead">把过程、题目、反馈都记下来 —— 复盘是最好的训练。</p>
    </div>

    <div v-if="error" class="alert">{{ error }}</div>

    <form class="form-grid" @submit.prevent="save">
      <!-- 主信息 -->
      <section class="block block-full">
        <div class="field-row">
          <div class="field">
            <label>公司 *</label>
            <input v-model="form.company" placeholder="如 字节跳动" />
          </div>
          <div class="field">
            <label>岗位 *</label>
            <input v-model="form.position" placeholder="如 Java 后端开发" />
          </div>
          <div class="field">
            <label>级别</label>
            <input v-model="form.level" placeholder="如 P5 / 校招 / 高级" />
          </div>
        </div>
      </section>

      <section class="block">
        <h3>面试详情</h3>
        <div class="field"><label>轮次</label>
          <select v-model="form.round">
            <option v-for="r in ROUND_OPTIONS" :key="r" :value="r">{{ r }}</option>
          </select>
        </div>
        <div class="field"><label>渠道</label>
          <select v-model="form.channel">
            <option v-for="c in CHANNEL_OPTIONS" :key="c" :value="c">{{ c }}</option>
          </select>
        </div>
        <div class="field-row">
          <div class="field"><label>日期</label>
            <input type="date" v-model="form.interviewDate" />
          </div>
          <div class="field"><label>时长（分钟）</label>
            <input type="number" v-model.number="form.duration" min="0" />
          </div>
        </div>
      </section>

      <section class="block">
        <h3>评价与结果</h3>
        <div class="field"><label>结果</label>
          <select v-model="form.result">
            <option v-for="r in RESULT_OPTIONS" :key="r.v" :value="r.v">{{ r.l }}</option>
          </select>
        </div>
        <div class="field"><label>难度 ({{ form.difficulty }} / 5)</label>
          <input type="range" min="1" max="5" v-model.number="form.difficulty" class="slider" />
        </div>
        <div class="field"><label>心情</label>
          <div class="mood-options">
            <button type="button" v-for="m in MOOD_OPTIONS" :key="m"
                    class="mood-btn" :class="{ active: form.mood === m }"
                    @click="form.mood = form.mood === m ? '' : m">{{ m }}</button>
          </div>
        </div>
      </section>

      <section class="block block-full">
        <h3>题目记录</h3>
        <p class="hint-text">建议格式：每题一行，Q: 题目 / A: 自答 / 标准答案可后续用 AI 补全</p>
        <textarea v-model="form.questions" rows="8"
                  placeholder="Q1: 介绍下你对 Spring IoC 的理解&#10;A1: ..."></textarea>
      </section>

      <section class="block block-full">
        <h3>面试官反馈</h3>
        <textarea v-model="form.feedback" rows="4" placeholder="对方如何评价你？有哪些建议？"></textarea>
      </section>

      <section class="block block-full">
        <h3>个人复盘</h3>
        <textarea v-model="form.summary" rows="6" placeholder="哪里答得好？哪里翻车？下次怎么改进？"></textarea>
      </section>

      <section class="block block-full publish-row">
        <label class="toggle">
          <input type="checkbox" v-model="form.isPublic" />
          <span class="toggle-track"><span class="toggle-thumb"></span></span>
          <div class="toggle-info">
            <strong>公开为面经</strong>
            <span>开启后所有人可见，关闭则仅自己可见</span>
          </div>
        </label>

        <div class="actions">
          <button type="button" class="btn" @click="router.back()">取消</button>
          <button type="submit" class="btn btn-primary" :disabled="saving">
            {{ saving ? '保存中…' : isEdit ? '保存修改' : '创建记录' }}
          </button>
        </div>
      </section>
    </form>
  </div>
</template>

<style scoped>
.editor-page { padding-top: 8px; max-width: 920px; }

.editor-head {
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border);
}
.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: .18em;
  text-transform: uppercase;
  color: var(--primary);
  font-weight: 600;
}
.editor-head h1 {
  margin: 0;
  font-size: clamp(24px, 4vw, 34px);
  font-weight: 800;
  letter-spacing: -.02em;
}
.lead { color: var(--text-soft); margin: 8px 0 0; }

.alert {
  background: rgba(244, 63, 94, .1);
  color: #e11d48;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}
.block-full { grid-column: 1 / -1; }
@media (max-width: 700px) {
  .form-grid { grid-template-columns: 1fr; }
}

.block {
  padding: 22px 24px;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  background: var(--bg-elev);
}
.block h3 {
  margin: 0 0 18px;
  font-size: 12px;
  letter-spacing: .15em;
  text-transform: uppercase;
  color: var(--text-mute);
  font-weight: 600;
}

.field { margin-bottom: 16px; }
.field:last-child { margin-bottom: 0; }
.field label {
  display: block;
  font-size: 13px;
  color: var(--text-soft);
  margin-bottom: 6px;
  font-weight: 500;
}
.field-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 14px;
}

.hint-text {
  font-size: 12px;
  color: var(--text-mute);
  margin: -12px 0 12px;
}

.slider {
  width: 100%;
  height: 4px;
  padding: 0;
  background: var(--border);
  -webkit-appearance: none;
  appearance: none;
  border-radius: 2px;
}
.slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--primary);
  cursor: pointer;
}

.mood-options { display: flex; gap: 8px; flex-wrap: wrap; }
.mood-btn {
  padding: 6px 14px;
  border-radius: 20px;
  border: 1px solid var(--border);
  background: var(--bg-elev);
  color: var(--text-soft);
  font-size: 13px;
}
.mood-btn:hover { color: var(--text); }
.mood-btn.active {
  border-color: var(--primary);
  background: var(--primary-soft);
  color: var(--primary);
  font-weight: 600;
}

textarea {
  font-family: 'JetBrains Mono', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.7;
  resize: vertical;
}

.publish-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}
.toggle {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
}
.toggle input { display: none; }
.toggle-track {
  position: relative;
  width: 42px;
  height: 24px;
  background: var(--border);
  border-radius: 30px;
  transition: background .2s;
  flex-shrink: 0;
}
.toggle-thumb {
  position: absolute;
  top: 3px; left: 3px;
  width: 18px; height: 18px;
  background: #fff;
  border-radius: 50%;
  transition: transform .2s;
  box-shadow: var(--shadow-sm);
}
.toggle input:checked + .toggle-track { background: var(--primary); }
.toggle input:checked + .toggle-track .toggle-thumb { transform: translateX(18px); }

.toggle-info { display: flex; flex-direction: column; line-height: 1.3; }
.toggle-info strong { font-size: 14px; color: var(--text); }
.toggle-info span { font-size: 12px; color: var(--text-mute); }

.actions { display: flex; gap: 12px; }
</style>
