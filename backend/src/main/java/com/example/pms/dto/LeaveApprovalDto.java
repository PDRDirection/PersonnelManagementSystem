package com.example.pms.dto;

import jakarta.validation.constraints.Size;

public class LeaveApprovalDto {

    @Size(max = 255, message = "审批备注过长")
    private String remark;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
