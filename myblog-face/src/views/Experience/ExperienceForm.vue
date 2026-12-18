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
const photos = ref([])
const dragIndex = ref(null)
const busy = ref(false)

function compressImage(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = (e) => {
      const img = new Image()
      img.onload = () => {
        const maxSize = 1200
        let w = img.width, h = img.height
        if (w > maxSize || h > maxSize) {
          if (w > h) { h = Math.round(h * maxSize / w); w = maxSize }
          else { w = Math.round(w * maxSize / h); h = maxSize }
        }
        const canvas = document.createElement('canvas')
        canvas.width = w
        canvas.height = h
        canvas.getContext('2d').drawImage(img, 0, 0, w, h)
        resolve(canvas.toDataURL('image/jpeg', 0.8))
      }
      img.onerror = reject
      img.src = e.target.result
    }
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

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

      if (data.photoUrls) {
        photos.value = JSON.parse(data.photoUrls)
      } else if (data.photoUrl) {
        photos.value = [data.photoUrl]
      }
    } catch (e) { error.value = e.message }
  }
})

const form = ref({
  happenedDate: '',
  title: '',
  category: '',
  description: '',
  linkUrl: ''
})


async function handlePhotos(event) {
  const files = Array.from(event.target.files)
  busy.value = true
  error.value = ''
  for (const file of files) {
    if (!file.type.startsWith('image/')) continue
    try {
      photos.value.push(await compressImage(file))
    } catch (e) {
      error.value = '有照片处理失败：' + e.message
    }
  }
  event.target.value = ''
  busy.value = false
}


function onDragStart(index) { dragIndex.value = index }
function onDragOver(event) { event.preventDefault() }
function onDrop(index) {
  if (dragIndex.value === null || dragIndex.value === index) return
  const item = photos.value.splice(dragIndex.value, 1)[0]
  photos.value.splice(index, 0, item)
  dragIndex.value = null
}
function removePhoto(index) { photos.value.splice(index, 1) }

async function save() {
  if (!form.value.happenedDate) { error.value = '请选择日期'; return }
  if (!form.value.title.trim()) { error.value = '标题不能为空'; return }
  if (!form.value.category.trim()) { error.value = '类别不能为空'; return }

  loading.value = true
  error.value = ''
  const payload = {
    year: Number(form.value.happenedDate.substring(0, 4)),
    happenedDate: form.value.happenedDate,
    title: form.value.title.trim(),
    category: form.value.category.trim(),
    description: form.value.description.trim() || null,
    linkUrl: form.value.linkUrl.trim() || null,

    photoUrls: photos.value.length ? JSON.stringify(photos.value) : null,
    photoUrl: photos.value[0] || null
  }
  try {
    if (isEdit.value) {
      await updateExperience(id.value, payload)
      router.push(`/experience/${id.value}`)
    } else {
      await createExperience(payload)
      sessionStorage.removeItem('expScroll')
      router.push('/experience')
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
    router.push('/experience')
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
      <label>日期 *</label>
      <input v-model="form.happenedDate" type="date" />

      <label>标题 *</label>
      <input v-model="form.title" type="text"  />

      <label>类别 *（输入时会提示以前填过的）</label>
      <input v-model="form.category" type="text" list="categoryOptions" />
      <datalist id="categoryOptions">
        <option v-for="c in categories" :key="c" :value="c"></option>
      </datalist>

      <label>描述</label>
      <textarea v-model="form.description" rows="5" placeholder="写下这段经历..."></textarea>

      <label>相关链接</label>
      <input v-model="form.linkUrl" type="text"  />

        <label>照片（可多选，按住缩略图拖动可调整顺序；第一张是封面）</label>

        <input id="photoInput" type="file" accept="image/*" multiple @change="handlePhotos" hidden />
        <label for="photoInput" class="file-btn">+ 选择照片</label>
        <p v-if="busy" class="hint">照片处理中…</p>



      <div v-if="photos.length" class="photo-grid">
        <div v-for="(photo, index) in photos" :key="index"
             class="photo-thumb" draggable="true"
             @dragstart="onDragStart(index)" @dragover="onDragOver" @drop="onDrop(index)">
          <img :src="photo" :alt="'照片' + (index + 1)" />
          <span class="badge">{{ index === 0 ? '封面' : index + 1 }}</span>
          <button type="button" class="remove-one" @click="removePhoto(index)">×</button>
        </div>
      </div>

      <p v-if="error" class="err">{{ error }}</p>

      <div class="actions">
        <button class="save-btn" @click="save" :disabled="loading || busy">
          {{ loading ? '保存中...' : '保存' }}
        </button>
        <button v-if="isEdit" class="del-btn" @click="remove">删除</button>
      </div>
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


.toolbar {
  display: flex; align-items: center; gap: 16px;
  width: 100%; margin-bottom: 24px; padding: 12px calc(50% - 450px);
  background: #0369a1; box-sizing: border-box;
  box-shadow: 0 4px 18px rgba(3,105,161,.22);
}
.toolbar h2 { margin: 0; color: #fff; font-size: 20px; }
.back-btn {
  padding: 8px 20px; color: #fff;
  border: 1px solid rgba(255,255,255,.65);
  background-color: rgba(255,255,255,.16);
  box-shadow: inset 0 2px 8px rgba(255,255,255,.45),
              inset 0 -4px 10px rgba(255,255,255,.12),
              0 6px 18px rgba(0,0,0,.18);
  border-radius: 999px; font-family: inherit; font-size: 14px;
  cursor: pointer; transition: transform .2s, background-color .2s;
}
.back-btn:hover { transform: translateY(-2px); background-color: rgba(255,255,255,.3); }


.card {
  max-width: 720px; margin: 0 auto; box-sizing: border-box;
  background: #fff; border: 1px solid #e0f2fe;
  border-radius: 18px; padding: 24px;
  box-shadow: 0 10px 30px rgba(3,105,161,.10);
}


label { display: block; margin: 14px 0 6px; font-size: 14px; color: #0c4a6e; font-weight: 600; }


input, textarea {
  width: 100%; box-sizing: border-box; padding: 10px 12px;
  border: 1px solid #bae6fd; border-radius: 10px;
  font-family: inherit; font-size: 14px; color: #0c4a6e;
  background: #f8fcff; transition: border-color .2s, box-shadow .2s;
}
input:focus, textarea:focus {
  outline: none; border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2,132,199,.15);
  background: #fff;
}
datalist option { color: #0c4a6e; background: #e0f2fe; padding: 6px; }


.actions { display: flex; gap: 10px; margin-top: 20px; }
.save-btn, .del-btn {
  padding: 8px 18px; border: none; border-radius: 999px;
  color: #fff; cursor: pointer; font-family: inherit; font-size: 14px;
  transition: transform .2s, box-shadow .2s, opacity .2s;
}
.save-btn {
  background: linear-gradient(135deg, #0284c7, #0369a1);
  box-shadow: 0 4px 12px rgba(3,105,161,.28);
}
.save-btn:hover { transform: translateY(-2px); box-shadow: 0 6px 16px rgba(3,105,161,.35); }
.save-btn:disabled { opacity: .6; cursor: not-allowed; transform: none; }
.del-btn {
  background: linear-gradient(135deg, #ef4444, #c0392b);
  box-shadow: 0 4px 12px rgba(192,57,43,.25);
}
.del-btn:hover { transform: translateY(-2px); }

.err { color: #c0392b; }
.hint { font-size: 12px; color: #64748b; }


.photo-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(100px, 1fr)); gap: 8px; margin-top: 10px; }
.photo-thumb {
  position: relative; border: 2px solid #bae6fd; border-radius: 10px;
  overflow: hidden; cursor: grab; box-shadow: 0 3px 10px rgba(3,105,161,.12);
}
.photo-thumb:active { cursor: grabbing; }
.photo-thumb img { width: 100%; height: 90px; object-fit: cover; display: block; }
.badge { position: absolute; left: 4px; top: 4px; background: #0369a1; color: #fff; font-size: 11px; padding: 2px 6px; border-radius: 6px; }
.remove-one { position: absolute; right: 4px; top: 4px; background: #c0392b; color: #fff; border: none; border-radius: 50%; width: 20px; height: 20px; cursor: pointer; line-height: 1; }

.file-btn {
  display: inline-block; margin: 0;
  padding: 8px 18px; border-radius: 999px;
  color: #0369a1; cursor: pointer; font-family: inherit; font-size: 14px;
  background: #e0f2fe;
  border: 1px solid #bae6fd;
  box-shadow: none;
  transition: background-color .2s, transform .2s;
}
.file-btn:hover { background: #bae6fd; transform: translateY(-2px); }
</style>
