-- 表结构初始化（幂等：重复执行不会报错）
-- 执行顺序：先执行本文件，再执行 data/V2__seed_data.sql

SET NAMES 'utf8mb4';

CREATE DATABASE IF NOT EXISTS demo
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE demo;

-- 图书表
CREATE TABLE IF NOT EXISTS book (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(200)    NOT NULL COMMENT '书名',
    author      VARCHAR(100)    NOT NULL COMMENT '作者',
    isbn        VARCHAR(32)     DEFAULT NULL COMMENT 'ISBN',
    price       INT             NOT NULL DEFAULT 0 COMMENT '价格（分）',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_author (author),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';
