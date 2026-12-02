package com.example.pms.mapper;

import com.example.pms.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper {

    List<Department> findPage(@Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("size") int size);

    long count(@Param("keyword") String keyword);

    List<Department> findAll();

    Department findById(@Param("id") Long id);

    Department findByName(@Param("name") String name);

    int insert(Department department);

    int update(Department department);

    int deleteById(@Param("id") Long id);
}
