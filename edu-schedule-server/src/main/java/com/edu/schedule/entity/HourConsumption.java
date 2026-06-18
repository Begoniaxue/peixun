package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 课时消耗记录实体类（不继承BaseEntity，无updateTime字段）
 */
@Data
@TableName("hour_consumption")
public class HourConsumption implements Serializable {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 关联排课记录ID
     */
    @TableField("schedule_id")
    private Long scheduleId;

    /**
     * 消耗课时数
     */
    @TableField("hours")
    private Integer hours;

    /**
     * 类型：1正常消耗 2请假顺延（退回）
     */
    @TableField("type")
    private Integer type;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作人ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除标识：0未删除 1已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
