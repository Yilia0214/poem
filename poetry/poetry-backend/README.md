# 古诗词学习网站后端

基于 Spring Boot 3 + MyBatis-Plus + JWT 的古诗词学习交流平台后端。

## 技术栈

- JDK 17
- Spring Boot 3.2.0
- Spring Security + JWT
- MyBatis-Plus 3.5.9
- MySQL 8.0

## 项目结构

```
src/main/java/com/poetry/
├── PoetryApplication.java      # 启动类
├── common/                     # 公共模块
├── config/                     # 配置类
├── controller/                 # 控制器
│   └── admin/                  # 管理员接口
├── dto/                        # 数据传输对象
├── entity/                     # 实体类
├── exception/                  # 异常处理
├── mapper/                     # Mapper接口
├── security/                   # 安全模块
├── service/                    # 服务层
│   └── impl/                   # 服务实现
└── vo/                         # 视图对象
```

## 快速开始

### 1. 创建数据库

执行 `1.sql` 脚本创建数据库和初始数据。

### 2. 修改配置

编辑 `src/main/resources/application-dev.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/poetry_db
    username: root
    password: your_password
```

### 3. 运行项目

```bash
mvn spring-boot:run
```

或打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/poetry-backend-1.0.0.jar
```

## API接口

### 公开接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/register | POST | 用户注册 |
| /api/user/login | POST | 用户登录 |
| /api/poetry/list | GET | 诗词列表 |
| /api/poetry/{id} | GET | 诗词详情 |
| /api/author/list | GET | 诗人列表 |
| /api/dynasty/list | GET | 朝代列表 |
| /api/category/list | GET | 分类列表 |

### 需要登录的接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/info | GET | 获取用户信息 |
| /api/user/avatar | POST | 上传头像 |
| /api/collection/add | POST | 添加收藏 |
| /api/study/record | POST | 记录学习 |
| /api/comment/add | POST | 发表评论 |

### 管理员接口 (/api/admin)

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/admin/statistics | GET | 数据统计 |
| /api/admin/user/list | GET | 用户列表 |
| /api/admin/poetry/add | POST | 添加诗词 |
| /api/admin/author/add | POST | 添加诗人 |

## 测试账号

- 管理员：admin / 123456
- 普通用户：zhangsan / 123456

## 文件上传

上传的文件保存在 `uploads/` 目录下：
- 头像：`uploads/avatar/`
- 诗人画像：`uploads/portrait/`
