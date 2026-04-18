CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    account_no VARCHAR(20) NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_profile (
    user_id BIGINT PRIMARY KEY,
    subject VARCHAR(100),
    phone VARCHAR(30),
    address VARCHAR(255),
    gender VARCHAR(20),
    birthday DATE,
    avatar_url VARCHAR(255),
    CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS labs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    owner_teacher_id BIGINT,
    subject VARCHAR(100),
    location VARCHAR(100),
    capacity INT,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    description VARCHAR(255),
    CONSTRAINT fk_lab_owner_teacher FOREIGN KEY (owner_teacher_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS equipments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(100) NOT NULL UNIQUE,
    owner_teacher_id BIGINT,
    subject VARCHAR(100),
    lab_id BIGINT,
    type VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    is_set TINYINT NOT NULL DEFAULT 0,
    set_name VARCHAR(100),
    description VARCHAR(255),
    image_url VARCHAR(255),
    CONSTRAINT fk_equipment_lab FOREIGN KEY (lab_id) REFERENCES labs(id),
    CONSTRAINT fk_equipment_owner_teacher FOREIGN KEY (owner_teacher_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS equipment_sets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    owner_teacher_id BIGINT,
    subject VARCHAR(100),
    lab_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    description VARCHAR(255),
    CONSTRAINT fk_equipment_set_lab FOREIGN KEY (lab_id) REFERENCES labs(id),
    CONSTRAINT fk_equipment_set_owner_teacher FOREIGN KEY (owner_teacher_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS equipment_set_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    set_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    CONSTRAINT fk_set_item_set FOREIGN KEY (set_id) REFERENCES equipment_sets(id) ON DELETE CASCADE,
    CONSTRAINT fk_set_item_equipment FOREIGN KEY (equipment_id) REFERENCES equipments(id),
    INDEX idx_set_item (set_id, equipment_id)
);

CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    reservation_type VARCHAR(30) NOT NULL,
    lab_id BIGINT,
    equipment_set_id BIGINT,
    reservation_date DATE NOT NULL,
    start_slot INT NOT NULL,
    end_slot INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    reason VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_user FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_reservation_lab FOREIGN KEY (lab_id) REFERENCES labs(id),
    CONSTRAINT fk_reservation_set FOREIGN KEY (equipment_set_id) REFERENCES equipment_sets(id),
    INDEX idx_reservation_time (reservation_date, start_slot, end_slot, status),
    INDEX idx_reservation_student (student_id, status)
);

CREATE TABLE IF NOT EXISTS reservation_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    CONSTRAINT fk_res_item_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_item_equipment FOREIGN KEY (equipment_id) REFERENCES equipments(id),
    INDEX idx_res_item_equipment (equipment_id, reservation_id)
);

CREATE TABLE IF NOT EXISTS approval_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    level INT NOT NULL,
    approver_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    comment VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_approval_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_approval_approver FOREIGN KEY (approver_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS checkin_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    token VARCHAR(100) NOT NULL UNIQUE,
    expire_at DATETIME NOT NULL,
    used TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_checkin_token_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_checkin_token_user FOREIGN KEY (student_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS checkin_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    checkin_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    checkin_method VARCHAR(30) NOT NULL DEFAULT 'QR',
    remark VARCHAR(255),
    CONSTRAINT fk_checkin_record_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_checkin_record_user FOREIGN KEY (student_id) REFERENCES users(id),
    INDEX idx_checkin_time (checkin_time)
);

CREATE TABLE IF NOT EXISTS repair_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    description VARCHAR(500) NOT NULL,
    image_url VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    processor_id BIGINT,
    process_note VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_repair_reporter FOREIGN KEY (reporter_id) REFERENCES users(id),
    CONSTRAINT fk_repair_equipment FOREIGN KEY (equipment_id) REFERENCES equipments(id),
    CONSTRAINT fk_repair_processor FOREIGN KEY (processor_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS maintenance_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_id BIGINT NOT NULL,
    maintainer_id BIGINT NOT NULL,
    maintenance_date DATE NOT NULL,
    next_maintenance_date DATE,
    content VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_maintenance_equipment FOREIGN KEY (equipment_id) REFERENCES equipments(id),
    CONSTRAINT fk_maintenance_maintainer FOREIGN KEY (maintainer_id) REFERENCES users(id),
    INDEX idx_maintenance_date (maintenance_date, status)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(500) NOT NULL,
    read_flag TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notification_user (user_id, read_flag, created_at)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(600) NOT NULL,
    expire_at DATETIME NOT NULL,
    revoked TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_refresh_token_user (user_id, revoked)
);

CREATE TABLE IF NOT EXISTS dashboard_daily_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_date DATE NOT NULL UNIQUE,
    reservation_count INT NOT NULL DEFAULT 0,
    equipment_usage_rate DECIMAL(6,2) NOT NULL DEFAULT 0,
    exception_count INT NOT NULL DEFAULT 0,
    approval_avg_hours DECIMAL(6,2) NOT NULL DEFAULT 0
);

SET @db_name = DATABASE();

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'users' AND COLUMN_NAME = 'account_no'
    ),
    'SELECT 1',
    'ALTER TABLE users ADD COLUMN account_no VARCHAR(20)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'users' AND INDEX_NAME = 'uk_users_account_no'
    ),
    'SELECT 1',
    'ALTER TABLE users ADD UNIQUE INDEX uk_users_account_no (account_no)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'user_profile' AND COLUMN_NAME = 'subject'
    ),
    'SELECT 1',
    'ALTER TABLE user_profile ADD COLUMN subject VARCHAR(100)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'labs' AND COLUMN_NAME = 'owner_teacher_id'
    ),
    'SELECT 1',
    'ALTER TABLE labs ADD COLUMN owner_teacher_id BIGINT'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'labs' AND COLUMN_NAME = 'subject'
    ),
    'SELECT 1',
    'ALTER TABLE labs ADD COLUMN subject VARCHAR(100)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'equipments' AND COLUMN_NAME = 'owner_teacher_id'
    ),
    'SELECT 1',
    'ALTER TABLE equipments ADD COLUMN owner_teacher_id BIGINT'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'equipments' AND COLUMN_NAME = 'subject'
    ),
    'SELECT 1',
    'ALTER TABLE equipments ADD COLUMN subject VARCHAR(100)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'equipments' AND COLUMN_NAME = 'image_url'
    ),
    'SELECT 1',
    'ALTER TABLE equipments ADD COLUMN image_url VARCHAR(255)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'equipment_sets' AND COLUMN_NAME = 'owner_teacher_id'
    ),
    'SELECT 1',
    'ALTER TABLE equipment_sets ADD COLUMN owner_teacher_id BIGINT'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'equipment_sets' AND COLUMN_NAME = 'subject'
    ),
    'SELECT 1',
    'ALTER TABLE equipment_sets ADD COLUMN subject VARCHAR(100)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'reservations' AND COLUMN_NAME = 'equipment_set_id'
    ),
    'SELECT 1',
    'ALTER TABLE reservations ADD COLUMN equipment_set_id BIGINT'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
