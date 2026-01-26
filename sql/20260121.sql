ALTER TABLE  `flyflow_process_instance_record`
    ADD UNIQUE INDEX `idx_process_instance_biz_code`(`process_instance_biz_code_col`) USING BTREE;
ALTER TABLE  `flyflow_process_instance_record`
DROP INDEX `idx_process_instance_id14`,
ADD UNIQUE INDEX `idx_process_instance_id14`(`process_instance_id_col` ASC) USING BTREE;