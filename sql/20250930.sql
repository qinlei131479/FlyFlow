ALTER TABLE `flyflow_process_instance_assign_user_exception_record`
DROP COLUMN `flow_unique_id_col`;
ALTER TABLE `flyflow_process_instance_assign_user_record`
DROP COLUMN `flow_unique_id_col`;
ALTER TABLE `flyflow_process_instance_node_record`
DROP COLUMN `flow_unique_id_col`;

ALTER TABLE  `flyflow_api_log`
    CHANGE COLUMN `flow_unique_id_col` `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程唯一标识' AFTER `task_id_col`;