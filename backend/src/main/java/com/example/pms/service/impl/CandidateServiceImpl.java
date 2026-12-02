package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Candidate;
import com.example.pms.mapper.CandidateMapper;
import com.example.pms.service.CandidateService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateServiceImpl implements CandidateService {

    private final CandidateMapper candidateMapper;
    private final NotificationService notificationService;

    public CandidateServiceImpl(CandidateMapper candidateMapper, NotificationService notificationService) {
        this.candidateMapper = candidateMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<Candidate> page(String keyword, String status, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(candidateMapper.count(keyword, status),
                candidateMapper.findPage(keyword, status, pp.offset(), pp.size()));
    }

    @Override
    public Candidate create(Candidate candidate) {
        if (candidate.getStatus() == null || candidate.getStatus().isEmpty()) {
            candidate.setStatus("PENDING");
        }
        candidateMapper.insert(candidate);
        return candidateMapper.findById(candidate.getId());
    }

    @Override
    public Candidate update(Long id, Candidate candidate) {
        if (candidateMapper.findById(id) == null) {
            throw new IllegalArgumentException("候选人不存在");
        }
        candidate.setId(id);
        candidateMapper.update(candidate);
        if ("OFFER".equals(candidate.getStatus())) {
            notificationService.notifyAdmins("RECRUIT", "候选人录用",
                    "候选人「" + candidate.getName() + "」已被录用" + (candidate.getApplyPosition() != null && !candidate.getApplyPosition().isEmpty() ? "（" + candidate.getApplyPosition() + "）" : ""));
        }
        return candidateMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (candidateMapper.findById(id) == null) {
            throw new IllegalArgumentException("候选人不存在");
        }
        candidateMapper.deleteById(id);
    }

    @Override
    public List<Candidate> listForExport(String keyword, String status) {
        return candidateMapper.findPage(keyword, status, 0, 10000);
    }
}
