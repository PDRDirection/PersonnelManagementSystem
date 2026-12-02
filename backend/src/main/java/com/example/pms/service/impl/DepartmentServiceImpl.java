package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Department;
import com.example.pms.mapper.DepartmentMapper;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.service.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    public DepartmentServiceImpl(DepartmentMapper departmentMapper, EmployeeMapper employeeMapper) {
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<Department> page(String keyword, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(departmentMapper.count(keyword), departmentMapper.findPage(keyword, pp.offset(), pp.size()));
    }

    @Override
    public List<Department> listAll() {
        return departmentMapper.findAll();
    }

    @Override
    public Department create(Department department) {
        if (departmentMapper.findByName(department.getName()) != null) {
            throw new IllegalArgumentException("部门名称已存在");
        }
        departmentMapper.insert(department);
        return departmentMapper.findById(department.getId());
    }

    @Override
    public Department update(Long id, Department department) {
        Department existing = departmentMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("部门不存在");
        }
        Department sameName = departmentMapper.findByName(department.getName());
        if (sameName != null && !sameName.getId().equals(id)) {
            throw new IllegalArgumentException("部门名称已存在");
        }
        department.setId(id);
        departmentMapper.update(department);
        return departmentMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        Department existing = departmentMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("部门不存在");
        }
        long empCount = employeeMapper.countByDepartmentName(existing.getName());
        if (empCount > 0) {
            throw new IllegalArgumentException("该部门下还有 " + empCount + " 名员工，无法删除");
        }
        departmentMapper.deleteById(id);
    }
}
