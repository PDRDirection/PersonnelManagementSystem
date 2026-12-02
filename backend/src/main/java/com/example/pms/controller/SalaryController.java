package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.common.CsvUtil;
import com.example.pms.dto.SalaryRequest;
import com.example.pms.entity.Salary;
import com.example.pms.service.SalaryService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/salaries")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String employeeKeyword,
                          @RequestParam(required = false) String month,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(salaryService.page(employeeKeyword, month, status, page, size));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody SalaryRequest req) {
        return Result.ok(salaryService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody SalaryRequest req) {
        return Result.ok(salaryService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        salaryService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String employeeKeyword,
                       @RequestParam(required = false) String month,
                       @RequestParam(required = false) String status,
                       HttpServletResponse response) throws IOException {
        List<Salary> list = salaryService.listForExport(employeeKeyword, month, status);
        List<String[]> rows = new ArrayList<>();
        for (Salary s : list) {
            rows.add(new String[]{
                    s.getEmployeeName(), s.getEmployeeDepartment(), s.getSalaryMonth(),
                    String.valueOf(s.getBaseSalary()), String.valueOf(s.getBonus()), String.valueOf(s.getDeduction()),
                    String.valueOf(s.getActualSalary()), "PAID".equals(s.getStatus()) ? "已发放" : "未发放", s.getRemark()
            });
        }
        CsvUtil.write(response, "salaries.csv",
                new String[]{"员工", "部门", "月份", "基本工资", "奖金", "扣款", "实发工资", "状态", "备注"}, rows);
    }

    private Salary toEntity(SalaryRequest req) {
        Salary s = new Salary();
        s.setEmployeeId(req.getEmployeeId());
        s.setSalaryMonth(req.getSalaryMonth());
        s.setBaseSalary(req.getBaseSalary());
        s.setBonus(req.getBonus());
        s.setDeduction(req.getDeduction());
        s.setStatus(req.getStatus());
        s.setRemark(req.getRemark());
        return s;
    }
}
