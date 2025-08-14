
ALTER TABLE  `flyflow_process_instance_record`
    ADD COLUMN `parent_process_node_id_col` varchar(100) NULL COMMENT '主流程的节点id' AFTER `parent_process_node_execution_id_col`;



ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `node_unique_id_col` varchar(100) NULL COMMENT '节点唯一id' AFTER `node_id_col`;

ALTER TABLE  `flyflow_process_instance_assign_user_record`
    ADD COLUMN `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点唯一id' AFTER `node_id_col`;


ALTER TABLE  `flyflow_process_instance_assign_user_exception_record`
    ADD COLUMN `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点唯一id' AFTER `node_id_col`;


