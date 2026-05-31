package com.portal.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.dto.Result;
import com.portal.entity.User;
import com.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/page")
    public Result<Page<User>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long deptId) {
        return Result.ok(userService.page(pageNum, pageSize, username, name, status, deptId));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        Map<String, Object> info = userService.getCurrentUserInfo(id);
        info.put("roleIds", userService.getRoleIds(id));
        return Result.ok(info);
    }

    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Object> body) {
        User user = new User();
        if (body.get("username") != null) user.setUsername((String) body.get("username"));
        if (body.get("name") != null) user.setName((String) body.get("name"));
        if (body.get("password") != null) user.setPassword((String) body.get("password"));
        if (body.get("email") != null) user.setEmail((String) body.get("email"));
        if (body.get("phone") != null) user.setPhone((String) body.get("phone"));
        if (body.get("deptId") != null) user.setDeptId(Long.valueOf(body.get("deptId").toString()));
        if (body.get("status") != null) user.setStatus(Integer.valueOf(body.get("status").toString()));
        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) body.get("roleIds");
        userService.add(user, roleIds);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        User user = new User();
        user.setId(id);
        if (body.get("username") != null) user.setUsername((String) body.get("username"));
        if (body.get("name") != null) user.setName((String) body.get("name"));
        if (body.get("email") != null) user.setEmail((String) body.get("email"));
        if (body.get("phone") != null) user.setPhone((String) body.get("phone"));
        if (body.get("deptId") != null) user.setDeptId(Long.valueOf(body.get("deptId").toString()));
        if (body.get("status") != null) user.setStatus(Integer.valueOf(body.get("status").toString()));
        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) body.get("roleIds");
        userService.update(user, roleIds);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.ok();
    }

    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }
}
