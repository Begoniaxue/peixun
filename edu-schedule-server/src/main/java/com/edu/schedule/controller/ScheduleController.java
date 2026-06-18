package com.edu.schedule.controller;

import com.edu.schedule.common.Result;
import com.edu.schedule.dto.BatchScheduleDTO;
import com.edu.schedule.dto.CalendarQueryDTO;
import com.edu.schedule.dto.ScheduleDTO;
import com.edu.schedule.entity.Schedule;
import com.edu.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 排课控制器
 * 提供排课创建、批量排课、日历查询、教师课表查询及删除功能
 */
@RestController
@RequestMapping("/api/schedule")
@Tag(name = "排课管理")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    /**
     * 创建排课
     * 必须校验教室冲突和教师冲突
     *
     * @param scheduleDTO 排课信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建排课")
    public Result<Void> create(@RequestBody @Valid ScheduleDTO scheduleDTO) {
        return scheduleService.create(scheduleDTO);
    }

    /**
     * 批量排课（周循环）
     * 在指定日期范围内，每周的指定星期几创建排课，每次排课都校验冲突
     *
     * @param batchScheduleDTO 批量排课信息
     * @return 创建结果
     */
    @PostMapping("/batch")
    @Operation(summary = "批量排课")
    public Result<Void> batchCreate(@RequestBody @Valid BatchScheduleDTO batchScheduleDTO) {
        return scheduleService.batchCreate(batchScheduleDTO);
    }

    /**
     * 日历查询
     * 根据日期范围、教室、教师查询排课记录
     *
     * @param calendarQueryDTO 日历查询参数
     * @return 排课记录列表
     */
    @GetMapping("/calendar")
    @Operation(summary = "日历查询")
    public Result<List<Schedule>> calendar(@Valid CalendarQueryDTO calendarQueryDTO) {
        return scheduleService.getCalendar(
                calendarQueryDTO.getStartDate(),
                calendarQueryDTO.getEndDate(),
                calendarQueryDTO.getClassroomId(),
                calendarQueryDTO.getTeacherId());
    }

    /**
     * 我的课表（教师端）
     * 从请求属性中获取当前登录用户的userId作为teacherId查询课表
     *
     * @param request   HTTP请求
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 排课记录列表
     */
    @GetMapping("/my")
    @Operation(summary = "我的课表")
    public Result<List<Schedule>> mySchedule(
            HttpServletRequest request,
            @RequestParam @Valid LocalDate startDate,
            @RequestParam @Valid LocalDate endDate) {
        Long userId = (Long) request.getAttribute("userId");
        return scheduleService.getMySchedule(userId, startDate, endDate);
    }

    /**
     * 删除排课
     *
     * @param id 排课ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除排课")
    public Result<Void> delete(@PathVariable Long id) {
        return scheduleService.delete(id);
    }
}
