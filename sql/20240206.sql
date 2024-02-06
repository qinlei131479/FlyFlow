ALTER TABLE  `process_starter`
    MODIFY COLUMN `process_id` bigint NOT NULL COMMENT '流程表id' AFTER `type`,
    ADD COLUMN `flow_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`;
