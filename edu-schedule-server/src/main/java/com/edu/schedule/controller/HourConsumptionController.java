package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HourConsumptionDTO;
import com.edu.schedule.entity.HourConsumption;
import com.edu.schedule.service.HourConsumptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 课时消耗控制器
 * 提供课时消耗录入和查询功能
 */
@RestController
@RequestMapping("/api/hour-consumption")
@Tag(name = "课时消耗管理")
public class HourConsumptionController {

    @Autowired
    private HourConsumptionService hourConsumptionService;

    /**
     * 录入课时消耗
     * 创建课时消耗记录，同时更新class_student的remainingHours和consumedHours
     *
     * @param hourConsumptionDTO 课时消耗信息
     * @param request            HTTP请求
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "录入课时消耗")
    public Result<Void> create(@RequestBody @Valid HourConsumptionDTO hourConsumptionDTO,
                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return hourConsumptionService.create(hourConsumptionDTO, userId);
    }

    /**
     * 分页查询课时消耗记录
     *
     * @param classId   班级ID
     * @param studentId 学员ID
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "课时消耗记录")
    public Result<PageResult<HourConsumption>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return hourConsumptionService.list(classId, studentId, page, size);
    }
}
