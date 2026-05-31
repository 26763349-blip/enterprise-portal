package com.portal.controller;

import com.portal.dto.Result;
import com.portal.security.JwtUtil;
import com.portal.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 待办任务 Controller
 */
@RestController
@RequestMapping("/api/todo")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;
    private final JwtUtil jwtUtil;

    /** 获取待办列表 */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source) {

        Long userId = getUserId(authHeader);
        return Result.ok(todoService.list(userId, source, status, page, size));
    }

    /** 获取待办统计 */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        return Result.ok(todoService.statistics(userId));
    }

    /** 处理待办 */
    @PostMapping("/{id}/handle")
    public Result<Void> handle(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Long userId = getUserId(authHeader);
        String action = body.getOrDefault("action", "done");
        boolean success = todoService.handle(id, action, userId);
        return success ? Result.ok() : Result.fail("操作失败，待办不存在或无权处理");
    }

    private Long getUserId(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return jwtUtil.getUserId(authHeader.substring(7));
        }
        return null;
    }
}
