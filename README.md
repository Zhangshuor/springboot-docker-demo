# Spring Boot Docker 示例工程

基于 Spring Boot 3 + MyBatis-Plus + MySQL + Redis 的示例后端，用于学习**将 Spring Boot 打成 Docker 镜像**及**使用 docker-compose 统一管理**。支持通过**挂载 JAR 运行**，版本迭代时只需重新打包并重启，无需重复构建镜像。

## 技术栈与版本

| 技术       | 版本说明                    |
|------------|-----------------------------|
| JDK        | 17                          |
| Spring Boot| 3.2.x                       |
| MyBatis-Plus | 3.5.5                    |
| MySQL      | 8.x                         |
| Redis      | 7.x                         |
| Knife4j    | 4.5.0（OpenAPI 3）          |
| Maven      | 3.6+                        |

## 项目结构概览

```
├── pom.xml
├── Dockerfile              # 多阶段构建，最终镜像内带默认 jar
├── .dockerignore
├── docker-compose.yml      # app + mysql + redis，app 挂载宿主 jar 运行
├── scripts/sql/            # 数据库脚本
│   ├── README.md           # 脚本说明与执行顺序
│   ├── schema/
│   │   └── V1__init_schema.sql
│   └── data/
│       └── V2__seed_data.sql
└── src/main/
    ├── java/.../controller、service、mapper、entity、dto、config、common
    └── resources/
        ├── application.yml
        ├── application-local.yml
        └── application-docker.yml
```

## 本地运行（不依赖 Docker）

### 环境要求

- JDK 17+
- MySQL 8.x（已创建库 `demo` 并执行脚本）
- Redis

### 数据库脚本执行顺序

1. 先执行表结构：`scripts/sql/schema/V1__init_schema.sql`
2. 再执行测试数据：`scripts/sql/data/V2__seed_data.sql`

示例（按实际账号修改）：

```bash
mysql -u root -p < scripts/sql/schema/V1__init_schema.sql
mysql -u root -p < scripts/sql/data/V2__seed_data.sql
```

### 启动应用

- 默认使用 `application-local.yml`（`spring.profiles.active=local`），连接本机 `localhost:3306`、`localhost:6379`。
- 在项目根目录执行：

```bash
mvn spring-boot:run
```

或先打包再运行：

```bash
mvn clean package -DskipTests
java -jar target/springboot-docker-demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

- 接口文档（Knife4j）：<http://localhost:8080/doc.html>

## Docker 构建与 docker-compose 启动

### 方式一：挂载 JAR（推荐，便于迭代）

版本更新时只重新打包、重启 app，无需重新构建镜像：

1. 本地打包：

```bash
mvn clean package -DskipTests
```

2. 启动所有服务（首次会构建镜像并初始化 MySQL）：

```bash
docker compose up -d
```

3. 应用使用 `application-docker.yml`，通过环境变量连接 `mysql`、`redis` 服务。  
4. 以后代码变更：再次执行 `mvn clean package -DskipTests`，然后重启 app：

```bash
docker compose restart app
```

### 方式二：镜像内自带 JAR（不挂载）

不挂载 JAR 时，使用镜像内构建好的 JAR：

```bash
docker build -t springboot-docker-demo:latest .
# 需先有 MySQL、Redis（或单独起 mysql/redis 容器），并设置环境变量或修改 compose 去掉 app 的 volumes 与 command
```

一般推荐用 docker-compose，并保留当前 compose 中的 JAR 挂载方式。

### MySQL 初始化说明

- `docker-compose` 中已将 `scripts/sql/schema/V1__init_schema.sql`、`scripts/sql/data/V2__seed_data.sql` 挂载到 MySQL 的 `/docker-entrypoint-initdb.d/`，命名为 `01-schema.sql`、`02-data.sql`。
- **仅当 MySQL 数据卷为空时**（首次启动）会执行这些脚本，顺序为先 01 再 02，即先建库建表再插入测试数据。
- 若 MySQL 已存在数据，不会再次执行；需要重新初始化时，需删除 `mysql_data` 卷后重新 `docker compose up -d`。

### 端口与环境变量

- 应用：<http://localhost:8080>（可通过 `APP_PORT` 修改）
- Knife4j 文档：<http://localhost:8080/doc.html>
- MySQL：3306（`MYSQL_PORT`）
- Redis：6379（`REDIS_PORT`）

可选 `.env` 示例（与 `application-docker.yml` 对应）：

```env
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=demo
APP_PORT=8080
MYSQL_PORT=3306
REDIS_PORT=6379
```

## 示例接口

| 方法   | 路径              | 说明           |
|--------|-------------------|----------------|
| GET    | /api/books/{id}   | 根据 ID 查询（带 Redis 缓存） |
| GET    | /api/books        | 分页列表（pageNum, pageSize） |
| POST   | /api/books        | 新增           |
| PUT    | /api/books/{id}   | 根据 ID 更新   |
| DELETE | /api/books/{id}   | 根据 ID 删除   |

统一响应体：`{ "code": 200, "message": "success", "data": ... }`。

## 常见问题

- **端口占用**：修改 `.env` 或 `docker-compose.yml` 中的 `APP_PORT`、`MYSQL_PORT`、`REDIS_PORT`。
- **app 启动报错连不上 MySQL**：MySQL 需通过 healthcheck 后再启动 app，首次启动可多等几秒；若仍失败，可 `docker compose logs mysql` 查看是否已执行 init 脚本。
- **挂载 JAR 后 404 或无法启动**：确认本地已执行 `mvn package`，且 `target/springboot-docker-demo-0.0.1-SNAPSHOT.jar` 存在且路径与 compose 中 `volumes` 一致。
