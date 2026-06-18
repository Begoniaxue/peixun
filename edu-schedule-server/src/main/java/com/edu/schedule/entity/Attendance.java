package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 签到记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("attendance")
public class Attendance extends BaseEntity {

    /**
     * 排课记录ID
     */
    @TableField("schedule_id")
    private Long scheduleId;

    /**
     * 班级ID
     */
    @TableField("class_id")
    private Long classId;

    /**
     * 学员ID
     */
    @TableField("student_id")
    private Long studentId;

    /**
     * 签到状态：0未签到 1已签到 2请假
     */
    @TableField("status")
    private Integer status;
}
