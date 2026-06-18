package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("course")
public class Course extends BaseEntity {

    /**
     * 课程名称
     */
    @TableField("name")
    private String name;

    /**
     * 总课时数
     */
    @TableField("total_hours")
    private Integer totalHours;

    /**
     * 单次课时时长（分钟）
     */
    @TableField("duration_min")
    private Integer durationMin;

    /**
     * 课程描述
     */
    @TableField("description")
    private String description;

    /**
     * 适用年龄段
     */
    @TableField("age_range")
    private String ageRange;

    /**
     * 状态：1上架 0下架
     */
    @TableField("status")
    private Integer status;
}
