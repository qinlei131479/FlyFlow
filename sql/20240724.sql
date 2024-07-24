ALTER TABLE `flyflow_process_instance_copy`
    ADD COLUMN `copy_unique_id` varchar(50) NULL COMMENT '抄送唯一id' AFTER `execution_id`;
