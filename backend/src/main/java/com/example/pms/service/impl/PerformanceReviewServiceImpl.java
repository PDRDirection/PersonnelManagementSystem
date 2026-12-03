package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.PerformanceReview;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.PerformanceReviewMapper;
import com.example.pms.service.PerformanceReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PerformanceReviewServiceImpl implements PerformanceReviewService {

    private final PerformanceReviewMapper reviewMapper;
    private final EmployeeMapper employeeMapper;

    public PerformanceReviewServiceImpl(PerformanceReviewMapper reviewMapper, EmployeeMapper employeeMapper) {
        this.reviewMapper = reviewMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<PerformanceReview> page(String employeeKeyword, String period, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(reviewMapper.count(employeeKeyword, period),
                reviewMapper.findPage(employeeKeyword, period, pp.offset(), pp.size()));
    }

    @Override
    public PerformanceReview create(PerformanceReview review) {
        validate(review);
        requireNoDuplicate(review, null);
        reviewMapper.insert(review);
        return reviewMapper.findById(review.getId());
    }

    @Override
    public PerformanceReview update(Long id, PerformanceReview review) {
        if (reviewMapper.findById(id) == null) {
            throw new IllegalArgumentException("绩效考核记录不存在");
        }
        validate(review);
        requireNoDuplicate(review, id);
        review.setId(id);
        reviewMapper.update(review);
        return reviewMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (reviewMapper.findById(id) == null) {
            throw new IllegalArgumentException("绩效考核记录不存在");
        }
        reviewMapper.deleteById(id);
    }

    @Override
    public List<PerformanceReview> listForExport(String employeeKeyword, String period) {
        return reviewMapper.findPage(employeeKeyword, period, 0, 10000);
    }

    /**
     * 分数决定等级: 90+ A优秀, 80+ B良好, 70+ C合格, 其余 D待改进。
     * 由服务端统一计算, 避免前端各自显示不同等级。
     */
    private void validate(PerformanceReview review) {
        if (employeeMapper.findById(review.getEmployeeId()) == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        if (review.getScore() == null || review.getScore() < 0 || review.getScore() > 100) {
            throw new IllegalArgumentException("考核分数需在 0-100 之间");
        }
        if (review.getPeriod() == null || review.getPeriod().trim().isEmpty()) {
            throw new IllegalArgumentException("请填写考核周期");
        }
        review.setLevel(levelOf(review.getScore()));
    }

    private String levelOf(int score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        return "D";
    }

    /**
     * 同一员工同一周期只允许一条有效记录; 已删除的历史记录不再占用周期。
     */
    private void requireNoDuplicate(PerformanceReview review, Long excludeId) {
        PerformanceReview existing = reviewMapper.findByEmployeeAndPeriod(review.getEmployeeId(), review.getPeriod());
        if (existing != null && (excludeId == null || !existing.getId().equals(excludeId))) {
            throw new IllegalArgumentException("该员工在此周期已有绩效考核记录");
        }
    }
}
