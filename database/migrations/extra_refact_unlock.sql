DROP TRIGGER IF EXISTS trg_users_ai_populate_user_exercises;
DROP TRIGGER IF EXISTS trg_exercises_ai_populate_user_exercises;

ALTER TABLE user_exercises
DROP COLUMN unlocked_at;

DELIMITER $$
CREATE TRIGGER trg_users_ai_populate_user_exercises
AFTER INSERT ON users
FOR EACH ROW
BEGIN
    INSERT IGNORE INTO user_exercises (user_id, exercise_id)
    SELECT NEW.id, e.id
    FROM exercises e
    WHERE e.price_mileage IS NULL;
END$$
DELIMITER ;

DELIMITER $$
CREATE TRIGGER trg_exercises_ai_populate_user_exercises
AFTER INSERT ON exercises
FOR EACH ROW
BEGIN
    IF NEW.price_mileage IS NULL THEN
        INSERT IGNORE INTO user_exercises (user_id, exercise_id)
        SELECT u.id, NEW.id
        FROM users u;
    END IF;
END$$
DELIMITER ;

