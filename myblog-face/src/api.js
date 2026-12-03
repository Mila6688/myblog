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

// ==================== 留言扩展：后端裸返回，不走getData/postData拆包校验 ====================
/**
 * 获取全部留言列表
 * 后端直接返回数组，没有Result{code,message,data}信封，直接使用桥导出的原始http实例
 */
export async function fetchMessages() {
    const resp = await http.get("/messages")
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
