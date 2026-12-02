package com.example.pms.controller;

import com.example.pms.common.JwtTokenProvider;
import com.example.pms.common.Result;
import com.example.pms.dto.ChangePasswordRequest;
import com.example.pms.dto.LoginRequest;
import com.example.pms.dto.LoginResponse;
import com.example.pms.dto.ProfileUpdateRequest;
import com.example.pms.dto.RegisterRequest;
import com.example.pms.entity.SysUser;
import com.example.pms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(UserService userService, JwtTokenProvider tokenProvider) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterRequest req) {
        SysUser user = userService.register(req.getUsername(), req.getPassword(), req.getRealName());
        return Result.ok(user);
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginRequest req) {
        SysUser user = userService.login(req.getUsername(), req.getPassword());
        String token = tokenProvider.generateToken(user.getId(), user.getUsername());
        return Result.ok(new LoginResponse(token, user));
    }

    /**
     * 获取当前登录用户信息(需携带 token, 由拦截器注入 userId)
     */
    @GetMapping("/me")
    public Result<?> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.ok(user);
    }

    /**
     * 修改当前登录用户自己的密码
     */
    @PostMapping("/change-password")
    public Result<?> changePassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        userService.changePassword(userId, req.getOldPassword(), req.getNewPassword());
        return Result.ok(null);
    }

    /**
     * 修改当前登录用户自己的资料(姓名/邮箱/手机)
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(HttpServletRequest request, @Valid @RequestBody ProfileUpdateRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(userService.updateSelf(userId, req.getRealName(), req.getEmail(), req.getPhone()));
    }
}
