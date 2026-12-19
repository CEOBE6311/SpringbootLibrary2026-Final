package com.library.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.library.common.BusinessException;
import com.library.dto.AiBookClassifyRequest;
import com.library.dto.AiBookClassifyResponse;
import com.library.entity.Book;
import com.library.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class AiBookService {

    private static final Logger log = LoggerFactory.getLogger(AiBookService.class);

    private static final String SYSTEM_PROMPT = """
            你是图书馆图书分类与标签生成助手。根据给出的图书信息，从允许类型中选择最合适的类型，并生成标签。
            必须返回严格 JSON 对象，不要输出 Markdown：
            {"type":"类型","tags":["标签1","标签2"],"reason":"一句话理由"}
            规则：
            1. type 只能从“允许类型”中选择一个；没有合适的只能选“其他”（若允许类型含其他），否则选第一个。
            2. tags 生成 2-5 个简短中文标签（可含英文主题词），每个不超过 12 个字；不要编造图书不存在的主题。
            3. 理由不超过 80 字。
            """;

    private final AiClient aiClient;
    private final BookRepository bookRepository;

    public AiBookService(AiClient aiClient, BookRepository bookRepository) {
        this.aiClient = aiClient;
        this.bookRepository = bookRepository;
    }

    public AiBookClassifyResponse classify(AiBookClassifyRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new BusinessException("书名不能为空");
        }
        List<String> allowed = bookRepository.findDistinctTypes();
        if (!aiClient.available()) {
            return new AiBookClassifyResponse(
                    "", "", "AI 暂不可用：请配置后端 AI_API_KEY 后重新生成，或手动填写类型和标签。", false);
        }
        String userPrompt = "允许类型：" + String.join("、", allowed) + "\n"
                + "书名：" + request.title() + "\n"
                + "作者：" + nullToEmpty(request.author()) + "\n"
                + "出版社：" + nullToEmpty(request.publisher()) + "\n"
                + "简介：" + nullToEmpty(request.introduction());
        try {
            JsonNode node = aiClient.completeJson(SYSTEM_PROMPT, userPrompt);
            String type = node.path("type").asText("").trim();
            if (type.isEmpty() || type.length() > 10) {
                type = fallbackType(allowed);
            }
            if (!allowed.isEmpty() && !allowed.contains(type)) {
                type = allowed.contains("其他") ? "其他" : allowed.get(0);
            }
            String tags = normalizeTags(node.path("tags"));
            String reason = node.path("reason").asText("").trim();
            if (reason.length() > 160) {
                reason = reason.substring(0, 160);
            }
            return new AiBookClassifyResponse(type, tags, reason, true);
        } catch (Exception e) {
            log.warn("AI classify failed: {}", e.getMessage());
            return new AiBookClassifyResponse(
                    "", "", "AI 调用失败，请稍后重试或手动填写类型和标签。", false);
        }
    }

    /** 为历史图书补标签，只更新标签，不改人工维护的类型。 */
    @Transactional
    public int backfillTags(int limit) {
        if (!aiClient.available()) {
            return 0;
        }
        int safeLimit = Math.max(1, Math.min(30, limit));
        List<Book> books = bookRepository.findByStatusOrderByTitleAsc("正常");
        int updated = 0;
        for (Book book : books) {
            if (updated >= safeLimit) {
                break;
            }
            if (book.getTags() != null && !book.getTags().isBlank()) {
                continue;
            }
            AiBookClassifyResponse response = classify(new AiBookClassifyRequest(
                    book.getTitle(), book.getAuthor(), book.getPublisher(), book.getIntroduction()));
            if (response.aiUsed() && !response.tags().isBlank()) {
                book.setTags(response.tags());
                bookRepository.save(book);
                updated++;
            }
        }
        return updated;
    }

    private static String normalizeTags(JsonNode node) {
        Set<String> tags = new LinkedHashSet<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                addTag(tags, item.asText(""));
            }
        } else if (node != null && node.isTextual()) {
            for (String item : node.asText("").split("[,，、;；]")) {
                addTag(tags, item);
            }
        }
        List<String> result = new ArrayList<>(tags);
        if (result.size() > 5) {
            result = result.subList(0, 5);
        }
        String joined = String.join(",", result);
        return joined.length() <= 500 ? joined : joined.substring(0, 500);
    }

    private static void addTag(Set<String> tags, String raw) {
        String value = raw == null ? "" : raw.trim();
        while (value.startsWith("#")) {
            value = value.substring(1).trim();
        }
        if (value.isEmpty()) {
            return;
        }
        if (value.length() > 12) {
            value = value.substring(0, 12);
        }
        tags.add(value);
    }

    private static String fallbackType(List<String> allowed) {
        if (allowed == null || allowed.isEmpty()) {
            return "其他";
        }
        return allowed.contains("其他") ? "其他" : allowed.get(0);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
