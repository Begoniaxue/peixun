package com.edu.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 请假申请DTO
 */
public class LeaveRequestDTO {

    /** 排课ID */
    @NotNull(message = "排课ID不能为空")
    private Long scheduleId;

    /** 请假类型（1=事假，2=病假） */
    @NotNull(message = "请假类型不能为空")
    @Min(value = 1, message = "请假类型最小为1")
    @Max(value = 2, message = "请假类型最大为2")
    private Integer type;

    /** 请假原因 */
    @NotBlank(message = "请假原因不能为空")
    private String reason;

    /** 目标日期（调课用） */
    private LocalDate targetDate;

    /** 目标开始时间（调课用） */
    private LocalTime targetStart;

    /** 目标结束时间（调课用） */
    private LocalTime targetEnd;

    /** 目标教室ID（调课用） */
    private Long targetClassroomId;

    public LeaveRequestDTO() {
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public LocalTime getTargetStart() {
        return targetStart;
    }

    public void setTargetStart(LocalTime targetStart) {
        this.targetStart = targetStart;
    }

    public LocalTime getTargetEnd() {
        return targetEnd;
    }

    public void setTargetEnd(LocalTime targetEnd) {
        this.targetEnd = targetEnd;
    }

    public Long getTargetClassroomId() {
        return targetClassroomId;
    }

    public void setTargetClassroomId(Long targetClassroomId) {
        this.targetClassroomId = targetClassroomId;
    }
}
