update flyflow_menu_template
set del_flag=1
where unique_id_col = '454a654df07f43279b6acfaaaad99b50';
update flyflow_role_menu
set del_flag=1
where menu_id_col = '454a654df07f43279b6acfaaaad99b50';


ALTER TABLE `flyflow_process_instance_oper_record`
    RENAME INDEX `idx_user_id13` TO `idx_user_id15`,
    RENAME INDEX `idx_flow_id13` TO `idx_flow_id15`,
    RENAME INDEX `idx_process_instance_id13` TO `idx_process_instance_id15`,
    RENAME INDEX `idx_node_id13` TO `idx_node_id15`,
    RENAME INDEX `idx_tenant_id13` TO `idx_tenant_id15`;