package com.example.pms.mapper;

import com.example.pms.entity.PerformanceReview;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PerformanceReviewMapper {

    List<PerformanceReview> findPage(@Param("employeeKeyword") String employeeKeyword,
                                     @Param("period") String period,
                                     @Param("offset") int offset,
                                     @Param("size") int size);

    long count(@Param("employeeKeyword") String employeeKeyword,
               @Param("period") String period);

    PerformanceReview findById(@Param("id") Long id);

    PerformanceReview findByEmployeeAndPeriod(@Param("employeeId") Long employeeId,
                                              @Param("period") String period);

    void insert(PerformanceReview review);

    void update(PerformanceReview review);

    void deleteById(@Param("id") Long id);
}
