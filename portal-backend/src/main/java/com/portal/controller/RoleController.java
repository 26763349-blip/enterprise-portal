package com.portal.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portal.dto.Result;
import com.portal.entity.Role;
import com.portal.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/page")
    public Result<Page<Role>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.ok(roleService.page(pageNum, pageSize, name));
    }

    @GetMapping("/list")
    public Result<List<Role>> list() {
        return Result.ok(roleService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        List<Long> permIds = roleService.getPermissionIds(id);
        return Result.ok(Map.of("role", role, "permissionIds", permIds));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Map<String, Object> body) {
        Role role = new Role();
        if (body.get("code") != null) role.setCode((String) body.get("code"));
        if (body.get("name") != null) role.setName((String) body.get("name"));
        if (body.get("dataScope") != null) role.setDataScope((String) body.get("dataScope"));
        if (body.get("status") != null) role.setStatus(Integer.valueOf(body.get("status").toString()));
        if (body.get("sort") != null) role.setSort(Integer.valueOf(body.get("sort").toString()));
        @SuppressWarnings("unchecked")
        List<Long> permissionIds = (List<Long>) body.get("permissionIds");
        roleService.add(role, permissionIds);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Role role = new Role();
        role.setId(id);
        if (body.get("code") != null) role.setCode((String) body.get("code"));
        if (body.get("name") != null) role.setName((String) body.get("name"));
        if (body.get("dataScope") != null) role.setDataScope((String) body.get("dataScope"));
        if (body.get("status") != null) role.setStatus(Integer.valueOf(body.get("status").toString()));
        if (body.get("sort") != null) role.setSort(Integer.valueOf(body.get("sort").toString()));
        @SuppressWarnings("unchecked")
        List<Long> permissionIds = (List<Long>) body.get("permissionIds");
        roleService.update(role, permissionIds);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }
}
