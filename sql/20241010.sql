ALTER TABLE `flyflow_process_instance_record`
    ADD COLUMN `suspend` tinyint(1) NULL DEFAULT 0 COMMENT '是否挂起了' AFTER `process_instance_biz_key`;
