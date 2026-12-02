package com.example.pms.dto;

import com.example.pms.entity.SysUser;

/**
 * 登录成功返回: token + 用户信息
 */
public class LoginResponse {

    private String token;
    private SysUser user;

    public LoginResponse() {
    }

    public LoginResponse(String token, SysUser user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public SysUser getUser() {
        return user;
    }

    public void setUser(SysUser user) {
        this.user = user;
    }
}
