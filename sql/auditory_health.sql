-- 听觉健康监测系统数据库脚本
-- 患者基础信息表
CREATE TABLE IF NOT EXISTS `ahm_patient` (
  `patient_id`       bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '患者ID',
  `hospital`         varchar(100) DEFAULT NULL COMMENT '就诊医院',
  `patient_no`       varchar(50)  DEFAULT NULL COMMENT '就诊ID',
  `patient_name`     varchar(50)  NOT NULL COMMENT '姓名',
  `gender`           char(1)      NOT NULL COMMENT '性别（0男 1女）',
  `birth_date`       date         DEFAULT NULL COMMENT '出生年月',
  `height`           decimal(5,1) DEFAULT NULL COMMENT '身高(cm)',
  `weight`           decimal(5,1) DEFAULT NULL COMMENT '体重(kg)',
  `ethnicity`        varchar(30)  DEFAULT NULL COMMENT '民族',
  `occupation`       varchar(50)  DEFAULT NULL COMMENT '职业',
  `military_branch`  varchar(50)  DEFAULT NULL COMMENT '兵种',
  `work_years`       int(3)       DEFAULT NULL COMMENT '从事工作年限',
  `education_level`  varchar(20)  DEFAULT NULL COMMENT '教育程度（1小学以下 2初中 3高中 4大学 5研究生以上）',
  `phone`            varchar(20)  DEFAULT NULL COMMENT '联系电话',
  `remark`           varchar(500) DEFAULT NULL COMMENT '备注',
  `del_flag`         char(1)      DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by`        varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`      datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`        varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`      datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`patient_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='患者基础信息表';

-- 调查问卷表
CREATE TABLE IF NOT EXISTS `ahm_questionnaire` (
  `q_id`                         bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
  `patient_id`                   bigint(20)   NOT NULL COMMENT '患者ID',
  `survey_date`                  date         DEFAULT NULL COMMENT '调查日期',
  -- 既往调研
  `family_hearing_loss`          char(1)      DEFAULT NULL COMMENT '家中是否有人听力下降（0否 1是）',
  `chronic_diseases`             varchar(200) DEFAULT NULL COMMENT '慢性病（逗号分隔：高血压,糖尿病,高血脂,心脏病）',
  `trauma_history`               char(1)      DEFAULT NULL COMMENT '头部/耳部外伤或振动史（0否 1是）',
  `ear_history`                  char(1)      DEFAULT NULL COMMENT '耳部症状或疾病史（0否 1是）',
  `ear_history_detail`           varchar(200) DEFAULT NULL COMMENT '耳部疾病详情',
  `ototoxic_drugs`               varchar(500) DEFAULT NULL COMMENT '耳毒性药物使用史（逗号分隔）',
  `chemical_exposure`            varchar(500) DEFAULT NULL COMMENT '化学物质接触史（逗号分隔）',
  `long_term_medication`         char(1)      DEFAULT NULL COMMENT '长期用药史（0否 1是）',
  `medication_detail`            varchar(500) DEFAULT NULL COMMENT '用药详情（药名+疾病）',
  `smoking`                      varchar(20)  DEFAULT NULL COMMENT '吸烟情况（0不吸 1每天 2偶尔 3曾经）',
  `smoking_amount`               int(3)       DEFAULT NULL COMMENT '每天吸烟量（支）',
  `alcohol`                      char(1)      DEFAULT NULL COMMENT '是否每天饮酒（0否 1是）',
  -- 噪声接触调研 Q1-Q6 频率: 0从不 1每隔2-3个月 2每个月 3每周 4每天
  `noise_q1_firearm`             varchar(5)   DEFAULT NULL COMMENT 'Q1轻武器射击频率',
  `noise_q2_occupational`        varchar(5)   DEFAULT NULL COMMENT 'Q2职业噪声频率',
  `noise_q3_daily`               varchar(5)   DEFAULT NULL COMMENT 'Q3日常噪声频率',
  `noise_q4_tinnitus`            varchar(5)   DEFAULT NULL COMMENT 'Q4引起耳鸣噪声频率',
  `noise_q5_hearing_loss`        varchar(5)   DEFAULT NULL COMMENT 'Q5引起听力下降噪声频率',
  `noise_q6_ear_pain`            varchar(5)   DEFAULT NULL COMMENT 'Q6引起耳痛噪声频率',
  -- Q7 强噪音机器
  `noise_q7_machine_freq`        varchar(5)   DEFAULT NULL COMMENT 'Q7强噪音机器频率',
  `noise_q7_machine_duration`    varchar(20)  DEFAULT NULL COMMENT 'Q7机器使用时长',
  `noise_q7_machine_protection`  varchar(20)  DEFAULT NULL COMMENT 'Q7机器防护频率（0从不 1有时 2总是）',
  -- Q8 重型机械
  `noise_q8_vehicle_freq`        varchar(5)   DEFAULT NULL COMMENT 'Q8重型机械频率',
  `noise_q8_vehicle_duration`    varchar(20)  DEFAULT NULL COMMENT 'Q8机械使用时长',
  `noise_q8_vehicle_protection`  varchar(20)  DEFAULT NULL COMMENT 'Q8机械防护频率',
  -- Q9 大功率音响活动
  `noise_q9_event_freq`          varchar(5)   DEFAULT NULL COMMENT 'Q9音乐会等活动频率',
  `noise_q9_event_duration`      varchar(20)  DEFAULT NULL COMMENT 'Q9活动时长',
  `noise_q9_event_protection`    varchar(20)  DEFAULT NULL COMMENT 'Q9活动防护频率',
  -- Q10 摩托车等
  `noise_q10_moto_freq`          varchar(5)   DEFAULT NULL COMMENT 'Q10摩托车等频率',
  `noise_q10_moto_duration`      varchar(20)  DEFAULT NULL COMMENT 'Q10摩托车使用时长',
  `noise_q10_moto_protection`    varchar(20)  DEFAULT NULL COMMENT 'Q10摩托车防护频率',
  -- Q11 小型飞机
  `noise_q11_plane_freq`         varchar(5)   DEFAULT NULL COMMENT 'Q11小型飞机频率',
  `noise_q11_plane_duration`     varchar(20)  DEFAULT NULL COMMENT 'Q11飞机时长',
  `noise_q11_plane_protection`   varchar(20)  DEFAULT NULL COMMENT 'Q11飞机防护频率',
  -- Q12 轻武器射击（近一年）
  `noise_q12_shoot_freq`         varchar(5)   DEFAULT NULL COMMENT 'Q12射击频率（近一年）',
  `noise_q12_rifle_rounds`       int(5)       DEFAULT NULL COMMENT 'Q12步枪发数/次',
  `noise_q12_pistol_rounds`      int(5)       DEFAULT NULL COMMENT 'Q12手枪发数/次',
  `noise_q12_shoot_protection`   varchar(20)  DEFAULT NULL COMMENT 'Q12射击防护频率',
  -- Q13 乐器
  `noise_q13_instrument_freq`    varchar(5)   DEFAULT NULL COMMENT 'Q13演奏乐器频率',
  `noise_q13_instrument_type`    varchar(100) DEFAULT NULL COMMENT 'Q13乐器种类',
  `noise_q13_instrument_duration` varchar(20) DEFAULT NULL COMMENT 'Q13演奏时长',
  `noise_q13_instrument_protection` varchar(20) DEFAULT NULL COMMENT 'Q13演奏防护频率',
  -- Q14 耳机
  `noise_q14_music_freq`         varchar(5)   DEFAULT NULL COMMENT 'Q14听音乐频率',
  `noise_q14_headphone_type`     varchar(20)  DEFAULT NULL COMMENT 'Q14耳机类型（1入耳 2头戴 3骨传导）',
  `noise_q14_music_duration`     varchar(20)  DEFAULT NULL COMMENT 'Q14音乐时长',
  -- Q15 扬声器
  `noise_q15_speaker_freq`       varchar(5)   DEFAULT NULL COMMENT 'Q15公放扬声器频率',
  `noise_q15_speaker_duration`   varchar(20)  DEFAULT NULL COMMENT 'Q15扬声器时长',
  -- Q16 夏天高噪声工作
  `noise_q16_summer_noise`       char(1)      DEFAULT NULL COMMENT 'Q16夏天高噪声工作（0否 1是）',
  `noise_q16_summer_desc`        varchar(200) DEFAULT NULL COMMENT 'Q16夏天工作描述',
  `noise_q16_summer_hours`       decimal(5,1) DEFAULT NULL COMMENT 'Q16夏天每周工时',
  `noise_q16_summer_protection`  varchar(20)  DEFAULT NULL COMMENT 'Q16夏天防护频率',
  -- Q17 近3年高噪声工作
  `noise_q17_3yr_noise`          char(1)      DEFAULT NULL COMMENT 'Q17近3年高噪声工作（0否 1是）',
  `noise_q17_3yr_desc`           varchar(200) DEFAULT NULL COMMENT 'Q17近3年工作描述',
  `noise_q17_3yr_hours`          decimal(5,1) DEFAULT NULL COMMENT 'Q17近3年每周工时',
  `noise_q17_3yr_protection`     varchar(20)  DEFAULT NULL COMMENT 'Q17近3年防护频率',
  `del_flag`                     char(1)      DEFAULT '0' COMMENT '删除标志',
  `create_by`                    varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`                  datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`                    varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`                  datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`q_id`),
  KEY `idx_patient_id` (`patient_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='噪声暴露调查问卷表';

-- 听力测试表（纯音测听）
CREATE TABLE IF NOT EXISTS `ahm_hearing_test` (
  `test_id`            bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '测试ID',
  `patient_id`         bigint(20)   NOT NULL COMMENT '患者ID',
  `test_date`          date         DEFAULT NULL COMMENT '测试日期',
  `test_type`          varchar(20)  DEFAULT '纯音测听' COMMENT '测试类型',
  `tester`             varchar(50)  DEFAULT NULL COMMENT '测试人员',
  `hospital`           varchar(100) DEFAULT NULL COMMENT '测试医院',
  -- 左耳各频率阈值 (dB HL), 250Hz 500Hz 1000Hz 2000Hz 3000Hz 4000Hz 6000Hz 8000Hz
  `left_250hz`         decimal(5,1) DEFAULT NULL COMMENT '左耳250Hz（dB）',
  `left_500hz`         decimal(5,1) DEFAULT NULL COMMENT '左耳500Hz（dB）',
  `left_1000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳1000Hz（dB）',
  `left_2000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳2000Hz（dB）',
  `left_3000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳3000Hz（dB）',
  `left_4000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳4000Hz（dB）',
  `left_6000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳6000Hz（dB）',
  `left_8000hz`        decimal(5,1) DEFAULT NULL COMMENT '左耳8000Hz（dB）',
  -- 右耳各频率阈值
  `right_250hz`        decimal(5,1) DEFAULT NULL COMMENT '右耳250Hz（dB）',
  `right_500hz`        decimal(5,1) DEFAULT NULL COMMENT '右耳500Hz（dB）',
  `right_1000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳1000Hz（dB）',
  `right_2000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳2000Hz（dB）',
  `right_3000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳3000Hz（dB）',
  `right_4000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳4000Hz（dB）',
  `right_6000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳6000Hz（dB）',
  `right_8000hz`       decimal(5,1) DEFAULT NULL COMMENT '右耳8000Hz（dB）',
  -- 平均听阈（PTA = 500+1000+2000+4000 / 4）
  `left_pta`           decimal(5,1) DEFAULT NULL COMMENT '左耳言语频率平均听阈PTA（dB）',
  `right_pta`          decimal(5,1) DEFAULT NULL COMMENT '右耳言语频率平均听阈PTA（dB）',
  `hearing_grade`      varchar(20)  DEFAULT NULL COMMENT '听力级别（正常/轻度/中度/中重度/重度/极重度）',
  `conclusion`         varchar(500) DEFAULT NULL COMMENT '测试结论',
  `remark`             varchar(500) DEFAULT NULL COMMENT '备注',
  `del_flag`           char(1)      DEFAULT '0' COMMENT '删除标志',
  `create_by`          varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`          varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`test_id`),
  KEY `idx_patient_id` (`patient_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='纯音听力测试表';

-- 菜单SQL（听觉健康监测系统业务菜单）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('听觉健康监测', 0, 10, 'auditory', NULL, 1, 0, 'M', '0', '0', '', 'ear', 'admin', sysdate(), '', NULL, '听觉健康监测主菜单');

-- 患者管理菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者管理', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='听觉健康监测' LIMIT 1) t), 1, 'patient', 'auditory/patient/index', 1, 0, 'C', '0', '0', 'auditory:patient:list', 'peoples', 'admin', sysdate(), '', NULL, '患者管理菜单');

-- 调查问卷菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('调查问卷', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='听觉健康监测' LIMIT 1) t), 2, 'questionnaire', 'auditory/questionnaire/index', 1, 0, 'C', '0', '0', 'auditory:questionnaire:list', 'form', 'admin', sysdate(), '', NULL, '调查问卷菜单');

-- 听力测试菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('听力测试', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='听觉健康监测' LIMIT 1) t), 3, 'hearingtest', 'auditory/hearingtest/index', 1, 0, 'C', '0', '0', 'auditory:hearingtest:list', 'chart', 'admin', sysdate(), '', NULL, '听力测试菜单');

-- 患者管理按钮
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者查询', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='患者管理' LIMIT 1) t), 1, '', '', 1, 0, 'F', '0', '0', 'auditory:patient:query', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者新增', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='患者管理' LIMIT 1) t), 2, '', '', 1, 0, 'F', '0', '0', 'auditory:patient:add', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者修改', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='患者管理' LIMIT 1) t), 3, '', '', 1, 0, 'F', '0', '0', 'auditory:patient:edit', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者删除', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='患者管理' LIMIT 1) t), 4, '', '', 1, 0, 'F', '0', '0', 'auditory:patient:remove', '#', 'admin', sysdate(), '', NULL, '');
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('患者导出', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name='患者管理' LIMIT 1) t), 5, '', '', 1, 0, 'F', '0', '0', 'auditory:patient:export', '#', 'admin', sysdate(), '', NULL, '');

-- 字典数据：兵种
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('兵种', 'ahm_military_branch', '0', 'admin', sysdate(), '患者兵种字典');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '炮兵', '炮兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (2, '装甲兵', '装甲兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (3, '空降兵', '空降兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (4, '海军', '海军', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (5, '空军', '空军', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (6, '步兵', '步兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (7, '工程兵', '工程兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (8, '通信兵', '通信兵', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (9, '其他', '其他', 'ahm_military_branch', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：噪声暴露频率
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('噪声暴露频率', 'ahm_noise_freq', '0', 'admin', sysdate(), '噪声暴露频率选项');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '从不', '0', 'ahm_noise_freq', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (2, '每隔2-3个月', '1', 'ahm_noise_freq', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (3, '每个月', '2', 'ahm_noise_freq', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (4, '每周', '3', 'ahm_noise_freq', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (5, '每天', '4', 'ahm_noise_freq', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：使用时长
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('噪声暴露时长', 'ahm_noise_duration', '0', 'admin', sysdate(), '噪声暴露时长选项');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '1小时以内', '1', 'ahm_noise_duration', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (2, '1到4小时', '2', 'ahm_noise_duration', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (3, '4到8小时', '3', 'ahm_noise_duration', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (4, '大于等于8小时', '4', 'ahm_noise_duration', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：防护频率
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('防护频率', 'ahm_protection_freq', '0', 'admin', sysdate(), '防护频率选项');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '从不', '0', 'ahm_protection_freq', '', 'danger', 'N', '0', 'admin', sysdate(), ''),
       (2, '有时', '1', 'ahm_protection_freq', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
       (3, '总是', '2', 'ahm_protection_freq', '', 'success', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：教育程度
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('教育程度', 'ahm_education', '0', 'admin', sysdate(), '教育程度选项');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '小学以下', '1', 'ahm_education', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (2, '初中', '2', 'ahm_education', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (3, '高中', '3', 'ahm_education', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (4, '大学', '4', 'ahm_education', '', 'default', 'N', '0', 'admin', sysdate(), ''),
       (5, '研究生以上', '5', 'ahm_education', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：民族
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('民族', 'ahm_ethnicity', '0', 'admin', sysdate(), '患者民族字典');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
  ( 1, '汉族',       '汉族',       'ahm_ethnicity', '', 'default', 'Y', '0', 'admin', sysdate(), ''),
  ( 2, '壮族',       '壮族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 3, '满族',       '满族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 4, '回族',       '回族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 5, '苗族',       '苗族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 6, '维吾尔族',   '维吾尔族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 7, '土家族',     '土家族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 8, '彝族',       '彝族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 9, '蒙古族',     '蒙古族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (10, '藏族',       '藏族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (11, '布依族',     '布依族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (12, '侗族',       '侗族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (13, '瑶族',       '瑶族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (14, '朝鲜族',     '朝鲜族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (15, '白族',       '白族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (16, '哈尼族',     '哈尼族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (17, '哈萨克族',   '哈萨克族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (18, '黎族',       '黎族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (19, '傣族',       '傣族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (20, '畲族',       '畲族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (21, '傈僳族',     '傈僳族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (22, '仡佬族',     '仡佬族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (23, '东乡族',     '东乡族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (24, '高山族',     '高山族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (25, '拉祜族',     '拉祜族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (26, '水族',       '水族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (27, '佤族',       '佤族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (28, '纳西族',     '纳西族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (29, '羌族',       '羌族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (30, '土族',       '土族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (31, '仫佬族',     '仫佬族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (32, '锡伯族',     '锡伯族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (33, '柯尔克孜族', '柯尔克孜族', 'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (34, '达斡尔族',   '达斡尔族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (35, '景颇族',     '景颇族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (36, '毛南族',     '毛南族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (37, '撒拉族',     '撒拉族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (38, '塔吉克族',   '塔吉克族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (39, '阿昌族',     '阿昌族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (40, '普米族',     '普米族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (41, '鄂温克族',   '鄂温克族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (42, '怒族',       '怒族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (43, '京族',       '京族',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (44, '基诺族',     '基诺族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (45, '德昂族',     '德昂族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (46, '保安族',     '保安族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (47, '裕固族',     '裕固族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (48, '乌孜别克族', '乌孜别克族', 'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (49, '俄罗斯族',   '俄罗斯族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (50, '鄂伦春族',   '鄂伦春族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (51, '门巴族',     '门巴族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (52, '珞巴族',     '珞巴族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (53, '赫哲族',     '赫哲族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (54, '独龙族',     '独龙族',     'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (55, '塔塔尔族',   '塔塔尔族',   'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (56, '其他',       '其他',       'ahm_ethnicity', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：职业
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('职业', 'ahm_occupation', '0', 'admin', sysdate(), '患者职业字典');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES
  ( 1, '现役军人',   '现役军人',   'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 2, '士官',       '士官',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 3, '军官',       '军官',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 4, '文职人员',   '文职人员',   'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 5, '工人',       '工人',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 6, '农民',       '农民',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 7, '教师',       '教师',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 8, '医生/护士',  '医生/护士',  'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  ( 9, '工程师/技术员', '工程师/技术员', 'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (10, '公务员',     '公务员',     'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (11, '警察/消防员', '警察/消防员', 'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (12, '驾驶员',     '驾驶员',     'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (13, '销售/商业',  '销售/商业',  'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (14, '学生',       '学生',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (15, '退役军人',   '退役军人',   'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), ''),
  (16, '其他',       '其他',       'ahm_occupation', '', 'default', 'N', '0', 'admin', sysdate(), '');

-- 字典数据：听力级别
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('听力级别', 'ahm_hearing_grade', '0', 'admin', sysdate(), '听力级别（WHO标准）');
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES (1, '正常（≤25dB）', '正常', 'ahm_hearing_grade', '', 'success', 'N', '0', 'admin', sysdate(), ''),
       (2, '轻度（26-40dB）', '轻度', 'ahm_hearing_grade', '', 'primary', 'N', '0', 'admin', sysdate(), ''),
       (3, '中度（41-55dB）', '中度', 'ahm_hearing_grade', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
       (4, '中重度（56-70dB）', '中重度', 'ahm_hearing_grade', '', 'warning', 'N', '0', 'admin', sysdate(), ''),
       (5, '重度（71-90dB）', '重度', 'ahm_hearing_grade', '', 'danger', 'N', '0', 'admin', sysdate(), ''),
       (6, '极重度（>90dB）', '极重度', 'ahm_hearing_grade', '', 'danger', 'N', '0', 'admin', sysdate(), '');

