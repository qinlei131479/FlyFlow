ALTER TABLE `flyflow_pro`.`flyflow_dept`
    RENAME INDEX `idx_id` TO `idx_id1`,
    RENAME INDEX `idx_parent_id` TO `idx_parent_id1`;
ALTER TABLE `flyflow_pro`.`flyflow_dept_leader`
    RENAME INDEX `idx_id` TO `idx_id2`,
    RENAME INDEX `idx_parent_id` TO `idx_parent_id2`;
ALTER TABLE `flyflow_pro`.`flyflow_dept_user`
    RENAME INDEX `idx_id` TO `idx_id3`,
    RENAME INDEX `idx_parent_id` TO `idx_parent_id3`;
ALTER TABLE `flyflow_pro`.`flyflow_dict`
    RENAME INDEX `idx_id` TO `idx_id4`;
ALTER TABLE `flyflow_pro`.`flyflow_dept`
    DROP INDEX `idx_id1`;
ALTER TABLE `flyflow_pro`.`flyflow_dept_leader`
    DROP INDEX `idx_id2`;
ALTER TABLE `flyflow_pro`.`flyflow_dept_user`
    DROP INDEX `idx_id3`;
ALTER TABLE `flyflow_pro`.`flyflow_dict`
    DROP INDEX `idx_id4`;
ALTER TABLE `flyflow_pro`.`flyflow_dict_type`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_label`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_label_group`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_message`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_param_data`
    RENAME INDEX `idx_uniqueid_key` TO `idx_uniqueid_key5`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id5`,
    RENAME INDEX `idx_param_group_key` TO `idx_param_group_key5`,
    RENAME INDEX `idx_param_key` TO `idx_param_key5`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_people_relation_biz`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_people_relation_detail`
    RENAME INDEX `idx_flow_id` TO `idx_biz_code6`,
    RENAME INDEX `idx_process_id` TO `idx_biz_type6`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id6`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_people_relation_main`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_post`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id7`,
    RENAME INDEX `idx_unique_id` TO `idx_unique_id7`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id7`,
    RENAME INDEX `idx_update_time` TO `idx_update_time7`,
    DROP INDEX `idx_form_id`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process`
    MODIFY COLUMN `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程ID，关联Flowable的' AFTER `update_time`,
    MODIFY COLUMN `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称' AFTER `flow_id_col`;
ALTER TABLE `flyflow_pro`.`flyflow_process_group`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_assign_user_record`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id8`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id8`,
    RENAME INDEX `idx_user_id` TO `idx_user_id8`,
    RENAME INDEX `idx_node_id` TO `idx_node_id8`,
    RENAME INDEX `idx_task_id` TO `idx_task_id8`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id8`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_copy`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id9`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id9`,
    RENAME INDEX `idx_user_id` TO `idx_user_id9`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id9`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_execution`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id10`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id10`,
    RENAME INDEX `idx_node_id` TO `idx_node_id10`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id10`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_form_value_change_record`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id11`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id11`,
    RENAME INDEX `idx_user_id` TO `idx_user_id11`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id11`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_node_record`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id12`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id12`,
    RENAME INDEX `idx_flow_unique_id` TO `idx_flow_unique_id12`,
    RENAME INDEX `idx_node_id` TO `idx_node_id12`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id12`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_oper_record`
    RENAME INDEX `idx_dep_id` TO `idx_user_id13`,
    RENAME INDEX `idx_flow_id` TO `idx_flow_id13`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id13`,
    RENAME INDEX `idx_node_id` TO `idx_node_id13`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id13`,
    DROP INDEX `idx_id`,
    DROP INDEX `idx_user_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_record`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id14`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id14`,
    RENAME INDEX `idx_user_id` TO `idx_user_id14`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id14`,
    DROP INDEX `idx_id`,
    DROP INDEX `idx_dep_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_sequence_record`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id15`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id15`,
    RENAME INDEX `idx_flow_unique_id` TO `idx_flow_unique_id15`,
    RENAME INDEX `idx_node_id` TO `idx_node_id15`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id15`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_instance_user_copy`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id16`,
    RENAME INDEX `idx_process_instance_id` TO `idx_process_instance_id16`,
    RENAME INDEX `idx_user_id` TO `idx_user_id16`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id16`,
    DROP INDEX `idx_id`;

ALTER TABLE `flyflow_pro`.`flyflow_process_main`
    RENAME INDEX `idx_unique_id` TO `idx_unique_id17`,
    RENAME INDEX `idx_group_id` TO `idx_group_id17`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id17`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_starter`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id18`,
    RENAME INDEX `idx_process_id` TO `idx_process_id18`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id18`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_process_sub_process`
    RENAME INDEX `idx_flow_id` TO `idx_flow_id19`,
    RENAME INDEX `idx_tenant_id` TO `idx_tenant_id19`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_role`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_signature_record`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_tenant`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_cert`
    RENAME INDEX `idx_dep_id` TO `idx_user_id`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_field`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_field_data`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_label`
    RENAME INDEX `idx_user_id` TO `idx_user_id20`,
    RENAME INDEX `idx_query_label_key` TO `idx_query_label_key20`,
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_post`
    DROP INDEX `idx_id`;
ALTER TABLE `flyflow_pro`.`flyflow_user_role`
    DROP INDEX `idx_id`;
