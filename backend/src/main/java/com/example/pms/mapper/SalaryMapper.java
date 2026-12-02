package com.example.pms.mapper;

import com.example.pms.entity.Salary;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SalaryMapper {

    List<Salary> findPage(@Param("employeeKeyword") String employeeKeyword,
                          @Param("month") String month,
                          @Param("status") String status,
                          @Param("offset") int offset,
                          @Param("size") int size);

    long count(@Param("employeeKeyword") String employeeKeyword,
               @Param("month") String month,
               @Param("status") String status);

    Salary findById(@Param("id") Long id);

    Salary findByEmployeeAndMonth(@Param("employeeId") Long employeeId,
                                  @Param("salaryMonth") String salaryMonth);

    int insert(Salary salary);

    int update(Salary salary);

    int deleteById(@Param("id") Long id);

    long countUnpaid();
}
