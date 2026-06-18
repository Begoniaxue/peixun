package com.edu.schedule.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.schedule.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教室实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("classroom")
public class Classroom extends BaseEntity {

    /**
     * 教室名称
     */
    @TableField("name")
    private String name;

    /**
     * 容纳人数
     */
    @TableField("capacity")
    private Integer capacity;

    /**
     * 位置
     */
    @TableField("location")
    private String location;

    /**
     * 设备描述
     */
    @TableField("equipment")
    private String equipment;

    /**
     * 状态：1启用 0停用
     */
    @TableField("status")
    private Integer status;
}
