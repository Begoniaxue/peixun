package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HomeworkDTO;
import com.edu.schedule.entity.Homework;
import com.edu.schedule.mapper.HomeworkMapper;
import com.edu.schedule.service.HomeworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 作业服务实现类
 * 处理作业创建和查询业务逻辑
 */
@Service
public class HomeworkServiceImpl implements HomeworkService {

    @Autowired
    private HomeworkMapper homeworkMapper;

    /**
     * 创建作业
     *
     * @param homeworkDTO 作业信息
     * @param teacherId   教师ID
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(HomeworkDTO homeworkDTO, Long teacherId) {
        Homework homework = new Homework();
        homework.setClassId(homeworkDTO.getClassId());
        homework.setTeacherId(teacherId);
        homework.setTitle(homeworkDTO.getTitle());
        homework.setContent(homeworkDTO.getContent());
        homework.setDeadline(homeworkDTO.getDeadline());
        homework.setStatus(1);
        homeworkMapper.insert(homework);
        return Result.ok();
    }

    /**
     * 分页查询作业列表
     *
     * @param classId 班级ID
     * @param page    页码
     * @param size    每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<Homework>> list(Long classId, int page, int size) {
        Page<Homework> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Homework> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(Homework::getClassId, classId);
        }
        wrapper.eq(Homework::getStatus, 1);
        wrapper.orderByDesc(Homework::getCreateTime);
        Page<Homework> result = homeworkMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }
}
