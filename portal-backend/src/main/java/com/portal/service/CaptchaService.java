package com.portal.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 算术验证码服务
 * 生成简单的加减法算术题，答案存储在内存中
 */
@Slf4j
@Service
public class CaptchaService {

    /** 验证码缓存：captchaKey -> { answer, expireTime } */
    private final Map<String, CaptchaItem> captchaCache = new ConcurrentHashMap<>();

    private final Random random = new Random();

    /** 验证码有效期：5 分钟 */
    private static final long CAPTCHA_EXPIRE_MS = 5 * 60 * 1000;

    /**
     * 生成一个算术验证码
     *
     * @return captchaKey 和算术表达式
     */
    public CaptchaResult generate() {
        int a = random.nextInt(20) + 1;  // 1 ~ 20
        int b = random.nextInt(20) + 1;  // 1 ~ 20
        boolean isAdd = random.nextBoolean();

        int answer;
        String expression;

        if (isAdd) {
            // 加法
            expression = a + " + " + b;
            answer = a + b;
        } else {
            // 减法：保证结果 >= 0
            if (a >= b) {
                expression = a + " - " + b;
                answer = a - b;
            } else {
                expression = b + " - " + a;
                answer = b - a;
            }
        }

        String captchaKey = UUID.randomUUID().toString().replace("-", "");

        captchaCache.put(captchaKey, new CaptchaItem(answer, System.currentTimeMillis() + CAPTCHA_EXPIRE_MS));

        log.debug("生成验证码: key={}, expr={}, answer={}", captchaKey, expression, answer);

        return new CaptchaResult(captchaKey, expression);
    }

    /**
     * 校验验证码答案
     *
     * @param captchaKey  验证码 Key
     * @param userAnswer  用户输入的答案
     * @return true = 正确, false = 错误或已过期
     */
    public boolean validate(String captchaKey, String userAnswer) {
        if (captchaKey == null || userAnswer == null || userAnswer.isBlank()) {
            return false;
        }

        CaptchaItem item = captchaCache.remove(captchaKey);  // 一次性使用
        if (item == null) {
            return false;
        }

        if (System.currentTimeMillis() > item.expireTime) {
            log.debug("验证码已过期: key={}", captchaKey);
            return false;
        }

        try {
            int answer = Integer.parseInt(userAnswer.trim());
            return answer == item.answer;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** 定时清理过期验证码（每 10 分钟） */
    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void cleanExpired() {
        long now = System.currentTimeMillis();
        captchaCache.entrySet().removeIf(entry -> now > entry.getValue().expireTime);
        if (!captchaCache.isEmpty()) {
            log.debug("验证码缓存清理后剩余: {}", captchaCache.size());
        }
    }

    /** 内部数据结构 */
    private static class CaptchaItem {
        final int answer;
        final long expireTime;

        CaptchaItem(int answer, long expireTime) {
            this.answer = answer;
            this.expireTime = expireTime;
        }
    }

    /** 返回结果 */
    public static class CaptchaResult {
        private final String captchaKey;
        private final String expression;

        public CaptchaResult(String captchaKey, String expression) {
            this.captchaKey = captchaKey;
            this.expression = expression;
        }

        public String getCaptchaKey() {
            return captchaKey;
        }

        public String getExpression() {
            return expression;
        }
    }
}
