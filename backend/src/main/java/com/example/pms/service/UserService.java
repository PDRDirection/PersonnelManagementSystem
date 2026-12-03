package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.SysUser;

public interface UserService {

    /**
     * 注册新用户, 用户名重复时抛出 IllegalArgumentException
     */
    SysUser register(String username, String rawPassword, String realName);

    /**
     * 登录校验, 失败时抛出 IllegalArgumentException
     */
    SysUser login(String username, String rawPassword);

    /**
     * 按 id 查询用户, 不存在返回 null
     */
    SysUser getById(Long id);

    PageResult<SysUser> page(String keyword, int page, int size);

    SysUser create(String username, String rawPassword, String realName, String role, Long employeeId);

    SysUser update(Long id, String realName, String role, Long employeeId);

    void resetPassword(Long id, String rawPassword);

    void changeStatus(Long id, Integer status);

    void changePassword(Long id, String oldPassword, String newPassword);

    SysUser updateSelf(Long id, String realName, String email, String phone);

    void delete(Long id);
}
