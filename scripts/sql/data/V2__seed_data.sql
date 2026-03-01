-- 测试数据（在 schema 之后执行）
-- 依赖：V1__init_schema.sql 已执行且已 USE demo;

SET NAMES 'utf8mb4';

USE demo;

-- 清空后插入，便于重复执行时保持数据一致（可选，按需保留或删除下一行）
-- TRUNCATE TABLE book;

INSERT INTO book (title, author, isbn, price) VALUES
('Java 核心技术 卷I', 'Cay S. Horstmann', '978-7-111-54742-6', 11900),
('Spring 实战（第6版）', 'Craig Walls', '978-7-115-59852-8', 9900),
('MySQL 必知必会', 'Ben Forta', '978-7-115-43289-4', 4900),
('Redis 设计与实现', '黄健宏', '978-7-111-54481-4', 8900),
('深入理解 Java 虚拟机', '周志明', '978-7-111-54748-8', 9900),
('代码整洁之道', 'Robert C. Martin', '978-7-115-29036-2', 5900),
('设计数据密集型应用', 'Martin Kleppmann', '978-7-111-64150-6', 12800),
('Effective Java（第3版）', 'Joshua Bloch', '978-7-115-51602-8', 7900);
