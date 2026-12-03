<script setup>
import { ref, onMounted } from 'vue'
import { fetchMessages, createMessage } from '../../api.js'

const messageList = ref([])
const error = ref('')
const loading = ref(true)
const submitLoading = ref(false)

const content = ref('')

async function loadMessages() {
  try {
    messageList.value = await fetchMessages()
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  if (!content.value.trim()) {
    alert('留言内容不能为空')
    return
  }
  submitLoading.value = true
  error.value = ''
  try {
    await createMessage({ content: content.value.trim() })
    content.value = ''
    await loadMessages()
  } catch (e) {
    error.value = e.message
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadMessages()
})
</script>

<template>
  <div class="page">
    <h2>留言板</h2>

    <div class="card">
      <h3>写下你的留言</h3>
      <textarea v-model="content" rows="4" placeholder="请输入留言内容..."></textarea>
      <button @click="handleSubmit" :disabled="submitLoading">
        {{ submitLoading ? '提交中...' : '提交留言' }}
      </button>
      <p v-if="error" class="err">{{ error }}</p>
    </div>

    <p v-if="loading">留言加载中…</p>
    <p v-else-if="messageList.length === 0">还没有任何留言</p>

    <div v-else>
      <div class="msg-item" v-for="msg in messageList" :key="msg.id">
        <div class="head">
          <span class="time">{{ new Date(msg.createdAt).toLocaleString() }}</span>
        </div>
        <div class="text">{{ msg.content }}</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  max-width: 720px;
  margin: 0 auto;
}
.card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}
textarea {
  width: 100%;
  box-sizing: border-box;
  padding: 10px;
  margin-bottom: 10px;
  border: 1px solid #ddd;
  border-radius: 8px;
}
button {
  padding: 8px 16px;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 8px;
}
button:disabled {
  opacity: 0.5;
}
.err {
  color: #c0392b;
}
.msg-item {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding:14px;
  margin-bottom: 10px;
}
.head {
  text-align: right;
  margin-bottom: 6px;
}
.time {
  font-size:12px;
  color:#666;
}
</style>
