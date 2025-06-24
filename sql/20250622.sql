ALTER TABLE `flyflow_message`
    ADD COLUMN `process_tenant_id_col` varchar(100) NULL COMMENT '流程所属租户id' AFTER `tenant_id`;
update flyflow_message set process_tenant_id_col=tenant_id;

ALTER TABLE `flyflow_process_instance_assign_user_record`
    ADD COLUMN `process_tenant_id_col` varchar(100) NULL COMMENT '流程所属租户id' AFTER `tenant_id`;
update flyflow_process_instance_assign_user_record set process_tenant_id_col=tenant_id;

ALTER TABLE `flyflow_process_instance_comment`
    ADD COLUMN `process_tenant_id_col` varchar(100) NULL COMMENT '流程所属租户id' AFTER `tenant_id`;
update flyflow_process_instance_comment set process_tenant_id_col=tenant_id;

ALTER TABLE `flyflow_process_instance_form_value_change_record`
    ADD COLUMN `process_tenant_id_col` varchar(100) NULL COMMENT '流程所属租户id' AFTER `tenant_id`;
update flyflow_process_instance_form_value_change_record set process_tenant_id_col=tenant_id;

ALTER TABLE `flyflow_process_instance_oper_record`
    ADD COLUMN `process_tenant_id_col` varchar(100) NULL COMMENT '流程所属租户id' AFTER `tenant_id`;
update flyflow_process_instance_oper_record set process_tenant_id_col=tenant_id;



ALTER TABLE  `flyflow_process_instance_comment`
    ADD COLUMN `parent_user_tenant_id_col` varchar(100) NULL COMMENT '回复的上级租户id' AFTER `tenant_id`;
update flyflow_process_instance_comment set parent_user_tenant_id_col = tenant_id where parent_user_id_col is not null;



