CREATE DATABASE IF NOT EXISTS `pbl_management_system` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `pbl_management_system`;

-- user 表，内联 KEY
CREATE TABLE IF NOT EXISTS `user` (
                                      `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      `username` VARCHAR(100),
    `email` VARCHAR(255),
    `phone` VARCHAR(50),
    `password` VARCHAR(255) NOT NULL,
    `avatarUrl` VARCHAR(500),
    `usertype` VARCHAR(50) NOT NULL,
    CONSTRAINT `uk_user_email` UNIQUE KEY (`email`),
    CONSTRAINT `uk_user_phone` UNIQUE KEY (`phone`),
    KEY `idx_user_username` (`username`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- demands 表，内联 KEY
CREATE TABLE IF NOT EXISTS `demands` (
                                         `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                         `version` BIGINT,
                                         `title` VARCHAR(255) NOT NULL,
    `description` LONGTEXT,
    `mind_map_data` LONGTEXT,
    `creator_id` BIGINT NOT NULL,
    `created_time` DATETIME,
    `updated_time` DATETIME,
    `status` VARCHAR(50) NOT NULL,
    `parent_id` BIGINT NULL,
    CONSTRAINT `fk_demands_creator` FOREIGN KEY (`creator_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_demands_parent` FOREIGN KEY (`parent_id`) REFERENCES `demands`(`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    KEY `idx_demands_creator` (`creator_id`),
    KEY `idx_demands_status` (`status`),
    KEY `idx_demands_parent` (`parent_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- comments 表，内联 KEY
CREATE TABLE IF NOT EXISTS `comments` (
                                          `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          `content` LONGTEXT NOT NULL,
                                          `created_time` DATETIME NOT NULL,
                                          `demand_id` BIGINT NOT NULL,
                                          `user_id` BIGINT NOT NULL,
                                          `user_name` VARCHAR(100) NOT NULL,
    `parent_id` BIGINT NULL,
    `is_read` TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT `fk_comments_demand` FOREIGN KEY (`demand_id`) REFERENCES `demands`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_comments_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_comments_parent` FOREIGN KEY (`parent_id`) REFERENCES `comments`(`id`) ON DELETE SET NULL ON UPDATE CASCADE,
    KEY `idx_comments_demand` (`demand_id`),
    KEY `idx_comments_user` (`user_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
