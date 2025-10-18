-- 작성자 : 이상우

-- =========================================================
-- version : 0.1
-- datetime : 2025-10-18 23:00:00
-- descrpition : 회원, 관리자의 계정 및 인증코드
-- =========================================================
CREATE TABLE `users` (
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`login_id` VARCHAR(64) NOT NULL,
	`password_hash` VARCHAR(255) NOT NULL,
	`password_algo` VARCHAR(16) NOT NULL,
	`is_verified` TINYINT NOT NULL DEFAULT 0,
	`nickname` VARCHAR(64) NOT NULL,
	`birth_date` DATE NULL,
	`sex` TINYINT NULL,
	`balance_mileage` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'default 0',
	`role` TINYINT NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT `pk_users` PRIMARY KEY (`id`),
	CONSTRAINT `uq_users_login` UNIQUE (`login_id`),
	CONSTRAINT `uq_users_password` UNIQUE (`password_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `admins` (
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`login_id` VARCHAR(64) NOT NULL,
	`password_hash` VARCHAR(255) NOT NULL,
	`password_algo`	VARCHAR(16)	NOT NULL,
	`name` VARCHAR(64) NOT NULL,
	`department` VARCHAR(64) NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT `pk_admins` PRIMARY KEY (`id`),
	CONSTRAINT `uq_admins_login` UNIQUE (`login_id`),
	CONSTRAINT `uq_admins_password` UNIQUE (`password_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `auth_codes` (
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`code_hash` VARCHAR(255) NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`expired_at` DATETIME NOT NULL,
	`verified_at` DATETIME NULL,
	CONSTRAINT `pk_auth_codes` PRIMARY KEY (`id`),
	CONSTRAINT `fk_auth_codes_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- =========================================================
-- version : 0.2
-- datetime : 2025-10-18 23:00:00
-- descrpition : 운동정보, ai 모델 및 그 연결 관리
-- =========================================================
CREATE TABLE `exercises` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`name` VARCHAR(64) NOT NULL,
	`category` ENUM('STAND','SIT','LIE') NOT NULL,
	`description` TEXT NOT NULL,
	`price_mileage` INT UNSIGNED COMMENT 'null 은 자동해금',
	-- `ai_model_id` INT NOT NULL,
	`sample_video_url` VARCHAR(100)	NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT `pk_exercises` PRIMARY KEY (`id`),
	-- CONSTRAINT `fk_exercises_ai_models` FOREIGN KEY (`ai_model_id`) 
    --     REFERENCES `ai_models`(`id`)
    --     ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `ai_models` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`exercise_id` INT UNSIGNED NOT NULL,
	`version` VARCHAR(64) NOT NULL,
	`accuracy` DECIMAL(5,2) NOT NULL,
	`performance` FLOAT NOT NULL,
	`f1_macro` FLOAT NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT `pk_ai_models` PRIMARY KEY (`id`),
    CONSTRAINT `fk_ai_models_exercise` FOREIGN KEY (`exercise_id`)
        REFERENCES `exercises`(`id`) ON UPDATE RESTRICT ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

---- 추가된 테이블 (운동 하나당 활성화된 모델 선정)
CREATE TABLE `exercise_active_model` (
    `exercise_id` INT UNSIGNED NOT NULL,
    `ai_model_id` INT UNSIGNED NOT NULL,
    CONSTRAINT `pk_eam_exercise` UNIQUE (`exercise_id`),
    CONSTRAINT `uq_eam_ai_model` UNIQUE (`ai_model_id`),
    CONSTRAINT `fk_eam_exercise` FOREIGN KEY (`exercise_id`),
        REFERENCES `exercises`(`id`) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT `fk_eam_ai_model` FOREIGN KEY (`ai_model_id`)
        REFERENCES `ai_models`(`id`) ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
