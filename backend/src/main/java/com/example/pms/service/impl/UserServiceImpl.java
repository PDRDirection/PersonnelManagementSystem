package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.SysUser;
import com.example.pms.mapper.SysUserMapper;
import com.example.pms.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserServiceImpl(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public SysUser register(String username, String rawPassword, String realName) {
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setRealName(realName);
        user.setStatus(1);
        user.setRole("USER");
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    @Override
    public SysUser login(String username, String rawPassword) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null || !encoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new IllegalArgumentException("账号已被禁用, 请联系管理员");
        }
        user.setPassword(null);
        return user;
    }

    @Override
    public SysUser getById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public PageResult<SysUser> page(String keyword, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        long total = userMapper.count(keyword);
        List<SysUser> list = userMapper.findPage(keyword, pp.offset(), pp.size());
        list.forEach(u -> u.setPassword(null));
        return new PageResult<>(total, list);
    }

    @Override
    public SysUser create(String username, String rawPassword, String realName, String role, Long employeeId) {
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setRealName(realName);
        user.setStatus(1);
        user.setRole("SUPER_ADMIN".equals(role) ? "SUPER_ADMIN" : "USER");
        user.setEmployeeId(employeeId);
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    @Override
    public SysUser update(Long id, String realName, String role, Long employeeId) {
        SysUser existing = userMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        existing.setRealName(realName);
        existing.setRole("SUPER_ADMIN".equals(role) ? "SUPER_ADMIN" : "USER");
        existing.setEmployeeId(employeeId);
        userMapper.updateProfile(existing);
        existing.setPassword(null);
        return existing;
    }

    @Override
    public void resetPassword(Long id, String rawPassword) {
        if (userMapper.findById(id) == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        userMapper.updatePassword(id, encoder.encode(rawPassword));
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (userMapper.findById(id) == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        userMapper.updateStatus(id, status != null && status == 0 ? 0 : 1);
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        if (!encoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("原密码不正确");
        }
        userMapper.updatePassword(id, encoder.encode(newPassword));
    }

    @Override
    public SysUser updateSelf(Long id, String realName, String email, String phone) {
        SysUser user = userMapper.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        user.setRealName(realName);
        user.setEmail(email);
        user.setPhone(phone);
        userMapper.updateSelfProfile(user);
        user.setPassword(null);
        return user;
    }

    @Override
    public void delete(Long id) {
        if (userMapper.findById(id) == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        userMapper.deleteById(id);
    }
}
