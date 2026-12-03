-- 请假管理数据表, 在 personnel_management 库执行一次即可
CREATE TABLE IF NOT EXISTS leave_request (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  employee_id bigint unsigned NOT NULL COMMENT '员工ID',
  leave_type varchar(20) NOT NULL COMMENT '类型: ANNUAL/SICK/PERSONAL/MARRIAGE/MATERNITY/OTHER',
  start_date date NOT NULL COMMENT '开始日期',
  end_date date NOT NULL COMMENT '结束日期',
  days int NOT NULL DEFAULT 1 COMMENT '请假天数(含首尾)',
  reason varchar(255) DEFAULT NULL COMMENT '请假原因',
  status varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/APPROVED/REJECTED',
  remark varchar(255) DEFAULT NULL COMMENT '审批备注',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '删除标记: 0正常 1已删除',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_employee (employee_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工请假申请';
