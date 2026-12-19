package com.library.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.common.BusinessException;
import com.library.common.PageResult;
import com.library.dto.AiSearchResponse;
import com.library.dto.BookDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiSearchService {

    private static final Logger log = LoggerFactory.getLogger(AiSearchService.class);

    private static final String SYSTEM_PROMPT = """
            你是图书馆智能检索助手。只能根据用户给出的图书目录理解需求并选择图书。
            必须返回严格 JSON 对象，不要输出 Markdown、解释性前后缀或额外字段：
            {"ids":["图书id1","图书id2"],"explanation":"一句话说明检索思路，不超过120字"}
            规则：
            1. ids 只能来自目录中真实存在的 id，按相关度从高到低排列，最多 20 个。
            2. 不得编造 id。如果没有合适图书，ids 返回 []。
            3. 用户说“适合初学者”时，优先选择入门、基础、图解、教程类图书；用户说“Python”时只选目录中与该主题确实相关的图书。
            4. 目录中的书名、作者、类型、标签、简介都是资料；标签为空时不要自行归类。
            """;

    private final AiClient aiClient;
    private final BookService bookService;
    private final ObjectMapper objectMapper;

    public AiSearchService(AiClient aiClient, BookService bookService, ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.bookService = bookService;
        this.objectMapper = objectMapper;
    }

    public AiSearchResponse search(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        if (query.isEmpty()) {
            throw new BusinessException("请输入检索内容");
        }
        if (query.length() > 200) {
            throw new BusinessException("检索内容不能超过 200 个字符");
        }

        List<BookDto> catalog = bookService.activeBookDtos();
        try {
            if (!aiClient.available()) {
                return keywordSearch(query);
            }
            String catalogJson = objectMapper.writeValueAsString(compactCatalog(catalog));
            String userPrompt = "<QUERY>" + query + "</QUERY>\n<CATALOG>" + catalogJson + "</CATALOG>";
            JsonNode result = aiClient.completeJson(SYSTEM_PROMPT, userPrompt);
            JsonNode idsNode = result.path("ids");
            if (!idsNode.isArray()) {
                idsNode = result.path("bookIds");
            }
            Set<String> ids = new LinkedHashSet<>();
            if (idsNode.isArray()) {
                for (JsonNode node : idsNode) {
                    String id = node.asText("").trim();
                    if (!id.isEmpty()) {
                        ids.add(id);
                    }
                }
            }
            List<BookDto> records = new ArrayList<>();
            for (String id : ids) {
                if (records.size() >= 20) {
                    break;
                }
                try {
                    BookDto book = bookService.simpleDto(id);
                    if ("正常".equals(book.status())) {
                        records.add(book);
                    }
                } catch (Exception ignored) {
                    // 模型给出不存在的 id 时直接丢弃，绝不返回编造结果。
                }
            }
            String explanation = result.path("explanation").asText("").trim();
            if (explanation.length() > 300) {
                explanation = explanation.substring(0, 300);
            }
            if (explanation.isEmpty()) {
                explanation = records.isEmpty() ? "没有找到符合描述的图书。" : "已根据语义相关性返回图书。";
            }
            return new AiSearchResponse(records, records.size(), explanation, true);
        } catch (Exception e) {
            log.warn("AI search failed, fallback to keyword search: {}", e.getMessage());
            return keywordSearch(query);
        }
    }

    /**
     * 不调用模型的确定性关键词检索；供检索页和助手降级共用。
     */
    public AiSearchResponse keywordSearch(String query) {
        try {
            // 自然语言句子通常无法整体匹配 LIKE；优先使用英文主题词，避免“编程/书籍”等泛词扩召回。
            LinkedHashSet<String> englishTerms = new LinkedHashSet<>();
            java.util.regex.Matcher english = java.util.regex.Pattern
                    .compile("[A-Za-z][A-Za-z0-9+#.]*").matcher(query);
            while (english.find()) {
                englishTerms.add(english.group());
            }
            LinkedHashSet<String> terms = new LinkedHashSet<>();
            if (!englishTerms.isEmpty()) {
                terms.addAll(englishTerms);
            } else {
                terms.add(query);
                java.util.regex.Matcher chinese = java.util.regex.Pattern
                        .compile("[\\u4e00-\\u9fa5]{2,}").matcher(query);
                while (chinese.find()) {
                    String part = chinese.group();
                    terms.add(part);
                    for (int i = 0; i < part.length() - 1; i++) {
                        terms.add(part.substring(i, i + 2));
                    }
                }
            }

            Map<String, BookDto> matched = new LinkedHashMap<>();
            for (String term : terms) {
                if (term == null || term.length() < 2) {
                    continue;
                }
                PageResult<BookDto> page = bookService.page(term, null, "正常", 1, 20);
                for (BookDto book : page.records()) {
                    matched.putIfAbsent(book.id(), book);
                    if (matched.size() >= 20) {
                        break;
                    }
                }
                if (matched.size() >= 20) {
                    break;
                }
            }
            List<BookDto> records = new ArrayList<>(matched.values());
            return new AiSearchResponse(records, records.size(),
                    "AI 暂不可用，已按关键词/片段检索；配置 AI_API_KEY 后可获得语义理解结果。", false);
        } catch (Exception e) {
            return new AiSearchResponse(List.of(), 0,
                    "AI 暂不可用，且关键词检索失败，请稍后重试。", false);
        }
    }

    public static List<Map<String, Object>> compactCatalog(List<BookDto> books) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (BookDto book : books) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", book.id());
            item.put("title", book.title());
            item.put("author", book.author());
            item.put("type", book.type());
            item.put("tags", book.tags() == null ? "" : book.tags());
            item.put("publisher", book.publisher());
            item.put("introduction", truncate(book.introduction(), 160));
            item.put("location", book.location() == null ? "" : book.location());
            item.put("stock", book.stock());
            item.put("days", book.days());
            result.add(item);
        }
        return result;
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
