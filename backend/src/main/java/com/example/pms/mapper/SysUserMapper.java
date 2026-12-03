package com.example.pms.mapper;

import com.example.pms.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);

    int insert(SysUser user);

    List<SysUser> findPage(@Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("size") int size);

    long count(@Param("keyword") String keyword);

    int updateProfile(SysUser user);

    int updateSelfProfile(SysUser user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    List<SysUser> findSuperAdmins();

    List<SysUser> findAllActive();
}
