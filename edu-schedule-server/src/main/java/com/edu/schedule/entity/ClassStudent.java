package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 班级学员关联实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("class_student")
public class ClassStudent extends BaseEntity {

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
     * 剩余课时
     */
    @TableField("remaining_hours")
    private Integer remainingHours;

    /**
     * 已消课时
     */
    @TableField("consumed_hours")
    private Integer consumedHours;

    /**
     * 入班日期
     */
    @TableField("join_date")
    private LocalDate joinDate;
}
