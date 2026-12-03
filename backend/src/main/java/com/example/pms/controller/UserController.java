package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.dto.PasswordResetRequest;
import com.example.pms.dto.UserCreateRequest;
import com.example.pms.dto.UserUpdateRequest;
import com.example.pms.entity.SysUser;
import com.example.pms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Result<?> page(HttpServletRequest request,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        return Result.ok(userService.page(keyword, page, size));
    }

    @PostMapping
    public Result<?> create(HttpServletRequest request, @Valid @RequestBody UserCreateRequest req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        return Result.ok(userService.create(req.getUsername(), req.getPassword(), req.getRealName(), req.getRole(), req.getEmployeeId()));
    }

    @PutMapping("/{id}")
    public Result<?> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody UserUpdateRequest req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        return Result.ok(userService.update(id, req.getRealName(), req.getRole(), req.getEmployeeId()));
    }

    @PutMapping("/{id}/password")
    public Result<?> resetPassword(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody PasswordResetRequest req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        userService.resetPassword(id, req.getPassword());
        return Result.ok(null);
    }

    @PutMapping("/{id}/status")
    public Result<?> changeStatus(HttpServletRequest request, @PathVariable Long id, @RequestBody SysUser body) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        Long currentId = (Long) request.getAttribute("userId");
        if (currentId.equals(id) && body.getStatus() != null && body.getStatus() == 0) {
            return Result.error("不能禁用当前登录账号");
        }
        userService.changeStatus(id, body.getStatus());
        return Result.ok(null);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(HttpServletRequest request, @PathVariable Long id) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        Long currentId = (Long) request.getAttribute("userId");
        if (currentId.equals(id)) {
            return Result.error("不能删除当前登录账号");
        }
        userService.delete(id);
        return Result.ok(null);
    }

    private Result<?> checkSuperAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser current = userService.getById(userId);
        if (current == null || !"SUPER_ADMIN".equals(current.getRole())) {
            return new Result<>(403, "仅超级管理员可执行此操作", null);
        }
        return null;
    }
}
