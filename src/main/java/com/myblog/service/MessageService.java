package com.myblog.service;

import com.myblog.model.Message;
import com.myblog.model.MessageRequest;
import com.myblog.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * The brain of MyBlog.
 * Responsibilities:
 *   1. Make business decisions (validate, translate request -> message)
 *   2. Delegate storage to the repository boundary
 * It knows NOTHING about HTTP (no annotations like @RequestBody here),
 * and NOTHING about where data actually lives (List? MySQL? doesn't care).
 */
@Service
public class MessageService {

    // Constructor injection + final: the dependency is assigned once
    // at construction time and locked for life.
    private final MessageRepository messageRepository;

    public MessageService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    /**
     * Accept a visitor's application form, produce a real message.
     * (Input shape: MessageRequest  ->  Output shape: Message)
     */
    public Message create(MessageRequest request) {
        // Business rule: reject empty content
        if (request.content == null || request.content.isBlank()) {
            throw new IllegalArgumentException("content must not be empty");
        }

        Message message = new Message();
        message.setContent(request.content);
        // id and createdAt are granted by the repository, not the visitor
        return messageRepository.save(message);
    }

    // ★改了:加了 sort 参数,按 createdAt 排序
    public List<Message> list(String sort) {
        List<Message> all = messageRepository.findAll();

        // ★新增:asc = 最旧在上;其余情况(包括 desc 和默认) = 最新在上
        all.sort((a, b) -> {
            if (a.getCreatedAt() == null && b.getCreatedAt() == null) return 0;
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return "asc".equals(sort)
                    ? a.getCreatedAt().compareTo(b.getCreatedAt())    // 旧的排前面
                    : b.getCreatedAt().compareTo(a.getCreatedAt());   // 新的排前面
        });

        return all;
    }


    /** Honest return type: the message may or may not exist. */
    public Optional<Message> findById(Long id) {
        return messageRepository.findById(id);
    }

    // ★新增:删除一条留言。没有额外业务规则,只转交仓库;
    // 返回 boolean 让 Controller 有机会把"删了个不存在的 id"翻译成 404。
    public boolean deleteById(Long id) {
        return messageRepository.deleteById(id);
    }
}
