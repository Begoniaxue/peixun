package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HomeworkDTO;
import com.edu.schedule.entity.Homework;
import com.edu.schedule.service.HomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/homework")
@Tag(name = "作业管理")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    @PostMapping
    @Operation(summary = "布置作业")
    public Result<Void> create(@RequestBody @Valid HomeworkDTO homeworkDTO,
                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return homeworkService.create(homeworkDTO, userId);
    }

    @GetMapping("/list")
    @Operation(summary = "作业列表")
    public Result<PageResult<Homework>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return homeworkService.list(classId, page, size);
    }
}
