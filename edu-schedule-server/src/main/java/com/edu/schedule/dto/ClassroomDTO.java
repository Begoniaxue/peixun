package com.edu.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 教室DTO
 */
public class ClassroomDTO {

    /** 教室名称 */
    @NotBlank(message = "教室名称不能为空")
    private String name;

    /** 容量 */
    @NotNull(message = "容量不能为空")
    @Min(value = 1, message = "容量不能小于1")
    private Integer capacity;

    /** 位置 */
    private String location;

    /** 设备信息 */
    private String equipment;

    public ClassroomDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEquipment() {
        return equipment;
    }

    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }
}
