CREATE TABLE `users` (
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`login_id` VARCHAR(64) NOT NULL,
	`password_hash` VARCHAR(255) NOT NULL,
	`password_algo` VARCHAR(16) NOT NULL,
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


 CREATE TABLE `exercises` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`name` VARCHAR(64) NOT NULL,
	`category` ENUM('STAND','SIT','LIE') NOT NULL,
	`description` TEXT NOT NULL,
	`price_mileage` INT UNSIGNED COMMENT 'null 은 자동해금',
	`ai_model_id` INT NOT NULL,
	`sample_video_url` VARCHAR(100)	NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT `pk_exercises` PRIMARY KEY (`id`)
	CONSTRAINT `fk_exercises_ai_models` FOREIGN KEY (`ai_model_id`) 
        REFERENCES `ai_models`(`id`)
        ON UPDATE CASCADE ON DELETE CASCADE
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
    CONSTRAINT `pk_user_exercises` PRIMARY KEY (`id`),
    CONSTRAINT `uk_user_exercises_user_exercise` UNIQUE (`user_id`, `exercise_id`),
    CONSTRAINT `fk user_exercises_user` FOREIGN KEY (`user_id`)
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk user_exercises_exercise` FOREIGN KEY (`exercise_id`)
        REFERENCES `exercises`(`id`) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk user_exercises_mileage` FOREIGN KEY (`mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `exercise_sets` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_exercise_id` INT UNSIGNED NOT NULL,
	`started_at` DATETIME NOT NULL,
	`total_duration_sec` INT UNSIGNED NOT NULL,
	`total_count` INT UNSIGNED NOT NULL,
	`avg_accuracy` DECIMAL(5,2) NOT NULL,
    CONSTRAINT `pk_exercise_sets` PRIMARY KEY (`id`),
    CONSTRAINT `fk exercise_sets_user_exercise` FOREIGN KEY (`user_exercise_id`)
        REFERENCES `user_exercises`(`id`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `challenges` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`challenge_date` DATE NOT NULL,
	`mileage_id` INT UNSIGNED NULL,
	`achieved_attendance` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class1` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class2` TINYINT(1) NOT NULL DEFAULT 0,
	`achieved_class3` TINYINT(1) NOT NULL DEFAULT 0,
	`received_attendance` TINYINT(1) NOT NULL DEFAULT 0,
	`received_class1` TINYINT(1) NOT NULL DEFAULT 0,
	`received_class2` TINYINT(1) NOT NULL DEFAULT 0,
	`received_class3` TINYINT(1) NOT NULL DEFAULT 0,

    CONSTRAINT `pk_challenges` PRIMARY KEY (`id`),
    CONSTRAINT `uk_challenges_user_date` UNIQUE (`user_id`, `challenge_date`),
    CONSTRAINT `fk_challenges_user` FOREIGN KEY (`user_id`)
        REFERENCES `users`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_challenges_mileage` FOREIGN KEY (`mileage_id`)
        REFERENCES `mileage_ledger`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


CREATE TABLE IF NOT EXISTS `inquiries` (
  `id`           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '건의사항번호',
  `user_id`      INT UNSIGNED NOT NULL                 COMMENT '작성자번호',
  `category`     ENUM('QNA','REPORT','FEEDBACK') NOT NULL COMMENT '건의사항분류',
  `title`        VARCHAR(100) NOT NULL                 COMMENT '건의사항제목',
  `content`      TEXT NOT NULL                         COMMENT '건의사항본문',
  `created_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '건의사항생성일자',
  `updated_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '건의사항수정일자',
  CONSTRAINT `pk_inquiries` PRIMARY KEY (`id`),
  CONSTRAINT `fk_inquiries_user`
    FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='건의사항';

CREATE TABLE IF NOT EXISTS `inquiry_replies` (
  `id`              INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '답변번호',
  `inquiry_id`      INT UNSIGNED NOT NULL                 COMMENT '건의사항번호',
  `admin_id`        INT UNSIGNED NOT NULL                 COMMENT '답변자번호(관리자/스태프)',
  `replied_content` TEXT NOT NULL                         COMMENT '건의사항본문',
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '건의사항생성일자',
  `updated_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '건의사항수정일자',
  CONSTRAINT `pk_inquiry_replies` PRIMARY KEY (`id`),
  CONSTRAINT `fk_replies_inquiry`
    FOREIGN KEY (`inquiry_id`) REFERENCES `inquiries` (`id`)
    ON UPDATE CASCADE ON DELETE CASCADE,
  -- 관리자도 users 테이블을 쓰는 구조라면 다음 FK를 사용하세요.
  CONSTRAINT `fk_replies_admin_user`
    FOREIGN KEY (`admin_id`) REFERENCES `users` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='건의사항답변';

  CREATE TABLE IF NOT EXISTS `edit_logs` (
  `id`            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '수정기록번호',
  `editor_type`   ENUM('USER','ADMIN','SYSTEM') NOT NULL COMMENT '수정기록수정자유형',
  `editor_id`     INT UNSIGNED NOT NULL COMMENT '수정기록수정자번호',
  `action`        ENUM('INSERT','UPDATE') NOT NULL COMMENT '수정기록분류',
  `edited_table`  VARCHAR(64) NOT NULL COMMENT '수정테이블',
  `edited_id`     INT UNSIGNED NOT NULL COMMENT '수정테이블번호',
  `edited_column` VARCHAR(128) DEFAULT NULL COMMENT '수정컬럼',
  `after_value`   VARCHAR(255) DEFAULT NULL COMMENT '수정값',
  `edited_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '수정일자',
  `description`   TEXT DEFAULT NULL COMMENT '수정설명',
  CONSTRAINT `pk_edit_logs` PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='수정기록';

  CREATE TABLE IF NOT EXISTS `delete_logs` (
  `id`           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '삭제기록번호',
  `admin_id`     INT UNSIGNED NOT NULL COMMENT '관리자번호',
  `deleted_table` VARCHAR(64) NOT NULL COMMENT '삭제테이블',
  `deleted_id`   INT UNSIGNED NOT NULL COMMENT '삭제테이블번호',
  `deleted_at`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '삭제일자',
  `reason`       TEXT DEFAULT NULL COMMENT '삭제사유',
  CONSTRAINT `pk_delete_logs` PRIMARY KEY (`id`),
  CONSTRAINT `fk_delete_logs_admin`
    FOREIGN KEY (`admin_id`) REFERENCES `users` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='삭제기록';