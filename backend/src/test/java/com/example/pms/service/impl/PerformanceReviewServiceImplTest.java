package com.example.pms.service.impl;

import com.example.pms.entity.Employee;
import com.example.pms.entity.PerformanceReview;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.PerformanceReviewMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerformanceReviewServiceImplTest {

    @Mock
    private PerformanceReviewMapper reviewMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private PerformanceReviewServiceImpl service;

    private PerformanceReview buildReview(int score) {
        PerformanceReview review = new PerformanceReview();
        review.setEmployeeId(1L);
        review.setPeriod("2026-12");
        review.setScore(score);
        review.setComment("表现良好");
        return review;
    }

    private Employee employee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("张三");
        return employee;
    }

    @Test
    void createAssignsLevelA() {
        when(employeeMapper.findById(1L)).thenReturn(employee());
        PerformanceReview review = buildReview(95);

        service.create(review);

        assertEquals("A", review.getLevel());
        verify(reviewMapper).insert(review);
    }

    @Test
    void createAssignsLevelD() {
        when(employeeMapper.findById(1L)).thenReturn(employee());
        PerformanceReview review = buildReview(65);

        service.create(review);

        assertEquals("D", review.getLevel());
    }

    @Test
    void createRejectsDuplicatePeriod() {
        when(employeeMapper.findById(1L)).thenReturn(employee());
        when(reviewMapper.findByEmployeeAndPeriod(1L, "2026-12")).thenReturn(buildReview(80));

        assertThrows(IllegalArgumentException.class, () -> service.create(buildReview(90)));
        verify(reviewMapper, never()).insert(any());
    }

    @Test
    void updateAllowsSameRecord() {
        PerformanceReview review = buildReview(85);
        when(reviewMapper.findById(5L)).thenReturn(review);
        when(employeeMapper.findById(1L)).thenReturn(employee());
        when(reviewMapper.findByEmployeeAndPeriod(1L, "2026-12")).thenReturn(review);
        review.setId(5L);

        service.update(5L, buildReview(85));

        verify(reviewMapper).update(any());
    }

    @Test
    void createRejectsInvalidScore() {
        when(employeeMapper.findById(1L)).thenReturn(employee());

        assertThrows(IllegalArgumentException.class, () -> service.create(buildReview(101)));
        verify(reviewMapper, never()).insert(any());
    }

    @Test
    void deleteMissingRecordThrows() {
        when(reviewMapper.findById(99L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.delete(99L));
        verify(reviewMapper, never()).deleteById(any());
    }
}
