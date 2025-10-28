ALTER TABLE `users`
  ADD COLUMN `email` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '이메일' 
  AFTER `password_algo`,
  ADD COLUMN `is_verified` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '0=미인증, 1=인증완료' 
  AFTER `email`;


CREATE TABLE `auth_codes` (
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` INT UNSIGNED NOT NULL COMMENT '인증코드 대상 사용자',
    `code_hash` VARCHAR(255) NOT NULL COMMENT '인증코드 해시',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일자',
    `expired_at` DATETIME NOT NULL COMMENT '만료일자',
    `verified_at` DATETIME NULL COMMENT '인증완료일자',
    CONSTRAINT `pk_auth_codes` PRIMARY KEY (`id`),
    CONSTRAINT `fk_auth_codes_user`
        FOREIGN KEY (`user_id`) REFERENCES `users`(`id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_general_ci
  COMMENT='이메일/비밀번호 인증 코드 관리';
