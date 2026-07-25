# 基于XGBoost+DeepSeek的城市房价预测系统

## 项目简介

本项目是一个集成机器学习预测模型与大语言模型智能分析的城市房价管理系统。采用前后端分离架构，后端基于Spring Boot 3构建，集成XGBoost与ARIMA混合模型进行房价趋势预测，并通过DeepSeek大模型提供智能分析解读。系统支持省/市/县/镇四级行政区划的房价数据管理、多维度统计分析、用户权限分级管理、社区文章评论等完整功能。

## 核心功能

### 1. 房价数据管理
- 房价数据的增删改查操作，支持逻辑删除与回收站机制
- 省/市/县/镇四级下拉联动筛选
- 分页列表查询，支持多条件组合过滤
- 爬虫数据批量导入入库
- 房价数据导出为CSV文件（EasyExcel）
- 首页统计概览：数据总量、省市县镇数量统计

### 2. 房价预测分析
- 基于XGBoost + ARIMA混合模型的房价预测
- 支持预测未来1~24个月的房价走势
- Python FastAPI独立预测服务，通过HTTP接口调用
- 爬虫服务实时采集最新房价数据
- 预测期限下拉框动态配置

### 3. AI智能对话分析
- 集成DeepSeek-V4-Pro大模型
- 支持流式对话（SSE Server-Sent Events）实时输出
- 支持JSON格式结构化响应
- 支持Markdown格式响应
- 内置房地产分析师系统提示词，自动结合历史数据与政策进行分析
- 自动评估预测准确率，给出风险提示与投资建议

### 4. 统计分析可视化
- 房价最高地区排行榜
- 涨幅最高地区排行榜
- 跌幅最高地区排行榜
- 价格区间占比分布统计
- 数据年份跨度查询
- 腾讯地图IP定位服务集成

### 5. 用户与权限管理
- 三级角色体系：超级管理员、系统管理员、普通用户
- 密码登录（含验证码）与短信验证码登录双模式
- JWT Token身份认证，Redis存储令牌
- 用户注册/注销/退出登录
- 用户信息修改、密码修改、头像更新
- 管理员功能：用户增删、禁用/恢复、角色分配、密码重置、登录失败次数清零
- 用户回收站机制，支持删除后恢复

### 6. 文章与评论系统
- 文章发布、编辑、删除、取消发布
- 个人文章列表与全平台文章列表
- 文章回收站管理（恢复/彻底删除）
- 文章详情查看及评论列表联合查询
- 评论发布与删除

### 7. 操作日志记录
- 用户操作行为日志记录（如预测操作等）
- 日志分页查询与管理
- 热门区域统计分析

### 8. 第三方服务集成
- **阿里云OSS对象存储**：文件上传、用户头像存储
- **阿里云短信服务**：短信验证码发送、手机号绑定/解绑/登录/重置密码
- **QQ邮箱SMTP服务**：邮件验证码发送、邮箱密码重置
- **腾讯地图API**：IP地址定位解析

## 技术架构

### 后端技术栈
| 分类 | 技术 | 版本 |
|------|------|------|
| 语言 | Java | 21 |
| 核心框架 | Spring Boot | 3.5.7 |
| ORM框架 | MyBatis Plus | 3.5.5 |
| 数据库 | MySQL | 8.0+ |
| 缓存中间件 | Redis | 6.0+ |
| 身份认证 | JWT (auth0) | 4.4.0 |
| 连接池 | HikariCP | Spring Boot内置 |
| 参数校验 | Jakarta Validation | Spring Boot内置 |
| AOP | Spring AOP | Spring Boot内置 |
| 响应式 | Spring WebFlux | Spring Boot内置 |
| 模板引擎 | Freemarker + Thymeleaf | Spring Boot内置 |

### AI与预测技术
| 分类 | 技术 | 说明 |
|------|------|------|
| 大语言模型 | DeepSeek-V4-Pro | 官方API / 魔塔社区API |
| 预测模型 | XGBoost + ARIMA | 混合预测模型 |
| Python服务框架 | FastAPI | 独立部署，端口8000（预测）/ 8001（爬虫） |
| AI SDK | deepseek-spring-boot-starter | 1.4.3 |

### 第三方服务与工具库
| 分类 | 技术 | 版本 |
|------|------|------|
| 对象存储 | 阿里云OSS SDK | 3.17.4 |
| 短信服务 | 阿里云短信SDK | 2.0.0 |
| 邮件服务 | javax.mail | 1.6.2 |
| API文档 | Knife4j + SpringDoc | 4.4.0 / 2.8.13 |
| Excel处理 | EasyExcel | 3.3.4 |
| 工具类库 | Hutool | 5.8.38 |
| 密码加密 | BCrypt | 0.4 |
| 国密加密 | Bouncy Castle (SM4) | 1.78.1 |

## 项目结构

```
src/main/java/com/fjycxt/
├── FjycxtApplication.java              # Spring Boot启动入口类
├── controller/                         # 控制层（REST API接口定义）
│   ├── admin/
│   │   ├── AdminController.java        # 管理员接口：用户管理、角色分配、权限操作
│   │   └── FjController.java           # 房价管理接口：数据CRUD、统计分析、导出
│   ├── auth/
│   │   ├── PasswordLoginController.java # 密码登录认证接口
│   │   └── SmsLoginController.java     # 短信验证码登录接口
│   ├── deepseek/
│   │   └── ChatController.java         # DeepSeek AI对话接口（流式/JSON/Markdown）
│   ├── model/
│   │   └── ModelFastApiController.java # 房价预测与爬虫接口（FastAPI调用）
│   └── user/
│       ├── ArticleController.java      # 文章管理接口
│       ├── CommentController.java      # 评论管理接口
│       ├── EmailController.java        # 邮件发送接口
│       ├── FileUploadController.java   # 文件上传接口（阿里云OSS）
│       ├── LogController.java          # 操作日志管理接口
│       ├── SmsController.java          # 短信验证码接口
│       ├── UrlController.java          # URL配置接口
│       └── UserController.java         # 用户信息管理接口
├── service/                            # 业务逻辑层
│   ├── AIService.java                  # AI对话服务接口
│   ├── ArticleService.java             # 文章业务接口
│   ├── CommentService.java             # 评论业务接口
│   ├── EmailService.java               # 邮件服务接口
│   ├── FjService.java                  # 房价管理业务接口
│   ├── LogService.java                 # 日志服务接口
│   ├── ModelFastApiService.java        # FastAPI预测服务接口
│   ├── SmsService.java                 # 短信服务接口
│   ├── UserService.java                # 用户业务接口
│   └── impl/                           # 服务实现类
├── mapper/                             # 数据访问层（MyBatis Plus Mapper）
│   ├── ArticleMapper.java
│   ├── CommentMapper.java
│   ├── FjMapper.java                   # 含大量自定义统计SQL
│   ├── LogMapper.java
│   ├── UrlMapper.java
│   ├── UserMapper.java
│   └── UserTypeMapper.java
├── pojo/                               # 数据模型层
│   ├── Do/                             # 数据库实体对象（Database Object）
│   ├── Dto/                            # 数据传输对象（请求入参）
│   └── Vo/                             # 视图对象（响应出参）
├── common/                             # 公共组件与工具
│   ├── deepseek/                       # DeepSeek配置类
│   ├── domain/Result.java              # 统一响应结果封装
│   ├── email/                          # 邮件配置与工具类
│   ├── enums/                          # 枚举定义
│   ├── file/                           # 文件处理工具类
│   ├── knife4j/                        # Knife4j API文档配置
│   ├── mybatisplus/                    # MyBatis Plus配置与分页工具
│   ├── python/                         # Python脚本调用配置
│   ├── sms/                            # 阿里云短信配置与工具
│   ├── tencentDW/                      # 腾讯地图配置与枚举
│   └── utils/                          # 通用工具类（JWT、加密、OSS等）
└── system/                             # 系统级配置
    ├── config/WebConfig.java           # Spring MVC配置（CORS、拦截器注册等）
    ├── exception/GlobalExceptionHandler.java # 全局异常处理器
    └── interceptor/LoginInterceptor.java     # JWT登录鉴权拦截器

src/main/resources/
├── application.yml                     # 主配置文件（数据库/Redis/邮件/AI/第三方密钥）
└── mapper/                             # MyBatis XML映射文件
    ├── ArticleMapper.xml
    ├── CommentMapper.xml
    ├── FjMapper.xml                    # 含复杂统计查询SQL
    ├── LogMapper.xml
    ├── UrlMapper.xml
    ├── UserMapper.xml
    └── UserTypeMapper.xml
```

## 数据库设计（核心表）

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| fj | 房价数据表 | id, province(省), city(市), county(县), town(镇), year, month, price, changeRate(涨幅), deleted(逻辑删除) |
| user | 用户表 | id, username, password, phone, email, avatar, userType(角色), deleted, disabled(禁用) |
| user_type | 用户类型表 | id, typeName(超级管理员/系统管理员/普通用户) |
| article | 文章表 | id, title, content, authorId, publishTime, status(发布状态), deleted |
| comment | 评论表 | id, articleId, userId, content, createTime |
| log | 操作日志表 | id, userId, operation, ip, location, createTime |
| url | URL配置表 | 系统URL配置管理 |

## 快速开始

### 环境要求
- JDK 21+（Spring Boot 3.x强制要求）
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Python 3.9+（预测与爬虫服务，可选独立部署）

### 1. 基础设施准备
```bash
# 启动MySQL并创建数据库
CREATE DATABASE bishe CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
# 导入数据库表结构与初始数据（需准备SQL脚本）

# 启动Redis（默认端口6379）
redis-server
```

### 2. 配置修改
编辑 `src/main/resources/application.yml`，根据实际环境修改以下配置：
- 数据库连接：`spring.datasource.url/username/password`
- Redis连接：`spring.data.redis.host/port`
- 阿里云OSS：`aliyun.accessKeyId/accessKeySecret`
- 阿里云短信：同上（与OSS共用AccessKey）
- 邮箱配置：`spring.mail.username/password（授权码）`
- DeepSeek API：`deepseek.api-key`
- 腾讯地图Key：`tencendw.key`
- Python脚本路径：`python.script-path`（改为本地实际路径）

### 3. Python预测服务（可选，房价预测功能必需）
```bash
# 进入Python服务目录
cd XGBoostAndARIMA

# 安装依赖
pip install -r requirements.txt

# 启动预测服务（端口8000）
python -m uvicorn main:app --host 0.0.0.0 --port 8000

# 启动爬虫服务（端口8001，另开终端）
python -m uvicorn crawler:app --host 0.0.0.0 --port 8001
```

### 4. 编译启动后端
```bash
# 项目根目录执行
mvn clean install -DskipTests

# 方式一：Maven直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/fjycxt-0.0.1-SNAPSHOT.jar
```

### 5. 验证启动
- 后端服务端口：**8083**
- API文档地址（Knife4j）：http://localhost:8083/doc.html
- 启动成功标志：控制台输出 `Started FjycxtApplication in X.XXs` 与 `启动成功`

## 核心API速览

| 模块 | 接口路径 | 方法 | 说明 |
|------|----------|------|------|
| **密码登录** | /passwordLogin/login | POST | 密码登录获取Token |
| **短信登录** | /smsLogin/login | POST | 短信验证码登录 |
| **用户注册** | /user/register | POST | 新用户注册 |
| **房价列表** | /fj/getFjPageList | POST | 分页查询房价数据 |
| **添加房价** | /fj/addFj | POST | 新增房价数据 |
| **数据导出** | /fj/exportFjList | POST | 导出房价CSV |
| **房价预测** | /predictFastApi/predictFastApi | POST | XGBoost+ARIMA预测 |
| **爬虫采集** | /predictFastApi/crawler | POST | 爬虫获取最新数据 |
| **AI流式对话** | /deepseek/chatStream | POST | SSE流式输出分析 |
| **AI JSON响应** | /deepseek/chatJson | POST | JSON格式AI回答 |
| **文章列表** | /article/getArticleTotalPageList | POST | 全平台文章分页 |
| **发布文章** | /article/uploadArticle | POST | 文章发布上线 |
| **添加评论** | /comment/addComment | POST | 发表文章评论 |
| **用户列表** | /user/getUserList | POST | 用户分页列表 |
| **禁用用户** | /admin/disableUser | POST | 管理员禁用账号 |
| **日志查询** | /log/getLogPageList | POST | 操作日志分页 |
| **IP定位** | /fj/ipdw | GET | 腾讯地图IP定位 |

## 安全机制
- **密码加密**：BCrypt强哈希加密存储用户密码
- **国密加密**：SM4对称加密支持敏感数据保护
- **JWT鉴权**：基于Token的无状态身份认证，Redis存储实现主动失效
- **登录保护**：登录失败次数限制，管理员可手动清零
- **逻辑删除**：核心业务表均支持逻辑删除与回收站恢复
- **分级权限**：三级角色隔离，管理员操作独立接口
- **参数校验**：Jakarta Validation全局入参校验
- **全局异常**：统一异常捕获，敏感信息脱敏返回

## 毕业设计信息

- **作者**：黄家力
- **学号**：202206044106
- **毕业设计题目**：基于XGBoost+DeepSeek的城市房价预测系统的设计与实现
- **项目性质**：本科毕业设计真实成果，可独立复现运行

## 许可证

详见项目根目录 LICENSE 文件。