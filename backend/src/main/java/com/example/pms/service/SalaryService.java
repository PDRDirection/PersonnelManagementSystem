package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Salary;

import java.util.List;

public interface SalaryService {

    PageResult<Salary> page(String employeeKeyword, String month, String status, int page, int size);

    Salary create(Salary salary);

    Salary update(Long id, Salary salary);

    void delete(Long id);

    List<Salary> listForExport(String employeeKeyword, String month, String status);
}
