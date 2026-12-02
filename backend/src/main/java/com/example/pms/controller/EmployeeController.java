package com.example.pms.controller;

import com.example.pms.common.CsvUtil;
import com.example.pms.common.PageResult;
import com.example.pms.common.Result;
import com.example.pms.dto.EmployeeRequest;
import com.example.pms.entity.Employee;
import com.example.pms.service.EmployeeService;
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
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        PageResult<Employee> data = employeeService.page(keyword, page, size);
        return Result.ok(data);
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.ok(employeeService.listAll());
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(employeeService.getById(id));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody EmployeeRequest req) {
        return Result.ok(employeeService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest req) {
        return Result.ok(employeeService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return Result.ok(null);
    }

    @PutMapping("/{id}/regularize")
    public Result<?> regularize(@PathVariable Long id) {
        return Result.ok(employeeService.regularize(id));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword, HttpServletResponse response) throws IOException {
        List<Employee> list = employeeService.listForExport(keyword);
        List<String[]> rows = new ArrayList<>();
        for (Employee e : list) {
            rows.add(new String[]{
                    e.getName(), e.getGender(), e.getPhone(), e.getEmail(), e.getDepartment(), e.getPosition(),
                    e.getHireDate() == null ? "" : e.getHireDate().toString(),
                    e.getStatus() != null && e.getStatus() == 1 ? "在职" : "离职",
                    "PROBATION".equals(e.getEmploymentType()) ? "试用" : "正式",
                    e.getRegularizationDate() == null ? "" : e.getRegularizationDate().toString()
            });
        }
        CsvUtil.write(response, "employees.csv",
                new String[]{"姓名", "性别", "手机号", "邮箱", "部门", "职位", "入职日期", "状态", "用工类型", "转正日期"}, rows);
    }

    private Employee toEntity(EmployeeRequest req) {
        Employee e = new Employee();
        e.setName(req.getName());
        e.setGender(req.getGender());
        e.setPhone(req.getPhone());
        e.setEmail(req.getEmail());
        e.setDepartment(req.getDepartment());
        e.setPosition(req.getPosition());
        e.setHireDate(req.getHireDate());
        e.setStatus(req.getStatus());
        e.setEmploymentType(req.getEmploymentType());
        return e;
    }
}
