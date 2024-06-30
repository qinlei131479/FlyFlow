INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('36684d49802a7b760780bf9c3ab8372e', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '删除人员数据', 4, '', NULL, 'sys:people_relation_detail:delete', 'a5882605c8504ae4bb3d9f30bc1960e6', 1, 1, '', NULL, '2024-06-28 21:20:48.493', '2024-06-28 21:20:48.493', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('b52880fc045e34f74b9b7f83e6d5fb99', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '编辑人员数据', 4, '', NULL, 'sys:people_relation_detail:edit', '6e27f8094b1b423f821abca94aee8641', 1, 1, '', NULL, '2024-06-28 21:20:32.718', '2024-06-28 21:20:32.718', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('a937d7b648f5ce7c7b4bc0ba92933072', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '新增人员数据', 4, '', NULL, 'sys:people_relation_detail:add', '475c6f94703e4f0f8d898386a5304b64', 1, 1, '', NULL, '2024-06-28 21:20:15.895', '2024-06-28 21:20:15.895', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('f53bca2cfaae884842dd1989f1135cb1', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '删除人员关联', 4, '', NULL, 'sys:people_relation_biz:delete', 'fe29763fa3e84bf1b660aafee668bfd5', 1, 1, '', NULL, '2024-06-28 16:16:19.129', '2024-06-28 16:16:19.129', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('7819ab8be964541bbb800773d5f91382', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '修改人员关联', 4, '', NULL, 'sys:people_relation_biz:edit', '3b932d01226543fbbcc4d488470e6535', 1, 1, '', NULL, '2024-06-28 16:16:00.199', '2024-06-28 16:16:00.199', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('f365d76da94cea50af4ea7042dcb6cb8', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '新增人员关联', 4, '', NULL, 'sys:people_relation_biz:add', 'fcb40c810d2645839870ded3b12a6985', 1, 1, '', NULL, '2024-06-28 16:15:39.192', '2024-06-28 16:15:39.192', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('b0c14a2f6ec3a46b88ae50a05445f4e9', '1', '业务人员关联', 1, '/people_relation', 'flyflow/views/system/people_relation/index', NULL, '6f0b742898ed4c3dae57ed2af5ebe862', 1, 1, 'uv', NULL, '2024-06-28 10:06:05.890', '2024-06-28 16:16:51.151', 0, NULL, 1);

INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107656', '1806857594174107653', '删除人员关联', 4, '', NULL, 'sys:people_relation_biz:delete', 'fe29763fa3e84bf1b660aafee668bfd5', 1, 1, '', NULL, '2024-06-29 09:09:55.415', '2024-06-29 09:09:55.415', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107655', '1806857594174107653', '新增人员关联', 4, '', NULL, 'sys:people_relation_biz:add', 'fcb40c810d2645839870ded3b12a6985', 1, 1, '', NULL, '2024-06-29 09:09:55.410', '2024-06-29 09:09:55.410', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107654', '1806857594174107653', '编辑人员数据', 4, '', NULL, 'sys:people_relation_detail:edit', '6e27f8094b1b423f821abca94aee8641', 1, 1, '', NULL, '2024-06-29 09:09:55.400', '2024-06-29 09:09:55.400', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107653', '1796746735800197122', '业务人员关联', 1, '/people_relation', 'flyflow/views/system/people_relation/index', NULL, '6f0b742898ed4c3dae57ed2af5ebe862', 1, 1, 'uv', NULL, '2024-06-29 09:09:55.394', '2024-06-29 09:09:55.394', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107652', '1806857594174107653', '新增人员数据', 4, '', NULL, 'sys:people_relation_detail:add', '475c6f94703e4f0f8d898386a5304b64', 1, 1, '', NULL, '2024-06-29 09:09:55.389', '2024-06-29 09:09:55.389', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107651', '1806857594174107653', '修改人员关联', 4, '', NULL, 'sys:people_relation_biz:edit', '3b932d01226543fbbcc4d488470e6535', 1, 1, '', NULL, '2024-06-29 09:09:55.359', '2024-06-29 09:09:55.359', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1806857594174107650', '1806857594174107653', '删除人员数据', 4, '', NULL, 'sys:people_relation_detail:delete', 'a5882605c8504ae4bb3d9f30bc1960e6', 1, 1, '', NULL, '2024-06-29 09:09:55.297', '2024-06-29 09:09:55.297', 0, '-1');

INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('1edeafe1d9935ebbf45ab9bf528811a2', 'ROOT', 'fe29763fa3e84bf1b660aafee668bfd5', 0, '2024-06-29 09:09:55.418', '2024-06-29 09:09:55.418', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('63b0dcba109ca6766d8da02642c4c313', 'ROOT', 'fcb40c810d2645839870ded3b12a6985', 0, '2024-06-29 09:09:55.413', '2024-06-29 09:09:55.413', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('34605232c1f9c774316e13c7d6588568', 'ROOT', '6e27f8094b1b423f821abca94aee8641', 0, '2024-06-29 09:09:55.403', '2024-06-29 09:09:55.403', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('362df84b7d537b260a697325a7a3bd0e', 'ROOT', '6f0b742898ed4c3dae57ed2af5ebe862', 0, '2024-06-29 09:09:55.397', '2024-06-29 09:09:55.397', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('2800f7b7d99034ef395bd039a24c01fc', 'ROOT', '475c6f94703e4f0f8d898386a5304b64', 0, '2024-06-29 09:09:55.392', '2024-06-29 09:09:55.392', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('3e5e60b89e9d7e7c2588661207b966ef', 'ROOT', '3b932d01226543fbbcc4d488470e6535', 0, '2024-06-29 09:09:55.362', '2024-06-29 09:09:55.362', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('d026db7bee1762247187f19a82883b5d', 'ROOT', 'a5882605c8504ae4bb3d9f30bc1960e6', 0, '2024-06-29 09:09:55.307', '2024-06-29 09:09:55.307', '-1');

CREATE TABLE `flyflow_people_relation_main` (
                                                `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                                `handle_title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办标题',
                                                `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                `biz_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '业务编码',
                                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                                `join_title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参与标题',
                                                PRIMARY KEY (`id`) USING BTREE,
                                                KEY `idx_id` (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='业务人员关联--人员主表';

CREATE TABLE `flyflow_people_relation_detail` (
                                                  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                  `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                  `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                                  `type_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id或者部门id',
                                                  `contain_children_dept` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否包含下级部门',
                                                  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept',
                                                  `biz_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务类型 参与人 join 经办人 handle',
                                                  `main_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '业务关联编码',
                                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                                  `biz_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '业务编码',
                                                  PRIMARY KEY (`id`) USING BTREE,
                                                  KEY `idx_id` (`id`) USING BTREE,
                                                  KEY `idx_flow_id` (`biz_code`) USING BTREE,
                                                  KEY `idx_process_id` (`biz_type`) USING BTREE,
                                                  KEY `idx_tenant_id` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='业务人员关联具体明细';

CREATE TABLE `flyflow_people_relation_biz` (
                                               `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                               `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                               `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                               `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                               `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '名字',
                                               `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
                                               `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                                               `status` int DEFAULT '1',
                                               `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                               PRIMARY KEY (`id`) USING BTREE,
                                               KEY `idx_id` (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='业务人员关联业务表';
