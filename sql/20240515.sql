ALTER TABLE `flyflow_process_sub_process`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_starter`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_id`(`process_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_node_data`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_node_id`(`node_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_main`
    ADD INDEX `idx_unique_id`(`unique_id`) USING BTREE,
    ADD INDEX `idx_group_id`(`group_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_instance_user_copy`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_instance_record`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_instance_oper_record`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,
    ADD INDEX `idx_node_id`(`node_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_instance_node_record`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_flow_unique_id`(`flow_unique_id`) USING BTREE,
    ADD INDEX `idx_node_id`(`node_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_instance_form_value_change_record`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,

    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;

ALTER TABLE `flyflow_process_instance_execution`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_node_id`(`node_id`) USING BTREE,

    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;

ALTER TABLE `flyflow_process_instance_copy`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,

    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;

ALTER TABLE `flyflow_process_instance_assign_user_record`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_process_instance_id`(`process_instance_id`) USING BTREE,
    ADD INDEX `idx_user_id`(`user_id`) USING BTREE,
    ADD INDEX `idx_node_id`(`node_id`) USING BTREE,
    ADD INDEX `idx_task_id`(`task_id`) USING BTREE,
    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process_form`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_unique_id`(`unique_id`) USING BTREE,

    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;
ALTER TABLE `flyflow_process`
    ADD INDEX `idx_flow_id`(`flow_id`) USING BTREE,
    ADD INDEX `idx_unique_id`(`unique_id`) USING BTREE,

    ADD INDEX `idx_tenant_id`(`tenant_id`) USING BTREE;


