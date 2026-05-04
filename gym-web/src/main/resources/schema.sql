-- 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS zq_gym DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE zq_gym;

-- 会员表
CREATE TABLE IF NOT EXISTS t_member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    password VARCHAR(255) COMMENT '密码',
    gender VARCHAR(10) COMMENT '性别',
    birthday DATE COMMENT '生日',
    avatar VARCHAR(255) COMMENT '头像',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系电话',
    member_type VARCHAR(20) COMMENT '会员类型',
    status VARCHAR(20) COMMENT '状态',
    join_date DATE COMMENT '入会日期',
    no_show_count INT DEFAULT 0 COMMENT '爽约次数',
    booking_frozen_until DATETIME COMMENT '预约冻结截止时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_phone (phone),
    KEY idx_status (status),
    KEY idx_member_type (member_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 会员卡表
CREATE TABLE IF NOT EXISTS t_membership_card (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    card_no VARCHAR(50) NOT NULL COMMENT '卡号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    card_type VARCHAR(20) COMMENT '卡类型',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    total_sessions INT COMMENT '总次数',
    used_sessions INT DEFAULT 0 COMMENT '已使用次数',
    freeze_days INT DEFAULT 0 COMMENT '冻结天数',
    freeze_start_date DATE COMMENT '冻结开始日期',
    status VARCHAR(20) COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_card_no (card_no),
    KEY idx_member_id (member_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡表';

-- 教练表
CREATE TABLE IF NOT EXISTS t_coach (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    password VARCHAR(255) COMMENT '密码',
    avatar VARCHAR(255) COMMENT '头像',
    certifications JSON COMMENT '资质证书',
    specialties JSON COMMENT '擅长领域',
    rating DECIMAL(3,2) DEFAULT 0 COMMENT '评分',
    total_sessions INT DEFAULT 0 COMMENT '总授课次数',
    status VARCHAR(20) COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 团课表
CREATE TABLE IF NOT EXISTS t_fitness_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '课程名称',
    type VARCHAR(20) COMMENT '课程类型',
    description TEXT COMMENT '课程描述',
    coach_id BIGINT COMMENT '教练ID',
    room VARCHAR(50) COMMENT '教室',
    max_capacity INT COMMENT '最大容量',
    current_enrolled INT DEFAULT 0 COMMENT '当前预约人数',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    difficulty VARCHAR(20) COMMENT '难度',
    recurrence JSON COMMENT '重复规则',
    status VARCHAR(20) COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_coach_id (coach_id),
    KEY idx_start_time (start_time),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团课表';

-- 课程预约表
CREATE TABLE IF NOT EXISTS t_class_booking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    class_id BIGINT NOT NULL COMMENT '课程ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    status VARCHAR(20) COMMENT '状态',
    booked_at DATETIME COMMENT '预约时间',
    cancelled_at DATETIME COMMENT '取消时间',
    check_in_at DATETIME COMMENT '签到时间',
    is_waitlist TINYINT DEFAULT 0 COMMENT '是否候补',
    waitlist_position INT COMMENT '候补位置',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_class_id (class_id),
    KEY idx_member_id (member_id),
    KEY idx_status (status),
    KEY idx_waitlist (class_id, is_waitlist, waitlist_position)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程预约表';

-- 签到记录表
CREATE TABLE IF NOT EXISTS t_check_in_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    check_in_at DATETIME COMMENT '签到时间',
    check_out_at DATETIME COMMENT '签退时间',
    duration BIGINT COMMENT '停留时长(分钟)',
    area VARCHAR(20) COMMENT '区域',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_member_id (member_id),
    KEY idx_check_in_at (check_in_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 私教课程包表
CREATE TABLE IF NOT EXISTS t_personal_training (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    package_sessions INT COMMENT '套餐次数',
    completed_sessions INT DEFAULT 0 COMMENT '已完成次数',
    status VARCHAR(20) COMMENT '状态',
    goals JSON COMMENT '训练目标',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    price DECIMAL(10,2) COMMENT '价格',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_member_id (member_id),
    KEY idx_coach_id (coach_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教课程包表';

-- 私教课记录表
CREATE TABLE IF NOT EXISTS t_pt_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    training_id BIGINT NOT NULL COMMENT '私教包ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    scheduled_at DATETIME COMMENT '预约时间',
    duration INT COMMENT '时长(分钟)',
    status VARCHAR(20) COMMENT '状态',
    coach_notes TEXT COMMENT '教练课后记录',
    exercises JSON COMMENT '训练内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_training_id (training_id),
    KEY idx_member_id (member_id),
    KEY idx_coach_id (coach_id),
    KEY idx_scheduled_at (scheduled_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私教课记录表';

-- 体测数据表
CREATE TABLE IF NOT EXISTS t_body_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    body_fat_percentage DECIMAL(4,2) COMMENT '体脂率(%)',
    muscle_mass DECIMAL(5,2) COMMENT '肌肉量(kg)',
    bmi DECIMAL(4,2) COMMENT 'BMI',
    recorded_at DATETIME COMMENT '记录时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_member_id (member_id),
    KEY idx_recorded_at (recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体测数据表';

-- 教练排班表
CREATE TABLE IF NOT EXISTS t_trainer_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    date DATE NOT NULL COMMENT '日期',
    time_slots JSON COMMENT '各时段状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_coach_date (coach_id, date),
    KEY idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练排班表';
