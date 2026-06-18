-- ============================================================
-- 培训机构排课教务系统 数据库建表SQL
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS edu_schedule DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE edu_schedule;

-- -----------------------------------------------------------
-- 1. 用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(50)  NOT NULL COMMENT '用户名',
    password        VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
    real_name       VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    role            VARCHAR(20)  NOT NULL COMMENT '角色: ADMIN/TEACHER',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- -----------------------------------------------------------
-- 2. 课程表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(100) NOT NULL COMMENT '课程名称',
    total_hours     INT          NOT NULL COMMENT '总课时数',
    duration_min    INT          NOT NULL COMMENT '单次课时时长(分钟)',
    description     VARCHAR(500) DEFAULT NULL COMMENT '课程描述',
    age_range       VARCHAR(50)  DEFAULT NULL COMMENT '适用年龄段',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1上架 0下架',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='课程表';

-- -----------------------------------------------------------
-- 3. 教室表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS classroom;
CREATE TABLE classroom (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(100) NOT NULL COMMENT '教室名称',
    capacity        INT          NOT NULL COMMENT '容纳人数',
    location        VARCHAR(200) DEFAULT NULL COMMENT '位置',
    equipment       VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='教室表';

-- -----------------------------------------------------------
-- 4. 班级表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS class_group;
CREATE TABLE class_group (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(100) NOT NULL COMMENT '班级名称',
    course_id       BIGINT       NOT NULL COMMENT '课程ID',
    teacher_id      BIGINT       NOT NULL COMMENT '授课教师ID',
    capacity        INT          NOT NULL COMMENT '班级容量',
    start_date      DATE         NOT NULL COMMENT '开课日期',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态: 0未开课 1进行中 2已结课',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_teacher_id (teacher_id)
) ENGINE=InnoDB COMMENT='班级表';

-- -----------------------------------------------------------
-- 5. 班级-学员关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS class_student;
CREATE TABLE class_student (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_id        BIGINT       NOT NULL COMMENT '班级ID',
    student_id      BIGINT       NOT NULL COMMENT '学员ID',
    remaining_hours INT          NOT NULL DEFAULT 0 COMMENT '剩余课时',
    consumed_hours  INT          NOT NULL DEFAULT 0 COMMENT '已消课时',
    join_date       DATE         NOT NULL COMMENT '入班日期',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_student (class_id, student_id),
    KEY idx_student_id (student_id)
) ENGINE=InnoDB COMMENT='班级学员关联表';

-- -----------------------------------------------------------
-- 6. 学员表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name            VARCHAR(50)  NOT NULL COMMENT '学员姓名',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '家长手机号',
    age             INT          DEFAULT NULL COMMENT '年龄',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE=InnoDB COMMENT='学员表';

-- -----------------------------------------------------------
-- 7. 排课记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS schedule;
CREATE TABLE schedule (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_id        BIGINT       NOT NULL COMMENT '班级ID',
    classroom_id    BIGINT       NOT NULL COMMENT '教室ID',
    teacher_id      BIGINT       NOT NULL COMMENT '教师ID',
    schedule_date   DATE         NOT NULL COMMENT '排课日期',
    start_time      TIME         NOT NULL COMMENT '开始时间',
    end_time        TIME         NOT NULL COMMENT '结束时间',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1正常 2已调课 3已停课',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_class_id (class_id),
    KEY idx_classroom_date (classroom_id, schedule_date),
    KEY idx_teacher_date (teacher_id, schedule_date),
    KEY idx_schedule_date (schedule_date)
) ENGINE=InnoDB COMMENT='排课记录表';

-- -----------------------------------------------------------
-- 8. 签到记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS attendance;
CREATE TABLE attendance (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    schedule_id     BIGINT       NOT NULL COMMENT '排课记录ID',
    class_id        BIGINT       NOT NULL COMMENT '班级ID',
    student_id      BIGINT       NOT NULL COMMENT '学员ID',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '签到状态: 0未签到 1已签到 2请假',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_schedule_id (schedule_id),
    KEY idx_student_id (student_id)
) ENGINE=InnoDB COMMENT='签到记录表';

-- -----------------------------------------------------------
-- 9. 作业表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS homework;
CREATE TABLE homework (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_id        BIGINT       NOT NULL COMMENT '班级ID',
    teacher_id      BIGINT       NOT NULL COMMENT '教师ID',
    title           VARCHAR(200) NOT NULL COMMENT '作业标题',
    content         TEXT         DEFAULT NULL COMMENT '作业内容',
    deadline        DATETIME     DEFAULT NULL COMMENT '截止日期',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1有效 0已删除',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_class_id (class_id),
    KEY idx_teacher_id (teacher_id)
) ENGINE=InnoDB COMMENT='作业表';

-- -----------------------------------------------------------
-- 10. 请假/调课申请表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS leave_request;
CREATE TABLE leave_request (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    teacher_id      BIGINT       NOT NULL COMMENT '教师ID',
    schedule_id     BIGINT       NOT NULL COMMENT '原排课记录ID',
    type            TINYINT      NOT NULL COMMENT '类型: 1调课 2停课',
    reason          VARCHAR(500) NOT NULL COMMENT '请假原因',
    target_date     DATE         DEFAULT NULL COMMENT '调课目标日期(type=1时必填)',
    target_start    TIME         DEFAULT NULL COMMENT '调课目标开始时间(type=1时必填)',
    target_end      TIME         DEFAULT NULL COMMENT '调课目标结束时间(type=1时必填)',
    target_classroom_id BIGINT   DEFAULT NULL COMMENT '调课目标教室ID(type=1时必填)',
    approval_status TINYINT      NOT NULL DEFAULT 0 COMMENT '审批状态: 0待审批 1已通过 2已拒绝',
    approval_remark VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    approver_id     BIGINT       DEFAULT NULL COMMENT '审批人ID',
    approval_time   DATETIME     DEFAULT NULL COMMENT '审批时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_teacher_id (teacher_id),
    KEY idx_approval_status (approval_status)
) ENGINE=InnoDB COMMENT='请假调课申请表';

-- -----------------------------------------------------------
-- 11. 课时消耗记录表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS hour_consumption;
CREATE TABLE hour_consumption (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    class_id        BIGINT       NOT NULL COMMENT '班级ID',
    student_id      BIGINT       NOT NULL COMMENT '学员ID',
    schedule_id     BIGINT       DEFAULT NULL COMMENT '关联排课记录ID',
    hours           INT          NOT NULL COMMENT '消耗课时数',
    type            TINYINT      NOT NULL COMMENT '类型: 1正常消耗 2请假顺延(退回)',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    operator_id     BIGINT       NOT NULL COMMENT '操作人ID',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_class_student (class_id, student_id),
    KEY idx_student_id (student_id)
) ENGINE=InnoDB COMMENT='课时消耗记录表';

-- ===========================================================
-- 初始化数据
-- ===========================================================

-- 管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, phone, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000000', 'ADMIN');

-- 教师账号 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, role) VALUES
('teacher01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张老师', '13800000001', 'TEACHER'),
('teacher02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李老师', '13800000002', 'TEACHER');

-- 示例教室
INSERT INTO classroom (name, capacity, location, equipment) VALUES
('A101', 30, 'A栋1楼', '投影仪、白板'),
('A201', 20, 'A栋2楼', '投影仪、白板、音响'),
('B101', 25, 'B栋1楼', '白板');

-- 示例课程
INSERT INTO course (name, total_hours, duration_min, description, age_range) VALUES
('少儿英语基础班', 48, 90, '适合零基础少儿英语启蒙', '4-6岁'),
('数学思维提升班', 36, 60, '培养数学逻辑思维能力', '7-9岁'),
('创意美术班', 24, 120, '激发创意与动手能力', '5-8岁');

-- 示例学员
INSERT INTO student (name, phone, age, remark) VALUES
('小明', '13900000001', 5, '英语基础班学员'),
('小红', '13900000002', 7, '数学思维班学员'),
('小刚', '13900000003', 6, '美术班学员');
