package com.edu.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 课时消耗DTO
 */
public class HourConsumptionDTO {

    /** 班级ID */
    @NotNull(message = "班级ID不能为空")
    private Long classId;

    /** 学生ID */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /** 排课ID */
    private Long scheduleId;

    /** 消耗课时 */
    @NotNull(message = "消耗课时不能为空")
    @Min(value = 1, message = "消耗课时不能小于1")
    private Integer hours;

    /** 备注 */
    private String remark;

    public HourConsumptionDTO() {
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
