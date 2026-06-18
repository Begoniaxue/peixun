package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.CourseDTO;
import com.edu.schedule.entity.Course;
import com.edu.schedule.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/course")
@Tag(name = "课程管理")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    @Operation(summary = "创建课程")
    public Result<Void> create(@RequestBody @Valid CourseDTO courseDTO) {
        return courseService.create(courseDTO);
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改课程")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid CourseDTO courseDTO) {
        return courseService.update(id, courseDTO);
    }

    @GetMapping("/list")
    @Operation(summary = "课程列表")
    public Result<PageResult<Course>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return courseService.list(name, status, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "课程详情")
    public Result<Course> getById(@PathVariable Long id) {
        return courseService.getById(id);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "课程上下架")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return courseService.updateStatus(id, status);
    }
}
