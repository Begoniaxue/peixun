# 培训机构排课教务系统 — 启动部署步骤

## 环境要求

| 依赖 | 版本要求 |
|------|----------|
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 16+ |
| npm | 8+ |
| MySQL | 8.0+ |

---

## 一、数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行建表脚本
source /path/to/peixun2/sql/init.sql
```

脚本会自动创建 `edu_schedule` 数据库及所有表，并插入初始数据：
- 管理员账号: `admin` / `admin123`
- 教师账号: `teacher01` / `123456`、`teacher02` / `123456`

---

## 二、后端启动

```bash
# 进入后端项目目录
cd edu-schedule-server

# 编译打包（跳过测试）
mvn clean package -DskipTests

# 运行
java -jar target/edu-schedule-server-1.0.0.jar
```

或开发模式直接运行：

```bash
cd edu-schedule-server
mvn spring-boot:run
```

### 配置说明

配置文件: `src/main/resources/application.yml`

```yaml
server:
  port: 8080                    # 服务端口

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/edu_schedule?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root               # 数据库用户名（按实际修改）
    password: 123456             # 数据库密码（按实际修改）
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 验证后端启动成功

- 访问接口文档: http://localhost:8080/doc.html
- 控制台显示 `Started EduScheduleApplication`

---

## 三、前端启动

```bash
# 进入前端项目目录
cd edu-schedule-web

# 安装依赖
npm install

# 开发模式启动
npm run dev
```

### 验证前端启动成功

- 访问 http://localhost:5173
- 看到登录页面即成功

### 生产构建

```bash
npm run build
```

构建产物在 `dist/` 目录，可部署到 Nginx 等 Web 服务器。

---

## 四、Nginx 部署（生产环境）

```nginx
server {
    listen       80;
    server_name  your-domain.com;

    # 前端静态资源
    location / {
        root   /usr/share/nginx/html/edu-schedule;
        index  index.html;
        try_files $uri $uri/ /index.html;
    }

    # 后端API代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

---

## 五、系统使用流程

### 教务端
1. 使用 `admin / admin123` 登录
2. 先创建课程 → 添加教室 → 添加教师
3. 开班（选择课程+教师+设置容量）
4. 添加学员并分班
5. 在排课日历中排课
6. 审批教师的调课/停课申请

### 教师端
1. 使用 `teacher01 / 123456` 登录
2. 查看我的课表
3. 上课时进行课堂签到
4. 布置作业、录入学员课时消耗
5. 需要调课/停课时提交请假申请

---

## 六、常见问题

### Q: 数据库连接失败
检查 MySQL 是否启动、用户名密码是否正确、edu_schedule 数据库是否已创建。

### Q: 接口返回401
Token 过期或未携带，请重新登录获取新 Token。

### Q: 前端页面空白
确认后端已启动且 8080 端口可访问，前端 vite.config.js 中的代理配置正确。
