ALTER TABLE  `process_instance_assign_user_record`
    ADD COLUMN `parent_execution_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点执行id' AFTER `auto`;
update process_instance_assign_user_record a,process_instance_execution b set a.parent_execution_id=b.execution_id
where a.execution_id=b.child_execution_id;

drop table process_instance_execution;


ALTER TABLE  `user`
    DROP COLUMN `nick_name`,
    DROP COLUMN `gender`,
    DROP COLUMN `entry_date`;
