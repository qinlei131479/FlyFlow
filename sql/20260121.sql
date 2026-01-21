ALTER TABLE  `flyflow_process_instance_record`
    ADD UNIQUE INDEX `idx_process_instance_biz_code`(`process_instance_biz_code_col`) USING BTREE;