CREATE TABLE `flyflow_dict` (
                                `id` bigint NOT NULL COMMENT 'id',
                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '名字',
                                `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
                                `status` int DEFAULT '1' COMMENT '状态',
                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                `type_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '字典类型编码',
                                `value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '字典值',
                                `sort` int DEFAULT '1' COMMENT '排序',
                                PRIMARY KEY (`id`) USING BTREE,
                                KEY `idx_id` (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='字典数据';
CREATE TABLE `flyflow_dict_type` (
                                     `id` bigint NOT NULL COMMENT 'id',
                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                     `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                     `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                     `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '名字',
                                     `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
                                     `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
                                     `status` int DEFAULT '1',
                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                     PRIMARY KEY (`id`) USING BTREE,
                                     KEY `idx_id` (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='字典类型';
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800814900041699329, 1, '字典管理', 1, 'dict', 'flyflow/views/system/dict/index', NULL, 'c6c64d94f6b441f48268db1bec946ecf', 1, 1, 'dict', NULL, '2024-06-12 16:58:24', '2024-06-12 16:58:24', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815084578492417, 1800814900041699329, '字典类型新增', 4, '', NULL, 'sys:dict_type:add', '63ff96be35f64f0bbfa78af3ed1dcc7c', 1, 1, '', NULL, '2024-06-12 16:59:08', '2024-06-12 16:59:08', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815180401561602, 1800814900041699329, '字典类型编辑', 4, '', NULL, 'sys:dict_type:edit', '4a3a8d4feec841e2b41a2cd21040bd7e', 1, 1, '', NULL, '2024-06-12 16:59:31', '2024-06-12 16:59:31', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815284697124865, 1800814900041699329, '字典类型删除', 4, '', NULL, 'sys:dict_type:delete', 'c70425a044994d5e9aee94ba4f2ff52e', 1, 1, '', NULL, '2024-06-12 16:59:56', '2024-06-12 17:00:27', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815374417481729, 1800814900041699329, '字典数据新增', 4, '', NULL, 'sys:dict:add', 'ecaef2b6b483491faffa8f9d6481612d', 1, 1, '', NULL, '2024-06-12 17:00:17', '2024-06-12 17:00:17', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815503383941121, 1800814900041699329, '字典数据编辑', 4, '', NULL, 'sys:dict:edit', '21ecea19099e4e349482335b502cf581', 1, 1, '', NULL, '2024-06-12 17:00:48', '2024-06-12 17:00:48', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES (1800815578562646018, 1800814900041699329, '字典数据删除', 4, '', NULL, 'sys:dict:delete', '4c68ec4ee5b94e2f862c4ec588a31b72', 1, 1, '', NULL, '2024-06-12 17:01:06', '2024-06-12 17:01:06', 0, NULL, 1);
