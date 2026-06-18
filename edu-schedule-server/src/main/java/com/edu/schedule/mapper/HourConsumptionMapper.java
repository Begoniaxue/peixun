package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.HourConsumption;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课时消耗记录Mapper接口
 */
@Mapper
public interface HourConsumptionMapper extends BaseMapper<HourConsumption> {
}
