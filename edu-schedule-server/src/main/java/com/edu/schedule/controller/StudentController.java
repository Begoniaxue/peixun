package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.StudentDTO;
import com.edu.schedule.entity.Student;
import com.edu.schedule.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 学员控制器
 * 提供学员的增删改查及课时查询功能
 */
@RestController
@RequestMapping("/api/student")
@Tag(name = "学员管理")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 创建学员
     *
     * @param studentDTO 学员信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建学员")
    public Result<Void> create(@RequestBody @Valid StudentDTO studentDTO) {
        return studentService.create(studentDTO);
    }

    /**
     * 修改学员
     *
     * @param id         学员ID
     * @param studentDTO 学员信息
     * @return 修改结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "修改学员")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid StudentDTO studentDTO) {
        return studentService.update(id, studentDTO);
    }

    /**
     * 分页查询学员列表
     *
     * @param name 学员姓名（模糊查询）
     * @param page 页码
     * @param size 每页条数
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "学员列表")
    public Result<PageResult<Student>> list(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return studentService.list(name, page, size);
    }

    /**
     * 查询学员课时情况
     * 返回学员在各班的课时消耗和剩余信息
     *
     * @param id 学员ID
     * @return 各班课时情况列表
     */
    @GetMapping("/{id}/hours")
    @Operation(summary = "学员课时查询")
    public Result<List<Map<String, Object>>> getHours(@PathVariable Long id) {
        return studentService.getHours(id);
    }
}
