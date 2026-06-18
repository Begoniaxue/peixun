package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 排课记录Mapper接口
 */
@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
}
