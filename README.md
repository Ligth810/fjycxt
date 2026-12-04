# 基于XGBoost+DeepSeek的城市房价预测系统

## 项目简介

本项目是一个集成机器学习预测模型与大语言模型智能分析的城市房价管理系统。系统采用前后端分离架构，本仓库提供后端服务；后端基于 Spring Boot 3.5.16 和 Java 21 构建，采用 Maven 多模块组织，集成 XGBoost 与 ARIMA 混合模型进行房价趋势预测，并通过 DeepSeek 大模型提供智能分析解读。系统引入 RocketMQ 消息队列实现点赞、评论和收藏操作的异步解耦，内置积分与奖品兑换体系（预测行为产出积分、秒杀兑换奖品、订单发货管理），支持 HTTPS 安全传输、省/市/县/镇四级行政区划的房价数据管理、多维度统计分析、用户权限分级管理以及社区文章互动等功能。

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
- Python FastAPI 独立预测服务，通过 HTTP 接口调用（服务代码不在本仓库内）
- 爬虫接口按行政区划和时间范围采集房价数据
- 预测期限下拉框动态配置
- 支持模型评估指标和预测明细查询

### 3. AI 智能对话分析
- 集成 DeepSeek 大模型
- 支持流式对话（SSE Server-Sent Events）实时输出
- 支持普通 JSON 响应和 Markdown 响应
- 流式接口内置房地产分析师提示词，要求结合历史数据和市场环境给出风险提示与投资建议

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

### 7. 积分与奖品兑换
- 积分规则配置查询，完成房价预测自动发放积分并记录积分日志
- 用户积分查询（总积分 / 余额 / 已使用 / 当天已获得）与积分明细分页
- 奖品管理（仅超管）：发布、上下架、定时开抢、立即开始 / 提前结束
- 奖品秒杀兑换：库存扣减、个人限购、订单生成
- 我的订单与取消订单（CAS 条件更新防超退，回退积分与库存）
- 奖品发放管理（超管）：按订单状态与创建时间筛选，标记发货，状态联动自动查询

### 8. 搜索历史
- 用户搜索关键词自动记录
- 搜索历史分页查询

### 9. 消息队列异步处理（RocketMQ）
- 点赞、收藏、评论操作异步解耦
- 支持消息发送失败重试与消息轨迹追踪
- 集群消费模式，提升高并发场景下的响应速度

### 10. 操作日志记录
- 用户操作行为日志记录（如预测操作等）
- 日志分页查询与管理
- 热门区域统计分析

### 11. 行政区划管理
- 省/市/县/镇四级数据的增删改查
- 行政区划树形结构展示
- 行政区划回收站管理（恢复/彻底删除）
- 行政区划数据导出
- 各层级数量统计

### 12. 第三方服务集成
- **阿里云 OSS 对象存储**：文件上传、用户头像存储
- **阿里云短信服务**：短信验证码发送、手机号绑定/解绑/登录/重置密码
- **QQ 邮箱 SMTP 服务**：邮件验证码发送、邮箱密码重置
- **腾讯地图 API**：IP 地址定位解析

## 技术架构

### 后端技术栈

| 分类       | 技术                      | 版本         |
| ---------- | ------------------------- | ------------ |
| 语言       | Java                      | 21           |
| 核心框架   | Spring Boot               | 3.5.16       |
| ORM 框架   | MyBatis Plus              | 3.5.5        |
| 数据库     | MySQL                     | 8.0+         |
| 缓存中间件 | Redis                     | 6.0+         |
| 消息队列   | RocketMQ Spring Starter   | 2.3.6        |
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

项目采用 Maven 多模块结构，启动类只位于 `auth` 模块，其他业务模块作为依赖被聚合运行：

```text
fjycxt/
├── pom.xml                     # 父 POM：版本、公共依赖、dev/prod Profile
├── common/                     # 公共工具、统一响应、JWT、加密、邮件、短信、配置属性
├── system/                     # Web 配置、登录拦截器、全局异常处理
├── modules/
│   ├── api/                    # 公共实体、MyBatis Mapper、文章/评论/搜索/日志模型
│   ├── user/                   # 用户、管理员与权限相关业务
│   ├── basedata/               # 行政区划与房价数据业务
│   ├── article/                # 文章、评论、点赞/收藏、搜索历史和 RocketMQ 消费者
│   ├── comapi/                 # 邮件、短信、OSS 文件、操作日志和 DeepSeek 接口
│   ├── model/                  # FastAPI 预测、爬虫、模型指标接口
│   └── prize/                  # 积分规则、积分日志、奖品、秒杀兑换与订单管理
├── auth/
│   ├── src/main/java/com/fjycxt/FjycxtApplication.java
│   ├── src/main/java/com/fjycxt/auth/   # 密码登录与短信登录
│   └── src/main/resources/              # 环境配置、JKS 证书、P6Spy、静态资源
├── docs/                       # Docker、后端部署与 Nginx 文档
└── README.md
```

模块源码分别位于各自的 `src/main/java/com/fjycxt/...` 目录下。MyBatis XML 映射文件位于对应业务模块的 `src/main/resources/mapper/` 中；运行配置统一放在 `auth/src/main/resources/`。

## 数据库设计（核心表）

| 表名         | 说明               | 核心字段                                                                                               |
| ------------ | ------------------ | ------------------------------------------------------------------------------------------------------ |
| housing_price | 房价数据表 | `id, region_id, year, month, price, change_rate, deleted` |
| base_region | 行政区划表 | `id, province, city, county, town, url, deleted` |
| user | 用户表 | `id, username, name, password, phone, email, user_pic, disable, user_type_dm, user_type_name, deleted` 等 |
| user_type | 用户类型表 | `id, type_dm, type_name` |
| article | 文章表 | `id, title, content, cover_img, state, user_id, username, create_time, update_time, upload_time, deleted, upvote_count, collect_count, comment_count` |
| article_like | 文章点赞/收藏关系表 | `id, article_id, user_id, upvote, collect` |
| comment | 评论表 | `id, article_id, content, user_id, upload_time` |
| search | 搜索历史表 | `id, user_id, keyword, menu` |
| event_log | 操作日志表 | `id, user_id, username, user_type_dm, user_type_name, time, event, type, rate` |
| user_points | 用户积分表 | `id, user_id, total_points, today_points, used_points, balance_points` |
| points_log | 积分日志表 | `id, user_id, points, description, create_time` |
| prize | 奖品表 | `id, name, points, stock, limit_per_user, publish_state, start_time, end_time, deleted` |
| prize_user_quota | 用户限购表 | `id, prize_id, user_id, quota` |
| prize_order | 奖品订单表 | `id, prize_id, user_id, order_status, create_time, deleted` |

> 仓库当前未包含建库 SQL 或初始化数据脚本，首次运行前需要根据上述实体准备数据库结构和基础数据。

## 快速开始

### 环境要求

- JDK 21
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- RocketMQ 5.0+（文章点赞、收藏、评论异步处理需要）
- Python 3.9+ 与 FastAPI 预测/爬虫服务（仅使用预测、爬虫功能时需要，服务代码不在本仓库内）

### 1. 基础设施准备

```bash
# 创建数据库（库名需与 application-dev.yml 中的数据源配置一致）
CREATE DATABASE bishe CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入自行准备的表结构与初始数据
# 仓库目前未附带 SQL 初始化脚本

# 启动 Redis（默认端口 6379）
redis-server

# 启动 RocketMQ（文章互动功能需要）
# 1. 启动 NameServer（端口 9876）
start mqnamesrv.cmd
# 2. 启动 Broker（端口 10911）
start mqbroker.cmd -n 127.0.0.1:9876
```

### 2. 配置修改

配置文件位于 `auth/src/main/resources/`，常用配置项如下：

- 数据源：`spring.datasource.*`
- Redis：`spring.data.redis.*`
- RocketMQ：`rocketmq.name-server`
- HTTPS：`server.ssl.*`，仓库自带开发用的 JKS 自签名证书
- 阿里云 OSS 与短信：`aliyun.accessKeyId / accessKeySecret`
- 邮箱：`spring.mail.*`
- DeepSeek：`deepseek.api-key / base-url / model / chat-endpoint`
- 腾讯地图：`tencendw.key / url`

`application-dev.yml` 中的 `server.address` 当前设置为 `172.20.10.5`，只适用于原开发网络。其他环境应改为实际监听地址，或注释该配置使用默认监听行为。

预测和爬虫服务地址目前在 `modules/model/src/main/java/com/fjycxt/model/service/impl/ModelFastApiServiceImpl.java` 中固定为 `http://172.20.10.5:8000`。部署到其他主机前需要修改该地址，或将 `pythonUrl` 改为可配置属性。

请勿将真实数据库密码、云服务 AccessKey、DeepSeek API Key 或邮箱授权码提交到仓库。

#### 多环境 Profile

父 `pom.xml` 提供 `dev` 和 `prod` 两个 Maven Profile，默认激活 `dev`。Maven 在构建时通过 `@profiles.active@` 将对应配置写入 `application.yml`。

- 开发环境：`-Pdev`，读取 `application-dev.yml`
- 生产环境：`-Pprod`，读取 `application-prod.yml`
- 运行时也可用 `--spring.profiles.active=dev/prod` 覆盖

### 3. Python 服务

预测和爬虫服务需要单独准备，后端默认访问 `8000` 端口：

```bash
# 在 FastAPI 项目目录中启动服务
python -m uvicorn main:app --host 0.0.0.0 --port 8000
```

### 4. 构建并启动后端

在项目根目录先安装全部模块，再从 `auth` 模块启动应用：

```bash
# 安装父 POM、公共模块和全部业务模块
mvn clean install -DskipTests

# 开发环境启动
mvn -pl auth spring-boot:run -Pdev

# 生产环境启动
mvn -pl auth spring-boot:run -Pprod
```

当前 `spring-boot-maven-plugin` 没有为 `auth` 模块绑定 `repackage`，所以 `mvn package` 生成的是普通模块 JAR，`auth/target/auth-0.0.1-SNAPSHOT.jar` 不含依赖，不能用 `java -jar` 直接启动。若需要可执行 JAR 或使用现有 `docs/Dockerfile`，需要先在 `auth/pom.xml` 中配置 Spring Boot Maven 插件的 `repackage` execution。

### 5. 验证启动

- 默认端口：`8083`
- 默认启用 HTTPS 自签名证书，浏览器访问时需要确认证书信任
- 临时切换到 HTTP：在启动参数中设置 `--server.ssl.enabled=false`
- API 文档（Knife4j）：`https://localhost:8083/doc.html`
- 除登录、注册、验证码、API 文档和 `/deepseek/**` 等放行路径外，请求需要携带 `Authorization` 请求头
- 启动成功标志：控制台输出 `Started FjycxtApplication in X.XXs`

## 核心 API 速览

| 模块         | 接口路径                          | 方法     | 说明                     |
| ------------ | --------------------------------- | -------- | ------------------------ |
| 密码登录     | /passwordLogin/login              | POST     | 密码登录获取 Token       |
| 简化密码登录 | /passwordLogin/simpleLogin        | POST     | 简化登录流程             |
| 获取令牌信息 | /passwordLogin/getTokenInfo       | POST     | 查询当前令牌信息         |
| 校验令牌     | /passwordLogin/validateToken      | POST     | 校验令牌有效性           |
| 发送短信验证码 | /smsLogin/sendCode              | POST     | 登录短信验证码           |
| 短信登录     | /smsLogin/login                   | POST     | 短信验证码登录           |
| 用户注册     | /user/register                    | POST     | 新用户注册               |
| 当前用户信息 | /user/getUserInfo                 | POST     | 查询当前登录用户         |
| 用户列表     | /user/getUserList                 | POST     | 用户分页列表             |
| 房价列表     | /fj/getFjPageList                 | POST     | 分页查询房价数据         |
| 添加房价     | /fj/addFj                         | POST     | 新增房价数据             |
| 数据导出     | /fj/exportFjList                  | POST     | 导出房价 CSV             |
| 房价预测     | /predictFastApi/predictFastApi    | POST     | XGBoost + ARIMA 预测     |
| 爬虫采集     | /predictFastApi/crawler           | POST     | 爬虫获取最新数据         |
| 模型指标     | /predictFastApi/getModelMetrics   | POST     | 计算模型评估指标         |
| 预测明细     | /predictFastApi/getModelDetails   | POST     | 查询真实值与预测值明细   |
| AI 流式对话  | /deepseek/chatStream              | POST     | SSE 流式输出分析         |
| AI JSON 响应 | /deepseek/chatJson                | POST     | 返回 DeepSeek 响应对象   |
| AI MD 响应   | /deepseek/ChatMD                  | POST     | Markdown 格式 AI 回答    |
| 文章列表     | /article/getArticleTotalPageList  | POST     | 全平台文章分页           |
| 发布文章     | /article/addArticle               | POST     | 文章发布上线             |
| 文章详情     | /article/getArticleAndComment     | POST     | 查询文章及评论           |
| 文章点赞     | /articleLike/upvoteArticle        | POST     | 文章点赞（RocketMQ 异步）|
| 取消点赞     | /articleLike/cancelUpvoteArticle  | POST     | 取消文章点赞             |
| 文章收藏     | /articleLike/collectArticle       | POST     | 文章收藏（RocketMQ 异步）|
| 取消收藏     | /articleLike/cancelCollectArticle | POST     | 取消文章收藏             |
| 搜索历史     | /search/getMySearchList           | POST     | 查询当前用户搜索历史     |
| 添加评论     | /comment/addComment               | POST     | 发表文章评论             |
| 管理员禁用   | /admin/disableUser                | POST     | 管理员禁用账号           |
| 日志查询     | /log/getLogPageList               | POST     | 操作日志分页             |
| 邮件验证码   | /email/sendCode                   | POST     | 发送邮箱验证码           |
| 文件上传     | /upload/upload                    | POST     | 上传文件到阿里云 OSS     |
| IP 定位      | /fj/ipdw                          | GET      | 腾讯地图 IP 定位         |
| 行政区划树   | /baseRegion/tree                  | GET      | 四级行政区划树形结构     |
| 积分查询     | /userPoints/getUserPoints         | POST     | 查询当前用户积分         |
| 积分明细     | /userPoints/getPointsLog          | POST     | 积分获取明细分页         |
| 奖品列表     | /prize/getPrizePage               | POST     | 可兑换奖品分页           |
| 积分规则     | /prize/getPointRule               | POST     | 查询积分发放规则         |
| 奖品秒杀     | /prize/seckill                    | POST     | 积分兑换奖品（秒杀）     |
| 我的订单     | /prize/getMyOrders                | POST     | 查询我的兑换订单         |
| 取消订单     | /prize/cancelOrder                | POST     | 取消兑换并回退积分库存   |
| 管理员订单   | /prize/getAdminOrderPage          | POST     | 发放管理订单分页         |
| 标记发货     | /prize/distributeOrder            | POST     | 待发放订单标记已发放     |

## 安全机制

- **密码加密**：BCrypt 强哈希加密存储用户密码
- **国密加密**：SM4 对称加密支持敏感数据保护
- **JWT 鉴权**：使用 auth0 java-jwt 签发和解析 Token，并通过 Redis 保存有效 Token；登录拦截器校验 `Authorization` 请求头及 Redis 中的令牌记录
- **HTTPS 加密传输**：服务端使用自签名 JKS 证书，浏览器与后端之间通过 HTTPS 通信
- **登录保护**：登录失败次数限制，管理员可手动清零
- **逻辑删除**：核心业务表均支持逻辑删除与回收站恢复
- **分级权限**：三级角色隔离，管理员操作独立接口
- **参数校验**：Jakarta Validation 全局入参校验
- **全局异常**：统一异常捕获，敏感信息脱敏返回
- **消息队列可靠性**：RocketMQ 使用集群消费模式，发送失败自动重试并开启消息轨迹

登录拦截器当前放行登录、注册、邮箱验证码、API 文档和 `/deepseek/**` 等路径。生产部署时应确认这些公开接口符合实际安全要求。

## 部署注意事项

- `docs/后端部署.md` 和 `docs/Dockerfile` 依赖一个可直接执行的 Spring Boot JAR。当前 Maven 构建默认只生成普通模块 JAR，使用 Docker 前需要先为 `auth` 模块启用 `spring-boot-maven-plugin:repackage`。
- 生产环境必须先创建数据库并导入表结构，当前仓库不包含 SQL 脚本。
- 部署前应替换开发证书、数据库与中间件地址、第三方服务密钥，并修改写死的 Python 服务地址。

## 毕业设计信息

- **作者**：黄家力
- **学号**：202206044106
- **毕业设计题目**：基于 XGBoost+DeepSeek 的城市房价预测系统的设计与实现
- **项目性质**：本科毕业设计真实成果，可独立复现运行

## 许可证

详见项目根目录 LICENSE 文件。
