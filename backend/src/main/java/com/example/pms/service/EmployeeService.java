package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Employee;

import java.util.List;

public interface EmployeeService {

    PageResult<Employee> page(String keyword, int page, int size);

    List<Employee> listAll();

    Employee getById(Long id);

    Employee create(Employee employee);

    Employee update(Long id, Employee employee);

    void delete(Long id);

    Employee regularize(Long id);

    List<Employee> listForExport(String keyword);
}
