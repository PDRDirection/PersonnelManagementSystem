package com.example.pms.mapper;

import com.example.pms.entity.Candidate;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface CandidateMapper {

    List<Candidate> findPage(@Param("keyword") String keyword,
                             @Param("status") String status,
                             @Param("offset") int offset,
                             @Param("size") int size);

    long count(@Param("keyword") String keyword,
               @Param("status") String status);

    Candidate findById(@Param("id") Long id);

    int insert(Candidate candidate);

    int update(Candidate candidate);

    int deleteById(@Param("id") Long id);

    long countRecruiting();

    List<Map<String, Object>> countByStatus();
}
