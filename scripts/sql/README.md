# 数据库脚本说明

## 目录结构

- `schema/`：表结构
  - `V1__init_schema.sql`：创建数据库 `demo` 与表 `book`
- `data/`：测试数据
  - `V2__seed_data.sql`：插入示例图书数据

## 执行顺序

1. **先执行** `schema/V1__init_schema.sql`（建库、建表）
2. **再执行** `data/V2__seed_data.sql`（插入测试数据）

## 执行方式

### 本地 MySQL 客户端

```bash
mysql -u root -p < scripts/sql/schema/V1__init_schema.sql
mysql -u root -p < scripts/sql/data/V2__seed_data.sql
```

### Docker 内一次性执行

若使用本项目的 docker-compose，MySQL 会将 `scripts/sql/` 挂载到容器内，可通过以下方式在容器内执行（或使用 docker-entrypoint-initdb.d，见项目 README）：

```bash
docker exec -i springboot-docker-demo-mysql-1 mysql -uroot -proot < scripts/sql/schema/V1__init_schema.sql
docker exec -i springboot-docker-demo-mysql-1 mysql -uroot -proot < scripts/sql/data/V2__seed_data.sql
```

## 幂等说明

- `V1__init_schema.sql` 使用 `CREATE DATABASE IF NOT EXISTS`、`CREATE TABLE IF NOT EXISTS`，可重复执行。
- `V2__seed_data.sql` 为直接 `INSERT`，重复执行会主键冲突；需要清空表时可在该文件中取消注释 `TRUNCATE TABLE book;` 后执行一次。
