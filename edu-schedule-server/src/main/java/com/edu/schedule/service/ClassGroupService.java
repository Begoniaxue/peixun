package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AssignStudentDTO;
import com.edu.schedule.dto.ClassGroupDTO;
import com.edu.schedule.entity.ClassGroup;

import java.util.Map;

/**
 * 班级服务接口
 * 提供班级的开班、查询、结课、学员分班等功能
 */
public interface ClassGroupService {

    /**
     * 开班
     * 创建班级记录，同时创建class_student记录，
     * 设置remainingHours为course.totalHours
     *
     * @param classGroupDTO 班级信息
     * @return 创建结果
     */
    Result<Void> create(ClassGroupDTO classGroupDTO);

    /**
     * 分页查询班级列表
     *
     * @param name   班级名称（模糊查询）
     * @param status 班级状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    Result<PageResult<ClassGroup>> list(String name, Integer status, int page, int size);

    /**
     * 获取班级详情（含学员列表）
     *
     * @param id 班级ID
     * @return 班级详情及学员列表
     */
    Result<Map<String, Object>> getById(Long id);

    /**
     * 结课
     * 将班级状态更新为已结课
     *
     * @param id 班级ID
     * @return 操作结果
     */
    Result<Void> finish(Long id);

    /**
     * 学员分班
     * 为班级添加学员，创建class_student记录
     *
     * @param id              班级ID
     * @param assignStudentDTO 学员分配信息
     * @return 操作结果
     */
    Result<Void> assignStudents(Long id, AssignStudentDTO assignStudentDTO);
}
