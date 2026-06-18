package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.AssignStudentDTO;
import com.edu.schedule.dto.ClassGroupDTO;
import com.edu.schedule.entity.ClassGroup;
import com.edu.schedule.entity.ClassStudent;
import com.edu.schedule.entity.Course;
import com.edu.schedule.mapper.ClassGroupMapper;
import com.edu.schedule.mapper.ClassStudentMapper;
import com.edu.schedule.mapper.CourseMapper;
import com.edu.schedule.service.ClassGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 班级服务实现类
 * 处理班级的开班、查询、结课、学员分班等业务逻辑
 */
@Service
public class ClassGroupServiceImpl implements ClassGroupService {

    @Autowired
    private ClassGroupMapper classGroupMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    @Autowired
    private CourseMapper courseMapper;

    /**
     * 开班
     * 创建班级记录，同时创建class_student记录，设置remainingHours为course.totalHours
     *
     * @param classGroupDTO 班级信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(ClassGroupDTO classGroupDTO) {
        // 查询课程信息获取总课时
        Course course = courseMapper.selectById(classGroupDTO.getCourseId());
        if (course == null) {
            return Result.fail("课程不存在");
        }
        // 创建班级
        ClassGroup classGroup = new ClassGroup();
        classGroup.setName(classGroupDTO.getName());
        classGroup.setCourseId(classGroupDTO.getCourseId());
        classGroup.setTeacherId(classGroupDTO.getTeacherId());
        classGroup.setCapacity(classGroupDTO.getCapacity());
        classGroup.setStartDate(classGroupDTO.getStartDate());
        classGroup.setStatus(1);
        classGroupMapper.insert(classGroup);
        // 创建班级学员关联记录
        if (classGroupDTO.getStudentIds() != null && !classGroupDTO.getStudentIds().isEmpty()) {
            for (Long studentId : classGroupDTO.getStudentIds()) {
                ClassStudent cs = new ClassStudent();
                cs.setClassId(classGroup.getId());
                cs.setStudentId(studentId);
                cs.setRemainingHours(course.getTotalHours());
                cs.setConsumedHours(0);
                cs.setJoinDate(LocalDate.now());
                classStudentMapper.insert(cs);
            }
        }
        return Result.ok();
    }

    /**
     * 分页查询班级列表
     *
     * @param name   班级名称（模糊查询）
     * @param status 班级状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<ClassGroup>> list(String name, Integer status, int page, int size) {
        Page<ClassGroup> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ClassGroup> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(ClassGroup::getName, name);
        }
        if (status != null) {
            wrapper.eq(ClassGroup::getStatus, status);
        }
        wrapper.orderByDesc(ClassGroup::getCreateTime);
        Page<ClassGroup> result = classGroupMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 获取班级详情（含学员列表）
     *
     * @param id 班级ID
     * @return 班级详情及学员列表
     */
    @Override
    public Result<Map<String, Object>> getById(Long id) {
        ClassGroup classGroup = classGroupMapper.selectById(id);
        if (classGroup == null) {
            return Result.fail("班级不存在");
        }
        // 查询班级下的学员关联记录
        List<ClassStudent> classStudents = classStudentMapper.selectList(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, id)
        );
        Map<String, Object> data = new HashMap<>();
        data.put("classGroup", classGroup);
        data.put("students", classStudents);
        return Result.ok(data);
    }

    /**
     * 结课
     * 将班级状态更新为已结课
     *
     * @param id 班级ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> finish(Long id) {
        ClassGroup classGroup = classGroupMapper.selectById(id);
        if (classGroup == null) {
            return Result.fail("班级不存在");
        }
        classGroup.setStatus(2);
        classGroupMapper.updateById(classGroup);
        return Result.ok();
    }

    /**
     * 学员分班
     * 为班级添加学员，创建class_student记录
     *
     * @param id               班级ID
     * @param assignStudentDTO 学员分配信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> assignStudents(Long id, AssignStudentDTO assignStudentDTO) {
        ClassGroup classGroup = classGroupMapper.selectById(id);
        if (classGroup == null) {
            return Result.fail("班级不存在");
        }
        // 查询已有学员数量
        Long existCount = classStudentMapper.selectCount(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, id)
        );
        // 校验班级容量
        if (existCount + assignStudentDTO.getStudentIds().size() > classGroup.getCapacity()) {
            return Result.fail("超出班级容量");
        }
        // 批量创建班级学员关联记录
        for (Long studentId : assignStudentDTO.getStudentIds()) {
            // 检查学员是否已在班级中
            Long count = classStudentMapper.selectCount(
                    new LambdaQueryWrapper<ClassStudent>()
                            .eq(ClassStudent::getClassId, id)
                            .eq(ClassStudent::getStudentId, studentId)
            );
            if (count > 0) {
                continue;
            }
            ClassStudent cs = new ClassStudent();
            cs.setClassId(id);
            cs.setStudentId(studentId);
            cs.setRemainingHours(assignStudentDTO.getRemainingHours());
            cs.setConsumedHours(0);
            cs.setJoinDate(LocalDate.now());
            classStudentMapper.insert(cs);
        }
        return Result.ok();
    }
}
