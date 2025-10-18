CREATE TABLE `users` (
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`login_id` VARCHAR(64) NOT NULL,
	`password_hash` VARCHAR(255) NOT NULL,
	`password_algo` VARCHAR(16) NOT NULL,
	`is_verified` TINYINT NOT NULL DEFAULT 0,
	`nickname` VARCHAR(64) NOT NULL,
	`birth_date` DATE NULL,
	`sex` TINYINT(1) NULL,
	`balance_mileage` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT 'default 0',
	`role` TINYINT(1) NOT NULL,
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

CREATE TABLE `auth_codes`(
	`id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
	`user_id` INT UNSIGNED NOT NULL,
	`code_hash` VARCHAR(255) NOT NULL,
	`created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`expired_at` DATETIME NOT NULL,
	`verified_at` DATETIME NULL,
	CONSTRAINT `pk_auth_codes` PRIMARY KEY (`id`),  
	CONSTRAINT `fk_auth_codes_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`)
    ON UPDATE CASCADE ON DELETE CASCADE
 )ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
