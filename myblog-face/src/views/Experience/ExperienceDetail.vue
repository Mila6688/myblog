<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { fetchExperience } from '../../api.js'

const router = useRouter()
const route = useRoute()
const exp = ref(null)
const photos = ref([])
const lightboxIndex = ref(null)

const error = ref('')
const loading = ref(true)

onMounted(async () => {
  window.addEventListener('keydown', onKeydown)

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
  sessionStorage.setItem('skipIntro', '1')

  router.push('/experience')
}

function goEdit() { router.push(`/experience/${exp.value.id}/edit`) }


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

      <div v-if="photos.length === 1" class="photo-single">
        <img :src="photos[0]" :alt="exp.title" />
      </div>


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

.page {
  width: 100vw;
  margin-left: calc(50% - 50vw);
  min-height: 100vh;
  padding-bottom: 60px;
  box-sizing: border-box;
  background: linear-gradient(180deg, #e0f2fe 0%, #f0f9ff 38%, #ffffff 100%);
}
.page > p { max-width: 852px; margin: 24px auto; padding: 0 16px; color: #0c4a6e; }


.toolbar {
  display: flex; justify-content: space-between; align-items: center;
  width: 100%; margin-bottom: 24px; padding: 12px calc(50% - 450px);
  background: #0369a1; box-sizing: border-box;
  box-shadow: 0 4px 18px rgba(3,105,161,.22);
}
.back-btn, .edit-btn {
  color: #fff; border: 1px solid rgba(255,255,255,.65);
  background-color: rgba(255,255,255,.16);
  box-shadow: inset 0 2px 8px rgba(255,255,255,.45),
              inset 0 -4px 10px rgba(255,255,255,.12),
              0 6px 18px rgba(0,0,0,.18);
  border-radius: 999px; padding: 8px 20px;
  font-family: inherit; font-size: 14px; cursor: pointer;
  transition: transform .2s, background-color .2s;
}
.back-btn:hover, .edit-btn:hover { transform: translateY(-2px); background-color: rgba(255,255,255,.3); }
.edit-btn { background-color: rgba(255,255,255,.92); color: #0369a1; font-weight: 700; }
.edit-btn:hover { background-color: #fff; }


.detail {
  max-width: 852px; margin: 0 auto;
  display: flex; gap: 24px; padding: 24px; box-sizing: border-box;
  background: #fff; border: 1px solid #e0f2fe;
  border-radius: 18px; box-shadow: 0 10px 30px rgba(3,105,161,.10);
}


.photo-single { flex: 0 0 45%; }
.photo-single img {
  width: 100%; height: 320px; object-fit: cover;
  border-radius: 12px; display: block;
  box-shadow: 0 6px 18px rgba(3,105,161,.18);
}


.photo-grid { flex: 0 0 45%; display: grid; grid-template-columns: repeat(2,1fr); gap: 10px; align-content: start; }
.thumb {
  border-radius: 10px; overflow: hidden; cursor: pointer;
  box-shadow: 0 4px 12px rgba(3,105,161,.14);
  transition: transform .2s, box-shadow .2s;
}
.thumb:hover { transform: translateY(-3px); box-shadow: 0 8px 18px rgba(3,105,161,.28); }
.thumb img { width: 100%; aspect-ratio: 1 / 1; object-fit: cover; display: block; transition: opacity .2s; }
.thumb:hover img { opacity: .85; }

.content { flex: 1; }
.content.no-photo { width: 100%; }


.meta { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; margin-bottom: 14px; }
.year { font-weight: 700; color: #0369a1; background: #e0f2fe; padding: 4px 12px; border-radius: 999px; font-size: 13px; }
.date { color: #64748b; font-size: 13px; }
.category { color: #0369a1; background: #e0f2fe; padding: 4px 12px; border-radius: 999px; font-size: 13px; }

.title { margin: 0 0 16px; color: #0c4a6e; font-size: 26px; }
.desc { line-height: 1.9; white-space: pre-wrap; color: #334155; }
.link {
  display: inline-block; margin-top: 18px; color: #0369a1;
  background: #f0f9ff; border: 1px solid #bae6fd;
  border-radius: 999px; padding: 8px 16px; text-decoration: none;
  transition: background-color .2s;
}
.link:hover { background: #e0f2fe; }
.err { color: #c0392b; }


.lightbox {
  position: fixed; inset: 0; background: rgba(3, 40, 62, .9);
  z-index: 999; display: flex; align-items: center; justify-content: center;
}
.lightbox img {
  max-width: 80vw; max-height: 85vh; object-fit: contain;
  border-radius: 8px; box-shadow: 0 12px 40px rgba(0,0,0,.5);
}
.lb-close, .lb-prev, .lb-next {
  position: absolute; background: rgba(255,255,255,.18); color: #fff;
  border: 1px solid rgba(255,255,255,.5); border-radius: 50%;
  width: 44px; height: 44px; font-size: 26px; cursor: pointer;
  transition: background-color .2s;
}
.lb-close:hover, .lb-prev:hover, .lb-next:hover { background: rgba(255,255,255,.35); }
.lb-close { top: 20px; right: 20px; }
.lb-prev { left: 20px; }
.lb-next { right: 20px; }
.lb-count {
  position: absolute; bottom: 24px; color: #e0f2fe; font-size: 14px;
  background: rgba(255,255,255,.12); padding: 6px 16px; border-radius: 999px;
}
</style>
