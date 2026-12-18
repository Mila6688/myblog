<template>
  <div class="app-shell">
    <header class="app-nav">
      <div class="nav-inner">
        <RouterLink to="/" class="brand">MyBlog</RouterLink>
        <nav>
          <RouterLink to="/article/list">文章</RouterLink>
          <RouterLink to="/message">留言</RouterLink>
          <RouterLink to="/experience">岁月足迹</RouterLink>
        </nav>
      </div>
    </header>
    <main>
      <RouterView />
    </main>



    <button class="back-to-top" :class="{ show: showTop }"
            @click="backToTop" aria-label="回到顶部">
      <span class="arrow">↑</span>
    </button>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const showTop = ref(false)
function handleScroll() {
  showTop.value = window.scrollY > 300
}
function backToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
onMounted(() => window.addEventListener('scroll', handleScroll, { passive: true }))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))
</script>

<style scoped>
:global(body) { margin: 0; }

.app-shell { min-height: 100vh; }

.app-nav {
  position: sticky;
  top: 0;
  z-index: 20;
  width: 100vw;
  margin-left: calc(50% - 50vw);
  margin-bottom: 0;
  background: #fff;
  box-shadow: 0 2px 12px rgba(202,138,4,.12);
}
.nav-inner {
  width: 100%;
  padding: 20px 32px;
  box-sizing: border-box;
  display: flex; align-items: center; justify-content: space-between;
}

.brand { margin: 0; font-size: 20px; font-weight: bold; color: #365314; text-decoration: none; }
.brand:hover { color: #ca8a04; }
.app-nav nav { display: flex; gap: 16px; }
.app-nav nav a { text-decoration: none; color: #713f12; font-size: 14px; }
.app-nav nav a:hover { color: #ca8a04; }


main { width: 100%; padding: 0; }


.back-to-top {
  position: fixed;
  right: 32px;
  bottom: 32px;
  z-index: 50;

  width: 52px; height: 52px;
  border: none; border-radius: 50%;
  background: linear-gradient(135deg, #fde047, #facc15 55%, #eab308);
  color: #1b4332; font-size: 26px; font-weight: 700;
  cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 6px 18px rgba(202,138,4,.4), inset 0 1px 0 rgba(255,255,255,.6);
  opacity: 0; visibility: hidden; transform: translateY(16px);
  transition: opacity .3s, transform .3s, visibility .3s, box-shadow .2s;
}
.back-to-top.show { opacity: 1; visibility: visible; transform: translateY(0); }
.back-to-top.show:hover { transform: translateY(-4px); box-shadow: 0 10px 24px rgba(202,138,4,.5); }
.back-to-top .arrow { line-height: 1; transition: transform .2s; }
.back-to-top.show:hover .arrow { transform: translateY(-3px); }
</style>
