<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { fetchExperience } from '../../api.js'

const router = useRouter()
const route = useRoute()
const exp = ref(null)
const error = ref('')
const loading = ref(true)

onMounted(async () => {
  try {
    exp.value = await fetchExperience(route.params.id)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

function goBack() {
  router.push('/experience')   // ★改了：原来 router.back() 在「详情→编辑→详情」后会退回编辑页
}


function goEdit() {
  router.push(`/experience/${exp.value.id}/edit`)
}
</script>

<template>
  <div class="page">
    <div class="toolbar">
      <button class="back-btn" @click="goBack">← 返回</button>
      <button v-if="exp" class="edit-btn" @click="goEdit">编辑</button>
    </div>

    <p v-if="loading">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>

    <article v-else-if="exp" class="detail">
      <!-- 左侧：照片区（第二期填，现在先留位置） -->
      <div v-if="exp.photoUrl" class="photo">
        <img :src="exp.photoUrl" :alt="exp.title" />
      </div>

      <!-- 右侧：文字区；没照片时占满宽度 -->
      <div class="content" :class="{ 'no-photo': !exp.photoUrl }">
        <div class="meta">
          <span class="year">{{ exp.year }}</span>
          <span v-if="exp.happenedDate" class="date">{{ exp.happenedDate }}</span>
          <span class="category">#{{ exp.category }}</span>
        </div>
        <h2 class="title">{{ exp.title }}</h2>
        <p v-if="exp.description" class="desc">{{ exp.description }}</p>
        <a v-if="exp.linkUrl" :href="exp.linkUrl" target="_blank" rel="noopener noreferrer" class="link">
          查看相关链接 ↗
        </a>
      </div>
    </article>
  </div>
</template>

<style scoped>
.page { max-width: 900px; margin: 0 auto; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-btn, .edit-btn { padding: 8px 14px; border: 1px solid #ddd; border-radius: 8px; background: #fff; cursor: pointer; }
.edit-btn { background: #2563eb; color: #fff; border-color: #2563eb; }
.detail { display: flex; gap: 24px; background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 24px; }
.photo { flex: 0 0 40%; }
.photo img { width: 100%; border-radius: 8px; display: block; }
.content { flex: 1; }
.content.no-photo { width: 100%; }
.meta { display: flex; gap: 12px; align-items: center; font-size: 13px; color: #666; margin-bottom: 12px; }
.year { font-weight: bold; color: #2563eb; }
.category { color: #2563eb; background: #eff6ff; padding: 2px 8px; border-radius: 999px; }
.title { margin: 0 0 16px; }
.desc { line-height: 1.8; white-space: pre-wrap; }
.link { display: inline-block; margin-top: 16px; color: #2563eb; }
.err { color: #c0392b; }
</style>
