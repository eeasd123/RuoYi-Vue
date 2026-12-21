-- 课程随堂测验系统 —— 菜单/权限/字典/账号/演示数据补丁
-- 适用前提：已执行若依自带初始化脚本，且已执行 course_quiz.sql 创建 ry_* 业务表
-- 本脚本可重复执行（INSERT IGNORE / 条件 UPDATE，不会覆盖已有业务数据）

SET NAMES utf8mb4;

-- ============================================================
-- 1. 补齐数据库已有菜单下缺失的按钮权限
-- ============================================================
INSERT IGNORE INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_by, create_time, update_by, update_time, remark
) VALUES
  (2006, '课程导出', 2001, 5, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:course:export', '', 'admin', sysdate(), '', NULL, '课程导出按钮'),
  (2015, '随机抽题组卷', 2010, 5, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:quiz:generate', '', 'admin', sysdate(), '', NULL, '随机抽题组卷按钮'),
  (2016, '测验导出', 2010, 6, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:quiz:export', '', 'admin', sysdate(), '', NULL, '测验导出按钮'),
  (2021, '题目查询', 2020, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:question:query', '', 'admin', sysdate(), '', NULL, '题目查询按钮'),
  (2022, '题目新增', 2020, 2, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:question:add', '', 'admin', sysdate(), '', NULL, '题目新增按钮'),
  (2023, '题目修改', 2020, 3, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:question:edit', '', 'admin', sysdate(), '', NULL, '题目修改按钮'),
  (2024, '题目删除', 2020, 4, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:question:remove', '', 'admin', sysdate(), '', NULL, '题目删除按钮'),
  (2025, '题目导出', 2020, 5, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:question:export', '', 'admin', sysdate(), '', NULL, '题目导出按钮'),
  (2031, '开始答题', 2030, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:record:answer', '', 'admin', sysdate(), '', NULL, '开始答题按钮'),
  (2032, '答题记录导出', 2030, 2, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:record:export', '', 'admin', sysdate(), '', NULL, '答题记录导出按钮'),
  (2033, '答题记录删除', 2030, 3, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:record:remove', '', 'admin', sysdate(), '', NULL, '答题记录删除按钮');

-- ============================================================
-- 2. 新增两项扩展功能菜单：在线答题、成绩统计
-- ============================================================
INSERT IGNORE INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query, route_name,
  is_frame, is_cache, menu_type, visible, status, perms, icon,
  create_by, create_time, update_by, update_time, remark
) VALUES
  (2040, '在线答题', 2000, 4, 'exam', 'system/exam/index', NULL, '', 1, 0, 'C', '0', '0', 'system:record:answer', 'education', 'admin', sysdate(), '', NULL, '在线答题菜单'),
  (2041, '可参加测验列表', 2040, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'system:quiz:list', '', 'admin', sysdate(), '', NULL, '学生端加载可参加测验所需的隐藏权限'),
  (2050, '成绩统计', 2000, 5, 'statistics', 'system/statistics/index', NULL, '', 1, 0, 'C', '0', '0', 'system:statistics:list', 'education', 'admin', sysdate(), '', NULL, '成绩统计菜单');

-- ============================================================
-- 3. 角色：教师（管理端）、学生（答题端）
--    角色 1 超级管理员保留给系统运维，演示与截图一律用教师/学生账号
-- ============================================================
INSERT IGNORE INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
VALUES
  (3, '教师', 'teacher', 3, '1', 1, 1, '0', '0', 'admin', sysdate(), '教师角色：课程/测验/题目/记录/统计全部权限'),
  (4, '学生', 'student', 4, '5', 1, 1, '0', '0', 'admin', sysdate(), '学生角色：仅在线答题与查看自己的成绩');

-- ============================================================
-- 4. 演示账号（统一初始密码 admin123，登录后可在“个人中心”修改）
--    teacher  —— 教师，1 个用户
--    student1 —— 学生，第 1 个用户
--    student2 —— 学生，第 2 个用户（同一角色不同用户，数据互不可见）
--    注意：演示/截图不要使用 admin 账号
-- ============================================================
INSERT IGNORE INTO sys_user (
  user_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar,
  password, status, del_flag, login_ip, create_by, create_time, remark
) VALUES
  (3, 105, 'teacher',  '王老师', '00', 'teacher@example.com', '13800000003', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', 'admin', sysdate(), '演示教师账号'),
  (4, 105, 'student1', '学生甲', '00', 'student1@example.com', '13800000004', '0', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', 'admin', sysdate(), '演示学生账号1'),
  (5, 105, 'student2', '学生乙', '00', 'student2@example.com', '13800000005', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', 'admin', sysdate(), '演示学生账号2');

INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES
  (3, 3),  -- teacher  -> 教师
  (4, 4),  -- student1 -> 学生
  (5, 4);  -- student2 -> 学生

-- 重置演示账号密码为 admin123（重复执行时保证可登录），并启用
UPDATE sys_user SET password = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', status = '0', del_flag = '0'
WHERE user_name IN ('teacher', 'student1', 'student2');

-- ============================================================
-- 5. 菜单授权
--    教师：课程/测验/题目管理 + 答题记录(含查看答卷) + 成绩统计，不含在线答题
--    学生：随堂测验管理目录 + 课程浏览(只读) + 在线答题 + 我的答题记录
--          不含课程/测验/题目的增删改、导出与成绩统计
-- ============================================================
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu
WHERE menu_id IN (2000,2001,2002,2003,2004,2005,2006,2010,2011,2012,2013,2014,2015,2016,
                  2020,2021,2022,2023,2024,2025,2030,2031,2032,2033,2040,2050);

-- 教师：去掉 2031(开始答题)、2040(在线答题)，教师不参与答题；保留 2030 答题记录用于查看/导出学生答卷
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 3, menu_id FROM sys_menu
WHERE menu_id IN (2000,2001,2002,2003,2004,2005,2006,2010,2011,2012,2013,2014,2015,2016,
                  2020,2021,2022,2023,2024,2025,2030,2032,2033,2050);

-- 清理教师历史误授权的在线答题菜单（可重复执行）
DELETE FROM sys_role_menu
WHERE role_id = 3 AND menu_id IN (2031, 2040);

-- 学生：新增课程菜单 2001（system:course:list）与 2002（system:course:query），
-- 仅可浏览课程列表/详情；无 add/edit/remove/export 权限，前端按钮隐藏、后端接口拦截
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 4, menu_id FROM sys_menu
WHERE menu_id IN (2000, 2001, 2002, 2030, 2031, 2040, 2041);

-- 学生角色不应看到管理/统计菜单，清理历史误授权（可重复执行）
-- 注意：2001/2002 现为学生只读课程权限，已从清理列表中移除
DELETE FROM sys_role_menu
WHERE role_id = 4
  AND menu_id IN (2003,2004,2005,2006,2010,2011,2012,2013,2014,2015,2016,
                  2020,2021,2022,2023,2024,2025,2032,2033,2050);

-- ============================================================
-- 6. 业务字典
-- ============================================================
INSERT IGNORE INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, update_by, update_time, remark) VALUES
  (11, '测验状态', 'quiz_status', '0', 'admin', sysdate(), '', NULL, '测验状态字典'),
  (12, '题目类型', 'quiz_question_type', '0', 'admin', sysdate(), '', NULL, '题目类型字典'),
  (13, '答题记录状态', 'quiz_record_status', '0', 'admin', sysdate(), '', NULL, '答题记录状态字典');

INSERT IGNORE INTO sys_dict_data (
  dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
  is_default, status, create_by, create_time, update_by, update_time, remark
) VALUES
  (30, 1, '未开始', '0', 'quiz_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, '测验未开始'),
  (31, 2, '进行中', '1', 'quiz_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '测验进行中'),
  (32, 3, '已结束', '2', 'quiz_status', '', 'danger', 'N', '0', 'admin', sysdate(), '', NULL, '测验已结束'),
  (33, 1, '单选题', '1', 'quiz_question_type', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '单选题'),
  (34, 2, '多选题', '2', 'quiz_question_type', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '多选题'),
  (35, 3, '判断题', '3', 'quiz_question_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', NULL, '判断题'),
  (36, 1, '未提交', '0', 'quiz_record_status', '', 'info', 'Y', '0', 'admin', sysdate(), '', NULL, '未提交'),
  (37, 2, '已提交', '1', 'quiz_record_status', '', 'success', 'N', '0', 'admin', sysdate(), '', NULL, '已提交');

-- ============================================================
-- 7. 演示数据：一门课程 + 一场测验 + 5 道题及选项（总分 30）
-- ============================================================
INSERT IGNORE INTO ry_course (course_id, course_name, teacher_id, course_desc, status, create_by, create_time, update_by, update_time, remark)
VALUES (100, 'Web开发技术', 3, '基于若依框架的课程随堂测验演示课程', '0', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_quiz (quiz_id, course_id, quiz_title, quiz_time, start_time, end_time, status, create_by, create_time, update_by, update_time, remark)
VALUES (100, 100, 'Web开发技术随堂测验', 10, sysdate(), date_add(sysdate(), INTERVAL 1 DAY), '1', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_question (question_id, quiz_id, question_content, question_type, score, sort, status, create_by, create_time, update_by, update_time, remark) VALUES
  (100, 100, '若依框架的前端默认使用哪个 UI 组件库？', '1', 5, 1, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (101, 100, 'Spring Boot 项目常用的配置文件后缀是？', '1', 5, 2, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (102, 100, '以下哪些属于若依框架中的 Maven 模块？', '2', 10, 3, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (103, 100, 'Redis 是一种关系型数据库。', '3', 5, 4, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (104, 100, 'MyBatis 中用于编写 SQL 映射的文件后缀是？', '1', 5, 5, '0', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_question_option (option_id, question_id, option_label, option_content, is_answer, sort) VALUES
  (100, 100, 'A', 'Element Plus', '1', 1),
  (101, 100, 'B', 'Ant Design', '0', 2),
  (102, 100, 'C', 'Bootstrap', '0', 3),
  (103, 100, 'D', 'Vuetify', '0', 4),
  (104, 101, 'A', '.yml', '1', 1),
  (105, 101, 'B', '.xml', '0', 2),
  (106, 101, 'C', '.ini', '0', 3),
  (107, 101, 'D', '.json', '0', 4),
  (108, 102, 'A', 'ruoyi-common', '1', 1),
  (109, 102, 'B', 'ruoyi-system', '1', 2),
  (110, 102, 'C', 'ruoyi-framework', '1', 3),
  (111, 102, 'D', 'ruoyi-manage', '1', 4),
  (112, 103, 'A', '正确', '0', 1),
  (113, 103, 'B', '错误', '1', 2),
  (114, 104, 'A', '.xml', '1', 1),
  (115, 104, 'B', '.java', '0', 2),
  (116, 104, 'C', '.sql', '0', 3),
  (117, 104, 'D', '.vue', '0', 4);

-- ============================================================
-- 8. 演示答题记录：学生甲、学生乙各一条，分数不同，用于证明
--    “同一角色不同用户所查看的数据不同”（学生端仅能看到自己的记录）
--    先清理旧的管理员演示记录，再插入学生记录（可重复执行）
-- ============================================================
DELETE FROM ry_quiz_record WHERE user_id IN (1, 2);
INSERT IGNORE INTO ry_quiz_record (record_id, quiz_id, user_id, score, submit_time, status, create_time) VALUES
  (100, 100, 4, 26, sysdate(), '1', sysdate()),
  (101, 100, 5, 18, sysdate(), '1', sysdate());

-- ============================================================
-- 9. 扩充演示数据：再增加三门不同课程，每门配一场进行中的测验
--    用于学生端“课程浏览”和“在线答题”看到不同课程的多套测验
--    ID 段：课程 110-112 / 测验 110-112 / 题目 110-124 / 选项 200-260
-- ============================================================
INSERT IGNORE INTO ry_course (course_id, course_name, teacher_id, course_desc, status, create_by, create_time, update_by, update_time, remark) VALUES
  (110, 'Java程序设计', 3, 'Java 语法基础与面向对象编程', '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (111, '数据库原理',   3, '关系数据库、SQL 与事务基础',   '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (112, '计算机网络',   3, 'TCP/IP 模型与常见网络协议',     '0', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_quiz (quiz_id, course_id, quiz_title, quiz_time, start_time, end_time, status, create_by, create_time, update_by, update_time, remark) VALUES
  (110, 110, 'Java 基础随堂测验',   15, sysdate(), date_add(sysdate(), INTERVAL 7 DAY), '1', 'teacher', sysdate(), '', NULL, '演示数据'),
  (111, 111, 'SQL 语言随堂测验',    10, sysdate(), date_add(sysdate(), INTERVAL 7 DAY), '1', 'teacher', sysdate(), '', NULL, '演示数据'),
  (112, 112, '网络协议随堂测验',    10, sysdate(), date_add(sysdate(), INTERVAL 7 DAY), '1', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_question (question_id, quiz_id, question_content, question_type, score, sort, status, create_by, create_time, update_by, update_time, remark) VALUES
  (110, 110, 'Java 中声明常量的关键字是？', '1', 5, 1, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (111, 110, '以下哪些属于 Java 基本数据类型？', '2', 10, 2, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (112, 110, 'Java 支持多继承（类同时继承多个父类）。', '3', 5, 3, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (113, 111, 'SQL 中用于查询数据的关键字是？', '1', 5, 1, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (114, 111, '以下哪些是关系型数据库？', '2', 10, 2, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (115, 111, '事务的 ACID 特性中 C 代表一致性。', '3', 5, 3, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (116, 112, 'HTTP 协议默认端口号是？', '1', 5, 1, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (117, 112, '以下哪些属于 TCP/IP 应用层协议？', '2', 10, 2, '0', 'teacher', sysdate(), '', NULL, '演示数据'),
  (118, 112, 'TCP 是面向连接的可靠传输协议。', '3', 5, 3, '0', 'teacher', sysdate(), '', NULL, '演示数据');

INSERT IGNORE INTO ry_question_option (option_id, question_id, option_label, option_content, is_answer, sort) VALUES
  (200, 110, 'A', 'final',   '1', 1), (201, 110, 'B', 'const',  '0', 2), (202, 110, 'C', 'static', '0', 3), (203, 110, 'D', 'public', '0', 4),
  (204, 111, 'A', 'int',     '1', 1), (205, 111, 'B', 'String', '0', 2), (206, 111, 'C', 'boolean','1', 3), (207, 111, 'D', 'List',   '0', 4),
  (208, 112, 'A', '正确',    '0', 1), (209, 112, 'B', '错误',   '1', 2),
  (210, 113, 'A', 'SELECT',  '1', 1), (211, 113, 'B', 'FIND',   '0', 2), (212, 113, 'C', 'QUERY',  '0', 3), (213, 113, 'D', 'GET',    '0', 4),
  (214, 114, 'A', 'MySQL',   '1', 1), (215, 114, 'B', 'Redis',  '0', 2), (216, 114, 'C', 'Oracle', '1', 3), (217, 114, 'D', 'MongoDB','0', 4),
  (218, 115, 'A', '正确',    '1', 1), (219, 115, 'B', '错误',   '0', 2),
  (220, 116, 'A', '80',      '1', 1), (221, 116, 'B', '21',     '0', 2), (222, 116, 'C', '3306',  '0', 3), (223, 116, 'D', '443',    '0', 4),
  (224, 117, 'A', 'HTTP',    '1', 1), (225, 117, 'B', 'FTP',    '1', 2), (226, 117, 'C', 'DNS',   '1', 3), (227, 117, 'D', 'TCP',    '0', 4),
  (228, 118, 'A', '正确',    '1', 1), (229, 118, 'B', '错误',   '0', 2);

-- 如需清理历史调试课程（均无测验引用），可取消下面语句的注释后执行：
-- DELETE FROM ry_course WHERE course_id IN (2,3,4,5,6,8,9,10,11);
