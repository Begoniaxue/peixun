package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 请假/调课申请实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("leave_request")
public class LeaveRequest extends BaseEntity {

    /**
     * 教师ID
     */
    @TableField("teacher_id")
    private Long teacherId;

    /**
     * 原排课记录ID
     */
    @TableField("schedule_id")
    private Long scheduleId;

    /**
     * 类型：1调课 2停课
     */
    @TableField("type")
    private Integer type;

    /**
     * 请假原因
     */
    @TableField("reason")
    private String reason;

    /**
     * 调课目标日期（type=1时必填）
     */
    @TableField("target_date")
    private LocalDate targetDate;

    /**
     * 调课目标开始时间（type=1时必填）
     */
    @TableField("target_start")
    private LocalTime targetStart;

    /**
     * 调课目标结束时间（type=1时必填）
     */
    @TableField("target_end")
    private LocalTime targetEnd;

    /**
     * 调课目标教室ID（type=1时必填）
     */
    @TableField("target_classroom_id")
    private Long targetClassroomId;

    /**
     * 审批状态：0待审批 1已通过 2已拒绝
     */
    @TableField("approval_status")
    private Integer approvalStatus;

    /**
     * 审批意见
     */
    @TableField("approval_remark")
    private String approvalRemark;

    /**
     * 审批人ID
     */
    @TableField("approver_id")
    private Long approverId;

    /**
     * 审批时间
     */
    @TableField("approval_time")
    private LocalDateTime approvalTime;
}
