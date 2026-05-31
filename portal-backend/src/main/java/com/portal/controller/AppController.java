package com.portal.controller;

import com.portal.dto.Result;
import com.portal.service.AppService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 应用广场 Controller
 */
@RestController
@RequestMapping("/api/apps")
@RequiredArgsConstructor
public class AppController {

    private final AppService appService;

    /** 获取应用列表 */
    @GetMapping("/list")
    public Result<List<com.portal.entity.App>> list(
            @RequestParam(required = false) String category) {
        return Result.ok(appService.list(category));
    }

    /** 获取应用分类 */
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.ok(appService.listCategories());
    }
}
