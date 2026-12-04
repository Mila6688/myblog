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
const photos = ref([])        // ★改了：photoUrl(单张字符串) → photos(多张数组)
const dragIndex = ref(null)   // ★新增：正在拖动的照片下标
const busy = ref(false)       // ★新增：压缩处理中

// ★新增：把一张文件压缩成 Base64（返回 Promise）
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
      // ★改了：优先读多图数组；没有老数据就退回单张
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

// ★改了：选多张 → 逐张压缩 → 追加进数组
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
  event.target.value = ''    // 清空，允许再次选同一张
  busy.value = false
}

// ★新增：拖拽排序
function onDragStart(index) { dragIndex.value = index }
function onDragOver(event) { event.preventDefault() }
function onDrop(index) {
  if (dragIndex.value === null || dragIndex.value === index) return
  const item = photos.value.splice(dragIndex.value, 1)[0]   // 从原位置拿出
  photos.value.splice(index, 0, item)                       // 插到新位置
  dragIndex.value = null
}
function removePhoto(index) { photos.value.splice(index, 1) }  // ★新增：删单张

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
    // ★改了：整个数组转 JSON 存多图；第一张也存进老字段做兼容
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
      <input v-model="form.title" type="text" placeholder="比如：参加编程竞赛" />

      <label>类别 *（输入时会提示以前填过的）</label>
      <input v-model="form.category" type="text" list="categoryOptions" placeholder="比如：项目 / 学习 / 成就" />
      <datalist id="categoryOptions">
        <option v-for="c in categories" :key="c" :value="c"></option>
      </datalist>

      <label>描述（可空）</label>
      <textarea v-model="form.description" rows="5" placeholder="写下这段经历..."></textarea>

      <label>相关链接（可空）</label>
      <input v-model="form.linkUrl" type="text" placeholder="https://..." />

        <label>照片（可多选，按住缩略图拖动可调整顺序；第一张是封面）</label>
        <!-- ★改了：input 隐藏，用自定义按钮触发 -->
        <input id="photoInput" type="file" accept="image/*" multiple @change="handlePhotos" hidden />
        <label for="photoInput" class="file-btn">+ 选择照片</label>
        <p v-if="busy" class="hint">照片处理中…</p>


      <!-- ★改了：多张缩略图网格，可拖拽排序 -->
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
.hint { font-size: 12px; color: #888; }
.photo-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(100px, 1fr)); gap: 8px; margin-top: 10px; }
.photo-thumb { position: relative; border: 2px solid #ddd; border-radius: 8px; overflow: hidden; cursor: grab; }
.photo-thumb:active { cursor: grabbing; }
.photo-thumb img { width: 100%; height: 90px; object-fit: cover; display: block; }
.badge { position: absolute; left: 4px; top: 4px; background: #2563eb; color: #fff; font-size: 11px; padding: 2px 6px; border-radius: 4px; }
.remove-one { position: absolute; right: 4px; top: 4px; background: #c0392b; color: #fff; border: none; border-radius: 50%; width: 20px; height: 20px; cursor: pointer; line-height: 1; }

.file-btn { display: inline-block; padding: 8px 16px; background: #2563eb; color: #fff;
            border-radius: 8px; cursor: pointer; font-size: 14px; margin: 0; }


</style>
