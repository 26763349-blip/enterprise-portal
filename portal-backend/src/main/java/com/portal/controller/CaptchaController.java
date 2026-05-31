package com.portal.controller;

import com.portal.dto.Result;
import com.portal.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 验证码 Controller
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaService captchaService;

    /** 获取算术验证码 */
    @GetMapping("/captcha")
    public Result<Map<String, String>> getCaptcha() {
        CaptchaService.CaptchaResult result = captchaService.generate();
        Map<String, String> data = Map.of(
            "captchaKey", result.getCaptchaKey(),
            "expression", result.getExpression()
        );
        return Result.ok(data);
    }
}
