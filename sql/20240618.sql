ALTER TABLE `flyflow_process_node_data`
    CHANGE COLUMN `flow_id` `param_group_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `node_id` `param_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `data`,
    DROP INDEX `idx_flow_id`,
    DROP INDEX `idx_node_id`,
    ADD INDEX `idx_param_group_id`(`param_group_id` ASC) USING BTREE,
    ADD INDEX `idx_param_id`(`param_id` ASC) USING BTREE;

rename table flyflow_process_node_data to flyflow_param_data;
ALTER TABLE `flyflow_param_data`
    CHANGE COLUMN `param_group_id` `param_group_key` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参数组key' AFTER `update_time`,
    CHANGE COLUMN `param_id` `param_key` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参数key' AFTER `data`,
    MODIFY COLUMN `data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据' AFTER `param_group_key`,
    DROP INDEX `idx_param_group_id`,
    DROP INDEX `idx_param_id`,
    ADD INDEX `idx_param_group_key`(`param_group_key` ASC) USING BTREE,
    ADD INDEX `idx_param_key`(`param_key` ASC) USING BTREE;
