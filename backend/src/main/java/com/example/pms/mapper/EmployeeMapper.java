package com.example.pms.mapper;

import com.example.pms.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface EmployeeMapper {

    List<Employee> findAll();

    List<Employee> findPage(@Param("keyword") String keyword,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long count(@Param("keyword") String keyword);

    Employee findById(@Param("id") Long id);

    int insert(Employee employee);

    int update(Employee employee);

    int deleteById(@Param("id") Long id);

    int regularize(@Param("id") Long id);

    long countByDepartmentName(@Param("department") String department);

    long countByPositionName(@Param("position") String position);

    List<Map<String, Object>> countByDepartment();
}
