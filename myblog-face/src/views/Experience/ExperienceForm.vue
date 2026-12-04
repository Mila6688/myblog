<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  fetchExperience, createExperience, updateExperience,
  deleteExperience, fetchCategories
} from '../../api.js'

const router = useRouter()
const route = useRoute()
const isEdit = ref(false)
const id = ref(null)
const categories = ref([])
const error = ref('')
const loading = ref(false)

// ★改了：去掉了 year 字段，只留日期；年份保存时从日期自动提取
const form = ref({
  happenedDate: '',
  title: '',
  category: '',
  description: '',
  linkUrl: ''
})

onMounted(async () => {
  try { categories.value = await fetchCategories() } catch (e) {}

  if (route.params.id) {
    isEdit.value = true
    id.value = route.params.id
    try {
      const data = await fetchExperience(id.value)
      form.value = {
        happenedDate: data.happenedDate || '',
        title: data.title,
        category: data.category,
        description: data.description || '',
        linkUrl: data.linkUrl || ''
      }
    } catch (e) { error.value = e.message }
  }
})

async function save() {
  // ★改了：年份校验换成日期校验
  if (!form.value.happenedDate) { error.value = '请选择日期'; return }
  if (!form.value.title.trim()) { error.value = '标题不能为空'; return }
  if (!form.value.category.trim()) { error.value = '类别不能为空'; return }

  loading.value = true
  error.value = ''
  const payload = {
    // ★改了：从日期里截取前 4 位当年份，比如 "2025-06-15" → 2025
    year: Number(form.value.happenedDate.substring(0, 4)),
    happenedDate: form.value.happenedDate,
    title: form.value.title.trim(),
    category: form.value.category.trim(),
    description: form.value.description.trim() || null,
    linkUrl: form.value.linkUrl.trim() || null
  }
  try {
    if (isEdit.value) {
      await updateExperience(id.value, payload)
      router.push(`/experience/${id.value}`)   // ★改了：编辑保存后回详情页
    } else {
      await createExperience(payload)
      sessionStorage.removeItem('expScroll')   // ★新增：新增后列表从头开始
      router.push('/experience')               // 新增后回列表
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function remove() {
  if (!confirm('确定要删除这条经历吗？删除后无法恢复')) return
  try {
    await deleteExperience(id.value)
    router.push('/experience')   // 删除后回列表（列表页会恢复之前的位置）
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <div class="page">
    <div class="toolbar">
      <button class="back-btn" @click="router.back()">← 返回</button>
      <h2>{{ isEdit ? '编辑经历' : '新增经历' }}</h2>
    </div>

    <div class="card">
      <!-- ★改了：删掉了原来的“年份 *”输入框 -->

      <label>日期 *（选一个年月日，年份会自动提取）</label>
      <input v-model="form.happenedDate" type="date" />

      <label>标题 *</label>
      <input v-model="form.title" type="text" placeholder="比如：参加编程竞赛" />

      <label>类别 *（可自由填写，输入时会提示以前填过的）</label>
      <input v-model="form.category" type="text" list="categoryOptions" placeholder="比如：项目 / 学习 / 成就" />
      <datalist id="categoryOptions">
        <option v-for="c in categories" :key="c" :value="c"></option>
      </datalist>

      <label>描述（可空）</label>
      <textarea v-model="form.description" rows="5" placeholder="写下这段经历..."></textarea>

      <label>相关链接（可空）</label>
      <input v-model="form.linkUrl" type="text" placeholder="https://..." />

      <p v-if="error" class="err">{{ error }}</p>

      <div class="actions">
        <button class="save-btn" @click="save" :disabled="loading">
          {{ loading ? '保存中...' : '保存' }}
        </button>
        <button v-if="isEdit" class="del-btn" @click="remove">删除</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page { max-width: 720px; margin: 0 auto; }
.toolbar { display: flex; align-items: center; gap: 16px; margin-bottom: 20px; }
.toolbar h2 { margin: 0; }
.back-btn { padding: 8px 14px; border: 1px solid #ddd; border-radius: 8px; background: #fff; cursor: pointer; }
.card { background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 20px; }
label { display: block; margin: 14px 0 6px; font-size: 14px; color: #444; }
input, textarea { width: 100%; box-sizing: border-box; padding: 10px; border: 1px solid #ddd; border-radius: 8px; }
.actions { display: flex; gap: 10px; margin-top: 20px; }
.save-btn, .del-btn { padding: 8px 18px; border: none; border-radius: 8px; color: #fff; cursor: pointer; }
.save-btn { background: #2563eb; }
.del-btn { background: #c0392b; }
.err { color: #c0392b; }
</style>
