package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.TeacherDTO;
import com.edu.schedule.entity.SysUser;

/**
 * 教师服务接口
 * 提供教师创建和查询功能
 */
public interface TeacherService {

    /**
     * 创建教师
     * 同时创建sys_user账号（role=TEACHER），密码BCrypt加密
     *
     * @param teacherDTO 教师信息
     * @return 创建结果
     */
    Result<Void> create(TeacherDTO teacherDTO);

    /**
     * 分页查询教师列表
     *
     * @param realName 教师真实姓名（模糊查询）
     * @param page     页码
     * @param size     每页条数
     * @return 分页结果
     */
    Result<PageResult<SysUser>> list(String realName, int page, int size);
}
