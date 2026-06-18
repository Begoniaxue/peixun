package com.edu.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.schedule.common.PageResult;
import com.edu.schedule.common.Result;
import com.edu.schedule.dto.TeacherDTO;
import com.edu.schedule.entity.SysUser;
import com.edu.schedule.mapper.SysUserMapper;
import com.edu.schedule.service.TeacherService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 教师服务实现类
 * 处理教师创建和查询业务逻辑
 */
@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 创建教师
     * 同时创建sys_user账号（role=TEACHER），密码BCrypt加密
     *
     * @param teacherDTO 教师信息
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> create(TeacherDTO teacherDTO) {
        // 检查用户名是否已存在
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, teacherDTO.getUsername())
        );
        if (count > 0) {
            return Result.fail("用户名已存在");
        }
        // 创建用户账号
        SysUser user = new SysUser();
        user.setUsername(teacherDTO.getUsername());
        user.setPassword(BCrypt.hashpw(teacherDTO.getPassword(), BCrypt.gensalt()));
        user.setRealName(teacherDTO.getRealName());
        user.setPhone(teacherDTO.getPhone());
        user.setRole("TEACHER");
        user.setStatus(1);
        sysUserMapper.insert(user);
        return Result.ok();
    }

    /**
     * 分页查询教师列表
     * 只查询角色为TEACHER的用户
     *
     * @param realName 教师真实姓名（模糊查询）
     * @param page     页码
     * @param size     每页条数
     * @return 分页结果
     */
    @Override
    public Result<PageResult<SysUser>> list(String realName, int page, int size) {
        Page<SysUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getRole, "TEACHER");
        if (realName != null && !realName.isEmpty()) {
            wrapper.like(SysUser::getRealName, realName);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = sysUserMapper.selectPage(pageParam, wrapper);
        // 清除密码信息
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(new PageResult<>(result.getRecords(), result.getTotal()));
    }
}
