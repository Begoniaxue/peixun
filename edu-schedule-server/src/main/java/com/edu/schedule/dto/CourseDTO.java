package com.edu.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 课程DTO
 */
public class CourseDTO {

    /** 课程名称 */
    @NotBlank(message = "课程名称不能为空")
    private String name;

    /** 总课时 */
    @NotNull(message = "总课时不能为空")
    @Min(value = 1, message = "总课时不能小于1")
    private Integer totalHours;

    /** 每次课时长（分钟） */
    @NotNull(message = "课时时长不能为空")
    @Min(value = 1, message = "课时时长不能小于1")
    private Integer durationMin;

    /** 课程描述 */
    private String description;

    /** 适用年龄段 */
    private String ageRange;

    public CourseDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(Integer totalHours) {
        this.totalHours = totalHours;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAgeRange() {
        return ageRange;
    }

    public void setAgeRange(String ageRange) {
        this.ageRange = ageRange;
    }
}
