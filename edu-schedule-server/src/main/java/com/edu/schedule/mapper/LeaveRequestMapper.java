package com.edu.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.schedule.entity.LeaveRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 请假/调课申请Mapper接口
 */
@Mapper
public interface LeaveRequestMapper extends BaseMapper<LeaveRequest> {
}
