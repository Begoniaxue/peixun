package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AttendanceCheckDTO;
import com.edu.schedule.entity.*;
import com.edu.schedule.mapper.*;
import com.edu.schedule.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 签到服务实现类
 * 处理签到面板查询、签到操作及签到记录查询业务逻辑
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    @Autowired
    private HourConsumptionMapper hourConsumptionMapper;

    /**
     * 获取签到面板
     * 返回排课信息和学员签到状态
     *
     * @param scheduleId 排课ID
     * @return 签到面板数据
     */
    @Override
    public Result<Map<String, Object>> getPanel(Long scheduleId) {
        // 查询排课信息
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            return Result.fail("排课记录不存在");
        }
        // 查询该排课的签到记录
        List<Attendance> attendances = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>()
                        .eq(Attendance::getScheduleId, scheduleId)
        );
        // 封装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("schedule", schedule);
        data.put("attendances", attendances);
        return Result.ok(data);
    }

    /**
     * 签到操作
     * 先删除该scheduleId的旧签到记录，再批量插入新记录；
     * 签到后自动为已签到学员（status=0出勤）消耗1课时
     *
     * @param attendanceCheckDTO 签到数据
     * @param teacherId          教师ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> check(AttendanceCheckDTO attendanceCheckDTO, Long teacherId) {
        Long scheduleId = attendanceCheckDTO.getScheduleId();
        // 查询排课信息
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            return Result.fail("排课记录不存在");
        }
        // 删除该排课的旧签到记录
        attendanceMapper.delete(
                new LambdaQueryWrapper<Attendance>()
                        .eq(Attendance::getScheduleId, scheduleId)
        );
        // 批量插入新签到记录，并为出勤学员消耗课时
        for (AttendanceCheckDTO.AttendanceRecord record : attendanceCheckDTO.getRecords()) {
            Attendance attendance = new Attendance();
            attendance.setScheduleId(scheduleId);
            attendance.setClassId(schedule.getClassId());
            attendance.setStudentId(record.getStudentId());
            attendance.setStatus(record.getStatus());
            attendanceMapper.insert(attendance);
            // 出勤学员（status=0）消耗1课时
            if (record.getStatus() == 0) {
                consumeHour(schedule.getClassId(), record.getStudentId(), scheduleId, teacherId);
            }
        }
        return Result.ok();
    }

    /**
     * 分页查询签到记录
     *
     * @param classId    班级ID
     * @param scheduleId 排课ID
     * @param page       页码
     * @param size       每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<Attendance>> list(Long classId, Long scheduleId, int page, int size) {
        Page<Attendance> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Attendance::getClassId, classId);
        }
        if (scheduleId != null) {
            wrapper.eq(Attendance::getScheduleId, scheduleId);
        }
        wrapper.orderByDesc(Attendance::getCreateTime);
        Page<Attendance> result = attendanceMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 为学员消耗1课时
     * 创建HourConsumption记录（type=1），更新class_student的remainingHours-1/consumedHours+1
     *
     * @param classId    班级ID
     * @param studentId  学员ID
     * @param scheduleId 排课ID
     * @param operatorId 操作人ID
     */
    private void consumeHour(Long classId, Long studentId, Long scheduleId, Long operatorId) {
        // 查询class_student记录
        ClassStudent classStudent = classStudentMapper.selectOne(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, classId)
                        .eq(ClassStudent::getStudentId, studentId)
        );
        if (classStudent == null) {
            return;
        }
        // 更新课时
        classStudent.setRemainingHours(classStudent.getRemainingHours() - 1);
        classStudent.setConsumedHours(classStudent.getConsumedHours() + 1);
        classStudentMapper.updateById(classStudent);
        // 创建课时消耗记录
        HourConsumption hc = new HourConsumption();
        hc.setClassId(classId);
        hc.setStudentId(studentId);
        hc.setScheduleId(scheduleId);
        hc.setHours(1);
        hc.setType(1);
        hc.setRemark("签到消耗课时");
        hc.setOperatorId(operatorId);
        hourConsumptionMapper.insert(hc);
    }
}
