package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AttendanceCheckDTO;
import com.edu.schedule.entity.Attendance;
import com.edu.schedule.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@Tag(name = "签到管理")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/panel")
    @Operation(summary = "签到面板")
    public Result<Map<String, Object>> panel(@RequestParam Long scheduleId) {
        return attendanceService.getPanel(scheduleId);
    }

    @PostMapping("/check")
    @Operation(summary = "签到")
    public Result<Void> check(@RequestBody @Valid AttendanceCheckDTO attendanceCheckDTO,
                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return attendanceService.check(attendanceCheckDTO, userId);
    }

    @GetMapping("/list")
    @Operation(summary = "签到记录")
    public Result<PageResult<Attendance>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return attendanceService.list(classId, scheduleId, page, size);
    }
}
