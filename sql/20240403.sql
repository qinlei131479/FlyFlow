ALTER TABLE  `process_instance_execution`
    ADD COLUMN `flow_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `parent_execution_id`;

UPDATE process_instance_execution a,
    process_instance_record b
SET a.flow_id = b.flow_id
WHERE
    a.process_instance_id = b.process_instance_id ;
