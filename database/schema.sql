-- 작성자 : 이상우


-- =========================================================
-- version : 0.01
-- datetime : 2025-10-19 14:21:00
-- descrpition : 데이터베이스 생성자
-- =========================================================
CREATE DATABASE `db25207`;
USE `db25207`;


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
	`email` VARCHAR(255) NOT NULL,
	`is_verified` TINYINT(1) NOT NULL DEFAULT 0,
	`nickname` VARCHAR(64) NOT NULL,
	`birth_date` DATE NULL,
	`sex` TINYINT(1) NULL,
	`balance_mileage` INT UNSIGNED NOT NULL DEFAULT 0,
	`role` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1=사용, 0=정지',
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
-- datetime : 2025-10-19 00:23:00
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
	CONSTRAINT `pk_exercises` PRIMARY KEY (`id`)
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

CREATE TABLE `exercise_active_model` (
    `exercise_id` INT UNSIGNED NOT NULL,
    `ai_model_id` INT UNSIGNED NOT NULL,
    CONSTRAINT `pk_eam_exercise` UNIQUE (`exercise_id`),
    CONSTRAINT `uq_eam_ai_model` UNIQUE (`ai_model_id`),
    CONSTRAINT `fk_eam_exercise` FOREIGN KEY (`exercise_id`)
        REFERENCES `exercises`(`id`) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT `fk_eam_ai_model` FOREIGN KEY (`ai_model_id`)
        REFERENCES `ai_models`(`id`) ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- =========================================================
-- version : 0.3
-- datetime : 2025-10-19 02:00:00
-- descrpition : 회원의 운동 및 마일리지 관리
-- =========================================================
CREATE TABLE `mileage_ledger` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` INT UNSIGNED NOT NULL,
    `amount` INT UNSIGNED NOT NULL,
    `direction` TINYINT(1) NOT NULL COMMENT '1=적립(credit), 0=차감(debit)',
    `ref_type` VARCHAR(64) NOT NULL COMMENT '출처 테이블/유형 (예: challenge_class1, user_exercise_unlock 등)',
    `ref_id` INT UNSIGNED NOT NULL COMMENT '출처 레코드의 id',
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `pk_mileage_ledger` PRIMARY KEY (`id`),
	CONSTRAINT `fk_mileage_ledger_user` FOREIGN KEY (`user_id`) 
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `user_exercises` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`exercise_id` INT UNSIGNED NOT NULL,
	`unlocked_at` DATETIME NULL COMMENT 'null 은 잠금상태',
	`mileage_id` INT UNSIGNED NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `pk_user_exercises` PRIMARY KEY (`id`),
    CONSTRAINT `uk_user_exercises_user_exercise` UNIQUE (`user_id`, `exercise_id`),
    CONSTRAINT `fk user_exercises_user` FOREIGN KEY (`user_id`)
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk user_exercises_exercise` FOREIGN KEY (`exercise_id`)
        REFERENCES `exercises`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk user_exercises_mileage` FOREIGN KEY (`mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- total_duration_sec, total_count 변수타입 상세하게 변경, check로 상한검증 추가
CREATE TABLE `exercise_sets` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_exercise_id` INT UNSIGNED NOT NULL,
	`started_at` DATETIME NOT NULL,
	`total_duration_sec` SMALLINT UNSIGNED NOT NULL,
	`total_count` TINYINT UNSIGNED NOT NULL,
	`avg_accuracy` DECIMAL(5,2) NOT NULL,
    CONSTRAINT `pk_exercise_sets` PRIMARY KEY (`id`),
    CONSTRAINT `fk exercise_sets_user_exercise` FOREIGN KEY (`user_exercise_id`)
        REFERENCES `user_exercises`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CHECK (`total_duration_sec` <= 10800),  -- 운동시간 3시간 상한
    CHECK (`total_count` <= 100)  -- 운동횟수 100회 상한
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- 1) mileage_id가 한개면, 각 도전 별로 보상을 취급 못함
-- 따라서 mileage_id 하나 대신, 각 received에 mileage_id를 넣었습니다.
-- 2) 나중에는 달성을 출석->class1->class2... 로만 True가 들어가게끔 해보겠습니다. (미정)
-- 3) 달성을 해야지만 보상수령이 들어갈 수 있게끔 제약 추가하겠습니다.
CREATE TABLE `challenges` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`challenge_date` DATE NOT NULL,
	-- `mileage_id` INT UNSIGNED NULL,
	`achieved_attendance` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class1` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class2` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class3` TINYINT(1) NOT NULL DEFAULT 0,
	`received_attendance_mileage_id` INT UNSIGNED NULL COMMENT 'null 은 보상미수령',
	`received_class1_mileage_id` INT UNSIGNED NULL COMMENT 'null 은 보상미수령',
	`received_class2_mileage_id` INT UNSIGNED NULL COMMENT 'null 은 보상미수령',
	`received_class3_mileage_id` INT UNSIGNED NULL COMMENT 'null 은 보상미수령',

    CONSTRAINT `pk_challenges` PRIMARY KEY (`id`),
    CONSTRAINT `uk_challenges_user_date` UNIQUE (`user_id`, `challenge_date`),
    CONSTRAINT `fk_challenges_user` FOREIGN KEY (`user_id`)
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_challenges_r_att` FOREIGN KEY (`received_attendance_mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_challenges_r_c1` FOREIGN KEY (`received_class1_mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_challenges_r_c2` FOREIGN KEY (`received_class2_mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_challenges_r_c3` FOREIGN KEY (`received_class3_mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT

    /*
    여기에 check 검증을 추가할 예정입니다.
    */

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =========================================================
-- version : 0.4
-- datetime : 2025-10-20 17:21:00
-- descrpition : 아이디 찾기 및 비밀번호 재설정 인증코드
-- dev : 이준우
-- =========================================================
-- 아이디 찾기 인증 코드 테이블 생성
CREATE TABLE IF NOT EXISTS `find_id_codes` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(255) NOT NULL,
    `code_hash` VARCHAR(255) NOT NULL,
    `login_id` VARCHAR(64) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `expired_at` DATETIME NOT NULL,
    `verified_at` DATETIME NULL,
    CONSTRAINT `pk_find_id_codes` PRIMARY KEY (`id`),
    INDEX `idx_find_id_email` (`email`),
    INDEX `idx_find_id_code` (`code_hash`),
    INDEX `idx_find_id_expired` (`expired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `password_reset_codes` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `login_id` VARCHAR(64) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `code_hash` VARCHAR(255) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `expired_at` DATETIME NOT NULL,
    `verified_at` DATETIME NULL,
    CONSTRAINT `pk_password_reset_codes` PRIMARY KEY (`id`),
    INDEX `idx_password_reset_login` (`login_id`),
    INDEX `idx_password_reset_email` (`email`),
    INDEX `idx_password_reset_code` (`code_hash`),
    INDEX `idx_password_reset_expired` (`expired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- =========================================================
-- version : 0.5
-- datetime : 2025-10-27 14:27:00
-- descrpition : 운동테이블을 설계서 방향으로 롤백 (되돌릴지 추후 상의)
-- dev : 이준우
-- =========================================================
ALTER TABLE exercise_sets
ADD COLUMN video_path VARCHAR(255) NULL;

ALTER TABLE exercises
ADD COLUMN ai_model_id INT UNSIGNED NULL AFTER price_mileage;



-- =========================================================
-- 문의(INQUIRIES) 및 답변(INQUIRY_REPLIES) 테이블 생성
-- version : 0.6
-- datetime : 2025-11-02 20:34:00
-- descrpition : 운동테이블을 설계서 방향으로 롤백 (되돌릴지 추후 상의)
-- dev : 이준우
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



-- =========================================================
-- 수정기록 (EDIT_LOGS)] 테이블 생성  ()
-- version : 0.7
-- datetime : 2025-11-04 15:32:00
-- descrpition : 소프트삭제 및 백업 기능 구현 취소에 따라, 삭제기록 (DELETE_LOGS) 테이블은 추가 X
--              (수정_값 => 수정전_값 + 수정후_값 나눔)
-- dev : 이상우
-- =========================================================

CREATE TABLE IF NOT EXISTS `edit_logs` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '수정기록_번호',
    `editor_type` ENUM('admin', 'user', 'system') NOT NULL COMMENT '수정자_유형',
    `editor_id` INT UNSIGNED NOT NULL COMMENT '수정자_번호',
    `action` ENUM('insert', 'update', 'delete') NOT NULL COMMENT '수정_분류',
    `edited_table` VARCHAR(64) NOT NULL COMMENT '수정_테이블',
    `edited_id` INT UNSIGNED NOT NULL COMMENT '수정_테이블_번호',
    `edited_column` VARCHAR(128) NOT NULL COMMENT '수정_컬럼',
    `before_value` VARCHAR(255) NOT NULL COMMENT '수정전_값',
    `after_value` VARCHAR(255) NOT NULL COMMENT '수정후_값',
    `edited_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '수정_일자',
    `description` TEXT NULL COMMENT '수정_설명',
    CONSTRAINT `pk_edit_logs` PRIMARY KEY (`id`),
    INDEX `idx_edit_logs_table_id` (`edited_table`, `edited_id`),
    INDEX `idx_edit_logs_editor` (`editor_type`, `editor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
