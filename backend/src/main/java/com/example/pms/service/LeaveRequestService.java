package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.LeaveRequest;

import java.util.List;

public interface LeaveRequestService {

    PageResult<LeaveRequest> page(String employeeKeyword, String status, int page, int size);

    LeaveRequest create(LeaveRequest leave);

    LeaveRequest update(Long id, LeaveRequest leave);

    void delete(Long id);

    LeaveRequest approve(Long id, String remark);

    LeaveRequest reject(Long id, String remark);

    List<LeaveRequest> listForExport(String employeeKeyword, String status);
}
