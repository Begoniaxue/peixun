package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到记录Mapper接口
 */
@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}
