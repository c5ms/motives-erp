-- 重构：sample_schedule -> sample_production_schedule
-- 新增：sample_production_report 打样报产表

RENAME TABLE sample_schedule TO sample_production_schedule;

CREATE TABLE IF NOT EXISTS sample_production_report (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  version BIGINT DEFAULT 0,
  sample_production_schedule_id BIGINT NOT NULL,
  report_date DATE NULL,
  quantity INT NULL,
  remark VARCHAR(2000) NULL,
  create_at DATETIME NULL,
  update_at DATETIME NULL,
  CONSTRAINT fk_report_schedule FOREIGN KEY (sample_production_schedule_id) REFERENCES sample_production_schedule(id)
);
