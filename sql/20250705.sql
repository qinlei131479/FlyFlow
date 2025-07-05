
ALTER TABLE `flyflow_process_instance_assign_user_record`
    ADD COLUMN `due_date_col` datetime NULL COMMENT '任务过期时间' AFTER `parent_execution_id_col`;