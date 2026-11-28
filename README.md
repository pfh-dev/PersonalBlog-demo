# 个人博客管理系统（Spring Boot 4.0.8 + Vue 3 + MySQL + Redis）

软件工程大作业 Demo 项目：多用户博客系统，分为**读者端**与**管理端**两套页面。

- 读者端（免登录）：浏览已发布文章、按分类筛选、关键词搜索、查看文章详情
- 管理端（需登录）：注册登录、文章分类、富文本文章发布与封面上传、个人资料与密码修改

前端 Vue 3 + Element Plus，后端 Spring Boot 分层架构（Controller–Service–Mapper），数据层 MySQL + Redis，
配套完整的软件工程阶段文档（见 `docs/`）。

## 1. 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3（`<script setup>`）、Vue Router、Pinia（持久化）、Element Plus、Axios、Vite |
| 后端 | Spring Boot 4.0.8、Spring MVC、Bean Validation、MyBatis、PageHelper |
| 数据 | MySQL 8（`big` 库）、Redis（登录令牌，12h TTL） |
| 文件 | 阿里云 OSS（可配置）／本地磁盘（默认，免配置） |
| 鉴权 | JWT（HS256）+ Redis 令牌白名单 + `ThreadLocal` 用户上下文 |

## 2. 目录结构

```
springboot3+vue3/
├── springboot3/                 # 后端工程（Maven）
│   ├── src/main/java/com/springboot/springboot3/
│   │   ├── controller/          # 表现层：User / Article / Category / FileUpload（含 /public 接口）
│   │   ├── service/ + impl/     # 业务层：事务、归属校验、业务规则
│   │   ├── mapper/              # 持久层：注解 SQL + XML 动态 SQL
│   │   ├── pojo/                # 实体与统一响应 Result / PageBean
│   │   ├── config/              # WebConfig：拦截器、静态资源映射
│   │   ├── interceptor          # LoginInterceptor：JWT + Redis 校验
│   │   ├── exception/           # 全局异常处理
│   │   └── util/                # JWT、MD5、ThreadLocal、文件存储策略
│   ├── src/main/resources/      # application.yml、ArticleMapper.xml
│   └── src/test/java/           # 单元测试（MD5 / JWT / 校验 / 上下文）
├── vue3/                        # 前端工程（Vite）
│   └── src/
│       ├── api/                 # 管理端 + 读者端接口封装
│       ├── views/               # 管理端页面
│       ├── views/public/        # 读者端：博客首页、文章详情
│       ├── router/              # 路由与登录守卫（/blog 免登录）
│       ├── stores/              # Pinia：token / 用户信息
│       └── util/                # axios 实例与拦截器
├── sql/blog.sql                 # 建库建表 + 演示数据
└── docs/                        # 大作业报告与图表
```

## 3. 快速启动

### 3.1 准备环境

- JDK 17+、Maven 3.8+
- Node.js 20+、npm
- MySQL 8、Redis 6（Redis 可选，未启动时登录会自动降级为纯 JWT 校验）

### 3.2 初始化数据库

```bash
mysql -uroot -p < sql/blog.sql
```

### 3.3 启动后端

```bash
cd springboot3
mvn spring-boot:run
```

默认端口 `8080`。数据库口令可用环境变量覆盖：`MYSQL_USER`、`MYSQL_PASSWORD`、
`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`。

### 3.4 启动前端

```bash
cd vue3
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`，开发服务器会把 `/api` 代理到 `http://localhost:8080`。

- 读者端（免登录）：`http://localhost:5173/blog`，浏览已发布文章、分类筛选、关键词搜索、查看详情
- 管理端：`http://localhost:5173/login`，演示账号 `demo` / `123456`（也可直接注册新账号）

发布文章时选择"已发布"，文章才会出现在读者端；选择"草稿"则只在管理端可见。

### 3.5 启用阿里云 OSS（可选）

```yaml
aliyun:
  oss:
    enabled: true          # 打开后使用 OSS，否则写入本地上传目录
```

并设置环境变量 `ALIBABA_CLOUD_ACCESS_KEY_ID`、`ALIBABA_CLOUD_ACCESS_KEY_SECRET`。
默认配置下图片保存在后端工作目录 `upload/`，通过 `/files/**` 直接访问。

## 4. 接口清单

| 方法 | 路径 | 说明 | 鉴权 |
| --- | --- | --- | --- |
| POST | `/user/register` | 注册（用户名/密码 5-16 位） | 否 |
| POST | `/user/login` | 登录，返回 JWT | 否 |
| GET | `/user/userInfo` | 当前用户信息 | 是 |
| PUT | `/user/update` | 修改昵称/邮箱（id 取自令牌） | 是 |
| PATCH | `/user/updateAvatar` | 更换头像 | 是 |
| PATCH | `/user/updatePwd` | 修改密码（成功后旧令牌失效） | 是 |
| GET | `/category` | 当前用户分类列表 | 是 |
| GET | `/category/detail` | 分类详情（校验归属） | 是 |
| POST | `/category` | 新增分类 | 是 |
| PUT | `/category` | 修改分类（校验归属） | 是 |
| DELETE | `/category?id=` | 删除分类（有文章引用时拒绝） | 是 |
| GET | `/category/public/list` | 读者端：全部分类（用于筛选） | 否 |
| GET | `/article` | 分页查询（pageNum/pageSize/categoryId/state） | 是 |
| GET | `/article/articleById` | 文章详情（校验归属） | 是 |
| POST | `/article` | 新增文章 | 是 |
| PUT | `/article` | 修改文章（校验归属） | 是 |
| DELETE | `/article?id=` | 删除文章（校验归属） | 是 |
| GET | `/article/public/list` | 读者端：已发布文章分页（含分类/关键词筛选） | 否 |
| GET | `/article/public/detail/{id}` | 读者端：文章详情（仅已发布） | 否 |
| POST | `/upload` | 上传图片，返回可访问 URL | 是 |

统一响应结构：`{"code": 0|1, "message": "...", "data": ...}`，`code=0` 表示成功。

## 5. 测试

```bash
cd springboot3
mvn test                 # 执行单元测试：MD5 / JWT / 实体校验 / ThreadLocal
mvn test -Dtest=Md5UtilTest   # 只跑单个测试类
```

`RedisTest` 为课堂演示用的集成测试，需要本地 Redis 已启动；如只做离线验证可跳过：
`mvn test -Dtest='!RedisTest'`。

## 6. 设计要点

1. **鉴权链路**：登录签发 JWT 并写入 Redis（12h），拦截器同时校验签名与 Redis 白名单，
   实现"改密/退出即失效"；Redis 不可用时降级为 JWT 单校验并在日志中告警。
2. **数据归属**：分类、文章的查询与写入均带 `create_user` 条件，避免横向越权（IDOR）；
   文章新增时校验分类存在且归属当前用户。
3. **引用完整性**：删除分类前统计其下文章数，非空则拒绝，避免产生孤儿文章。
4. **文件存储策略**：`FileStorageOperator` 接口 + 条件装配，OSS 与本地磁盘可切换。
5. **统一异常**：参数校验异常转换为字段级中文提示，其余异常记录日志后返回可读信息。
6. **管理/使用分离**：`/public/**` 在拦截器中放行，只查询 `state='已发布'` 的文章，
   与后台按 `create_user` 隔离的查询互不影响；读者端页面独立于后台布局，路由守卫对 `/blog` 放行。

## 7. 文档索引

- `docs/软件工程大作业报告.docx`：可行性分析、需求分析、总体/详细设计、实现与测试、维护、
  AI 分级机制与 Agent 失效评分监管设计。
- `docs/figures/`：雷达图、用例图、架构图、类图、流程图、帕累托图等源图（PNG）。
