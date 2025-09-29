INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('295684955296264192', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:update_task_recipient',
        '8ca0a09274be41c48c7ff943a04ca2ac', 1, 1, '', NULL, '2025-06-26 11:27:26.903', '2025-06-26 11:27:26.903', 0,
        NULL, 1, '修改配置');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('295684876061667328', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:delete_task_recipient',
        'ba5347be586e40659e75bcdfa7324fff', 1, 1, '', NULL, '2025-06-26 11:27:08.012', '2025-06-26 11:27:08.012', 0,
        NULL, 1, '删除配置');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('295684783002644480', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:save_task_recipient',
        '97b95bdeee3f43c198da4ceebeb47b68', 1, 1, '', NULL, '2025-06-26 11:26:45.825', '2025-06-26 11:26:45.825', 0,
        NULL, 1, '添加配置');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('295684661493657600', '295481154321596416', '', 4, '', NULL, 'sys:tenant:save_task_recipient',
        '5cb13fb3724a42f989c0d89ef7a4d288', 1, 1, '', NULL, '2025-06-26 11:26:16.855', '2025-06-26 11:26:16.855', 0,
        NULL, 1, '设置租户默认任务接收人');

INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('295685002121474049', 'ROOT', '8ca0a09274be41c48c7ff943a04ca2ac', 0, '2025-06-26 11:27:38.067',
        '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('295685002121474048', 'ROOT', 'ba5347be586e40659e75bcdfa7324fff', 0, '2025-06-26 11:27:38.067',
        '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('295685002117279747', 'ROOT', '97b95bdeee3f43c198da4ceebeb47b68', 0, '2025-06-26 11:27:38.067',
        '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('295685002117279746', 'ROOT', '5cb13fb3724a42f989c0d89ef7a4d288', 0, '2025-06-26 11:27:38.066',
        '2025-06-26 11:27:38.066', '1');
