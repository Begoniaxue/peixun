package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 班级实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("class_group")
public class ClassGroup extends BaseEntity {

    /**
     * 班级名称
     */
    @TableField("name")
    private String name;

    /**
     * 课程ID
     */
    @TableField("course_id")
    private Long courseId;

    /**
     * 授课教师ID
     */
    @TableField("teacher_id")
    private Long teacherId;

    /**
     * 班级容量
     */
    @TableField("capacity")
    private Integer capacity;

    /**
     * 开课日期
     */
    @TableField("start_date")
    private LocalDate startDate;

    /**
     * 状态：0未开课 1进行中 2已结课
     */
    @TableField("status")
    private Integer status;
}
