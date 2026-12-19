package com.library.controller;

import com.library.common.ApiResponse;
import com.library.common.AuthContext;
import com.library.common.SessionUser;
import com.library.dto.AiBookClassifyRequest;
import com.library.dto.AiBookClassifyResponse;
import com.library.dto.AiChatHistoryItem;
import com.library.dto.AiChatRequest;
import com.library.dto.AiChatResponse;
import com.library.dto.AiHealthResponse;
import com.library.dto.AiSearchRequest;
import com.library.dto.AiSearchResponse;
import com.library.service.AiBookService;
import com.library.service.AiChatService;
import com.library.service.AiClient;
import com.library.service.AiSearchService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiClient aiClient;
    private final AiSearchService aiSearchService;
    private final AiBookService aiBookService;
    private final AiChatService aiChatService;

    public AiController(AiClient aiClient, AiSearchService aiSearchService,
                        AiBookService aiBookService, AiChatService aiChatService) {
        this.aiClient = aiClient;
        this.aiSearchService = aiSearchService;
        this.aiBookService = aiBookService;
        this.aiChatService = aiChatService;
    }

    @GetMapping("/health")
    public ApiResponse<AiHealthResponse> health(HttpServletRequest request) {
        AuthContext.current(request);
        boolean available = aiClient.available();
        return ApiResponse.ok(new AiHealthResponse(available, aiClient.model(),
                available ? "AI 已配置" : "AI 未配置，将使用关键词/规则降级"));
    }

    @PostMapping("/search")
    public ApiResponse<AiSearchResponse> search(@Valid @RequestBody AiSearchRequest request,
                                                 HttpServletRequest httpRequest) {
        AuthContext.current(httpRequest);
        return ApiResponse.ok(aiSearchService.search(request.query()));
    }

    @PostMapping("/books/classify")
    public ApiResponse<AiBookClassifyResponse> classify(@Valid @RequestBody AiBookClassifyRequest request,
                                                         HttpServletRequest httpRequest) {
        AuthContext.requireStaff(httpRequest);
        return ApiResponse.ok(aiBookService.classify(request));
    }

    @PostMapping("/books/backfill")
    public ApiResponse<Map<String, Integer>> backfill(@RequestParam(defaultValue = "5") int limit,
                                                       HttpServletRequest httpRequest) {
        AuthContext.requireAdmin(httpRequest);
        return ApiResponse.ok(Map.of("updated", aiBookService.backfillTags(limit)));
    }

    @PostMapping("/assistant/chat")
    public ApiResponse<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request,
                                             HttpServletRequest httpRequest) {
        SessionUser user = AuthContext.current(httpRequest);
        return ApiResponse.ok(aiChatService.chat(user.id(), request.sessionId(), request.message()));
    }

    @GetMapping("/assistant/history")
    public ApiResponse<List<AiChatHistoryItem>> history(@RequestParam(required = false) String sessionId,
                                                         HttpServletRequest httpRequest) {
        SessionUser user = AuthContext.current(httpRequest);
        return ApiResponse.ok(aiChatService.history(user.id(), sessionId));
    }
}
