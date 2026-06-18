package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ApproveDTO;
import com.edu.schedule.dto.LeaveRequestDTO;
import com.edu.schedule.entity.LeaveRequest;
import com.edu.schedule.service.LeaveRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 请假/调课控制器
 * 提供请假申请、审批列表、我的请假记录及审批功能
 */
@RestController
@RequestMapping("/api/leave-request")
@Tag(name = "请假调课管理")
public class LeaveRequestController {

    @Autowired
    private LeaveRequestService leaveRequestService;

    /**
     * 提交请假申请
     * 教师端操作，从请求属性中获取当前登录用户的userId作为teacherId
     *
     * @param leaveRequestDTO 请假信息
     * @param request         HTTP请求
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "提交请假")
    public Result<Void> create(@RequestBody @Valid LeaveRequestDTO leaveRequestDTO,
                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return leaveRequestService.create(leaveRequestDTO, userId);
    }

    /**
     * 审批列表（教务端）
     * 查询所有待审批或已审批的请假记录
     *
     * @param approvalStatus 审批状态
     * @param type           请假类型
     * @param page           页码
     * @param size           每页条数
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "审批列表")
    public Result<PageResult<LeaveRequest>> list(
            @RequestParam(required = false) Integer approvalStatus,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return leaveRequestService.list(approvalStatus, type, page, size);
    }

    /**
     * 我的请假记录（教师端）
     * 从请求属性中获取当前登录用户的userId作为teacherId查询
     *
     * @param request HTTP请求
     * @param page    页码
     * @param size    每页条数
     * @return 分页结果
     */
    @GetMapping("/my")
    @Operation(summary = "我的请假")
    public Result<PageResult<LeaveRequest>> myRequests(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        return leaveRequestService.myRequests(userId, page, size);
    }

    /**
     * 审批操作（教务端）
     * 通过(调课): 更新原schedule状态为已调课，创建新schedule记录
     * 通过(停课): 更新原schedule状态为已停课，为该班级所有学员退回1课时
     * 拒绝: 仅更新审批状态
     *
     * @param id         请假记录ID
     * @param approveDTO 审批信息
     * @param request    HTTP请求
     * @return 操作结果
     */
    @PutMapping("/{id}/approve")
    @Operation(summary = "审批请假")
    public Result<Void> approve(@PathVariable Long id,
                                @RequestBody @Valid ApproveDTO approveDTO,
                                HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return leaveRequestService.approve(id, approveDTO, userId);
    }
}
