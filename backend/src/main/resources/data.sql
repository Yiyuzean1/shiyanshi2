

INSERT INTO users (id, account_no, username, password, role, enabled) VALUES
(1, '2205010301', '张同学', '123456a', 'STUDENT', 1),
(2, '1203010001', '李老师', '123456a', 'TEACHER', 1),
(3, '1000000001', '王管理员', '123456a', 'ADMIN', 1);

INSERT INTO user_profile (user_id, subject, phone, address, gender, birthday, avatar_url) VALUES
(1, '计算机科学', '13800000001', '学生公寓A1', '男', '2003-06-01', 'https://api.dicebear.com/9.x/lorelei/svg?seed=student-2205010301'),
(2, '电子信息', '13800000002', '教师公寓B2', '女', '1988-09-01', 'https://api.dicebear.com/9.x/lorelei/svg?seed=teacher-1203010001'),
(3, '教务管理', '13800000003', '行政楼C3', '男', '1985-01-12', 'https://api.dicebear.com/9.x/lorelei/svg?seed=admin-1000000001');

INSERT INTO labs (id, name, owner_teacher_id, subject, location, capacity, status, description) VALUES
(1, '电子实验室A', 2, '电子信息', '理工楼301', 40, 'AVAILABLE', '电子电路基础实验室'),
(2, '嵌入式实验室B', 2, '电子信息', '理工楼302', 35, 'AVAILABLE', '单片机与嵌入式开发实验室'),
(3, 'AI计算实验室C', NULL, '计算机科学', '信息楼501', 60, 'AVAILABLE', 'AI训练与推理实验室');

INSERT INTO equipments (id, name, code, owner_teacher_id, subject, lab_id, type, status, is_set, set_name, description) VALUES
(1, '示波器', 'EQ-OSC-001', 2, '电子信息', 1, 'SINGLE', 'AVAILABLE', 0, NULL, '高精度数字示波器'),
(2, '信号发生器', 'EQ-SIG-001', 2, '电子信息', 1, 'SINGLE', 'AVAILABLE', 0, NULL, '函数信号发生器'),
(3, '嵌入式开发套件A-主设备', 'EQ-EMB-SET-01A', 2, '电子信息', 2, 'SET', 'AVAILABLE', 1, '嵌入式开发套件A', '含主控板与传感器'),
(4, '嵌入式开发套件A-子设备', 'EQ-EMB-SET-01B', 2, '电子信息', 2, 'SET', 'AVAILABLE', 1, '嵌入式开发套件A', '套件子设备'),
(5, 'GPU工作站', 'EQ-AI-001', NULL, '计算机科学', 3, 'SINGLE', 'AVAILABLE', 0, NULL, '高性能训练工作站');

INSERT INTO equipment_sets (id, name, owner_teacher_id, subject, lab_id, status, description) VALUES
(1, '嵌入式开发套件A', 2, '电子信息', 2, 'AVAILABLE', '主控板+传感器整套');

INSERT INTO equipment_set_items (set_id, equipment_id) VALUES
(1, 3),
(1, 4);

INSERT INTO reservations (id, student_id, reservation_type, lab_id, equipment_set_id, reservation_date, start_slot, end_slot, status, reason) VALUES
(1, 1, 'EQUIPMENT', NULL, NULL, CURDATE(), 3, 4, 'PENDING_L1', '课程实验'),
(2, 2, 'LAB', 1, NULL, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 5, 7, 'APPROVED', '电子课程上机'),
(3, 1, 'EQUIPMENT_SET', NULL, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 7, 8, 'APPROVED', '嵌入式项目开发');

INSERT INTO reservation_items (reservation_id, equipment_id) VALUES
(1, 1),
(3, 3),
(3, 4);

INSERT INTO approval_records (reservation_id, level, approver_id, action, comment) VALUES
(3, 1, 2, 'APPROVED', '符合实验要求'),
(3, 2, 3, 'APPROVED', '同意使用');

INSERT INTO repair_orders (id, reporter_id, equipment_id, description, image_url, status, processor_id, process_note) VALUES
(1, 1, 1, '示波器显示异常闪烁', NULL, 'REPORTED', NULL, NULL),
(2, 1, 5, 'GPU风扇噪音较大', NULL, 'PROCESSING', 2, '已安排检修');

INSERT INTO maintenance_records (id, equipment_id, maintainer_id, maintenance_date, next_maintenance_date, content, status) VALUES
(1, 1, 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_ADD(CURDATE(), INTERVAL 27 DAY), '示波器常规校准', 'DONE'),
(2, 5, 3, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'GPU散热系统清洁', 'PENDING');

INSERT INTO notifications (user_id, type, title, content, read_flag) VALUES
(1, 'RESERVATION_STATUS_CHANGE', '预约状态更新', '你的设备预约#1 正在等待初审', 0),
(2, 'RESERVATION_STATUS_CHANGE', '有新的预约待初审', '预约#1 等待你的审核', 0),
(3, 'RESERVATION_STATUS_CHANGE', '有新的预约待终审', '预约#3 等待你的审核', 0);

INSERT INTO dashboard_daily_stats (stat_date, reservation_count, equipment_usage_rate, exception_count, approval_avg_hours) VALUES
(DATE_SUB(CURDATE(), INTERVAL 6 DAY), 8, 46.5, 2, 3.8),
(DATE_SUB(CURDATE(), INTERVAL 5 DAY), 10, 55.0, 1, 3.1),
(DATE_SUB(CURDATE(), INTERVAL 4 DAY), 7, 40.0, 3, 4.2),
(DATE_SUB(CURDATE(), INTERVAL 3 DAY), 12, 62.0, 2, 2.7),
(DATE_SUB(CURDATE(), INTERVAL 2 DAY), 11, 58.0, 1, 2.9),
(DATE_SUB(CURDATE(), INTERVAL 1 DAY), 13, 66.0, 2, 2.5),
(CURDATE(), 9, 50.0, 1, 3.0);
