package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AssignStudentDTO;
import com.edu.schedule.dto.ClassGroupDTO;
import com.edu.schedule.entity.ClassGroup;
import com.edu.schedule.service.ClassGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/class-group")
@Tag(name = "班级管理")
public class ClassGroupController {

    @Autowired
    private ClassGroupService classGroupService;

    @PostMapping
    @Operation(summary = "开班")
    public Result<Void> create(@RequestBody @Valid ClassGroupDTO classGroupDTO) {
        return classGroupService.create(classGroupDTO);
    }

    @GetMapping("/list")
    @Operation(summary = "班级列表")
    public Result<PageResult<ClassGroup>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return classGroupService.list(name, status, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "班级详情")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        return classGroupService.getById(id);
    }

    @PutMapping("/{id}/finish")
    @Operation(summary = "结课")
    public Result<Void> finish(@PathVariable Long id) {
        return classGroupService.finish(id);
    }

    @PostMapping("/{id}/assign-students")
    @Operation(summary = "学员分班")
    public Result<Void> assignStudents(@PathVariable Long id, @RequestBody @Valid AssignStudentDTO assignStudentDTO) {
        return classGroupService.assignStudents(id, assignStudentDTO);
    }
}
