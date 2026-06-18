package com.edu.schedule.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 教室占用查询DTO
 */
public class OccupancyQueryDTO {

    /** 查询日期 */
    @NotNull(message = "查询日期不能为空")
    private LocalDate date;

    public OccupancyQueryDTO() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
