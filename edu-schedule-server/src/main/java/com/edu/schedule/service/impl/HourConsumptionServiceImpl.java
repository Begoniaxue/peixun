package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HourConsumptionDTO;
import com.edu.schedule.entity.ClassStudent;
import com.edu.schedule.entity.HourConsumption;
import com.edu.schedule.mapper.ClassStudentMapper;
import com.edu.schedule.mapper.HourConsumptionMapper;
import com.edu.schedule.service.HourConsumptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 课时消耗服务实现类
 * 处理课时消耗录入和查询业务逻辑
 */
@Service
public class HourConsumptionServiceImpl implements HourConsumptionService {

    @Autowired
    private HourConsumptionMapper hourConsumptionMapper;

    @Autowired
    private ClassStudentMapper classStudentMapper;

    /**
     * 录入课时消耗
     * 创建课时消耗记录，同时更新class_student的remainingHours和consumedHours
     *
     * @param hourConsumptionDTO 课时消耗信息
     * @param operatorId         操作人ID
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(HourConsumptionDTO hourConsumptionDTO, Long operatorId) {
        // 查询class_student记录
        ClassStudent classStudent = classStudentMapper.selectOne(
                new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, hourConsumptionDTO.getClassId())
                        .eq(ClassStudent::getStudentId, hourConsumptionDTO.getStudentId())
        );
        if (classStudent == null) {
            return Result.fail("学员不在该班级中");
        }
        // 校验剩余课时是否足够
        if (classStudent.getRemainingHours() < hourConsumptionDTO.getHours()) {
            return Result.fail("剩余课时不足");
        }
        // 更新class_student的课时
        classStudent.setRemainingHours(classStudent.getRemainingHours() - hourConsumptionDTO.getHours());
        classStudent.setConsumedHours(classStudent.getConsumedHours() + hourConsumptionDTO.getHours());
        classStudentMapper.updateById(classStudent);
        // 创建课时消耗记录
        HourConsumption hc = new HourConsumption();
        hc.setClassId(hourConsumptionDTO.getClassId());
        hc.setStudentId(hourConsumptionDTO.getStudentId());
        hc.setScheduleId(hourConsumptionDTO.getScheduleId());
        hc.setHours(hourConsumptionDTO.getHours());
        hc.setType(1);
        hc.setRemark(hourConsumptionDTO.getRemark());
        hc.setOperatorId(operatorId);
        hourConsumptionMapper.insert(hc);
        return Result.ok();
    }

    /**
     * 分页查询课时消耗记录
     *
     * @param classId   班级ID
     * @param studentId 学员ID
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<HourConsumption>> list(Long classId, Long studentId, int page, int size) {
        Page<HourConsumption> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<HourConsumption> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            wrapper.eq(HourConsumption::getClassId, classId);
        }
        if (studentId != null) {
            wrapper.eq(HourConsumption::getStudentId, studentId);
        }
        wrapper.orderByDesc(HourConsumption::getCreateTime);
        Page<HourConsumption> result = hourConsumptionMapper.selectPage(pageParam, wrapper);
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }
}
