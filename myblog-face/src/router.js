import { createRouter, createWebHistory } from 'vue-router'
// ===== 新增：导入Home =====
import Home from './views/Home.vue'
import LayoutWithNav from './views/LayoutWithNav.vue'
import ArticleList from './views/Article/ArticleList.vue'
import ArticleDetail from './views/Article/ArticleDetail.vue'
import ArticleCreate from './views/Article/ArticleCreate.vue'   // ★ 新
import ArticleEdit from './views/Article/ArticleEdit.vue'       // ★ 新


export default createRouter({
    history: createWebHistory(),
    routes: [
        { path: '/', component: Home },
        { path: '/', component: LayoutWithNav,
            children: [
                { path: 'article/list', component: ArticleList },
                { path: 'articles/:id', component: ArticleDetail },
                { path: 'new', component: ArticleCreate },
                { path: 'articles/:id/edit', component: ArticleEdit },
            ]
        }
    ]
})