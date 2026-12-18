<script setup>
import { ref, onMounted } from 'vue'
import { fetchMessages, createMessage, deleteMessage } from '../../api.js'  //



const messageList = ref([])
const error = ref('')
const loading = ref(true)
const submitLoading = ref(false)
const sort = ref('desc')



const content = ref('')

async function loadMessages() {
  try {
    messageList.value = await fetchMessages(sort.value)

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

const deletingId = ref(null)



async function handleDelete(msg) {
  if (!confirm('确定删除这条留言吗?')) return
  deletingId.value = msg.id
  error.value = ''
  try {
    await deleteMessage(msg.id)
    await loadMessages()

  } catch (e) {
    error.value = e.message
  } finally {
    deletingId.value = null
  }
}


onMounted(() => {
  loadMessages()
})


const lemons = Array.from({ length: 28 }, (_, i) => ({
  x: (i * 37 + 9) % 96,
  y: (i * 53 + 5) % 94,
  size: 18 + (i * 11 % 26),
  delay: (i % 7) * 0.8,
  dur: 6 + (i % 5) * 1.6,
  op: 0.18 + (i % 4) * 0.07
}))

</script>

<template>
  <div class="page">
    <div class="lemon-bg" aria-hidden="true">
      <span v-for="(l, i) in lemons" :key="i" class="bg-lemon"
            :style="{ left: l.x + '%', top: l.y + '%', fontSize: l.size + 'px',
                      animationDelay: l.delay + 's', animationDuration: l.dur + 's',
                      opacity: l.op }">🍋</span>
    </div>

    <div class="content-wrap">
      <div class="card compose">
        <h3>写下你的留言 🍋</h3>
        <div class="input-row">
          <span class="mini-lemon">🍋</span>
          <textarea v-model="content" rows="4" placeholder="请输入留言内容..."></textarea>
        </div>
        <div class="compose-foot">
          <button @click="handleSubmit" :disabled="submitLoading">
            {{ submitLoading ? '提交中...' : '留言' }}
          </button>
        </div>
        <p v-if="error" class="err">{{ error }}</p>
      </div>

      <div class="sort-bar">
        <label for="sortSelect">排序方式：</label>
        <select id="sortSelect" v-model="sort" @change="loadMessages">
          <option value="desc">最新在上</option>
          <option value="asc">最旧在上</option>
        </select>
      </div>

      <p v-if="loading" class="tip">留言加载中…</p>
      <p v-else-if="messageList.length === 0" class="tip">还没有任何留言，来写第一条吧 🍋</p>

      <div v-else>
        <div class="msg-wrap" v-for="(msg, index) in messageList" :key="msg.id"
             :style="{ animationDelay: (index * 0.07) + 's' }">
          <div class="msg-item">
            <div class="head">
              <span class="who"><span class="avatar">🍋</span><span class="who-name">访客</span></span>
              <div class="head-right">
                <span class="time">{{ new Date(msg.createdAt).toLocaleString() }}</span>
                <button class="del-btn" @click="handleDelete(msg)" :disabled="deletingId === msg.id">
                  {{ deletingId === msg.id ? '删除中...' : '删除' }}
                </button>
              </div>
            </div>
            <div class="text">{{ msg.content }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>



<style scoped>
.page {
  --lemon: #facc15;
  --lemon-deep: #ca8a04;
  --ink: #713f12;
  --line: #f2df9a;
  font-family: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

.lemon-bg {
  position: fixed;
  inset: 0;
  z-index: -1;
  overflow: hidden;
  pointer-events: none;
  background: linear-gradient(160deg, #fffde7 0%, #fff9d6 50%, #fef3c7 100%);
}

.bg-lemon {
  position: absolute;
  animation: lemonFloat linear infinite;
  filter: drop-shadow(0 2px 3px rgba(202,138,4,.18));
}
@keyframes lemonFloat {
  0%   { transform: translateY(0) rotate(-12deg); }
  50%  { transform: translateY(-28px) rotate(12deg); }
  100% { transform: translateY(0) rotate(-12deg); }
}


.content-wrap {
  position: relative;
  z-index: 1;
  max-width: 720px;
  margin: 0 auto;
  padding: 24px 16px 60px;
  box-sizing: border-box;
}

/* 卡片 */
.card {
  background: #fff;
  border: 2px solid var(--line);
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 4px 14px rgba(202,138,4,.12);
}
.card h3 { margin: 0 0 12px; font-size: 16px; color: var(--ink); }
.input-row { display: flex; gap: 10px; align-items: flex-start; }
.mini-lemon { font-size: 22px; padding-top: 6px; animation: sway 4s ease-in-out infinite; }
textarea {
  flex: 1; box-sizing: border-box; padding: 10px 12px;
  border: 2px solid var(--line); border-radius: 10px;
  font-family: inherit; font-size: 14px; color: #44403c;
  background: #fffdf5; transition: border-color .2s, box-shadow .2s;
}
textarea:focus { outline: none; border-color: var(--lemon); box-shadow: 0 0 0 3px rgba(250,204,21,.18); }
.compose-foot { display: flex; justify-content: flex-end; margin-top: 10px; }
button {
  padding: 9px 22px; background: var(--lemon); color: var(--ink);
  font-weight: 700; border: none; border-radius: 999px; cursor: pointer;
  box-shadow: 0 4px 12px rgba(202,138,4,.28);
  transition: transform .18s, box-shadow .18s, background .18s;
}
button:hover:not(:disabled) { transform: translateY(-2px); background: #f7dc4a; box-shadow: 0 6px 16px rgba(202,138,4,.35); }
button:disabled { opacity: .55; cursor: not-allowed; }
.err { color: #b91c1c; font-size: 13px; margin: 10px 0 0; }


.sort-bar { margin-bottom: 14px; font-size: 14px; color: var(--ink); display: flex; align-items: center; gap: 8px; }
.sort-bar select {
  padding: 5px 14px; border: 2px solid var(--line); border-radius: 999px;
  background: #fff; color: var(--ink); font-family: inherit; font-size: 13px; cursor: pointer;
}
.tip { text-align: center; color: var(--lemon-deep); font-size: 14px; padding: 30px 0; }


.msg-wrap { animation: cardIn .5s ease both; }
.msg-item {
  background: #fff;
  border: 2px solid var(--line);
  border-left: 6px solid var(--lemon);
  border-radius: 12px;
  padding: 14px 16px;
  margin-bottom: 12px;
  box-shadow: 0 3px 10px rgba(202,138,4,.10);
  transition: transform .2s, box-shadow .2s;
}
.msg-item:hover { transform: translateY(-4px); box-shadow: 0 10px 22px rgba(202,138,4,.18); }
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.who { display: flex; align-items: center; gap: 8px; }
.avatar {
  width: 30px; height: 30px; border-radius: 50%;
  background: #fffde7; border: 2px solid var(--line);
  display: inline-flex; align-items: center; justify-content: center; font-size: 16px;
}
.who-name { font-size: 13px; font-weight: 700; color: var(--ink); }
.head-right { display: flex; align-items: center; gap: 10px; }
.time { font-size: 12px; color: #b8a36a; }
.del-btn {
  margin-left: 0; padding: 4px 12px; font-size: 12px; font-weight: 400;
  background: #fff; color: #a8a29e; border: 2px solid var(--line);
  box-shadow: none;
}
.del-btn:hover:not(:disabled) { background: #fee2e2; color: #b91c1c; border-color: #fecaca; transform: none; box-shadow: none; }

@keyframes sway { 0%,100% { transform: rotate(-7deg); } 50% { transform: rotate(7deg); } }
@keyframes cardIn { from { opacity: 0; transform: translateY(16px); } to { opacity: 1; transform: none; } }

</style>
