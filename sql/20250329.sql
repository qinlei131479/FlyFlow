INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('263448477419651072', '1', 'WorkDate', 1, '/system/workdate', 'system/workdate/index', NULL,
        '8ad8169ff91442deb8586fa00b262be8', 1, 1, 'flyflow:plan', NULL, '2025-03-29 12:31:11.652',
        '2025-03-29 12:34:35.878', 0, NULL, 1, '工作日管理');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('263471810689339392', '263448477419651072', '', 4, '', NULL, 'sys:workdate:add',
        '942e899c442949e78b58991b9b7b50dd', 1, 1, '', NULL, '2025-03-29 14:03:54.742', '2025-03-29 14:03:54.742', 0,
        NULL, 1, '新增日期');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('263471882911059968', '263448477419651072', '', 4, '', NULL, 'sys:workdate:edit',
        'b6ffecf439704f5a984ddcee983bc856', 1, 1, '', NULL, '2025-03-29 14:04:11.956', '2025-03-29 14:04:11.956', 0,
        NULL, 1, '编辑日期');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('263471963441696768', '263448477419651072', '', 4, '', NULL, 'sys:workdate:delete',
        '6665a262e97745a980935acc2a621801', 1, 1, '', NULL, '2025-03-29 14:04:31.156', '2025-03-29 14:04:31.156', 0,
        NULL, 1, '删除日期');


##
创建完菜单 记得要给角色赋权
