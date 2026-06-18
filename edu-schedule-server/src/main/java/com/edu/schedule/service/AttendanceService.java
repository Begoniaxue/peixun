package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AttendanceCheckDTO;
import com.edu.schedule.entity.Attendance;

import java.util.Map;

/**
 * 签到服务接口
 * 提供签到面板查询、签到操作及签到记录查询功能
 */
public interface AttendanceService {

    /**
     * 获取签到面板
     * 返回排课信息和学员签到状态
     *
     * @param scheduleId 排课ID
     * @return 签到面板数据
     */
    Result<Map<String, Object>> getPanel(Long scheduleId);

    /**
     * 签到操作
     * 先删除该scheduleId的旧签到记录，再批量插入新记录；
     * 签到后自动为已签到学员消耗1课时
     *
     * @param attendanceCheckDTO 签到数据
     * @param teacherId          教师ID
     * @return 操作结果
     */
    Result<Void> check(AttendanceCheckDTO attendanceCheckDTO, Long teacherId);

    /**
     * 分页查询签到记录
     *
     * @param classId    班级ID
     * @param scheduleId 排课ID
     * @param page       页码
     * @param size       每页条数
     * @return 分页结果
     */
    Result<PageResult<Attendance>> list(Long classId, Long scheduleId, int page, int size);
}
