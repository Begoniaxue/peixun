package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.StudentDTO;
import com.edu.schedule.entity.ClassStudent;
import com.edu.schedule.entity.ClassGroup;
import com.edu.schedule.entity.Student;
import com.edu.schedule.mapper.ClassGroupMapper;
import com.edu.schedule.mapper.ClassStudentMapper;
import com.edu.schedule.mapper.StudentMapper;
import com.edu.schedule.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学员服务实现类
 * 处理学员的增删改查及课时查询业务逻辑
 */
@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    @Autowired
    private ClassGroupMapper classGroupMapper;

    /**
     * 创建学员
     *
     * @param studentDTO 学员信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(StudentDTO studentDTO) {
        Student student = new Student();
        student.setName(studentDTO.getName());
        student.setPhone(studentDTO.getPhone());
        student.setAge(studentDTO.getAge());
        student.setRemark(studentDTO.getRemark());
        studentMapper.insert(student);
        return Result.ok();
    }

    /**
     * 修改学员
     *
     * @param id         学员ID
     * @param studentDTO 学员信息
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> update(Long id, StudentDTO studentDTO) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            return Result.fail("学员不存在");
        }
        student.setName(studentDTO.getName());
        student.setPhone(studentDTO.getPhone());
        student.setAge(studentDTO.getAge());
        student.setRemark(studentDTO.getRemark());
        studentMapper.updateById(student);
        return Result.ok();
    }

    /**
     * 分页查询学员列表
     *
     * @param name 学员姓名（模糊查询）
     * @param page 页码
     * @param size 每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<Student>> list(String name, int page, int size) {
        Page<Student> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Student::getName, name);
        }
        wrapper.orderByDesc(Student::getCreateTime);
        Page<Student> result = studentMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }

    /**
     * 获取学员详情
     *
     * @param id 学员ID
     * @return 学员详情
     */
    @Override
    public Result<Student> getById(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            return Result.fail("学员不存在");
        }
        return Result.ok(student);
    }

    /**
     * 查询学员在各班的课时情况
     * 返回学员在每个班级的剩余课时和已消课时
     *
     * @param studentId 学员ID
     * @return 各班课时情况列表
     */
    @Override
    public Result<List<Map<String, Object>>> getHours(Long studentId) {
        // 查询学员所在的所有班级关联记录
        List<ClassStudent> classStudents = classStudentMapper.selectList(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getStudentId, studentId)
        );
        List<Map<String, Object>> result = new ArrayList<>();
        for (ClassStudent cs : classStudents) {
            Map<String, Object> item = new HashMap<>();
            item.put("classId", cs.getClassId());
            item.put("studentId", cs.getStudentId());
            item.put("remainingHours", cs.getRemainingHours());
            item.put("consumedHours", cs.getConsumedHours());
            item.put("joinDate", cs.getJoinDate());
            // 查询班级名称
            ClassGroup classGroup = classGroupMapper.selectById(cs.getClassId());
            if (classGroup != null) {
                item.put("className", classGroup.getName());
            }
            result.add(item);
        }
        return Result.ok(result);
    }
}
