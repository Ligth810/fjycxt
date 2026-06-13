# 毕业设计代码/算法留档说明

**姓名：** 黄家力  
**学号：** 202206044106
**毕业设计题目：** 基于XGBoost+DeepSeek的城市房价预测系统的设计与实现

---

## 1. 项目功能说明（简要描述）

本代码实现的功能：

1. **房价数据管理**：支持房价数据的增删改查、回收站恢复/彻底删除、分页列表查询、地区下拉联动筛选、数据批量导入（爬虫数据）、数据导出为CSV等功能。
2. **房价预测分析**：集成Python FastAPI预测服务（XGBoost+ARIMA模型），支持根据地区信息预测未来1~24个月的房价走势；集成爬虫服务获取最新房价数据。
3. **AI智能对话**：集成DeepSeek大模型，支持流式对话（SSE）、JSON格式响应、Markdown格式响应等AI交互功能。
4. **用户与权限管理**：支持密码登录、短信验证码登录、用户注册/注销、JWT身份认证、管理员角色分级（超级管理员/系统管理员/普通用户）、用户禁用/恢复、密码重置等。
5. **文章与评论系统**：支持文章发布/编辑/删除/回收站管理、评论功能。
6. **日志记录**：记录用户操作日志（如预测操作），支持日志查询与管理。
7. **短信与邮件服务**：集成阿里云短信服务、QQ邮箱SMTP邮件发送服务。
8. **文件上传与存储**：集成阿里云OSS对象存储，支持文件上传与头像管理。

**主要算法/技术栈：**

- 后端：Java 21 + Spring Boot 3.3.0 + MyBatis Plus 3.5.5 + MySQL + Redis + JWT
- AI集成：DeepSeek大模型（魔塔社区API / 官方API）
- 预测算法：Python FastAPI + XGBoost + ARIMA（独立部署，通过HTTP接口调用）
- 数据采集：Python爬虫（FastAPI独立部署，通过HTTP接口调用）
- API文档：Knife4j 4.4.0（OpenAPI 3）
- 其他：阿里云OSS、阿里云短信、EasyExcel、Hutool、BCrypt/SM加密

---

## 2. 运行环境（必须精确填写版本）

- **操作系统：** Windows 10 / Windows 11（推荐Windows 11 22H2及以上）
- **编程环境：** Java JDK 21（必须使用JDK 21，Spring Boot 3.3要求）
- **核心框架/库：**
  - Spring Boot 3.3.0
  - MyBatis Plus 3.5.5（mybatis-plus-spring-boot3-starter）
  - MySQL Connector（mysql-connector-j，Spring Boot 3.3.0管理版本）
  - Spring Data Redis（Spring Boot 3.3.0管理版本）
  - DeepSeek Spring Boot Starter 1.4.3
  - Knife4j 4.4.0（OpenAPI 3 Jakarta）
  - 阿里云OSS SDK 3.17.4
  - Hutool 5.8.38
  - EasyExcel 3.3.4
  - java-jwt 4.4.0（auth0）
  - BCrypt 0.4 + Bouncy Castle 1.78.1
  - Spring Boot WebFlux
  - Spring Boot Freemarker + Thymeleaf
  - javax.mail 1.6.2
  - 阿里云短信SDK（dypnsapi20170525 2.0.0）
- **数据库：** MySQL 8.0及以上
- **缓存：** Redis 6.0及以上
- **预测服务：** Python 3.9+，需独立启动FastAPI服务（端口8000用于预测，端口8001用于爬虫）
- **构建工具：** Maven 3.8+

---

## 3. 环境安装方法

### 3.1 Java后端环境

1. 安装 JDK 21，配置 JAVA_HOME 环境变量
2. 安装 Maven 3.8+，配置 MAVEN_HOME 环境变量
3. 安装 MySQL 8.0+，创建数据库 `bishe`，导入数据库脚本
4. 安装 Redis，默认端口6379

```bash
# Maven依赖安装（在项目根目录执行）
mvn clean install -DskipTests
```

### 3.2 Python预测服务环境

```bash
# 进入预测服务目录，安装Python依赖
pip install -r requirements.txt
# 启动预测服务
python main.py
```

### 3.3 配置文件修改

修改 `src/main/resources/application.yml` 中以下配置项（按实际环境调整）：

- MySQL连接地址、用户名、密码
- Redis连接地址
- 阿里云OSS AccessKeyId/AccessKeySecret
- 阿里云短信 AccessKeyId/AccessKeySecret
- DeepSeek API Key
- 邮箱SMTP配置（授权码）
- Python预测服务地址（如需修改默认 localhost:8000/8001）

---

## 4. 项目文件结构说明

```
src/main/
├── java/com/fjycxt/
│   ├── FjycxtApplication.java              # 主启动类，Spring Boot入口
│   ├── controller/                         # 控制器层，定义REST API接口
│   │   ├── admin/
│   │   │   ├── AdminController.java        # 管理员接口：用户增删、角色管理、禁用/恢复
│   │   │   └── FjController.java           # 房价管理接口：数据CRUD、导出、统计分析
│   │   ├── auth/
│   │   │   ├── PasswordLoginController.java # 密码登录接口：登录、验证码
│   │   │   └── SmsLoginController.java     # 短信登录接口
│   │   ├── deepseek/
│   │   │   └── ChatController.java         # DeepSeek AI对话接口：流式/JSON/Markdown
│   │   ├── model/
│   │   │   ├── ModelController.java        # 房价预测接口（Python进程调用）
│   │   │   └── ModelFastApiController.java # 房价预测接口（FastAPI HTTP调用）
│   │   └── user/
│   │       ├── ArticleController.java      # 文章管理接口
│   │       ├── CommentController.java      # 评论管理接口
│   │       ├── EmailController.java        # 邮件发送接口
│   │       ├── FileUploadController.java   # 文件上传接口（阿里云OSS）
│   │       ├── LogController.java          # 日志管理接口
│   │       ├── SmsController.java          # 短信验证码接口
│   │       ├── UrlController.java          # URL配置接口
│   │       └── UserController.java         # 用户管理接口：注册/登录/信息修改
│   ├── mapper/                             # MyBatis Plus Mapper接口，数据库操作
│   │   ├── ArticleMapper.java              # 文章数据Mapper
│   │   ├── CommentMapper.java              # 评论数据Mapper
│   │   ├── FjMapper.java                   # 房价数据Mapper（含统计SQL）
│   │   ├── LogMapper.java                  # 日志数据Mapper
│   │   ├── UrlMapper.java                  # URL配置Mapper
│   │   ├── UserMapper.java                 # 用户数据Mapper
│   │   └── UserTypeMapper.java             # 用户类型Mapper
│   ├── pojo/                               # 数据模型层
│   │   ├── Do/                             # 数据库实体对象（Database Object）
│   │   │   ├── ArticleDo.java              # 文章实体
│   │   │   ├── CommentDo.java              # 评论实体
│   │   │   ├── FjDo.java                   # 房价数据实体
│   │   │   ├── LogDo.java                  # 日志实体
│   │   │   ├── UrlDo.java                  # URL配置实体
│   │   │   ├── UserDo.java                 # 用户实体
│   │   │   └── UserTypeDo.java             # 用户类型实体
│   │   ├── Dto/                            # 数据传输对象（请求参数）
│   │   │   ├── article/                    # 文章相关DTO
│   │   │   ├── comment/                    # 评论相关DTO
│   │   │   ├── deepseek/                   # AI对话DTO
│   │   │   ├── fj/                         # 房价相关DTO
│   │   │   ├── log/                        # 日志相关DTO
│   │   │   ├── model/                      # 预测相关DTO（PredictDto, CrawlerDto）
│   │   │   ├── sms/                        # 短信相关DTO
│   │   │   ├── url/                        # URL相关DTO
│   │   │   └── user/                       # 用户相关DTO（登录、注册、修改等）
│   │   └── Vo/                             # 视图对象（响应数据）
│   │       ├── article/                    # 文章相关VO
│   │       ├── comment/                    # 评论相关VO
│   │       ├── deepseek/                   # AI对话响应VO
│   │       ├── fj/                         # 房价相关VO（统计、排行榜等）
│   │       ├── log/                        # 日志相关VO
│   │       ├── model/                      # 预测结果VO（PredictVo, CrawlerVo）
│   │       ├── url/                        # URL相关VO
│   │       └── user/                       # 用户相关VO
│   ├── service/                            # 业务逻辑层
│   │   ├── AIService.java                  # AI对话服务接口
│   │   ├── ArticleService.java             # 文章服务接口
│   │   ├── CommentService.java             # 评论服务接口
│   │   ├── EmailService.java               # 邮件服务接口
│   │   ├── FjService.java                  # 房价管理服务接口
│   │   ├── LogService.java                 # 日志服务接口
│   │   ├── ModelFastApiService.java        # FastAPI预测服务接口
│   │   ├── ModelService.java               # Python进程预测服务接口
│   │   ├── SmsService.java                 # 短信服务接口
│   │   ├── UserService.java                # 用户服务接口
│   │   └── impl/                           # 服务实现类
│   │       ├── AIServiceImpl.java          # DeepSeek AI对话实现
│   │       ├── ArticleServiceImpl.java     # 文章业务实现
│   │       ├── CommentServiceImpl.java     # 评论业务实现
│   │       ├── ModelFastApiServiceImpl.java # FastAPI HTTP调用预测实现
│   │       └── ... 其他7个服务实现类
│   ├── common/                             # 公共组件
│   │   ├── deepseek/                       # DeepSeek配置（DeepSeekConfig, WebClientConfig）
│   │   ├── domain/Result.java              # 统一响应封装类
│   │   ├── email/                          # 邮件发送配置与工具
│   │   ├── enums/AiEnum.java               # AI枚举定义
│   │   ├── file/                           # 文件工具类（FileUtils, MimeTypeUtils, ServletUtils）
│   │   ├── knife4j/SwaggerConfig.java      # Knife4j API文档配置
│   │   ├── mybatisplus/                    # MyBatis Plus配置与分页工具
│   │   ├── python/PythonConfig.java        # Python脚本调用配置
│   │   ├── sms/                            # 阿里云短信配置与工具
│   │   └── utils/                          # 通用工具类（AESUtil, AliOssUtil, JwtUtil, Sm4Util等）
│   └── system/                             # 系统级配置
│       ├── config/                         # Spring配置类
│       ├── exception/                      # 全局异常处理
│       └── interceptor/                    # JWT拦截器（登录鉴权）
└── resources/
├── application.yml                          # Spring Boot主配置文件（数据库、Redis、邮件、AI等配置）
├── com/fjycxt/mapper/                       # MyBatis XML映射文件
│   ├── ArticleMapper.xml                    # 文章SQL映射
│   ├── CommentMapper.xml                    # 评论SQL映射
│   ├── FjMapper.xml                         # 房价数据SQL映射（含统计查询）
│   ├── LogMapper.xml                        # 日志SQL映射
│   ├── UrlMapper.xml                        # URL配置SQL映射
│   ├── UserMapper.xml                       # 用户SQL映射
│   └── UserTypeMapper.xml                   # 用户类型SQL映射
└── static/favicon.ico                       # 网站图标
```

---

## 5. 运行步骤

### 步骤1：准备基础设施

1. 安装并启动 MySQL 8.0+，创建数据库 `bishe`，导入初始数据脚本
2. 安装并启动 Redis（默认端口6379）

### 步骤2：配置项目

修改 `src/main/resources/application.yml` 中的配置：
- 数据库连接信息（host、port、username、password）
- Redis连接信息
- 各第三方服务密钥（阿里云OSS、阿里云短信、DeepSeek API Key、邮箱授权码等）
- Python预测脚本路径（`python.script-path`）

### 步骤3：启动Python预测服务（如需房价预测功能）

```bash
# 进入Python预测服务目录
cd XGBoostAndARIMA
# 安装依赖
pip install -r requirements.txt
# 启动预测服务（端口8000）
python -m uvicorn main:app --host 0.0.0.0 --port 8000
# 启动爬虫服务（端口8001）
python -m uvicorn crawler:app --host 0.0.0.0 --port 8001
```

### 步骤4：编译并启动Java后端

```bash
# 在项目根目录执行
mvn clean install -DskipTests
mvn spring-boot:run
```

**主运行命令（直接复制即可执行）：**

```bash
mvn spring-boot:run
```

或打包后运行：

```bash
mvn clean package -DskipTests
java -jar target/fjycxt-0.0.1-SNAPSHOT.jar
```

---

## 6. 输入与输出说明

- **输入文件：** 无需额外输入文件，系统通过 MySQL 数据库存储所有数据，通过 HTTP API 接口接收请求参数
- **输出结果：**
  - 启动成功后，后端服务监听端口 `8083`
  - API文档访问地址：`http://localhost:8083/doc.html`（Knife4j界面）
  - 各功能模块通过RESTful API返回JSON格式数据
  - 房价数据导出功能生成CSV文件下载
- **成功运行标志：**
  - 控制台输出 `Started FjycxtApplication in X.XXs` 类日志
  - 访问 `http://localhost:8083/doc.html` 可正常显示API文档界面
  - 调用 `/passwordLogin/login` 等接口可正常返回JSON响应

---

## 7. 注意事项与常见问题

1. **JDK版本必须为21**：Spring Boot 3.3.0最低要求JDK 17，本项目使用JDK 21特性，请确保 JAVA_HOME 配置正确。
2. **数据库必须预先创建**：MySQL需手动创建 `bishe` 数据库，并导入初始表结构和数据。
3. **Redis必须启动**：项目使用Redis存储JWT令牌和短信验证码，Redis未启动将导致登录和短信功能不可用。
4. **Python预测服务独立部署**：房价预测和爬虫功能依赖独立运行的FastAPI服务（端口8000和8001），若未启动Python服务，预测和爬虫接口将报错，但其他功能不受影响。
5. **第三方API密钥配置**：阿里云OSS、阿里云短信、DeepSeek AI、邮箱SMTP等服务均需配置有效密钥/授权码，密钥失效将导致对应功能不可用。
6. **application.yml中存在硬编码路径**：`python.script-path` 配置项为绝对路径（如 `D:/HJL/...`），需根据实际Python脚本位置修改为本地路径。
7. **可能报错及解决方法：**
   - `Port 8083 already in use`：端口被占用，修改 application.yml 中 server.port 或关闭占用进程
   - `Communications link failure`：MySQL连接失败，检查数据库是否启动、连接配置是否正确
   - `Unable to connect to Redis`：Redis未启动或连接配置错误
   - `预测服务调用失败`：FastAPI服务未启动，需先启动Python预测服务
   - `ModuleNotFoundError`：Maven依赖缺失，执行 `mvn clean install`

---

## 8. 本人承诺

本人承诺提交的代码/算法为本人毕业设计真实成果，可独立复现、可正常运行，所有内容真实有效，若因代码残缺、文档缺失、填写虚假信息导致无法审查，后果自负。

**签名：** ____________________  
**日期：** ______年____月____日

---

## 快速自查清单

- [x] 文件夹命名符合规范（姓名_学号_毕业设计_代码留档）
- [x] 源代码完整、无缺失，所有依赖文件一并提交
- [ ] 代码中无绝对路径，全部使用相对路径（**注意：application.yml中python.script-path为绝对路径，需修改**）
- [x] 主运行文件命名清晰，关键代码有中文注释
- [x] 说明文档（README.md）全部填写完整，无空缺
- [x] 提供了环境安装命令，可直接复制执行
- [x] 提供了可直接复制的主运行命令
- [ ] 提供了测试数据/最小样本，确保可复现（**需补充数据库初始化脚本**）
- [ ] 自己本地重新运行过一次，确认无报错、可正常输出结果
