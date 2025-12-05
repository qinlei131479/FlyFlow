ALTER TABLE `flyflow_process_instance_copy`
    ADD COLUMN `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主节点id' AFTER `node_unique_id_col`,
ADD COLUMN `main_node_unique_id_col` varchar(255) NULL COMMENT '主节点唯一id' AFTER `main_node_id_col`;