CREATE DATABASE IF NOT EXISTS lost_link_campus
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE lost_link_campus;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS status_log;
DROP TABLE IF EXISTS message_notice;
DROP TABLE IF EXISTS clue_record;
DROP TABLE IF EXISTS handover_record;
DROP TABLE IF EXISTS claim_evidence;
DROP TABLE IF EXISTS claim_application;
DROP TABLE IF EXISTS item_image;
DROP TABLE IF EXISTS lost_found_item;
DROP TABLE IF EXISTS item_category;
DROP TABLE IF EXISTS sys_user;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密密码',
  nickname VARCHAR(50) NOT NULL COMMENT '昵称',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
  role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER普通用户 ADMIN管理员',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
  last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_username (username),
  UNIQUE KEY uk_phone (phone),
  UNIQUE KEY uk_email (email),
  KEY idx_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE item_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
  icon VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_category_name (category_name),
  KEY idx_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

CREATE TABLE lost_found_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物品ID',
  user_id BIGINT NOT NULL COMMENT '发布用户ID',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  item_type VARCHAR(20) NOT NULL COMMENT '类型：LOST失物 FOUND拾物',
  title VARCHAR(100) NOT NULL COMMENT '物品标题',
  description VARCHAR(500) NOT NULL COMMENT '详细描述',
  location VARCHAR(100) NOT NULL COMMENT '丢失或拾取地点',
  event_time DATETIME NOT NULL COMMENT '丢失或拾取时间',
  contact_info VARCHAR(100) NOT NULL COMMENT '联系方式',
  is_public_contact TINYINT NOT NULL DEFAULT 0 COMMENT '是否公开联系方式：1公开 0隐藏',
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW' COMMENT '物品状态',
  expire_time DATETIME NOT NULL COMMENT '过期时间',
  view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
  claim_count INT NOT NULL DEFAULT 0 COMMENT '认领申请数量',
  review_user_id BIGINT DEFAULT NULL COMMENT '审核管理员ID',
  review_time DATETIME DEFAULT NULL COMMENT '审核时间',
  review_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  complete_time DATETIME DEFAULT NULL COMMENT '找回或认领完成时间',
  removed_reason VARCHAR(255) DEFAULT NULL COMMENT '下架原因',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_user_status (user_id, status),
  KEY idx_category_status (category_id, status),
  KEY idx_type_status_time (item_type, status, create_time),
  KEY idx_expire_status (expire_time, status),
  KEY idx_duplicate_check (user_id, item_type, category_id, title, event_time),
  KEY idx_location_time (location, event_time),
  CONSTRAINT fk_item_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES item_category(id),
  CONSTRAINT fk_item_review_user FOREIGN KEY (review_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物拾物信息表';

CREATE TABLE item_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  image_url VARCHAR(255) NOT NULL COMMENT '图片地址',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_item_sort (item_id, sort_order),
  CONSTRAINT fk_image_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品图片表';

CREATE TABLE claim_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '认领申请ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  applicant_id BIGINT NOT NULL COMMENT '申请人ID',
  applicant_phone VARCHAR(20) DEFAULT NULL COMMENT '申请人联系电话',
  claim_desc VARCHAR(500) NOT NULL COMMENT '认领说明',
  proof_info VARCHAR(500) DEFAULT NULL COMMENT '证明信息',
  lost_time DATETIME DEFAULT NULL COMMENT '申请人声称丢失时间',
  lost_location VARCHAR(100) DEFAULT NULL COMMENT '申请人声称丢失地点',
  feature_desc VARCHAR(500) DEFAULT NULL COMMENT '物品特征说明',
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT '申请状态',
  supplement_deadline DATETIME DEFAULT NULL COMMENT '补充材料截止时间',
  review_user_id BIGINT DEFAULT NULL COMMENT '审核管理员ID',
  review_time DATETIME DEFAULT NULL COMMENT '审核时间',
  review_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_item_applicant (item_id, applicant_id),
  KEY idx_item_status (item_id, status),
  KEY idx_applicant_status (applicant_id, status),
  KEY idx_status_time (status, create_time),
  CONSTRAINT fk_claim_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  CONSTRAINT fk_claim_user FOREIGN KEY (applicant_id) REFERENCES sys_user(id),
  CONSTRAINT fk_claim_review_user FOREIGN KEY (review_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='认领申请表';

CREATE TABLE claim_evidence (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '证明材料ID',
  claim_id BIGINT NOT NULL COMMENT '认领申请ID',
  evidence_url VARCHAR(255) NOT NULL COMMENT '证明图片地址',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_claim_id (claim_id),
  CONSTRAINT fk_evidence_claim FOREIGN KEY (claim_id) REFERENCES claim_application(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='认领证明材料表';

CREATE TABLE handover_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '交接记录ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  claim_id BIGINT NOT NULL COMMENT '认领申请ID',
  publisher_id BIGINT NOT NULL COMMENT '拾物发布人ID',
  applicant_id BIGINT NOT NULL COMMENT '认领申请人ID',
  appoint_time DATETIME DEFAULT NULL COMMENT '预约交接时间',
  appoint_location VARCHAR(100) DEFAULT NULL COMMENT '预约交接地点',
  handover_code VARCHAR(20) NOT NULL COMMENT '交接码',
  status VARCHAR(30) NOT NULL DEFAULT 'WAIT_CONFIRM' COMMENT '交接状态',
  complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_claim_id (claim_id),
  UNIQUE KEY uk_handover_code (handover_code),
  KEY idx_item_id (item_id),
  KEY idx_applicant_status (applicant_id, status),
  KEY idx_publisher_status (publisher_id, status),
  KEY idx_status_time (status, appoint_time),
  CONSTRAINT fk_handover_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  CONSTRAINT fk_handover_claim FOREIGN KEY (claim_id) REFERENCES claim_application(id),
  CONSTRAINT fk_handover_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user(id),
  CONSTRAINT fk_handover_applicant FOREIGN KEY (applicant_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约交接记录表';

CREATE TABLE clue_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '线索ID',
  item_id BIGINT NOT NULL COMMENT '失物ID',
  user_id BIGINT NOT NULL COMMENT '提交人ID',
  clue_content VARCHAR(500) NOT NULL COMMENT '线索内容',
  contact_info VARCHAR(100) DEFAULT NULL COMMENT '线索提交人联系方式',
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT '线索状态',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_item_id (item_id),
  KEY idx_user_id (user_id),
  KEY idx_status (status),
  CONSTRAINT fk_clue_item FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  CONSTRAINT fk_clue_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物线索表';

CREATE TABLE message_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
  user_id BIGINT NOT NULL COMMENT '接收用户ID',
  title VARCHAR(100) NOT NULL COMMENT '消息标题',
  content VARCHAR(500) NOT NULL COMMENT '消息内容',
  biz_type VARCHAR(30) DEFAULT NULL COMMENT '业务类型',
  biz_id BIGINT DEFAULT NULL COMMENT '业务ID',
  is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：1已读 0未读',
  read_time DATETIME DEFAULT NULL COMMENT '阅读时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_user_read_time (user_id, is_read, create_time),
  KEY idx_biz (biz_type, biz_id),
  CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

CREATE TABLE status_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  biz_type VARCHAR(30) NOT NULL COMMENT '业务类型：ITEM CLAIM HANDOVER',
  biz_id BIGINT NOT NULL COMMENT '业务ID',
  old_status VARCHAR(30) DEFAULT NULL COMMENT '原状态',
  new_status VARCHAR(30) NOT NULL COMMENT '新状态',
  operator_id BIGINT DEFAULT NULL COMMENT '操作人ID',
  remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_biz_time (biz_type, biz_id, create_time),
  KEY idx_operator_time (operator_id, create_time),
  CONSTRAINT fk_status_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='状态流转日志表';

CREATE TABLE operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  user_id BIGINT DEFAULT NULL COMMENT '操作用户ID',
  module VARCHAR(50) NOT NULL COMMENT '模块',
  operation VARCHAR(100) NOT NULL COMMENT '操作',
  request_method VARCHAR(10) DEFAULT NULL COMMENT '请求方法',
  request_url VARCHAR(255) DEFAULT NULL COMMENT '请求地址',
  request_param TEXT DEFAULT NULL COMMENT '请求参数',
  ip_address VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  result_status VARCHAR(20) DEFAULT NULL COMMENT '结果状态',
  error_msg VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_user_time (user_id, create_time),
  KEY idx_module_time (module, create_time),
  CONSTRAINT fk_operation_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

INSERT INTO item_category(category_name, icon, sort_order, status) VALUES
('证件', 'id-card', 10, 1),
('数码', 'smartphone', 20, 1),
('书籍', 'book-open', 30, 1),
('钥匙', 'key', 40, 1),
('衣物', 'shirt', 50, 1),
('其他', 'package', 99, 1);

-- 初始管理员账号：admin / 123456
-- 这里使用 BCrypt 哈希，若需要替换密码，可在应用内用管理员重置密码接口更新。
INSERT INTO sys_user(username, password, nickname, role, status)
VALUES ('admin', '$2b$10$rwHQSALwhQdratz9c7Wev..nUVxoAgT5PRbTk3PEQ9XKFH1P0Ye5.', '系统管理员', 'ADMIN', 1);
