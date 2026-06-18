package com.edu.schedule.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排课DTO
 */
public class ScheduleDTO {

    /** 班级ID */
    @NotNull(message = "班级ID不能为空")
    private Long classId;

    /** 教室ID */
    @NotNull(message = "教室ID不能为空")
    private Long classroomId;

    /** 排课日期 */
    @NotNull(message = "排课日期不能为空")
    private LocalDate scheduleDate;

    /** 开始时间 */
    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    /** 结束时间 */
    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    public ScheduleDTO() {
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Long classroomId) {
        this.classroomId = classroomId;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }

    public void setScheduleDate(LocalDate scheduleDate) {
        this.scheduleDate = scheduleDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
