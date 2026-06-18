package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.TeacherDTO;
import com.edu.schedule.entity.SysUser;
import com.edu.schedule.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 教师控制器
 * 提供教师创建和查询功能
 */
@RestController
@RequestMapping("/api/teacher")
@Tag(name = "教师管理")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    /**
     * 创建教师
     * 同时创建sys_user账号（role=TEACHER），密码BCrypt加密
     *
     * @param teacherDTO 教师信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建教师")
    public Result<Void> create(@RequestBody @Valid TeacherDTO teacherDTO) {
        return teacherService.create(teacherDTO);
    }

    /**
     * 分页查询教师列表
     *
     * @param realName 教师真实姓名（模糊查询）
     * @param page     页码
     * @param size     每页条数
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "教师列表")
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String realName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return teacherService.list(realName, page, size);
    }
}
