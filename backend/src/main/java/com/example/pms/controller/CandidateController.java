package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.common.CsvUtil;
import com.example.pms.dto.CandidateRequest;
import com.example.pms.entity.Candidate;
import com.example.pms.service.CandidateService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(candidateService.page(keyword, status, page, size));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody CandidateRequest req) {
        return Result.ok(candidateService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody CandidateRequest req) {
        return Result.ok(candidateService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        candidateService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       HttpServletResponse response) throws IOException {
        List<Candidate> list = candidateService.listForExport(keyword, status);
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put("PENDING", "待筛选");
        statusNames.put("INTERVIEW", "面试中");
        statusNames.put("OFFER", "已录用");
        statusNames.put("REJECTED", "已淘汰");
        List<String[]> rows = new ArrayList<>();
        for (Candidate c : list) {
            rows.add(new String[]{
                    c.getName(), c.getPhone(), c.getEmail(), c.getApplyPosition(), c.getSource(),
                    c.getApplyDate() == null ? "" : c.getApplyDate().toString(),
                    statusNames.getOrDefault(c.getStatus(), c.getStatus()), c.getRemark()
            });
        }
        CsvUtil.write(response, "candidates.csv",
                new String[]{"姓名", "电话", "邮箱", "应聘职位", "渠道", "应聘日期", "状态", "备注"}, rows);
    }

    private Candidate toEntity(CandidateRequest req) {
        Candidate c = new Candidate();
        c.setName(req.getName());
        c.setPhone(req.getPhone());
        c.setEmail(req.getEmail());
        c.setApplyPosition(req.getApplyPosition());
        c.setSource(req.getSource());
        c.setApplyDate(req.getApplyDate());
        c.setStatus(req.getStatus());
        c.setRemark(req.getRemark());
        return c;
    }
}
