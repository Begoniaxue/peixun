package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HomeworkDTO;
import com.edu.schedule.entity.Homework;

/**
 * 作业服务接口
 * 提供作业创建和查询功能
 */
public interface HomeworkService {

    /**
     * 创建作业
     *
     * @param homeworkDTO 作业信息
     * @param teacherId   教师ID
     * @return 创建结果
     */
    Result<Void> create(HomeworkDTO homeworkDTO, Long teacherId);

    /**
     * 分页查询作业列表
     *
     * @param classId 班级ID
     * @param page    页码
     * @param size    每页条数
     * @return 分页结果
     */
    Result<PageResult<Homework>> list(Long classId, int page, int size);
}
