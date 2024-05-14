ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `auto_jump_to_node_id` varchar(150) NULL COMMENT '要自动跳到的节点--现在只针对驳回后的审批通过' AFTER `status`;
