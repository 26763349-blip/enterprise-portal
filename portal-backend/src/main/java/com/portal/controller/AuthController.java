package com.portal.controller;

import com.portal.dto.Result;
import com.portal.entity.User;
import com.portal.mapper.UserMapper;
import com.portal.security.JwtUtil;
import com.portal.service.CaptchaService;
import com.portal.service.DashboardService;
import com.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 认证 & 用户 Controller
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final DashboardService dashboardService;
    private final CaptchaService captchaService;
    private final UserMapper userMapper;  // 添加 UserMapper 用于调试

    /** 登录（用户名+密码+验证码） */
    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String captchaKey = body.get("captchaKey");
        String captchaAnswer = body.get("captchaAnswer");

        // 验证码校验
        if (!captchaService.validate(captchaKey, captchaAnswer)) {
            return Result.fail(400, "验证码错误或已过期");
        }

        var user = userService.getByUsername(username);
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            return Result.fail(401, "用户名或密码错误");
        }

        if (!userService.verifyPassword(password, user.getPassword())) {
            return Result.fail(401, "用户名或密码错误");
        }

        // 开发模式：如果数据库是明文密码，自动升级为 BCrypt 哈希
        if (!user.getPassword().startsWith("$2a$")
                && !user.getPassword().startsWith("$2b$")
                && !user.getPassword().startsWith("$2y$")) {
            userService.upgradePassword(user.getId(), password);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        Map<String, Object> data = new java.util.HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("name", user.getName());
        return Result.ok(data);
    }

    /** SSO 回调（通过 ticket 获取用户） */
    @GetMapping("/sso/callback")
    public Result<Map<String, Object>> ssoCallback(@RequestParam String ticket) {
        // TODO: 调用 SSO Server 验证 ticket，获取用户信息
        // 演示：使用默认用户
        var user = userService.getById(1L);
        if (user == null) {
            return Result.fail("SSO 认证失败");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("token", token);
        return Result.ok(data);
    }

    /** SSO 退出 */
    @PostMapping("/sso/logout")
    public Result<Void> ssoLogout() {
        return Result.ok();
    }

    /** 获取当前用户信息 */
    @GetMapping("/user/current")
    public Result<Map<String, Object>> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 已过期");
        }
        Map<String, Object> userInfo = userService.getCurrentUserInfo(userId);
        if (userInfo == null) {
            return Result.fail(401, "用户不存在");
        }
        return Result.ok(userInfo);
    }

    /** 获取用户菜单和权限 */
    @GetMapping("/user/menus")
    public Result<Map<String, Object>> getUserMenus(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 已过期");
        }
        return Result.ok(userService.getUserMenus(userId));
    }

    /** 工作台数据 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long userId = getUserId(authHeader);
        if (userId == null) {
            return Result.fail(401, "未登录或 Token 已过期");
        }
        return Result.ok(dashboardService.getDashboard(userId));
    }

    /** 从 Token 解析 userId */
    private Long getUserId(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.getUserId(token);
        }
        return null;
    }

    /** 调试接口：查看所有用户（开发模式专用） */
    @GetMapping("/debug/users")
    public Result<List<User>> debugUsers() {
        return Result.ok(userMapper.selectList(null));
    }

    /** 调试接口：重置 admin 密码为 admin123 */
    @PostMapping("/debug/reset-password")
    public Result<Void> resetPassword() {
        User user = userService.getByUsername("admin");
        if (user == null) {
            return Result.fail("用户 admin 不存在");
        }
        userService.upgradePassword(user.getId(), "admin123");
        return Result.ok();
    }
}
