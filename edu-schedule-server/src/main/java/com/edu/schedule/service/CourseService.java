package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.CourseDTO;
import com.edu.schedule.entity.Course;

/**
 * 课程服务接口
 * 提供课程的增删改查及上下架功能
 */
public interface CourseService {

    /**
     * 创建课程
     *
     * @param courseDTO 课程信息
     * @return 创建结果
     */
    Result<Void> create(CourseDTO courseDTO);

    /**
     * 修改课程
     *
     * @param id        课程ID
     * @param courseDTO 课程信息
     * @return 修改结果
     */
    Result<Void> update(Long id, CourseDTO courseDTO);

    /**
     * 分页查询课程列表
     *
     * @param name   课程名称（模糊查询）
     * @param status 课程状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    Result<PageResult<Course>> list(String name, Integer status, int page, int size);

    /**
     * 获取课程详情
     *
     * @param id 课程ID
     * @return 课程详情
     */
    Result<Course> getById(Long id);

    /**
     * 课程上下架
     * 校验已开班课程不可下架
     *
     * @param id     课程ID
     * @param status 目标状态
     * @return 操作结果
     */
    Result<Void> updateStatus(Long id, Integer status);
}
