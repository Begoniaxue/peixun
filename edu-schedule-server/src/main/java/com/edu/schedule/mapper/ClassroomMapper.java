package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.Classroom;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教室Mapper接口
 */
@Mapper
public interface ClassroomMapper extends BaseMapper<Classroom> {
}
