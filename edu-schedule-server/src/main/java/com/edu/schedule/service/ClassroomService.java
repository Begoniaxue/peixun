package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ClassroomDTO;
import com.edu.schedule.entity.Classroom;
import com.edu.schedule.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

/**
 * 教室服务接口
 * 提供教室的增删改查及占用时段查询功能
 */
public interface ClassroomService {

    /**
     * 创建教室
     *
     * @param classroomDTO 教室信息
     * @return 创建结果
     */
    Result<Void> create(ClassroomDTO classroomDTO);

    /**
     * 修改教室
     *
     * @param id           教室ID
     * @param classroomDTO 教室信息
     * @return 修改结果
     */
    Result<Void> update(Long id, ClassroomDTO classroomDTO);

    /**
     * 分页查询教室列表
     *
     * @param name   教室名称（模糊查询）
     * @param status 教室状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    Result<PageResult<Classroom>> list(String name, Integer status, int page, int size);

    /**
     * 获取教室详情
     *
     * @param id 教室ID
     * @return 教室详情
     */
    Result<Classroom> getById(Long id);

    /**
     * 查询教室某天的占用时段
     * 返回该教室在指定日期的所有排课记录
     *
     * @param classroomId 教室ID
     * @param date        日期
     * @return 排课记录列表
     */
    Result<List<Schedule>> getOccupancy(Long classroomId, LocalDate date);
}
