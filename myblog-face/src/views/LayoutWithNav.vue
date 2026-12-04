<template>
  <div class="app-shell">
    <header class="app-nav">
      <h1>MyBlog</h1>
            <nav>
              <RouterLink to="/article/list">文章</RouterLink>
              <RouterLink to="/message">留言</RouterLink>                    <!-- ★顺手修掉原来的空格 -->
              <RouterLink to="/experience">岁月足迹</RouterLink>              <!-- ★新增 -->
            </nav>

    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<script setup>
</script>

<style scoped>
    .app-shell {
      max-width: 720px;
      margin: 0 auto;
      padding: 16px;
    }
    .app-nav {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 24px;
    }
    .app-nav h1 {
      margin: 0;
      font-size: 22px;
    }
    .app-nav nav {
      display: flex;
      gap: 16px;
    }
    .app-nav a {
      text-decoration: none;
      color: #333;
    }
    .app-nav a:hover {
      color: #2563eb;
    }
</style>
