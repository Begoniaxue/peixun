package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.Student;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学员Mapper接口
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}
