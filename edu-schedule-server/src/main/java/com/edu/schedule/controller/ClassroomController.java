package com.edu.schedule.controller;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ClassroomDTO;
import com.edu.schedule.dto.OccupancyQueryDTO;
import com.edu.schedule.entity.Classroom;
import com.edu.schedule.entity.Schedule;
import com.edu.schedule.service.ClassroomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 教室控制器
 * 提供教室的增删改查及占用时段查询功能
 */
@RestController
@RequestMapping("/api/classroom")
@Tag(name = "教室管理")
public class ClassroomController {

    @Autowired
    private ClassroomService classroomService;

    /**
     * 创建教室
     *
     * @param classroomDTO 教室信息
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建教室")
    public Result<Void> create(@RequestBody @Valid ClassroomDTO classroomDTO) {
        return classroomService.create(classroomDTO);
    }

    /**
     * 修改教室
     *
     * @param id           教室ID
     * @param classroomDTO 教室信息
     * @return 修改结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "修改教室")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid ClassroomDTO classroomDTO) {
        return classroomService.update(id, classroomDTO);
    }

    /**
     * 分页查询教室列表
     *
     * @param name   教室名称（模糊查询）
     * @param status 教室状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    @GetMapping("/list")
    @Operation(summary = "教室列表")
    public Result<PageResult<Classroom>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return classroomService.list(name, status, page, size);
    }

    /**
     * 获取教室详情
     *
     * @param id 教室ID
     * @return 教室详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "教室详情")
    public Result<Classroom> getById(@PathVariable Long id) {
        return classroomService.getById(id);
    }

    /**
     * 查询教室占用看板
     * 返回该教室在指定日期的所有排课记录
     *
     * @param id               教室ID
     * @param occupancyQueryDTO 占用查询参数
     * @return 排课记录列表
     */
    @GetMapping("/{id}/occupancy")
    @Operation(summary = "教室占用看板")
    public Result<List<Schedule>> occupancy(
            @PathVariable Long id,
            @Valid OccupancyQueryDTO occupancyQueryDTO) {
        return classroomService.getOccupancy(id, occupancyQueryDTO.getDate());
    }
}
