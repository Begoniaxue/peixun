package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.CourseDTO;
import com.edu.schedule.entity.ClassGroup;
import com.edu.schedule.entity.Course;
import com.edu.schedule.mapper.ClassGroupMapper;
import com.edu.schedule.mapper.CourseMapper;
import com.edu.schedule.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程服务实现类
 * 处理课程的增删改查及上下架业务逻辑
 */
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ClassGroupMapper classGroupMapper;

    /**
     * 创建课程
     *
     * @param courseDTO 课程信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(CourseDTO courseDTO) {
        Course course = new Course();
        course.setName(courseDTO.getName());
        course.setTotalHours(courseDTO.getTotalHours());
        course.setDurationMin(courseDTO.getDurationMin());
        course.setDescription(courseDTO.getDescription());
        course.setAgeRange(courseDTO.getAgeRange());
        course.setStatus(1);
        courseMapper.insert(course);
        return Result.ok();
    }

    /**
     * 修改课程
     *
     * @param id        课程ID
     * @param courseDTO 课程信息
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> update(Long id, CourseDTO courseDTO) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Result.fail("课程不存在");
        }
        course.setName(courseDTO.getName());
        course.setTotalHours(courseDTO.getTotalHours());
        course.setDurationMin(courseDTO.getDurationMin());
        course.setDescription(courseDTO.getDescription());
        course.setAgeRange(courseDTO.getAgeRange());
        courseMapper.updateById(course);
        return Result.ok();
    }

    /**
     * 分页查询课程列表
     *
     * @param name   课程名称（模糊查询）
     * @param status 课程状态
     * @param page   页码
     * @param size   每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<Course>> list(String name, Integer status, int page, int size) {
        Page<Course> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Course::getName, name);
        }
        if (status != null) {
            wrapper.eq(Course::getStatus, status);
        }
        wrapper.orderByDesc(Course::getCreateTime);
        Page<Course> result = courseMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 获取课程详情
     *
     * @param id 课程ID
     * @return 课程详情
     */
    @Override
    public Result<Course> getById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Result.fail("课程不存在");
        }
        return Result.ok(course);
    }

    /**
     * 课程上下架
     * 校验已开班课程不可下架
     *
     * @param id     课程ID
     * @param status 目标状态
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> updateStatus(Long id, Integer status) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Result.fail("课程不存在");
        }
        // 下架时校验是否有进行中的班级
        if (status == 0) {
            List<ClassGroup> groups = classGroupMapper.selectList(
                    new LambdaQueryWrapper<ClassGroup>()
                            .eq(ClassGroup::getCourseId, id)
                            .in(ClassGroup::getStatus, 0, 1)
            );
            if (!groups.isEmpty()) {
                return Result.fail("该课程已有开班记录，不可下架");
            }
        }
        course.setStatus(status);
        courseMapper.updateById(course);
        return Result.ok();
    }
}
