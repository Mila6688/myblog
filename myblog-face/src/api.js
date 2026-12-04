/**
 * MyBlog 的 api.js —— Week10版本，电线层
 */

// 删掉Week09遗留的getJson整套（原生fetch已经被axios桥替代）
import { getData, postData, http } from './http.js'

// ==================== Week10标准电线：文章（遵守Result饭盒契约） ====================
export async function fetchArticles() {
    // Week10：使用桥getData，不再用旧getJson + fetch
    return getData('/articles')
}

export async function fetchArticle(id) {
    return getData(`/articles/${id}`)
}

/**
 * 获取全部留言列表
 * @param {string} sort 'desc'=最新在前(默认) / 'asc'=最旧在前
 */
export async function fetchMessages(sort = 'desc') {                    // ★改了:加 sort 参数,默认 desc
    const resp = await http.get('/messages', { params: { sort } })       // ★改了:把 sort 放进查询参数
    return resp.data
}


/**
 * 新增一条留言
 * @param {Object} msg { content:"留言内容" }
 */
export async function createMessage(msg) {
    const resp = await http.post("/messages", msg)
    return resp.data
}

/**
 * ★新增:删除一条留言
 * 注意:留言接口后端是"裸返回"(没有 Result 信封),所以不能用 deleteData
 * (它是给 Result 契约用的,会去读 code 格子然后误判失败),
 * 和 fetchMessages / createMessage 一样,直接用原始 http 实例。
 * @param {number} id 要删除的留言 id
 */
export async function deleteMessage(id) {
    await http.delete(`/messages/${id}`)
}
