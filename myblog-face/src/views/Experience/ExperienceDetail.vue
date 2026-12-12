<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { fetchExperience } from '../../api.js'

const router = useRouter()
const route = useRoute()
const exp = ref(null)
const photos = ref([])
const lightboxIndex = ref(null)   // ★新增：当前放大的照片下标，null=没打开
const error = ref('')
const loading = ref(true)

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)   // ★新增：键盘左右/ESC
  try {
    exp.value = await fetchExperience(route.params.id)
    if (exp.value.photoUrls) {
      photos.value = JSON.parse(exp.value.photoUrls)
    } else if (exp.value.photoUrl) {
      photos.value = [exp.value.photoUrl]
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

onUnmounted(() => window.removeEventListener('keydown', onKeydown))

function goBack() {
  sessionStorage.setItem('skipIntro', '1')   // ★新增：告诉列表页"我是返回，别播动画"
  router.push('/experience')
}

function goEdit() { router.push(`/experience/${exp.value.id}/edit`) }

// ★新增：灯箱控制
function openLightbox(i) { lightboxIndex.value = i }
function closeLightbox() { lightboxIndex.value = null }
function prevPhoto() { if (lightboxIndex.value > 0) lightboxIndex.value-- }
function nextPhoto() { if (lightboxIndex.value < photos.value.length - 1) lightboxIndex.value++ }
function onKeydown(e) {
  if (lightboxIndex.value === null) return
  if (e.key === 'Escape') closeLightbox()
  if (e.key === 'ArrowLeft') prevPhoto()
  if (e.key === 'ArrowRight') nextPhoto()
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
      <!-- ★一张照片：左侧整张大图 -->
      <div v-if="photos.length === 1" class="photo-single">
        <img :src="photos[0]" :alt="exp.title" />
      </div>

      <!-- ★多张照片：缩略图网格，点击放大 -->
      <div v-else-if="photos.length > 1" class="photo-grid">
        <div v-for="(photo, i) in photos" :key="i" class="thumb" @click="openLightbox(i)">
          <img :src="photo" :alt="'照片' + (i + 1)" />
        </div>
      </div>

      <div class="content" :class="{ 'no-photo': !photos.length }">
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

    <!-- ★灯箱：点缩略图后弹出大图；点背景/× 关闭，左右按钮切换 -->
    <div v-if="lightboxIndex !== null" class="lightbox" @click="closeLightbox">
      <button class="lb-close" @click.stop="closeLightbox">×</button>
      <button v-if="lightboxIndex > 0" class="lb-prev" @click.stop="prevPhoto">‹</button>
      <img :src="photos[lightboxIndex]" @click.stop />
      <button v-if="lightboxIndex < photos.length - 1" class="lb-next" @click.stop="nextPhoto">›</button>
      <span class="lb-count">{{ lightboxIndex + 1 }} / {{ photos.length }}</span>
    </div>
  </div>
</template>

<style scoped>
.page { max-width: 900px; margin: 0 auto; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.back-btn, .edit-btn { padding: 8px 14px; border: 1px solid #ddd; border-radius: 8px; background: #fff; cursor: pointer; }
.edit-btn { background: #2563eb; color: #fff; border-color: #2563eb; }
.detail { display: flex; gap: 24px; background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 24px; }

/* ★一张照片：整块大图 */
.photo-single { flex: 0 0 45%; }
.photo-single img { width: 100%; height: 320px; object-fit: cover; border-radius: 8px; display: block; }

/* ★多张照片：2 列缩略图 */
.photo-grid { flex: 0 0 45%; display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; align-content: start; }
.thumb { border-radius: 8px; overflow: hidden; cursor: pointer; }
.thumb img { width: 100%; height: 100px; object-fit: cover; display: block; transition: opacity .2s; }
.thumb:hover img { opacity: .8; }

.content { flex: 1; }
.content.no-photo { width: 100%; }
.meta { display: flex; gap: 12px; align-items: center; font-size: 13px; color: #666; margin-bottom: 12px; }
.year { font-weight: bold; color: #2563eb; }
.category { color: #2563eb; background: #eff6ff; padding: 2px 8px; border-radius: 999px; }
.title { margin: 0 0 16px; }
.desc { line-height: 1.8; white-space: pre-wrap; }
.link { display: inline-block; margin-top: 16px; color: #2563eb; }
.err { color: #c0392b; }

/* 灯箱 */
.lightbox { position: fixed; inset: 0; background: rgba(0,0,0,.85); z-index: 999;
            display: flex; align-items: center; justify-content: center; }
.lightbox img { max-width: 80vw; max-height: 85vh; object-fit: contain; border-radius: 4px; }
.lb-close, .lb-prev, .lb-next { position: absolute; background: rgba(255,255,255,.2); color: #fff;
    border: none; border-radius: 50%; width: 40px; height: 40px; font-size: 24px; cursor: pointer; }
.lb-close { top: 20px; right: 20px; }
.lb-prev { left: 20px; }
.lb-next { right: 20px; }
.lb-count { position: absolute; bottom: 20px; color: #fff; font-size: 14px; }
</style>
