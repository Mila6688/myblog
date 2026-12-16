package com.myblog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.myblog.config.LlmProperties;
import com.myblog.model.Article;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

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

    /** 两路共用的信纸：W12 非流式和 W13 流式，大脑是同一位 */
    private List<Map<String, String>> buildMessages(Article article) {
        String system = "You are MyBlog's writing helper. "
                + "Summarize the article clearly in a few sentences. "
                + "Use only the given content; do not invent facts.";
        String user = "Title: " + article.getTitle()
                + "\nContent: " + article.getContent();
        return List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user",   "content", user));
    }

    /** W12 老路：一次性拿回整封信（对照组 / 退路，保留不动） */
    public String summarize(Long articleId) {
        Article article = articleService.getById(articleId);
        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", buildMessages(article));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llm.getApiKey());

        try {
            ResponseEntity<String> resp = rest.postForEntity(
                    llm.getBaseUrl() + "/chat/completions",
                    new HttpEntity<>(request, headers), String.class);
            JsonNode root = mapper.readTree(resp.getBody());
            String summary = root.path("choices").path(0)
                    .path("message").path("content").asText();
            if (summary == null || summary.isBlank()) {
                throw new IllegalStateException("empty summary");
            }
            return summary;
        } catch (org.springframework.web.client.HttpClientErrorException.Unauthorized e) {
            throw new IllegalStateException("AI key invalid or missing");
        } catch (Exception e) {
            throw new IllegalStateException("AI request failed: " + e.getMessage());
        }
    }

    /** W13 流式版：同一位大脑、同一套 prompt、同一把钥匙，只多一个 stream=true */
    public void streamSummarize(Long articleId, SseEmitter emitter) throws Exception {
        // ① 准备和 W12 一字不差：先从库里捞真文章
        Article article = articleService.getById(articleId);
        if (article == null) {
            throw new NoSuchElementException("article not found: " + articleId);
        }
        if (article.getContent() == null || article.getContent().isBlank()) {
            throw new IllegalStateException("没有可摘要的内容");
        }

        // ② 同一封信，只多一个开关
        Map<String, Object> request = Map.of(
                "model", llm.getModel(),
                "messages", buildMessages(article),
                "stream", true);                      // ← 本周唯一的"智能侧"改动

        // ③ 流式出门：不能用 RestTemplate（它会憋到读完才交 = 缓冲戏服）
        HttpURLConnection conn = (HttpURLConnection)
                new URL(llm.getBaseUrl() + "/chat/completions").openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + llm.getApiKey());
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            mapper.writeValue(os, request);
        }
        int code = conn.getResponseCode();
        if (code != 200) {
            conn.disconnect();
            throw new IllegalStateException("AI provider error: " + code);
        }

        // ④ 灵魂循环：读到一行，立刻上交（yield immediately）
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("data:")) continue;
                String payload = line.substring(5).trim();
                if ("[DONE]".equals(payload)) break;
                JsonNode chunk = mapper.readTree(payload);
                // 流式文本在 delta 里（非流式是 message）
                String piece = chunk.path("choices").path(0)
                        .path("delta").path("content").asText("");
                if (!piece.isEmpty()) {
                    emitter.send(Map.of("text", piece));    // ★ 立刻交，不攒！
                }
            }
        }
        emitter.send(Map.of("done", true));                  // ⑤ 明确的完成
    }
}
