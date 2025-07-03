ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `main_node_id_col` varchar(150) NULL COMMENT '主节点id' AFTER `node_id_col`;