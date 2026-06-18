package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排课记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("schedule")
public class Schedule extends BaseEntity {

    /**
     * 班级ID
     */
    @TableField("class_id")
    private Long classId;

    /**
     * 教室ID
     */
    @TableField("classroom_id")
    private Long classroomId;

    /**
     * 教师ID
     */
    @TableField("teacher_id")
    private Long teacherId;

    /**
     * 排课日期
     */
    @TableField("schedule_date")
    private LocalDate scheduleDate;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalTime endTime;

    /**
     * 状态：1正常 2已调课 3已停课
     */
    @TableField("status")
    private Integer status;
}
