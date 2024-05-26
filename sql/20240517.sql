ALTER TABLE  `flyflow_process_instance_copy`
    ADD COLUMN `execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id' AFTER `tenant_id`;
