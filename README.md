# AcademicHub（学霸到家）

基于微信小程序的家教服务平台，连接有辅导需求的学生与专业家教老师，提供在线搜索、发布需求、即时通讯等一站式家教服务。

## 技术架构

### 后端（Academic-Backed）

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.6 | 主框架 |
| Java | 1.8 | 编程语言 |
| MySQL | 8.0 | 关系型数据库 |
| MyBatis-Plus | 3.5.3 | ORM 框架 |
| Redis (Jedis) | — | 缓存与会话管理 |
| Elasticsearch | 8.15.5 | 全文搜索引擎 |
| Spring Security | — | 安全认证框架 |
| JWT (java-jwt) | 4.4.0 | 令牌认证 |
| WebSocket | — | 即时通讯 |
| 阿里云 OSS | 3.18.1 | 对象存储（头像、图片） |
| 阿里云短信 SDK | — | 短信验证码 |
| Knife4j | 3.0.2 | API 接口文档 |
| Druid | 1.2.24 | 数据库连接池 |

### 前端（ScholarToHome）

| 技术 | 说明 |
|------|------|
| uni-app | 跨平台开发框架 |
| Vue 3 | 前端框架 |
| @escook/request-miniprogram | 小程序网络请求封装 |
| FontAwesome | 图标库 |
| date-fns | 日期处理工具 |

## 项目结构

```
AcademicHub/
├── Academic-Backed/                    # 后端服务
│   ├── src/main/java/com/gnust/academicbacked/
│   │   ├── config/                     # 配置类（Druid、Redis、WebSocket、拦截器）
│   │   ├── controller/                 # 控制器层（RESTful API）
│   │   ├── service/                    # 业务逻辑层
│   │   │   └── impl/                   # 服务实现类
│   │   ├── mapper/                     # 数据访问层（MyBatis-Plus Mapper）
│   │   ├── pojo/                       # 数据对象
│   │   │   ├── entity/                 # 实体类
│   │   │   ├── dto/                    # 数据传输对象
│   │   │   ├── vo/                     # 视图对象
│   │   │   ├── enums/                  # 枚举定义
│   │   │   └── properties/             # 配置属性类
│   │   ├── filter/                     # 过滤器与拦截器
│   │   ├── handler/                    # 处理器（WebSocket、类型转换）
│   │   ├── exception/                  # 异常处理（全局异常捕获）
│   │   ├── utils/                      # 工具类（JWT、OSS、Redis、短信、地图）
│   │   └── AcademicBackedApplication.java
│   ├── src/main/resources/
│   │   └── application.yml.example     # 配置模板（不含真实密码）
│   └── pom.xml
│
└── ScholarToHome/                      # 前端（微信小程序）
    ├── pages/                          # 主页面（TabBar）
    │   ├── home/                       # 广场首页
    │   ├── tutor/                      # 家教列表
    │   ├── message/                    # 聊天记录
    │   └── my/                         # 个人中心
    ├── subpackage/                     # 子包页面
    │   ├── tutor_detail/               # 家教详情
    │   ├── post_request/               # 发布需求
    │   ├── select_subject/             # 选择科目
    │   ├── search/                     # 搜索
    │   ├── post_tutor_info/            # 发布家教信息
    │   ├── edit_tutor_info/            # 编辑家教信息
    │   ├── certification/              # 身份认证
    │   ├── login/                      # 登录
    │   ├── member/                     # 会员
    │   ├── invite/                     # 邀请
    │   ├── settings/                   # 设置（含个人资料、账号、隐私、关于）
    │   └── chat/                       # 聊天
    ├── components/                     # 自定义组件
    ├── libs/                           # 第三方库（腾讯地图 SDK）
    ├── static/                         # 静态资源（图标、字体、图片）
    ├── uni_modules/                    # uni-app 组件库
    ├── manifest.json                   # 应用配置
    ├── pages.json                      # 页面路由配置
    ├── App.vue                         # 应用入口
    └── main.js                         # 主入口文件
```

## 功能模块

### TabBar 页面

| 页面 | 路径 | 功能说明 |
|------|------|----------|
| 广场 | pages/home/home | 首页，展示轮播图和家教信息列表 |
| 家教 | pages/tutor/tutor | 家教列表，支持筛选和搜索 |
| 消息 | pages/message/message | 聊天记录列表 |
| 我的 | pages/my/my | 个人中心，登录入口和账号管理 |

### 子包页面

| 页面 | 路径 | 功能说明 |
|------|------|----------|
| 家教详情 | subpackage/tutor_detail | 查看家教老师详细信息 |
| 填写需求 | subpackage/post_request | 学生发布辅导需求 |
| 选择科目 | subpackage/select_subject | 选择辅导科目 |
| 搜索 | subpackage/search | 全局搜索家教信息 |
| 发布家教信息 | subpackage/post_tutor_info | 家教老师发布个人信息 |
| 编辑家教信息 | subpackage/edit_tutor_info | 编辑已发布的家教信息 |
| 身份认证 | subpackage/certification | 教师身份认证 |
| 登录 | subpackage/login | 用户登录 |
| 会员 | subpackage/member | 会员管理 |
| 邀请 | subpackage/invite | 邀请好友 |
| 设置 | subpackage/settings | 系统设置 |
| 聊天 | subpackage/chat | 即时通讯聊天页 |

### 后端 API 模块

| Controller | 功能 |
|------------|------|
| UserController | 用户注册、登录、信息管理 |
| TutorController | 家教信息发布、查询、编辑 |
| DemandController | 辅助需求发布与查询 |
| SubjectController | 科目信息管理 |
| CarouselController | 首页轮播图管理 |
| ChatController | 聊天相关接口 |

## 本地开发

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+
- Node.js 14+
- HBuilderX（推荐，用于 uni-app 开发）
- 微信开发者工具

### 后端启动

```bash
cd Academic-Backed

# 1. 复制配置模板并填写真实配置
cp src/main/resources/application.yml.example src/main/resources/application.yml

# 2. 创建 MySQL 数据库
# CREATE DATABASE academic_hub DEFAULT CHARACTER SET utf8mb4;

# 3. 编译运行
mvn clean package -DskipTests
java -jar target/Academic-Backed-0.0.1-SNAPSHOT.jar
```

### 前端启动

```bash
cd ScholarToHome

# 1. 安装依赖
npm install

# 2. 使用 HBuilderX 打开项目
# 3. 运行到微信小程序：运行 → 运行到小程序模拟器 → 微信开发者工具
```

### 配置说明

后端配置文件为 `Academic-Backed/src/main/resources/application.yml`，首次运行需从 `application.yml.example` 复制并填写以下配置：

| 配置项 | 说明 |
|--------|------|
| MySQL 密码 | 数据库连接密码 |
| Redis 密码 | Redis 缓存密码 |
| 邮箱 SMTP 授权码 | QQ 邮箱 SMTP 发送授权码 |
| Elasticsearch 密码 | ES 搜索引擎密码 |
| 阿里云 OSS KeyId/KeySecret | 对象存储访问密钥 |
| 腾讯地图 Key | 位置服务 API Key |
