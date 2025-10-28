ALTER TABLE `exercise_sets`
  MODIFY COLUMN `total_duration_sec` SMALLINT UNSIGNED NOT NULL COMMENT '운동 시간(초 단위, 최대 3시간)',
  MODIFY COLUMN `total_count` TINYINT UNSIGNED NOT NULL COMMENT '운동 횟수(최대 100회)',
  ADD CONSTRAINT `chk_exercise_sets_duration` CHECK (`total_duration_sec` <= 10800),
  ADD CONSTRAINT `chk_exercise_sets_count` CHECK (`total_count` <= 100);
