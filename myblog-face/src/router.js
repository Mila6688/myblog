import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import LayoutWithNav from './views/LayoutWithNav.vue'
import ArticleList from './views/Article/ArticleList.vue'
import ArticleDetail from './views/Article/ArticleDetail.vue'
import ArticleCreate from './views/Article/ArticleCreate.vue'
import ArticleEdit from './views/Article/ArticleEdit.vue'
import MessageList from './views/Message/MessageList.vue'

export default createRouter({
    history: createWebHistory(),
    routes: [
        // 主页：单独，不带导航
        { path: '/', component: Home },
        // 需要导航栏的页面，统一放在这个父路由下
        {
            path: '/',
            component: LayoutWithNav,
            children: [
                { path: 'article/list', component: ArticleList },
                { path: 'articles/:id', component: ArticleDetail },
                { path: 'new', component: ArticleCreate },
                { path: 'articles/:id/edit', component: ArticleEdit },
                { path: 'message', component: MessageList }
            ]
        }
    ]
})
