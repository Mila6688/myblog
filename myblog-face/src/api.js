

import { getData, postData, putData, deleteData, http } from './http.js'



export async function fetchArticles() {

    return getData('/articles')
}

export async function fetchArticle(id) {
    return getData(`/articles/${id}`)
}



export async function fetchMessages(sort = 'desc') {
    const resp = await http.get('/messages', { params: { sort } })
    return resp.data
}


export async function createMessage(msg) {
    const resp = await http.post("/messages", msg)
    return resp.data
}

export async function deleteMessage(id) {
    await http.delete(`/messages/${id}`)
}


export async function fetchExperiences(sort = 'desc') {
    return getData('/experiences', { params: { sort } })

}
export async function fetchExperience(id) {
    return getData(`/experiences/${id}`)
}
export async function fetchCategories() {
    return getData('/experiences/categories')
}
export async function createExperience(data) {
    return postData('/experiences', data)
}
export async function updateExperience(id, data) {
    return putData(`/experiences/${id}`, data)
}
export async function deleteExperience(id) {
    return deleteData(`/experiences/${id}`)
}
