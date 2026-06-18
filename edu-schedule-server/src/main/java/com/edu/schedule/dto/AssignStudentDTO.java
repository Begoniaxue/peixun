package com.edu.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 分配学生DTO
 */
public class AssignStudentDTO {

    /** 学生ID列表 */
    @NotEmpty(message = "学生ID列表不能为空")
    private List<Long> studentIds;

    /** 剩余课时 */
    @NotNull(message = "剩余课时不能为空")
    @Min(value = 0, message = "剩余课时不能为负数")
    private Integer remainingHours;

    public AssignStudentDTO() {
    }

    public List<Long> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }

    public Integer getRemainingHours() {
        return remainingHours;
    }

    public void setRemainingHours(Integer remainingHours) {
        this.remainingHours = remainingHours;
    }
}
