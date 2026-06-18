package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 作业实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("homework")
public class Homework extends BaseEntity {

    /**
     * 班级ID
     */
    @TableField("class_id")
    private Long classId;

    /**
     * 教师ID
     */
    @TableField("teacher_id")
    private Long teacherId;

    /**
     * 作业标题
     */
    @TableField("title")
    private String title;

    /**
     * 作业内容
     */
    @TableField("content")
    private String content;

    /**
     * 截止日期
     */
    @TableField("deadline")
    private LocalDateTime deadline;

    /**
     * 状态：1有效 0已删除
     */
    @TableField("status")
    private Integer status;
}
