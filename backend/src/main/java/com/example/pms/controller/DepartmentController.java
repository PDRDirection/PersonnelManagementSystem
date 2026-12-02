package com.example.pms.controller;

import com.example.pms.common.PageResult;
import com.example.pms.common.Result;
import com.example.pms.dto.DepartmentRequest;
import com.example.pms.entity.Department;
import com.example.pms.service.DepartmentService;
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

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        PageResult<Department> data = departmentService.page(keyword, page, size);
        return Result.ok(data);
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.ok(departmentService.listAll());
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody DepartmentRequest req) {
        Department d = new Department();
        d.setName(req.getName());
        d.setDescription(req.getDescription());
        return Result.ok(departmentService.create(d));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest req) {
        Department d = new Department();
        d.setName(req.getName());
        d.setDescription(req.getDescription());
        return Result.ok(departmentService.update(id, d));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.ok(null);
    }
}
