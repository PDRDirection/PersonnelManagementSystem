package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Department;

import java.util.List;

public interface DepartmentService {

    PageResult<Department> page(String keyword, int page, int size);

    List<Department> listAll();

    Department create(Department department);

    Department update(Long id, Department department);

    void delete(Long id);
}
