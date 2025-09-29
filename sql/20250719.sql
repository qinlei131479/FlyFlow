CREATE TABLE `flyflow_agent_user`
(
    `id`                      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT 'id',
    `del_flag`                tinyint(1) NOT NULL COMMENT '逻辑删除字段',
    `create_time`             datetime(3) NOT NULL COMMENT '创建时间',
    `update_time`             datetime(3) NOT NULL COMMENT '更新时间',
    `user_id_col`             varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '被代理人id',
    `target_user_id_col`      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '代理人id',
    `status_col`              int                                                           NOT NULL DEFAULT '1' COMMENT '1启用0禁用',
    `tenant_id`               varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
    `start_date_col`          datetime                                                      NOT NULL COMMENT '生效开始日期',
    `end_date_col`            datetime                                                      NOT NULL COMMENT '生效结束日期',
    `user_content_col`        varchar(500) COLLATE utf8mb4_general_ci                       NOT NULL,
    `target_user_content_col` varchar(500) COLLATE utf8mb4_general_ci                       NOT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    KEY                       `idx_user_id22` (`user_id_col`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='代理用户';



INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('303829367758934016', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:delete',
        'aadcfc5926394daba33fcd4335173eb7', 1, 1, '', NULL, '2025-07-18 22:50:26.150', '2025-07-18 22:50:26.150', 0,
        NULL, 1, '删除');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('303829315829256192', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:edit',
        '46b2370fc4b749d18394e54d91c8b004', 1, 1, '', NULL, '2025-07-18 22:50:13.769', '2025-07-18 22:50:13.769', 0,
        NULL, 1, '编辑');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('303829175517204480', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:add',
        '8a1ad3eaae3540dd92cd5bdd10cfb208', 1, 1, '', NULL, '2025-07-18 22:49:40.322', '2025-07-18 22:49:40.322', 0,
        NULL, 1, '新增');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`,
                                     `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`,
                                     `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`,
                                     `title_col`)
VALUES ('303792422790033408', '1', 'AgentUser', 1, '/system/agent-user', 'system/agent_user/index', NULL,
        '04248bfb6371439497bd96c3587e9602', 1, 1, 'flyflow:exchange', NULL, '2025-07-18 20:23:37.783',
        '2025-07-19 09:12:14.450', 0, NULL, 1, '代理用户配置');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('303829445018013698', 'ROOT', '04248bfb6371439497bd96c3587e9602', 0, '2025-07-18 22:50:44.570',
        '2025-07-18 22:50:44.570', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('303829445022208000', 'ROOT', '8a1ad3eaae3540dd92cd5bdd10cfb208', 0, '2025-07-18 22:50:44.571',
        '2025-07-18 22:50:44.571', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('303829445022208001', 'ROOT', '46b2370fc4b749d18394e54d91c8b004', 0, '2025-07-18 22:50:44.571',
        '2025-07-18 22:50:44.571', '1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`,
                                 `tenant_id`)
VALUES ('303829445022208002', 'ROOT', 'aadcfc5926394daba33fcd4335173eb7', 0, '2025-07-18 22:50:44.571',
        '2025-07-18 22:50:44.571', '1');
