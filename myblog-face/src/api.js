/**
 新建 src/api.js:  （在myblog-face/src文件夹里面），以下是api.js内容
 **/


/**
 * MyBlog 的 api.js —— Week09 版:一根内核 + 两根电线
 *
 * 分层职责(记进 Error Log 的 Learning):
 *   getJson  = 内核:管【怎么拆】—— 发请求 + res.json() 拆饭盒 + code!==0 判据
 *              (与具体 URL 无关,谁都能用)
 *   fetchArticles / fetchArticle = 电线:管【去哪拿】—— 知道自己的 URL,
 *              复用内核拆包,交付【真身 data】而不是整个 Result 信封
 *
 * 链路纪律落点:
 *   ① 发请求(fetch)   → 在本文件
 *   ② 拆包(读 Result) → 在本文件,且拆到真身 body.data 再交付
 *   ③ 渲染(v-for/插值) → 在页面组件(本文件不管画)
 *
 * 伏笔(Week10):后端地址 http://localhost:8080 目前硬编码在电线里;
 *   等页面变多,会把"内核 + 电线"收拢进一座共享的桥 —— 本文件就是那座桥的地基。
 */

// ==================== 内核:怎么拆 ====================

/**
 * 发 GET 请求并拆 Result 饭盒:
 *   - await res.json():HTTP 响应体(字符串)→ JS 对象
 *   - body.code !== 0:Week08 契约在前端的消费 —— HTTP 200 ≠ 业务成功,
 *     Result.code 才是成功判据
 *   - ★ 返回 body.data(真身),不是 body(信封)—— 拆到真身再交付
 * @param {string} url 完整 API 地址
 * @returns {Promise<Object>} Result.data 的真身
 */
async function getJson(url) {
    const res = await fetch(url)
    const body = await res.json()
    if (body.code !== 0) {
        throw new Error(body.message || 'request failed')
    }
    return body.data
}

// ==================== 电线:去哪拿 ====================

/**
 * 拉文章列表 → 真身 PageResult { items: [...], total: n }
 * 对应后端:GET http://localhost:8080/articles
 */
export async function fetchArticles() {
    return getJson('http://localhost:8080/articles')
}

/**
 * 拉单篇文章 → 真身 Article { id, title, content }
 * 对应后端:GET http://localhost:8080/articles/{id}
 */
export async function fetchArticle(id) {
    return getJson(`http://localhost:8080/articles/${id}`)
}
