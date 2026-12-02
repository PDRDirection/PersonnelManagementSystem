package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Candidate;

import java.util.List;

public interface CandidateService {

    PageResult<Candidate> page(String keyword, String status, int page, int size);

    Candidate create(Candidate candidate);

    Candidate update(Long id, Candidate candidate);

    void delete(Long id);

    List<Candidate> listForExport(String keyword, String status);
}
