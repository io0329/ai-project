-- =========================================================
-- 수정된 challenges 테이블 (외래키 오류 수정)
-- =========================================================

CREATE TABLE `challenges` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`challenge_date` DATE NOT NULL,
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

