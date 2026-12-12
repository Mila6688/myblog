package com.myblog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myblog.config.LlmProperties;
import com.myblog.model.Article;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * MyBlog 的第一位"会想的员工" —— 但它和 ArticleService 同级同规矩:
 * 不懂 HTTP 语义之外的事,出错诚实抛异常(Advice 统一翻译成 Result)。
 */
@Service
public class AiService {

    private final LlmProperties llm;
    private final ArticleService articleService;
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public AiService(LlmProperties llm, ArticleService articleService) {
        this.llm = llm;
        this.articleService = articleService;
    }

    public String summarize(Long articleId) {
        // ① 从 Memory(MySQL)加载耐久的真文章 —— 不是前端送来的文本!
        //    这是"落地的根源":AI 摘的是库里的那篇,谁也骗不了它
        Article article = articleService.getById(articleId);   // 不存在 → 抛 404 族异常

        // ② 双信纸:system 定角色,user 装材料
        String system = "You are MyBlog's writing helper. "
                + "Summarize clearly in a few sentences. "
                + "Use only the given content; do not invent facts.";
        String user = "Title: " + article.getTitle()
                + "\nContent: " + article.getContent();

        // ③ POST 到 LLM(OpenAI 兼容形状;校园网关不同则按其文档改)
        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user)));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llm.getApiKey());   // ← key 只在这里出现,只住在后端

        try {
            ResponseEntity<String> resp = rest.postForEntity(
                    llm.getBaseUrl() + "/chat/completions",
                    new HttpEntity<>(request, headers), String.class);

            // ⑤ 从响应 JSON 里抠出 assistant 的文本(路径随服务商调整)
            JsonNode root = mapper.readTree(resp.getBody());
            String summary = root.path("choices").path(0)
                    .path("message").path("content").asText();
            if (summary == null || summary.isBlank()) {
                throw new IllegalStateException("empty summary");
            }
            return summary;
        } catch (org.springframework.web.client.HttpClientErrorException.Unauthorized e) {
            throw new IllegalStateException("AI key invalid or missing");   // 诚实的 401 翻译
        } catch (Exception e) {
            throw new IllegalStateException("AI request failed: " + e.getMessage());
        }
    }
}