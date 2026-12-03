-- 绩效考核数据表, 在 personnel_management 库执行一次即可
CREATE TABLE IF NOT EXISTS performance_review (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  employee_id bigint unsigned NOT NULL COMMENT '员工ID',
  period varchar(20) NOT NULL COMMENT '考核周期, 如 2026-12',
  score int NOT NULL COMMENT '考核分数 0-100',
  level varchar(10) NOT NULL COMMENT '等级: A优秀/B良好/C合格/D待改进',
  comment varchar(255) DEFAULT NULL COMMENT '评语',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '删除标记: 0正常 1已删除',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_employee_period (employee_id, period)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工绩效考核';
