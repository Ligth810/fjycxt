# 基于XGBoost+DeepSeek的城市房价预测系统

## 项目简介

本项目是一个集成机器学习预测模型与大语言模型智能分析的城市房价管理系统。采用前后端分离架构，后端基于 Spring Boot 3 构建，集成 XGBoost 与 ARIMA 混合模型进行房价趋势预测，并通过 DeepSeek 大模型提供智能分析解读。系统引入 RocketMQ 消息队列实现点赞/评论/收藏等高频操作的异步解耦，支持 HTTPS 安全传输、省/市/县/镇四级行政区划的房价数据管理、多维度统计分析、用户权限分级管理、社区文章点赞收藏评论等完整功能。

## 核心功能

### 1. 房价数据管理
- 房价数据的增删改查操作，支持逻辑删除与回收站机制
- 省/市/县/镇四级下拉联动筛选
- 分页列表查询，支持多条件组合过滤
- 爬虫数据批量导入入库
- 房价数据导出为 CSV 文件（EasyExcel）
- 首页统计概览：数据总量、省市县镇数量统计

### 2. 房价预测分析
- 基于 XGBoost + ARIMA 混合模型的房价预测
- 支持预测未来 1~24 个月的房价走势
- Python FastAPI 独立预测服务，通过 HTTP 接口调用
- 爬虫服务实时采集最新房价数据
- 预测期限下拉框动态配置

### 3. AI 智能对话分析
- 集成 DeepSeek 大模型
- 支持流式对话（SSE Server-Sent Events）实时输出
- 支持 JSON 格式结构化响应
- 支持 Markdown 格式响应
- 内置房地产分析师系统提示词，自动结合历史数据与政策进行分析
- 自动评估预测准确率，给出风险提示与投资建议

### 4. 统计分析可视化
- 房价最高地区排行榜
- 涨幅最高地区排行榜
- 跌幅最高地区排行榜
- 价格区间占比分布统计
- 数据年份跨度查询
- 腾讯地图 IP 定位服务集成

### 5. 用户与权限管理
- 三级角色体系：超级管理员、系统管理员、普通用户
- 密码登录（含验证码）与短信验证码登录双模式
- JWT Token 身份认证，Redis 存储令牌
- 用户注册/注销/退出登录
- 用户信息修改、密码修改、头像更新
- 管理员功能：用户增删、禁用/恢复、角色分配、密码重置、登录失败次数清零
- 用户回收站机制，支持删除后恢复

### 6. 文章、点赞与评论系统
- 文章发布、编辑、删除、取消发布
- 个人文章列表与全平台文章列表
- 文章回收站管理（恢复/彻底删除）
- 文章详情查看及评论列表联合查询
- 评论发布与删除
- 文章点赞（异步，RocketMQ 驱动）
- 文章收藏（异步，RocketMQ 驱动）

### 7. 搜索历史
- 用户搜索关键词自动记录
- 搜索历史分页查询

### 8. 消息队列异步处理（RocketMQ）
- 点赞、收藏、评论操作异步解耦
- 支持消息发送失败重试与消息轨迹追踪
- 集群消费模式，提升高并发场景下的响应速度

### 9. 操作日志记录
- 用户操作行为日志记录（如预测操作等）
- 日志分页查询与管理
- 热门区域统计分析

### 10. 行政区划管理
- 省/市/县/镇四级数据的增删改查
- 行政区划树形结构展示
- 行政区划回收站管理（恢复/彻底删除）
- 行政区划数据导出
- 各层级数量统计

### 11. 第三方服务集成
- **阿里云 OSS 对象存储**：文件上传、用户头像存储
- **阿里云短信服务**：短信验证码发送、手机号绑定/解绑/登录/重置密码
- **QQ 邮箱 SMTP 服务**：邮件验证码发送、邮箱密码重置
- **腾讯地图 API**：IP 地址定位解析

## 技术架构

### 后端技术栈

| 分类       | 技术                      | 版本         |
| ---------- | ------------------------- | ------------ |
| 语言       | Java                      | 21           |
| 核心框架   | Spring Boot               | 3.5.7        |
| ORM 框架   | MyBatis Plus              | 3.5.5        |
| 数据库     | MySQL                     | 8.0+         |
| 缓存中间件 | Redis                     | 6.0+         |
| 消息队列   | RocketMQ                  | 2.3.6        |
| 身份认证   | JWT (auth0 java-jwt)      | 4.4.0        |
| 身份认证   | JJWT (io.jsonwebtoken)    | 0.12.3       |
| 连接池     | HikariCP                  | Spring Boot 内置 |
| 参数校验   | Jakarta Validation        | Spring Boot 内置 |
| AOP        | Spring AOP                | Spring Boot 内置 |
| 响应式     | Spring WebFlux            | Spring Boot 内置 |
| 模板引擎   | Freemarker + Thymeleaf    | Spring Boot 内置 |
| SQL 监控   | P6Spy                     | 3.9.1        |
| JSON 处理  | FastJSON + Jackson        | 1.2.83       |
| 简化开发   | Lombok                    | Spring Boot 内置 |
| HTTPS      | JKS 自签名证书            | -            |

### AI 与预测技术

| 分类         | 技术                       | 说明                                  |
| ------------ | -------------------------- | ------------------------------------- |
| 大语言模型   | DeepSeek                   | 官方 API / 魔塔社区 API               |
| 预测模型     | XGBoost + ARIMA            | 混合预测模型                          |
| Python 服务框架 | FastAPI                 | 独立部署，端口 8000（预测） |
| AI SDK       | deepseek-spring-boot-starter | 1.4.3                               |

### 第三方服务与工具库

| 分类         | 技术                          | 版本      |
| ------------ | ----------------------------- | --------- |
| 对象存储     | 阿里云 OSS SDK                | 3.17.4    |
| 短信服务     | 阿里云短信 SDK (dypnsapi)     | 2.0.0     |
| 邮件服务     | javax.mail                    | 1.6.2     |
| API 文档     | Knife4j + SpringDoc OpenAPI   | 4.5.0 / 2.8.13 |
| Excel 处理   | EasyExcel                     | 3.3.4     |
| 工具类库     | Hutool                        | 5.8.38    |
| 密码加密     | BCrypt (jbcrypt)              | 0.4       |
| 国密加密     | Bouncy Castle (SM4)           | 1.78.1    |

## 项目结构

```
src/main/java/com/fjycxt/
├── FjycxtApplication.java                # Spring Boot 启动入口类
│
├── controller/                            # 控制层（REST API 接口定义）
│   ├── admin/
│   │   └── AdminController.java           # 管理员接口：用户管理、角色分配、权限操作
│   ├── article/
│   │   ├── ArticleController.java         # 文章管理接口
│   │   ├── ArticleLikeController.java     # 文章点赞/收藏接口（触发 RocketMQ 消息）
│   │   ├── CommentController.java         # 评论管理接口
│   │   └── SearchController.java          # 搜索历史接口
│   ├── auth/
│   │   ├── PasswordLoginController.java   # 密码登录认证接口
│   │   └── SmsLoginController.java        # 短信验证码登录接口
│   ├── baseData/
│   │   ├── BaseRegionController.java      # 行政区划管理接口（省/市/县/镇）
│   │   ├── HousingPriceController.java    # 房价管理接口：数据 CRUD、统计分析、导出
│   │   └── LogController.java             # 操作日志管理接口
│   ├── common/
│   │   ├── EmailController.java           # 邮件发送接口
│   │   ├── FileUploadController.java      # 文件上传接口（阿里云 OSS）
│   │   └── SmsController.java             # 短信验证码接口
│   ├── deepseek/
│   │   └── ChatController.java            # DeepSeek AI 对话接口（流式/JSON/Markdown）
│   ├── model/
│   │   └── ModelFastApiController.java    # 房价预测与爬虫接口（FastAPI 调用）
│   └── user/
│       └── UserController.java            # 用户信息管理接口
│
├── service/                               # 业务逻辑层（接口 + impl 实现）
│   ├── AIService.java
│   ├── ArticleService.java
│   ├── ArticleLikeService.java            # 文章点赞/收藏服务
│   ├── BaseRegionService.java
│   ├── CommentService.java
│   ├── EmailService.java
│   ├── HousingPriceService.java
│   ├── LogService.java
│   ├── ModelFastApiService.java
│   ├── SmsService.java
│   ├── UserService.java
│   └── impl/                              # 服务实现类（含上述所有接口实现）
│
├── mapper/                                # 数据访问层（MyBatis Plus Mapper）
│   ├── ArticleLikeMapper.java
│   ├── ArticleMapper.java
│   ├── BaseRegionMapper.java
│   ├── CommentMapper.java
│   ├── HousingPriceMapper.java
│   ├── LogMapper.java
│   ├── SearchMapper.java
│   ├── UserMapper.java
│   └── UserTypeMapper.java
│
├── mq/                                    # RocketMQ 消息队列
│   ├── consumer/                          # 消息消费者
│   │   ├── CancelCollectConsumer.java
│   │   ├── CancelCommentConsumer.java
│   │   ├── CancelUpvoteConsumer.java
│   │   ├── CollectConsumer.java
│   │   ├── CommentConsumer.java
│   │   └── UpvoteConsumer.java
│   └── message/
│       └── ArticleLikeMessage.java        # 点赞/收藏消息体
│
├── pojo/                                  # 数据模型层
│   ├── Do/                                # 数据库实体对象（Database Object）
│   │   ├── ArticleDo.java
│   │   ├── ArticleLikeDo.java
│   │   ├── BaseRegionDo.java
│   │   ├── CommentDo.java
│   │   ├── HousingPriceDo.java
│   │   ├── LogDo.java
│   │   ├── SearchDo.java
│   │   ├── UserDo.java
│   │   └── UserTypeDo.java
│   ├── Dto/                               # 数据传输对象（请求入参）
│   └── Vo/                                # 视图对象（响应出参）
│
├── common/                                # 公共组件与工具
│   ├── deepseek/                          # DeepSeek 配置类
│   │   ├── DeepSeekConfig.java
│   │   └── WebClientConfig.java
│   ├── domain/
│   │   ├── Result.java                    # 统一响应结果封装
│   │   └── ServiceException.java          # 自定义业务异常
│   ├── email/                             # 邮件配置与工具类
│   ├── enums/                             # 枚举定义（AI、日志、邮件、Redis 等）
│   ├── file/                              # 文件处理工具类
│   ├── json/                              # Jackson JSON 序列化配置
│   │   ├── config/
│   │   │   └── JacksonConfig.java
│   │   ├── handler/
│   │   │   ├── BigNumberSerializer.java   # 大数字序列化（防止精度丢失）
│   │   │   └── CustomDateDeserializer.java# 自定义日期反序列化
│   │   └── utils/
│   │       └── JsonUtils.java
│   ├── knife4j/                           # Knife4j API 文档配置
│   ├── mybatisplus/                       # MyBatis Plus 配置与分页工具
│   ├── sms/                               # 阿里云短信配置与工具
│   ├── ssl/                               # HTTPS/SSL 配置
│   │   ├── HttpsConfig.java
│   │   └── HttpsProperties.java
│   ├── tencentDW/                         # 腾讯地图配置与枚举
│   └── utils/                             # 通用工具类（JWT、加密、OSS、日期等）
│
└── system/                                # 系统级配置
    ├── config/
    │   └── WebConfig.java                 # Spring MVC 配置（CORS、拦截器注册等）
    ├── exception/
    │   └── GlobalExceptionHandler.java    # 全局异常处理器
    └── interceptor/
        └── LoginInterceptor.java          # JWT 登录鉴权拦截器
```

```
src/main/resources/
├── application.yml                        # 主配置文件（数据库/Redis/邮件/AI/第三方密钥/SSL/RocketMQ）
├── application-dev.yml                   # 开发环境配置 Profile
├── application-prod.yml                  # 生产环境配置 Profile
├── fjycxt.jks                            # HTTPS 自签名证书文件
├── spy.properties                        # P6Spy SQL 监控配置
├── mapper/                                # MyBatis XML 映射文件
│   ├── ArticleLikeMapper.xml
│   ├── ArticleMapper.xml
│   ├── BaseRegionMapper.xml
│   ├── CommentMapper.xml
│   ├── HousingPriceMapper.xml
│   ├── LogMapper.xml
│   ├── SearchMapper.xml
│   ├── UserMapper.xml
│   └── UserTypeMapper.xml
└── static/
    └── favicon.ico
```

```
docs/
├── Dockerfile                             # 后端 Docker 构建文件
├── 后端部署.md                             # 后端部署文档
├── 部署修改.md                             # 部署注意事项
├── nginx/
│   ├── nginx.md
│   └── nginx搭建.md
└── local-cert/                            # 本地 HTTPS 证书
    ├── README.txt
    ├── local.crt
    └── local.key
```

## 数据库设计（核心表）

| 表名         | 说明               | 核心字段                                                                                               |
| ------------ | ------------------ | ------------------------------------------------------------------------------------------------------ |
| housing_price | 房价数据表         | id, province(省), city(市), county(县), town(镇), year, month, price, changeRate(涨幅), deleted(逻辑删除) |
| base_region  | 行政区划表         | id, province, city, county, town, level(层级), url(爬虫地址), deleted                                  |
| user         | 用户表             | id, username, password, phone, email, avatar, userType(角色), deleted, disabled(禁用)                  |
| user_type    | 用户类型表         | id, typeName(超级管理员/系统管理员/普通用户)                                                           |
| article      | 文章表             | id, title, content, authorId, publishTime, status(发布状态), deleted                                    |
| article_like | 文章点赞/收藏表     | id, articleId, userId, type(1点赞/2收藏), createTime, deleted                                            |
| comment      | 评论表             | id, articleId, userId, content, createTime                                                             |
| search       | 搜索历史表         | id, userId, keyword(搜索关键词), createTime                                                             |
| event_log    | 操作日志表         | id, userId, operation, ip, location, createTime                                                        |

## 快速开始

### 环境要求
- JDK 21+（Spring Boot 3.x 强制要求）
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- RocketMQ 5.0+（点赞/收藏/评论异步处理，可选关闭）
- Python 3.9+（预测与爬虫服务，可选独立部署）

### 1. 基础设施准备
```bash
# 启动 MySQL 并创建数据库
CREATE DATABASE bishe CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
# 导入数据库表结构与初始数据（需准备 SQL 脚本）

# 启动 Redis（默认端口 6379）
redis-server

# 启动 RocketMQ（如需使用点赞/收藏功能）
# 1. 启动 NameServer（端口 9876）
start mqnamesrv.cmd
# 2. 启动 Broker（端口 10911）
start mqbroker.cmd -n 127.0.0.1:9876
```

### 2. 配置修改
编辑 `src/main/resources/application.yml`，根据实际环境修改以下配置：
- 数据库连接：`spring.datasource.url / username / password`
- Redis 连接：`spring.data.redis.host / port`
- RocketMQ：`rocketmq.name-server`（如需启用，默认 `127.0.0.1:9876`）
- HTTPS 证书：`server.ssl.key-store / key-store-password`（证书路径与密码）
- 阿里云 OSS：`aliyun.accessKeyId / accessKeySecret`
- 阿里云短信：同上（与 OSS 共用 AccessKey）
- 邮箱配置：`spring.mail.username / password（授权码）`
- DeepSeek API：`deepseek.api-key`
- 腾讯地图 Key：`tencendw.key`
- Python 脚本路径：`python.script-path`（改为本地实际路径）

#### 多环境 Profile
项目使用 Maven Profile 切换环境（`pom.xml` 中已定义 `dev` 和 `prod`）：
- **开发环境**（默认）：`mvn spring-boot:run -Pdev`，读取 `application-dev.yml`
- **生产环境**：`mvn spring-boot:run -Pprod`，读取 `application-prod.yml`
- 也可通过启动参数覆盖：`java -jar fjycxt.jar --spring.profiles.active=dev`

### 3. Python 服务
```bash
# 启动预测服务（端口 8000）
python -m uvicorn main:app --host 0.0.0.0 --port 8000
```

### 4. 编译启动后端
```bash
# 项目根目录执行
mvn clean install -DskipTests

# 方式一：Maven 直接运行
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/fjycxt-0.0.1-SNAPSHOT.jar
```

### 5. 验证启动
- 后端服务端口：**8083**（HTTPS 自签名证书已启用，访问时需接受证书信任）
- 如启动 HTTPS 失败，可在 `application.yml` 中临时设置 `server.ssl.enabled: false` 切换为 HTTP
- API 文档地址（Knife4j）：https://localhost:8083/doc.html
- 启动成功标志：控制台输出 `Started FjycxtApplication in X.XXs`

## 核心 API 速览

| 模块         | 接口路径                          | 方法     | 说明                     |
| ------------ | --------------------------------- | -------- | ------------------------ |
| 密码登录     | /passwordLogin/login              | POST     | 密码登录获取 Token       |
| 短信登录     | /smsLogin/login                   | POST     | 短信验证码登录           |
| 用户注册     | /user/register                    | POST     | 新用户注册               |
| 用户列表     | /user/getUserList                 | POST     | 用户分页列表             |
| 房价列表     | /fj/getFjPageList                 | POST     | 分页查询房价数据         |
| 添加房价     | /fj/addFj                         | POST     | 新增房价数据             |
| 数据导出     | /fj/exportFjList                  | POST     | 导出房价 CSV             |
| 房价预测     | /predictFastApi/predictFastApi    | POST     | XGBoost + ARIMA 预测     |
| 爬虫采集     | /predictFastApi/crawler           | POST     | 爬虫获取最新数据         |
| AI 流式对话  | /deepseek/chatStream              | POST     | SSE 流式输出分析         |
| AI JSON 响应 | /deepseek/chatJson                | POST     | JSON 格式 AI 回答        |
| AI MD 响应   | /deepseek/ChatMD                  | POST     | Markdown 格式 AI 回答    |
| 文章列表     | /article/getArticleTotalPageList  | POST     | 全平台文章分页           |
| 发布文章     | /article/addArticle               | POST     | 文章发布上线             |
| 文章点赞     | /articleLike/upvote               | POST     | 文章点赞（RocketMQ 异步）|
| 文章收藏     | /articleLike/collect              | POST     | 文章收藏（RocketMQ 异步）|
| 搜索历史     | /search/getSearchPageList         | POST     | 搜索历史分页查询         |
| 添加评论     | /comment/addComment               | POST     | 发表文章评论             |
| 管理员禁用   | /admin/disableUser                | POST     | 管理员禁用账号           |
| 日志查询     | /log/getLogPageList               | POST     | 操作日志分页             |
| IP 定位      | /fj/ipdw                          | GET      | 腾讯地图 IP 定位         |
| 行政区划树   | /baseRegion/tree                  | GET      | 四级行政区划树形结构     |

## 安全机制

- **密码加密**：BCrypt 强哈希加密存储用户密码
- **国密加密**：SM4 对称加密支持敏感数据保护
- **JWT 鉴权**：双重 JWT 实现（auth0 java-jwt + io.jsonwebtoken JJWT），基于 Token 的无状态身份认证，Redis 存储实现主动失效
- **HTTPS 加密传输**：自签名 JKS 证书，全链路 HTTPS 保障数据传输安全
- **登录保护**：登录失败次数限制，管理员可手动清零
- **逻辑删除**：核心业务表均支持逻辑删除与回收站恢复
- **分级权限**：三级角色隔离，管理员操作独立接口
- **参数校验**：Jakarta Validation 全局入参校验
- **全局异常**：统一异常捕获，敏感信息脱敏返回
- **消息队列安全**：RocketMQ 集群消费模式，消息发送失败自动重试，支持 ACL 访问控制（可配置）

## 毕业设计信息

- **作者**：黄家力
- **学号**：202206044106
- **毕业设计题目**：基于 XGBoost+DeepSeek 的城市房价预测系统的设计与实现
- **项目性质**：本科毕业设计真实成果，可独立复现运行

## 许可证

详见项目根目录 LICENSE 文件。