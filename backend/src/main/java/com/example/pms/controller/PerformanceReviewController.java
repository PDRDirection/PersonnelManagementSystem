package com.example.pms.controller;

import com.example.pms.common.CsvUtil;
import com.example.pms.common.Result;
import com.example.pms.dto.PerformanceReviewDto;
import com.example.pms.entity.PerformanceReview;
import com.example.pms.service.PerformanceReviewService;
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
@RequestMapping("/api/performances")
public class PerformanceReviewController {

    private final PerformanceReviewService reviewService;

    public PerformanceReviewController(PerformanceReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String employeeKeyword,
                          @RequestParam(required = false) String period,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(reviewService.page(employeeKeyword, period, page, size));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody PerformanceReviewDto req) {
        return Result.ok(reviewService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody PerformanceReviewDto req) {
        return Result.ok(reviewService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String employeeKeyword,
                       @RequestParam(required = false) String period,
                       HttpServletResponse response) throws IOException {
        List<PerformanceReview> list = reviewService.listForExport(employeeKeyword, period);
        List<String[]> rows = new ArrayList<>();
        for (PerformanceReview review : list) {
            rows.add(new String[]{
                    review.getEmployeeName(), review.getPeriod(),
                    String.valueOf(review.getScore()), levelText(review.getLevel()), review.getComment()
            });
        }
        CsvUtil.write(response, "performances.csv",
                new String[]{"员工", "考核周期", "分数", "等级", "评语"}, rows);
    }

    private PerformanceReview toEntity(PerformanceReviewDto req) {
        PerformanceReview review = new PerformanceReview();
        review.setEmployeeId(req.getEmployeeId());
        review.setPeriod(req.getPeriod());
        review.setScore(req.getScore());
        review.setComment(req.getComment());
        return review;
    }

    private String levelText(String level) {
        if (level == null) return "";
        switch (level) {
            case "A": return "优秀";
            case "B": return "良好";
            case "C": return "合格";
            case "D": return "待改进";
            default: return level;
        }
    }
}
