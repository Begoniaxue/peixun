package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.BatchScheduleDTO;
import com.edu.schedule.dto.ScheduleDTO;
import com.edu.schedule.entity.ClassGroup;
import com.edu.schedule.entity.Schedule;
import com.edu.schedule.mapper.ClassGroupMapper;
import com.edu.schedule.mapper.ScheduleMapper;
import com.edu.schedule.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 排课服务实现类
 * 处理排课创建、批量排课、日历查询、教师课表查询及删除业务逻辑
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private ClassGroupMapper classGroupMapper;

    /**
     * 创建排课
     * 必须校验教室冲突和教师冲突
     *
     * @param scheduleDTO 排课信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(ScheduleDTO scheduleDTO) {
        // 获取班级信息，得到教师ID
        ClassGroup classGroup = classGroupMapper.selectById(scheduleDTO.getClassId());
        if (classGroup == null) {
            return Result.fail("班级不存在");
        }
        Long teacherId = classGroup.getTeacherId();
        // 校验教室冲突
        String classroomConflict = checkClassroomConflict(
                scheduleDTO.getClassroomId(), scheduleDTO.getScheduleDate(),
                scheduleDTO.getStartTime(), scheduleDTO.getEndTime(), null);
        if (classroomConflict != null) {
            return Result.fail(classroomConflict);
        }
        // 校验教师冲突
        String teacherConflict = checkTeacherConflict(
                teacherId, scheduleDTO.getScheduleDate(),
                scheduleDTO.getStartTime(), scheduleDTO.getEndTime(), null);
        if (teacherConflict != null) {
            return Result.fail(teacherConflict);
        }
        // 创建排课记录
        Schedule schedule = new Schedule();
        schedule.setClassId(scheduleDTO.getClassId());
        schedule.setClassroomId(scheduleDTO.getClassroomId());
        schedule.setTeacherId(teacherId);
        schedule.setScheduleDate(scheduleDTO.getScheduleDate());
        schedule.setStartTime(scheduleDTO.getStartTime());
        schedule.setEndTime(scheduleDTO.getEndTime());
        schedule.setStatus(1);
        scheduleMapper.insert(schedule);
        return Result.ok();
    }

    /**
     * 批量排课（周循环）
     * 根据开始和结束日期，按指定星期几循环创建排课，每次都校验冲突
     *
     * @param batchScheduleDTO 批量排课信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchCreate(BatchScheduleDTO batchScheduleDTO) {
        // 获取班级信息，得到教师ID
        ClassGroup classGroup = classGroupMapper.selectById(batchScheduleDTO.getClassId());
        if (classGroup == null) {
            return Result.fail("班级不存在");
        }
        Long teacherId = classGroup.getTeacherId();
        // 计算日期范围内所有匹配的星期几日期
        List<LocalDate> dates = getDatesByWeekDay(
                batchScheduleDTO.getStartDate(), batchScheduleDTO.getEndDate(),
                batchScheduleDTO.getWeekDay());
        // 逐日创建排课并校验冲突
        for (LocalDate date : dates) {
            // 校验教室冲突
            String classroomConflict = checkClassroomConflict(
                    batchScheduleDTO.getClassroomId(), date,
                    batchScheduleDTO.getStartTime(), batchScheduleDTO.getEndTime(), null);
            if (classroomConflict != null) {
                return Result.fail("日期" + date + "教室冲突：" + classroomConflict);
            }
            // 校验教师冲突
            String teacherConflict = checkTeacherConflict(
                    teacherId, date,
                    batchScheduleDTO.getStartTime(), batchScheduleDTO.getEndTime(), null);
            if (teacherConflict != null) {
                return Result.fail("日期" + date + "教师冲突：" + teacherConflict);
            }
            // 创建排课记录
            Schedule schedule = new Schedule();
            schedule.setClassId(batchScheduleDTO.getClassId());
            schedule.setClassroomId(batchScheduleDTO.getClassroomId());
            schedule.setTeacherId(teacherId);
            schedule.setScheduleDate(date);
            schedule.setStartTime(batchScheduleDTO.getStartTime());
            schedule.setEndTime(batchScheduleDTO.getEndTime());
            schedule.setStatus(1);
            scheduleMapper.insert(schedule);
        }
        return Result.ok();
    }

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
    @Override
    public Result<List<Schedule>> getCalendar(LocalDate startDate, LocalDate endDate,
                                               Long classroomId, Long teacherId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Schedule::getScheduleDate, startDate);
        wrapper.le(Schedule::getScheduleDate, endDate);
        if (classroomId != null) {
            wrapper.eq(Schedule::getClassroomId, classroomId);
        }
        if (teacherId != null) {
            wrapper.eq(Schedule::getTeacherId, teacherId);
        }
        wrapper.eq(Schedule::getStatus, 1);
        wrapper.orderByAsc(Schedule::getScheduleDate, Schedule::getStartTime);
        List<Schedule> schedules = scheduleMapper.selectList(wrapper);
        return Result.ok(schedules);
    }

    /**
     * 教师自己的课表
     *
     * @param teacherId 教师ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 排课记录列表
     */
    @Override
    public Result<List<Schedule>> getMySchedule(Long teacherId, LocalDate startDate, LocalDate endDate) {
        List<Schedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getTeacherId, teacherId)
                        .ge(Schedule::getScheduleDate, startDate)
                        .le(Schedule::getScheduleDate, endDate)
                        .eq(Schedule::getStatus, 1)
                        .orderByAsc(Schedule::getScheduleDate, Schedule::getStartTime)
        );
        return Result.ok(schedules);
    }

    /**
     * 删除排课
     *
     * @param id 排课ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        Schedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            return Result.fail("排课记录不存在");
        }
        scheduleMapper.deleteById(id);
        return Result.ok();
    }

    /**
     * 校验教室冲突
     * 查询同一教室同一日期，已有排课时间段与新增时间段是否有重叠
     * 重叠条件：startTime < existingEndTime AND endTime > existingStartTime
     *
     * @param classroomId 教室ID
     * @param date        排课日期
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param excludeId   排除的排课ID（用于编辑场景，可为null）
     * @return 冲突描述，null表示无冲突
     */
    private String checkClassroomConflict(Long classroomId, LocalDate date,
                                           LocalTime startTime, LocalTime endTime, Long excludeId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getClassroomId, classroomId);
        wrapper.eq(Schedule::getScheduleDate, date);
        wrapper.eq(Schedule::getStatus, 1);
        if (excludeId != null) {
            wrapper.ne(Schedule::getId, excludeId);
        }
        List<Schedule> existingSchedules = scheduleMapper.selectList(wrapper);
        for (Schedule existing : existingSchedules) {
            if (startTime.isBefore(existing.getEndTime()) && endTime.isAfter(existing.getStartTime())) {
                return "教室在" + existing.getStartTime() + "-" + existing.getEndTime() + "已有排课";
            }
        }
        return null;
    }

    /**
     * 校验教师冲突
     * 查询同一教师同一日期，已有排课时间段与新增时间段是否有重叠
     *
     * @param teacherId  教师ID
     * @param date       排课日期
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @param excludeId  排除的排课ID（可为null）
     * @return 冲突描述，null表示无冲突
     */
    private String checkTeacherConflict(Long teacherId, LocalDate date,
                                         LocalTime startTime, LocalTime endTime, Long excludeId) {
        LambdaQueryWrapper<Schedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Schedule::getTeacherId, teacherId);
        wrapper.eq(Schedule::getScheduleDate, date);
        wrapper.eq(Schedule::getStatus, 1);
        if (excludeId != null) {
            wrapper.ne(Schedule::getId, excludeId);
        }
        List<Schedule> existingSchedules = scheduleMapper.selectList(wrapper);
        for (Schedule existing : existingSchedules) {
            if (startTime.isBefore(existing.getEndTime()) && endTime.isAfter(existing.getStartTime())) {
                return "教师在" + existing.getStartTime() + "-" + existing.getEndTime() + "已有排课";
            }
        }
        return null;
    }

    /**
     * 根据星期几获取日期范围内所有匹配的日期
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param weekDay   星期几（1-7，1=周一）
     * @return 匹配的日期列表
     */
    private List<LocalDate> getDatesByWeekDay(LocalDate startDate, LocalDate endDate, int weekDay) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            // ISO标准：1=周一，7=周日
            if (current.getDayOfWeek().getValue() == weekDay) {
                dates.add(current);
            }
            current = current.plus(1, ChronoUnit.DAYS);
        }
        return dates;
    }
}
