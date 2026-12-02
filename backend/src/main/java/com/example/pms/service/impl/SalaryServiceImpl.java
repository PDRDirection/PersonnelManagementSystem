package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Salary;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.SalaryMapper;
import com.example.pms.service.SalaryService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SalaryServiceImpl implements SalaryService {

    private final SalaryMapper salaryMapper;
    private final EmployeeMapper employeeMapper;
    private final NotificationService notificationService;

    public SalaryServiceImpl(SalaryMapper salaryMapper, EmployeeMapper employeeMapper, NotificationService notificationService) {
        this.salaryMapper = salaryMapper;
        this.employeeMapper = employeeMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<Salary> page(String employeeKeyword, String month, String status, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(salaryMapper.count(employeeKeyword, month, status),
                salaryMapper.findPage(employeeKeyword, month, status, pp.offset(), pp.size()));
    }

    @Override
    public Salary create(Salary salary) {
        if (employeeMapper.findById(salary.getEmployeeId()) == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        if (salaryMapper.findByEmployeeAndMonth(salary.getEmployeeId(), salary.getSalaryMonth()) != null) {
            throw new IllegalArgumentException("该员工 " + salary.getSalaryMonth() + " 的工资记录已存在");
        }
        fillDefaultsAndCompute(salary);
        salaryMapper.insert(salary);
        notificationService.notifyAdmins("SALARY", "新增工资记录",
                "员工 " + employeeMapper.findById(salary.getEmployeeId()).getName() + " " + salary.getSalaryMonth() + " 工资已创建，实发 " + salary.getActualSalary() + " 元");
        return salaryMapper.findById(salary.getId());
    }

    @Override
    public Salary update(Long id, Salary salary) {
        if (salaryMapper.findById(id) == null) {
            throw new IllegalArgumentException("工资记录不存在");
        }
        if (employeeMapper.findById(salary.getEmployeeId()) == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        Salary same = salaryMapper.findByEmployeeAndMonth(salary.getEmployeeId(), salary.getSalaryMonth());
        if (same != null && !same.getId().equals(id)) {
            throw new IllegalArgumentException("该员工 " + salary.getSalaryMonth() + " 的工资记录已存在");
        }
        salary.setId(id);
        fillDefaultsAndCompute(salary);
        salaryMapper.update(salary);
        return salaryMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (salaryMapper.findById(id) == null) {
            throw new IllegalArgumentException("工资记录不存在");
        }
        salaryMapper.deleteById(id);
    }

    @Override
    public List<Salary> listForExport(String employeeKeyword, String month, String status) {
        return salaryMapper.findPage(employeeKeyword, month, status, 0, 10000);
    }

    private void fillDefaultsAndCompute(Salary salary) {
        if (salary.getBonus() == null) {
            salary.setBonus(BigDecimal.ZERO);
        }
        if (salary.getDeduction() == null) {
            salary.setDeduction(BigDecimal.ZERO);
        }
        if (salary.getStatus() == null || salary.getStatus().isEmpty()) {
            salary.setStatus("UNPAID");
        }
        salary.setActualSalary(salary.getBaseSalary().add(salary.getBonus()).subtract(salary.getDeduction()));
    }
}
