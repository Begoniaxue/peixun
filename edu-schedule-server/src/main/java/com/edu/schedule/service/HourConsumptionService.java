package com.edu.schedule.service;

import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.HourConsumptionDTO;
import com.edu.schedule.entity.HourConsumption;

/**
 * 课时消耗服务接口
 * 提供课时消耗录入和查询功能
 */
public interface HourConsumptionService {

    /**
     * 录入课时消耗
     * 创建课时消耗记录，同时更新class_student的remainingHours和consumedHours
     *
     * @param hourConsumptionDTO 课时消耗信息
     * @param operatorId         操作人ID
     * @return 创建结果
     */
    Result<Void> create(HourConsumptionDTO hourConsumptionDTO, Long operatorId);

    /**
     * 分页查询课时消耗记录
     *
     * @param classId   班级ID
     * @param studentId 学员ID
     * @param page      页码
     * @param size      每页条数
     * @return 分页结果
     */
    Result<PageResult<HourConsumption>> list(Long classId, Long studentId, int page, int size);
}
