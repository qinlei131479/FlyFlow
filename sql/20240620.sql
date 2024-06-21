INSERT INTO  `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('e8204d0cb14a49b69f49b2fc1df775f4', '91', '版本管理', 2, 'version', 'Layout', NULL, '713b115468ee47378c0254fab3270c7e', 0, 1, '', NULL, '2024-06-20 10:53:06', '2024-06-20 10:53:06', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('126d3ff9fa6fbd593eb5d42bfc7471e4', 'e8204d0cb14a49b69f49b2fc1df775f4', '查看列表', 4, '', NULL, 'flowmain:manage', 'f438d04126634917b84924eea27d533a', 1, 1, '', NULL, '2024-06-20 10:57:51', '2024-06-20 10:57:51', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('1f65962477ffd3a5f2881b2e009d6a12', 'e8204d0cb14a49b69f49b2fc1df775f4', '设为主流程', 4, '', NULL, 'flowmain:setmain', '0b6fffe87c4841a182e705fbbbd94870', 1, 1, '', NULL, '2024-06-20 10:58:11', '2024-06-20 10:58:11', 0, NULL, 1);

update flyflow_menu_template set create_time=now() where create_time is null;

ALTER TABLE  `flyflow_user_role`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user_post`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user_label`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user_field_data`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user_field`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user_cert`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_user`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_tenant`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_signature_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_role_menu`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_role`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_starter`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_sub_process`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_main`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_user_copy`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_oper_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_node_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_form_value_change_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_execution`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_copy`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_instance_assign_user_record`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_group`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process_form`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_process`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_post`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_message`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_menu_template`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_menu`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_label_group`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_label`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_dict_type`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_dict`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_dept_user`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_dept_leader`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;


ALTER TABLE  `flyflow_dept`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_param_data`
      MODIFY COLUMN `create_time` datetime(3) NOT  NULL    COMMENT '创建时间' ,
    MODIFY COLUMN `update_time` datetime(3) NULL    COMMENT '更新时间' ;

ALTER TABLE  `flyflow_param_data`
    ADD UNIQUE INDEX `idx_uniqueid_key`(`param_group_key`, `param_key`) USING BTREE;
