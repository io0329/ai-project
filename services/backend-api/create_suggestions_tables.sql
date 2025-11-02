-- =========================================================
-- 문의(INQUIRIES) 및 답변(INQUIRY_REPLIES) 테이블 생성
-- =========================================================

-- 문의 테이블
CREATE TABLE IF NOT EXISTS `inquiries` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` INT UNSIGNED NOT NULL,
    `category` ENUM('QNA','REPORT','FEEDBACK') NOT NULL COMMENT 'QNA=질문, REPORT=신고, FEEDBACK=피드백',
    `title` VARCHAR(100) NOT NULL,
    `content` TEXT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `pk_inquiries` PRIMARY KEY (`id`),
    CONSTRAINT `fk_inquiries_user` FOREIGN KEY (`user_id`)
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX `idx_inquiries_user_id` (`user_id`),
    INDEX `idx_inquiries_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 문의 답변 테이블
CREATE TABLE IF NOT EXISTS `inquiry_replies` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `inquiry_id` INT UNSIGNED NOT NULL,
    `admin_id` INT UNSIGNED NOT NULL,
    `replied_content` TEXT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `pk_inquiry_replies` PRIMARY KEY (`id`),
    CONSTRAINT `uq_inquiry_replies_inquiry` UNIQUE (`inquiry_id`),
    CONSTRAINT `fk_inquiry_replies_inquiry` FOREIGN KEY (`inquiry_id`)
        REFERENCES `inquiries`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_inquiry_replies_admin` FOREIGN KEY (`admin_id`)
        REFERENCES `admins`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
