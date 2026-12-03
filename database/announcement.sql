-- 系统公告数据表, 在 personnel_management 库执行一次即可
CREATE TABLE IF NOT EXISTS announcement (
  id bigint unsigned NOT NULL AUTO_INCREMENT,
  title varchar(100) NOT NULL COMMENT '公告标题',
  content varchar(1000) NOT NULL COMMENT '公告内容',
  publisher_id bigint unsigned DEFAULT NULL COMMENT '发布人ID',
  publisher_name varchar(50) DEFAULT NULL COMMENT '发布人姓名',
  deleted tinyint NOT NULL DEFAULT 0 COMMENT '删除标记: 0正常 1已删除',
  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告';
