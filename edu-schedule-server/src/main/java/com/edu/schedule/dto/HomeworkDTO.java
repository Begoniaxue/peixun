package com.edu.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 作业DTO
 */
public class HomeworkDTO {

    /** 班级ID */
    @NotNull(message = "班级ID不能为空")
    private Long classId;

    /** 作业标题 */
    @NotBlank(message = "作业标题不能为空")
    private String title;

    /** 作业内容 */
    private String content;

    /** 截止时间 */
    private LocalDateTime deadline;

    public HomeworkDTO() {
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }
}
