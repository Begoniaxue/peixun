package com.edu.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 审批DTO
 */
public class ApproveDTO {

    /** 审批状态（1=通过，2=拒绝） */
    @NotNull(message = "审批状态不能为空")
    @Min(value = 1, message = "审批状态最小为1")
    @Max(value = 2, message = "审批状态最大为2")
    private Integer approvalStatus;

    /** 审批备注 */
    private String approvalRemark;

    public ApproveDTO() {
    }

    public Integer getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(Integer approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getApprovalRemark() {
        return approvalRemark;
    }

    public void setApprovalRemark(String approvalRemark) {
        this.approvalRemark = approvalRemark;
    }
}
