package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.PerformanceReview;

import java.util.List;

public interface PerformanceReviewService {

    PageResult<PerformanceReview> page(String employeeKeyword, String period, int page, int size);

    PerformanceReview create(PerformanceReview review);

    PerformanceReview update(Long id, PerformanceReview review);

    void delete(Long id);

    List<PerformanceReview> listForExport(String employeeKeyword, String period);
}
