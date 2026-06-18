package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ApproveDTO;
import com.edu.schedule.dto.LeaveRequestDTO;
import com.edu.schedule.entity.LeaveRequest;

/**
 * 请假/调课服务接口
 * 提供请假申请、审批列表、我的请假记录及审批功能
 */
public interface LeaveRequestService {

    /**
     * 提交请假申请
     *
     * @param leaveRequestDTO 请假信息
     * @param teacherId       教师ID
     * @return 创建结果
     */
    Result<Void> create(LeaveRequestDTO leaveRequestDTO, Long teacherId);

    /**
     * 审批列表（教务用）
     *
     * @param approvalStatus 审批状态
     * @param type           请假类型
     * @param page           页码
     * @param size           每页条数
     * @return 分页结果
     */
    Result<PageResult<LeaveRequest>> list(Integer approvalStatus, Integer type, int page, int size);

    /**
     * 我的请假记录
     *
     * @param teacherId 教师ID
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    Result<PageResult<LeaveRequest>> myRequests(Long teacherId, int page, int size);

    /**
     * 审批操作
     * 通过(type=1调课): 更新原schedule状态为2已调课，创建新schedule记录到目标时间
     * 通过(type=2停课): 更新原schedule状态为3已停课，为该班级所有学员退回1课时
     * 拒绝: 仅更新审批状态
     *
     * @param id         请假记录ID
     * @param approveDTO 审批信息
     * @param approverId 审批人ID
     * @return 操作结果
     */
    Result<Void> approve(Long id, ApproveDTO approveDTO, Long approverId);
}
