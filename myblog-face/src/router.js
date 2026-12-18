import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import LayoutWithNav from './views/LayoutWithNav.vue'
import ArticleList from './views/Article/ArticleList.vue'
import ArticleDetail from './views/Article/ArticleDetail.vue'
import ArticleCreate from './views/Article/ArticleCreate.vue'
import ArticleEdit from './views/Article/ArticleEdit.vue'
import MessageList from './views/Message/MessageList.vue'
import ExperienceList from './views/Experience/ExperienceList.vue'
import ExperienceDetail from './views/Experience/ExperienceDetail.vue'
import ExperienceForm from './views/Experience/ExperienceForm.vue'



export default createRouter({
    history: createWebHistory(),
    routes: [

        { path: '/', component: Home },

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

                { path: 'experience', component: ExperienceList },
                { path: 'experience/new', component: ExperienceForm },
                { path: 'experience/:id/edit', component: ExperienceForm },
                { path: 'experience/:id', component: ExperienceDetail }

            ]
        }
    ]
})
