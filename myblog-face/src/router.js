import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import LayoutWithNav from './views/LayoutWithNav.vue'
import ArticleList from './views/Article/ArticleList.vue'
import ArticleDetail from './views/Article/ArticleDetail.vue'
import ArticleCreate from './views/Article/ArticleCreate.vue'
import ArticleEdit from './views/Article/ArticleEdit.vue'
import MessageList from './views/Message/MessageList.vue'
import ExperienceList from './views/Experience/ExperienceList.vue'      // ★新增
import ExperienceDetail from './views/Experience/ExperienceDetail.vue'  // ★新增
import ExperienceForm from './views/Experience/ExperienceForm.vue'      // ★新增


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
                { path: 'message', component: MessageList },
                { path: 'message', component: MessageList },
                // ★新增：岁月足迹（顺序很重要，带 new 和 :id/edit 的放前面）
                { path: 'experience', component: ExperienceList },
                { path: 'experience/new', component: ExperienceForm },
                { path: 'experience/:id/edit', component: ExperienceForm },
                { path: 'experience/:id', component: ExperienceDetail }

            ]
        }
    ]
})
