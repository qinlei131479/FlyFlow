ALTER TABLE  `flyflow_role`
    DROP COLUMN `user_id`;
ALTER TABLE  `flyflow_dept`
    MODIFY COLUMN `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id' AFTER `sort`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `del_flag`, `tenant_id`) USING BTREE;
ALTER TABLE  `flyflow_dept`
    MODIFY COLUMN `create_time` datetime NOT NULL COMMENT '创建时间' AFTER `del_flag`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;
ALTER TABLE  `flyflow_user`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST,
    MODIFY COLUMN `parent_id` varchar(50) NULL DEFAULT NULL COMMENT '直属领导id' AFTER `status`;
ALTER TABLE  `flyflow_user`
    MODIFY COLUMN `create_time` datetime NOT NULL COMMENT '创建时间' AFTER `del_flag`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;
ALTER TABLE  `flyflow_role`
    MODIFY COLUMN `create_time` datetime NOT NULL COMMENT '创建时间' AFTER `del_flag`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;
ALTER TABLE  `flyflow_role`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;
ALTER TABLE  `flyflow_user_role`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;
ALTER TABLE  `flyflow_user_post`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;
ALTER TABLE  `flyflow_user_label`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_user_field_data`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_user_field`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_user_cert`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_tenant`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_signature_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_role_menu`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_role`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_process_sub_process`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_process_starter`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_process_node_data`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;

ALTER TABLE  `flyflow_process_main`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_user_copy`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_oper_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_node_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_form_value_change_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_execution`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_copy`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_instance_assign_user_record`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_group`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process_form`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_process`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_post`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;


ALTER TABLE  `flyflow_message`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;



ALTER TABLE  `flyflow_menu_template`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_menu`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_label_group`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_label`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_dict_type`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_dict`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_dept_user`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_dept_leader`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;




ALTER TABLE  `flyflow_dept`
    MODIFY COLUMN `id` varchar(50) NOT NULL COMMENT 'id' FIRST;



ALTER TABLE  `flyflow_user_field_data`
    MODIFY COLUMN `user_id` varchar(50) NOT NULL COMMENT '用户id' AFTER `id`;


ALTER TABLE  `flyflow_process_starter`
    MODIFY COLUMN `process_id` varchar(50) NOT NULL COMMENT '流程表id' AFTER `type`;
ALTER TABLE  `flyflow_process_main`
    MODIFY COLUMN `group_id` varchar(50) NOT NULL COMMENT '分组ID' AFTER `logo`;
ALTER TABLE  `flyflow_process_instance_user_copy`
    MODIFY COLUMN `group_id` varchar(50) NOT NULL COMMENT '分组id' AFTER `process_instance_id`;
ALTER TABLE  `flyflow_process_instance_record`
    MODIFY COLUMN `group_id` varchar(50) NULL DEFAULT NULL COMMENT '组id' AFTER `form_data`;
ALTER TABLE  `flyflow_process_instance_copy`
    MODIFY COLUMN `group_id` varchar(50) NOT NULL COMMENT '分组id' AFTER `node_id`;
ALTER TABLE  `flyflow_process`
    MODIFY COLUMN `group_id` varchar(50) NOT NULL COMMENT '分组ID' AFTER `settings`;
ALTER TABLE  `flyflow_post`
    DROP COLUMN `user_id`;
ALTER TABLE  `flyflow_menu_template`
    MODIFY COLUMN `parent_id` varchar(50) NOT NULL COMMENT '父菜单ID' AFTER `id`;
ALTER TABLE  `flyflow_menu`
    MODIFY COLUMN `parent_id` varchar(50) NOT NULL COMMENT '父菜单ID' AFTER `id`;
ALTER TABLE  `flyflow_dept`
    MODIFY COLUMN `parent_id` varchar(50) NOT NULL DEFAULT 0 COMMENT '上级部门id' AFTER `name`;
