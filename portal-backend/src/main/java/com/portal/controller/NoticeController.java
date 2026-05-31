package com.portal.controller;

import com.portal.dto.Result;
import com.portal.security.JwtUtil;
import com.portal.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 新闻通知 Controller
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;
    private final JwtUtil jwtUtil;

    /** 获取通知列表 */
    @GetMapping("/notice/list")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type) {

        return Result.ok(noticeService.list(type, page, size));
    }

    /** 获取新闻列表 */
    @GetMapping("/news/list")
    public Result<Map<String, Object>> newsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(noticeService.list("news", page, size));
    }

    /** 获取通知详情 */
    @GetMapping("/notice/{id}")
    public Result<Map<String, Object>> detail(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        Map<String, Object> detail = noticeService.getById(id, userId);
        return detail != null ? Result.ok(detail) : Result.fail("通知不存在");
    }

    /** 标记已读 */
    @PostMapping("/notice/{id}/read")
    public Result<Void> markRead(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        noticeService.markRead(id, userId);
        return Result.ok();
    }

    /** 获取通知统计 */
    @GetMapping("/notice/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        return Result.ok(noticeService.statistics(userId));
    }

    private Long getUserId(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtil.getUserId(authHeader.substring(7));
        }
        return null;
    }
}
