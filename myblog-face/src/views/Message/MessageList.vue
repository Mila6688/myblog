<script setup>
import { ref, onMounted } from 'vue'
import { fetchMessages, createMessage, deleteMessage } from '../../api.js'  // ★只加了 deleteMessage


const messageList = ref([])
const error = ref('')
const loading = ref(true)
const submitLoading = ref(false)
const sort = ref('desc')   // ★新增:排序方式,默认最新在前


const content = ref('')

async function loadMessages() {
  try {
    messageList.value = await fetchMessages(sort.value)   // ★改了:把当前排序方式传给后端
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

const deletingId = ref(null)   // ★新增:正在删除的那条留言 id,让按钮能显示"删除中"

// ★新增:点删除 → confirm 二次确认 → 调 api → 成功后重新拉列表
async function handleDelete(msg) {
  if (!confirm('确定删除这条留言吗?')) return
  deletingId.value = msg.id
  error.value = ''
  try {
    await deleteMessage(msg.id)
    await loadMessages()   // 删完重新加载,那条留言就从页面上消失
  } catch (e) {
    error.value = e.message
  } finally {
    deletingId.value = null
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

    <!-- ★新增:排序切换 -->
    <div class="sort-bar">
      <label for="sortSelect">排序方式：</label>
      <select id="sortSelect" v-model="sort" @change="loadMessages">
        <option value="desc">最新在上</option>
        <option value="asc">最旧在上</option>
      </select>
    </div>


    <p v-if="loading">留言加载中…</p>
    <p v-else-if="messageList.length === 0">还没有任何留言</p>

    <div v-else>
      <div class="msg-item" v-for="msg in messageList" :key="msg.id">
        <div class="head">
          <span class="time">{{ new Date(msg.createdAt).toLocaleString() }}</span>
          <button class="del-btn" @click="handleDelete(msg)" :disabled="deletingId === msg.id">
            {{ deletingId === msg.id ? '删除中...' : '删除' }}
          </button>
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

.del-btn {           /* ★新增:删除键,红色警示 */
  margin-left: 8px;
  padding: 2px 10px;
  font-size: 12px;
  background: #c0392b;
}

.sort-bar {           /* ★新增:排序栏 */
  margin-bottom: 12px;
  font-size: 14px;
}
.sort-bar select {
  padding: 4px 8px;
  border: 1px solid #ddd;
  border-radius: 6px;
}

</style>
