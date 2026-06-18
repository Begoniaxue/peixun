package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ApproveDTO;
import com.edu.schedule.dto.LeaveRequestDTO;
import com.edu.schedule.entity.*;
import com.edu.schedule.mapper.*;
import com.edu.schedule.service.LeaveRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 请假/调课服务实现类
 * 处理请假申请、审批列表、我的请假记录及审批业务逻辑
 */
@Service
public class LeaveRequestServiceImpl implements LeaveRequestService {

    @Autowired
    private LeaveRequestMapper leaveRequestMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    @Autowired
    private HourConsumptionMapper hourConsumptionMapper;

    /**
     * 提交请假申请
     *
     * @param leaveRequestDTO 请假信息
     * @param teacherId       教师ID
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(LeaveRequestDTO leaveRequestDTO, Long teacherId) {
        // 校验排课记录是否存在
        Schedule schedule = scheduleMapper.selectById(leaveRequestDTO.getScheduleId());
        if (schedule == null) {
            return Result.fail("排课记录不存在");
        }
        // 调课时校验目标信息是否完整
        if (leaveRequestDTO.getType() == 1) {
            if (leaveRequestDTO.getTargetDate() == null
                    || leaveRequestDTO.getTargetStart() == null
                    || leaveRequestDTO.getTargetEnd() == null
                    || leaveRequestDTO.getTargetClassroomId() == null) {
                return Result.fail("调课必须填写目标日期、时间和教室");
            }
        }
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setTeacherId(teacherId);
        leaveRequest.setScheduleId(leaveRequestDTO.getScheduleId());
        leaveRequest.setType(leaveRequestDTO.getType());
        leaveRequest.setReason(leaveRequestDTO.getReason());
        leaveRequest.setTargetDate(leaveRequestDTO.getTargetDate());
        leaveRequest.setTargetStart(leaveRequestDTO.getTargetStart());
        leaveRequest.setTargetEnd(leaveRequestDTO.getTargetEnd());
        leaveRequest.setTargetClassroomId(leaveRequestDTO.getTargetClassroomId());
        leaveRequest.setApprovalStatus(0);
        leaveRequestMapper.insert(leaveRequest);
        return Result.ok();
    }

    /**
     * 审批列表（教务用）
     *
     * @param approvalStatus 审批状态
     * @param type           请假类型
     * @param page           页码
     * @param size           每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<LeaveRequest>> list(Integer approvalStatus, Integer type, int page, int size) {
        Page<LeaveRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        if (approvalStatus != null) {
            wrapper.eq(LeaveRequest::getApprovalStatus, approvalStatus);
        }
        if (type != null) {
            wrapper.eq(LeaveRequest::getType, type);
        }
        wrapper.orderByDesc(LeaveRequest::getCreateTime);
        Page<LeaveRequest> result = leaveRequestMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 我的请假记录
     *
     * @param teacherId 教师ID
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<LeaveRequest>> myRequests(Long teacherId, int page, int size) {
        Page<LeaveRequest> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeaveRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveRequest::getTeacherId, teacherId);
        wrapper.orderByDesc(LeaveRequest::getCreateTime);
        Page<LeaveRequest> result = leaveRequestMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 审批操作
     * 通过(type=1调课): 更新原schedule状态为2已调课，创建新schedule记录到目标时间
     * 通过(type=2停课): 更新原schedule状态为3已停课，为该班级所有学员退回1课时，
     *                   创建HourConsumption记录type=2
     * 拒绝: 仅更新审批状态
     *
     * @param id         请假记录ID
     * @param approveDTO 审批信息
     * @param approverId 审批人ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> approve(Long id, ApproveDTO approveDTO, Long approverId) {
        LeaveRequest leaveRequest = leaveRequestMapper.selectById(id);
        if (leaveRequest == null) {
            return Result.fail("请假记录不存在");
        }
        if (leaveRequest.getApprovalStatus() != 0) {
            return Result.fail("该申请已审批");
        }
        // 更新审批信息
        leaveRequest.setApprovalStatus(approveDTO.getApprovalStatus());
        leaveRequest.setApprovalRemark(approveDTO.getApprovalRemark());
        leaveRequest.setApproverId(approverId);
        leaveRequest.setApprovalTime(LocalDateTime.now());
        // 审批通过
        if (approveDTO.getApprovalStatus() == 1) {
            Schedule originalSchedule = scheduleMapper.selectById(leaveRequest.getScheduleId());
            if (originalSchedule == null) {
                return Result.fail("原排课记录不存在");
            }
            if (leaveRequest.getType() == 1) {
                // 调课：更新原排课状态为2已调课
                originalSchedule.setStatus(2);
                scheduleMapper.updateById(originalSchedule);
                // 创建新排课记录到目标时间
                Schedule newSchedule = new Schedule();
                newSchedule.setClassId(originalSchedule.getClassId());
                newSchedule.setClassroomId(leaveRequest.getTargetClassroomId());
                newSchedule.setTeacherId(originalSchedule.getTeacherId());
                newSchedule.setScheduleDate(leaveRequest.getTargetDate());
                newSchedule.setStartTime(leaveRequest.getTargetStart());
                newSchedule.setEndTime(leaveRequest.getTargetEnd());
                newSchedule.setStatus(1);
                scheduleMapper.insert(newSchedule);
            } else if (leaveRequest.getType() == 2) {
                // 停课：更新原排课状态为3已停课
                originalSchedule.setStatus(3);
                scheduleMapper.updateById(originalSchedule);
                // 为该班级所有学员退回1课时
                rollbackHours(originalSchedule.getClassId(), originalSchedule.getId(), approverId);
            }
        }
        leaveRequestMapper.updateById(leaveRequest);
        return Result.ok();
    }

    /**
     * 为班级所有学员退回1课时
     * 更新class_student的remainingHours+1/consumedHours-1，
     * 创建HourConsumption记录type=2
     *
     * @param classId    班级ID
     * @param scheduleId 排课ID
     * @param operatorId 操作人ID
     */
    private void rollbackHours(Long classId, Long scheduleId, Long operatorId) {
        List<ClassStudent> classStudents = classStudentMapper.selectList(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, classId)
        );
        for (ClassStudent cs : classStudents) {
            cs.setRemainingHours(cs.getRemainingHours() + 1);
            cs.setConsumedHours(cs.getConsumedHours() - 1);
            classStudentMapper.updateById(cs);
            // 创建课时退回记录
            HourConsumption hc = new HourConsumption();
            hc.setClassId(classId);
            hc.setStudentId(cs.getStudentId());
            hc.setScheduleId(scheduleId);
            hc.setHours(1);
            hc.setType(2);
            hc.setRemark("停课退回课时");
            hc.setOperatorId(operatorId);
            hourConsumptionMapper.insert(hc);
        }
    }
}
