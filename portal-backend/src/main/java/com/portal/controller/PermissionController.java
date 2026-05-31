package com.portal.controller;

import com.portal.dto.Result;
import com.portal.entity.Permission;
import com.portal.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/system/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/tree")
    public Result<List<Permission>> tree() {
        return Result.ok(permissionService.getMenuTree());
    }

    @GetMapping("/{id}")
    public Result<Permission> getById(@PathVariable Long id) {
        return Result.ok(permissionService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Permission permission) {
        permissionService.add(permission);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Permission permission) {
        permissionService.update(permission);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return Result.ok();
    }
}
