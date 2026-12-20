-- ============================================================
-- NailStudio 数据库结构
-- 用法：在 MySQL 里执行本文件即可建出空库表（不含测试数据）
-- 注意：对外键 orders -> staff，先建 staff，再建 orders
-- ============================================================

CREATE DATABASE IF NOT EXISTS nail_studio
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE nail_studio;

-- 员工表
CREATE TABLE IF NOT EXISTS `staff` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `phone` varchar(20) NOT NULL COMMENT '手机号(登录账号)',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt加密密码',
  `role` varchar(20) NOT NULL COMMENT 'boss/employee',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1在职 0离职',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `need_change_password` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1需改密 0已改密',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `phone`(`phone`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '员工表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_name` varchar(50) NOT NULL,
  `customer_phone` varchar(20) NULL DEFAULT NULL,
  `amount` decimal(10, 2) NULL DEFAULT NULL,
  `start_time` datetime NULL DEFAULT NULL,
  `end_time` datetime NULL DEFAULT NULL,
  `service` varchar(50) NULL DEFAULT NULL,
  `nail_option` varchar(20) NULL DEFAULT NULL,
  `remark` varchar(255) NULL DEFAULT NULL,
  `image` varchar(255) NULL DEFAULT NULL,
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '0未完成 1已完成 -1已取消',
  `staff_id` int(11) NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_orders_staff_id`(`staff_id`),
  INDEX `idx_orders_status`(`status`),
  INDEX `idx_orders_start_time`(`start_time`),
  CONSTRAINT `fk_orders_staff` FOREIGN KEY (`staff_id`) REFERENCES `staff` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表';
