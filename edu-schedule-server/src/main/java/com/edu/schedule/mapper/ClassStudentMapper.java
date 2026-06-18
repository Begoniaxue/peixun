package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.ClassStudent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班级学员关联Mapper接口
 */
@Mapper
public interface ClassStudentMapper extends BaseMapper<ClassStudent> {
}
