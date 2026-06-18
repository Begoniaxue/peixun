package com.edu.schedule.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 考勤签到DTO
 */
public class AttendanceCheckDTO {

    /** 排课ID */
    @NotNull(message = "排课ID不能为空")
    private Long scheduleId;

    /** 考勤记录列表 */
    @NotEmpty(message = "考勤记录列表不能为空")
    @Valid
    private List<AttendanceRecord> records;

    /**
     * 考勤记录内部静态类
     */
    public static class AttendanceRecord {

        /** 学生ID */
        @NotNull(message = "学生ID不能为空")
        private Long studentId;

        /** 考勤状态（0=出勤，1=迟到，2=缺勤） */
        @NotNull(message = "考勤状态不能为空")
        @Min(value = 0, message = "考勤状态最小为0")
        @Max(value = 2, message = "考勤状态最大为2")
        private Integer status;

        public AttendanceRecord() {
        }

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    public AttendanceCheckDTO() {
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public List<AttendanceRecord> getRecords() {
        return records;
    }

    public void setRecords(List<AttendanceRecord> records) {
        this.records = records;
    }
}
