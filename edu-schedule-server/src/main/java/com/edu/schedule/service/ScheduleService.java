package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.BatchScheduleDTO;
import com.edu.schedule.dto.ScheduleDTO;
import com.edu.schedule.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

/**
 * 排课服务接口
 * 提供排课创建、批量排课、日历查询、教师课表查询及删除功能
 */
public interface ScheduleService {

    /**
     * 创建排课
     * 必须校验教室冲突和教师冲突
     *
     * @param scheduleDTO 排课信息
     * @return 创建结果
     */
    Result<Void> create(ScheduleDTO scheduleDTO);

    /**
     * 批量排课（周循环）
     * 每次排课都校验冲突
     *
     * @param batchScheduleDTO 批量排课信息
     * @return 创建结果
     */
    Result<Void> batchCreate(BatchScheduleDTO batchScheduleDTO);

    /**
     * 日历查询
     * 根据日期范围、教室、教师查询排课记录
     *
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @param classroomId 教室ID（可选）
     * @param teacherId   教师ID（可选）
     * @return 排课记录列表
     */
    Result<List<Schedule>> getCalendar(LocalDate startDate, LocalDate endDate, Long classroomId, Long teacherId);

    /**
     * 教师自己的课表
     *
     * @param teacherId 教师ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 排课记录列表
     */
    Result<List<Schedule>> getMySchedule(Long teacherId, LocalDate startDate, LocalDate endDate);

    /**
     * 删除排课
     *
     * @param id 排课ID
     * @return 删除结果
     */
    Result<Void> delete(Long id);
}
