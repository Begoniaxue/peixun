# 培训机构排课教务系统 — 接口文档

> 基础路径: `/api`
> 统一返回体: `{ "code": 200, "msg": "success", "data": {} }`
> 认证方式: 请求头 `Authorization: Bearer {token}`

---

## 一、认证模块

### 1.1 登录
- **POST** `/auth/login`
- 入参:
```json
{ "username": "admin", "password": "admin123" }
```
- 出参:
```json
{
  "code": 200, "msg": "success",
  "data": {
    "token": "eyJhbG...",
    "user": { "id": 1, "username": "admin", "realName": "系统管理员", "role": "ADMIN", "phone": "13800000000" }
  }
}
```

### 1.2 获取当前用户信息
- **GET** `/auth/info`
- 出参: 同上 user 对象

---

## 二、课程管理（教务）

### 2.1 创建课程
- **POST** `/course`
- 入参:
```json
{ "name": "少儿英语", "totalHours": 48, "durationMin": 90, "description": "...", "ageRange": "4-6岁" }
```

### 2.2 修改课程
- **PUT** `/course/{id}`
- 入参: 同创建

### 2.3 课程列表
- **GET** `/course/list?name=&status=&page=1&size=10`

### 2.4 课程详情
- **GET** `/course/{id}`

### 2.5 上下架课程
- **PUT** `/course/{id}/status?status=0`

---

## 三、教室管理（教务）

### 3.1 创建教室
- **POST** `/classroom`
- 入参:
```json
{ "name": "A101", "capacity": 30, "location": "A栋1楼", "equipment": "投影仪" }
```

### 3.2 修改教室
- **PUT** `/classroom/{id}`

### 3.3 教室列表
- **GET** `/classroom/list?name=&status=&page=1&size=10`

### 3.4 教室占用看板
- **GET** `/classroom/{id}/occupancy?date=2026-06-18`
- 出参:
```json
{
  "data": [
    { "scheduleId": 1, "className": "英语1班", "teacherName": "张老师", "startTime": "09:00", "endTime": "10:30" }
  ]
}
```

---

## 四、班级管理（教务）

### 4.1 开班
- **POST** `/class-group`
- 入参:
```json
{
  "name": "英语1班", "courseId": 1, "teacherId": 2,
  "capacity": 20, "startDate": "2026-07-01",
  "studentIds": [1, 2]
}
```

### 4.2 班级列表
- **GET** `/class-group/list?name=&status=&page=1&size=10`

### 4.3 班级详情
- **GET** `/class-group/{id}`

### 4.4 结课
- **PUT** `/class-group/{id}/finish`

### 4.5 学员分班
- **POST** `/class-group/{id}/assign-students`
- 入参:
```json
{ "studentIds": [3, 4], "remainingHours": 48 }
```

---

## 五、学员管理（教务）

### 5.1 添加学员
- **POST** `/student`
- 入参:
```json
{ "name": "小明", "phone": "13900000001", "age": 5, "remark": "" }
```

### 5.2 学员列表
- **GET** `/student/list?name=&phone=&page=1&size=10`

### 5.3 学员课时查询
- **GET** `/student/{id}/hours`
- 出参:
```json
{
  "data": [
    { "className": "英语1班", "remainingHours": 40, "consumedHours": 8 }
  ]
}
```

---

## 六、排课管理（教务）

### 6.1 创建排课
- **POST** `/schedule`
- 入参:
```json
{
  "classId": 1, "classroomId": 1,
  "scheduleDate": "2026-07-01", "startTime": "09:00", "endTime": "10:30"
}
```
- 规则: 同一教室同一时段不可冲突；同一教师同一时段不可冲突

### 6.2 批量排课（周循环）
- **POST** `/schedule/batch`
- 入参:
```json
{
  "classId": 1, "classroomId": 1,
  "startDate": "2026-07-01", "endDate": "2026-08-31",
  "weekDay": 1, "startTime": "09:00", "endTime": "10:30"
}
```

### 6.3 排课日历
- **GET** `/schedule/calendar?startDate=2026-06-15&endDate=2026-06-21&classroomId=&teacherId=`
- 出参:
```json
{
  "data": [
    {
      "id": 1, "scheduleDate": "2026-06-18", "startTime": "09:00", "endTime": "10:30",
      "className": "英语1班", "classroomName": "A101", "teacherName": "张老师", "status": 1
    }
  ]
}
```

### 6.4 删除排课
- **DELETE** `/schedule/{id}`

---

## 七、教师管理（教务）

### 7.1 添加教师（自动创建账号）
- **POST** `/teacher`
- 入参:
```json
{ "username": "teacher03", "password": "123456", "realName": "王老师", "phone": "13800000003" }
```

### 7.2 教师列表
- **GET** `/teacher/list?realName=&page=1&size=10`

---

## 八、请假/调课审批（教务）

### 8.1 审批列表
- **GET** `/leave-request/list?approvalStatus=0&type=&page=1&size=10`

### 8.2 审批操作
- **PUT** `/leave-request/{id}/approve`
- 入参:
```json
{ "approvalStatus": 1, "approvalRemark": "同意" }
```
- 逻辑: 通过后自动更新排课；停课通过后自动顺延学员课时

---

## 九、教师端接口

### 9.1 我的课表
- **GET** `/schedule/my?startDate=2026-06-15&endDate=2026-06-21`
- 根据 Token 中 teacherId 过滤

### 9.2 课堂签到 — 获取签到面板
- **GET** `/attendance/panel?scheduleId=1`
- 出参:
```json
{
  "data": {
    "scheduleInfo": { "scheduleDate": "2026-06-18", "startTime": "09:00", "className": "英语1班" },
    "students": [
      { "studentId": 1, "studentName": "小明", "status": 0 }
    ]
  }
}
```

### 9.3 课堂签到 — 提交签到
- **POST** `/attendance/check`
- 入参:
```json
{ "scheduleId": 1, "records": [{ "studentId": 1, "status": 1 }, { "studentId": 2, "status": 2 }] }
```

### 9.4 签到记录
- **GET** `/attendance/list?classId=1&scheduleId=&page=1&size=10`

### 9.5 布置作业
- **POST** `/homework`
- 入参:
```json
{ "classId": 1, "title": "第一单元练习", "content": "完成课本P10-P12", "deadline": "2026-06-25 18:00:00" }
```

### 9.6 作业列表
- **GET** `/homework/list?classId=1&page=1&size=10`

### 9.7 提交请假
- **POST** `/leave-request`
- 入参:
```json
{
  "scheduleId": 1, "type": 2, "reason": "身体不适",
  "targetDate": null, "targetStart": null, "targetEnd": null, "targetClassroomId": null
}
```

### 9.8 我的请假记录
- **GET** `/leave-request/my?page=1&size=10`

### 9.9 录入学员课时消耗
- **POST** `/hour-consumption`
- 入参:
```json
{ "classId": 1, "studentId": 1, "scheduleId": 1, "hours": 1, "remark": "正常上课" }
```

### 9.10 学员课时消耗记录
- **GET** `/hour-consumption/list?classId=1&studentId=&page=1&size=10`
