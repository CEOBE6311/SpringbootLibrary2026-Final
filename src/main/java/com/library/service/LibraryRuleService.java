package com.library.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 图书馆管理规则是 AI 的唯一规则知识源。
 * 文件同时保留在 docs/ 与 classpath:ai/，打包后从 classpath 读取。
 */
@Service
public class LibraryRuleService {

    public static final String FALLBACK = "抱歉，暂时没有查询到相关信息，请前往一楼人工服务台咨询";

    private static final Logger log = LoggerFactory.getLogger(LibraryRuleService.class);

    @Value("classpath:ai/library-rules.md")
    private Resource resource;

    private String fullText = "";
    private List<Section> sections = List.of();

    public record Section(String title, String content) {
    }

    @PostConstruct
    public void load() {
        try {
            String text = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            this.fullText = text;
            this.sections = parseSections(text);
        } catch (Exception e) {
            log.error("Failed to load library rules", e);
            this.fullText = "";
            this.sections = List.of();
        }
    }

    public String fullText() {
        return fullText;
    }

    public List<Section> sections() {
        return sections;
    }

    public boolean hasSection(String title) {
        return sections.stream().anyMatch(s -> s.title().equals(title));
    }

    /** 本地无模型时的规则降级：只返回规则中确实存在的章节，不做推断。 */
    public Section findRuleSection(String message) {
        if (message == null || message.isBlank()) {
            return null;
        }
        String normalized = message.toLowerCase(Locale.ROOT);
        Section best = null;
        int bestScore = 0;
        for (Section section : sections) {
            String title = section.title().toLowerCase(Locale.ROOT);
            String haystack = (section.title() + " " + section.content()).toLowerCase(Locale.ROOT);
            int score = 0;
            for (String token : tokens(normalized)) {
                if (token.length() >= 2 && haystack.contains(token)) {
                    score++;
                }
                if (token.length() >= 2 && title.contains(token)) {
                    score += 2;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = section;
            }
        }
        return bestScore >= 1 ? best : null;
    }

    private static List<String> tokens(String text) {
        List<String> result = new ArrayList<>();
        for (String part : text.split("[\\s,，。；;、？?！!：:（）()]+")) {
            if (part.isBlank()) {
                continue;
            }
            result.add(part);
            // 无模型降级时，中文问句通常没有空格；补充 2-4 字片段提高规则章节命中率。
            if (part.length() > 2) {
                for (int size = 2; size <= 4 && size <= part.length(); size++) {
                    for (int i = 0; i + size <= part.length(); i++) {
                        result.add(part.substring(i, i + size));
                    }
                }
            }
        }
        return result;
    }

    private static List<Section> parseSections(String text) {
        List<Section> result = new ArrayList<>();
        String title = null;
        StringBuilder body = new StringBuilder();
        for (String line : text.split("\\R")) {
            if (line.startsWith("## ")) {
                if (title != null) {
                    result.add(new Section(title, body.toString().trim()));
                }
                title = line.substring(3).trim();
                body.setLength(0);
            } else if (title != null) {
                body.append(line).append('\n');
            }
        }
        if (title != null) {
            result.add(new Section(title, body.toString().trim()));
        }
        return result;
    }
}
