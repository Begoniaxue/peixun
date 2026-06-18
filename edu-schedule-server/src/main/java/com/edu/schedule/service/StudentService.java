package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.StudentDTO;
import com.edu.schedule.entity.Student;

import java.util.List;
import java.util.Map;

/**
 * 学员服务接口
 * 提供学员的增删改查及课时查询功能
 */
public interface StudentService {

    /**
     * 创建学员
     *
     * @param studentDTO 学员信息
     * @return 创建结果
     */
    Result<Void> create(StudentDTO studentDTO);

    /**
     * 修改学员
     *
     * @param id         学员ID
     * @param studentDTO 学员信息
     * @return 修改结果
     */
    Result<Void> update(Long id, StudentDTO studentDTO);

    /**
     * 分页查询学员列表
     *
     * @param name 学员姓名（模糊查询）
     * @param page 页码
     * @param size 每页条数
     * @return 分页结果
     */
    Result<PageResult<Student>> list(String name, int page, int size);

    /**
     * 获取学员详情
     *
     * @param id 学员ID
     * @return 学员详情
     */
    Result<Student> getById(Long id);

    /**
     * 查询学员在各班的课时情况
     *
     * @param studentId 学员ID
     * @return 各班课时情况列表
     */
    Result<List<Map<String, Object>>> getHours(Long studentId);
}
