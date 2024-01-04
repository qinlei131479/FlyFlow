ALTER TABLE  `process_instance_assign_user_record`
    ADD COLUMN `auto` tinyint(1) NULL DEFAULT 0 COMMENT '是否是自动完成' AFTER `tenant_id`;
