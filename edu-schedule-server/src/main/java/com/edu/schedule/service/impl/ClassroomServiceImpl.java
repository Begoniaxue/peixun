package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.ClassroomDTO;
import com.edu.schedule.entity.Classroom;
import com.edu.schedule.entity.Schedule;
import com.edu.schedule.mapper.ClassroomMapper;
import com.edu.schedule.mapper.ScheduleMapper;
import com.edu.schedule.service.ClassroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 教室服务实现类
 * 处理教室的增删改查及占用时段查询业务逻辑
 */
@Service
public class ClassroomServiceImpl implements ClassroomService {

    @Autowired
    private ClassroomMapper classroomMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    /**
     * 创建教室
     *
     * @param classroomDTO 教室信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(ClassroomDTO classroomDTO) {
        Classroom classroom = new Classroom();
        classroom.setName(classroomDTO.getName());
        classroom.setCapacity(classroomDTO.getCapacity());
        classroom.setLocation(classroomDTO.getLocation());
        classroom.setEquipment(classroomDTO.getEquipment());
        classroom.setStatus(1);
        classroomMapper.insert(classroom);
        return Result.ok();
    }

    /**
     * 修改教室
     *
     * @param id           教室ID
     * @param classroomDTO 教室信息
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> update(Long id, ClassroomDTO classroomDTO) {
        Classroom classroom = classroomMapper.selectById(id);
        if (classroom == null) {
            return Result.fail("教室不存在");
        }
        classroom.setName(classroomDTO.getName());
        classroom.setCapacity(classroomDTO.getCapacity());
        classroom.setLocation(classroomDTO.getLocation());
        classroom.setEquipment(classroomDTO.getEquipment());
        classroomMapper.updateById(classroom);
        return Result.ok();
    }

    /**
     * 分页查询教室列表
     *
     * @param name   教室名称（模糊查询）
     * @param status 教室状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<Classroom>> list(String name, Integer status, int page, int size) {
        Page<Classroom> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Classroom> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Classroom::getName, name);
        }
        if (status != null) {
            wrapper.eq(Classroom::getStatus, status);
        }
        wrapper.orderByDesc(Classroom::getCreateTime);
        Page<Classroom> result = classroomMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 获取教室详情
     *
     * @param id 教室ID
     * @return 教室详情
     */
    @Override
    public Result<Classroom> getById(Long id) {
        Classroom classroom = classroomMapper.selectById(id);
        if (classroom == null) {
            return Result.fail("教室不存在");
        }
        return Result.ok(classroom);
    }

    /**
     * 查询教室某天的占用时段
     * 返回该教室在指定日期的所有正常排课记录
     *
     * @param classroomId 教室ID
     * @param date        日期
     * @return 排课记录列表
     */
    @Override
    public Result<List<Schedule>> getOccupancy(Long classroomId, LocalDate date) {
        List<Schedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getClassroomId, classroomId)
                        .eq(Schedule::getScheduleDate, date)
                        .eq(Schedule::getStatus, 1)
                        .orderByAsc(Schedule::getStartTime)
        );
        return Result.ok(schedules);
    }
}
