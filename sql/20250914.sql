

CREATE TABLE `flyflow_process_instance_sign_contract_node_file_record` (
                                                                           `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                           `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                           `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                           `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                           `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                           `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                           `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                           `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                           `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                           `file_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署之后的文件url',
                                                                           `file_name_col` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名称',
                                                                           PRIMARY KEY (`id`) USING BTREE,
                                                                           KEY `idx_flow_id092301` (`flow_id_col`) USING BTREE,
                                                                           KEY `idx_process_instance_id092301` (`process_instance_id_col`) USING BTREE,
                                                                           KEY `idx_node_id092301` (`node_id_col`) USING BTREE,
                                                                           KEY `idx_tenant_id092301` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='签署合同节点下的文件记录';

CREATE TABLE `flyflow_process_instance_sign_contract_user_record` (
                                                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                      `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                      `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                      `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                      `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                      `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                                      `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT ' 任务id',
                                                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                      `sign_result_col` int NOT NULL COMMENT '签署结果  1未签署2已签署3拒签4签署中',
                                                                      `seal_type_col` varchar(50) COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '签章类型',
                                                                      `sign_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署之后的文件url',
                                                                      `config_col` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署配置',
                                                                      PRIMARY KEY (`id`) USING BTREE,
                                                                      KEY `idx_flow_id092302` (`flow_id_col`) USING BTREE,
                                                                      KEY `idx_process_instance_id092302` (`process_instance_id_col`) USING BTREE,
                                                                      KEY `idx_user_id092302` (`user_id_col`) USING BTREE,
                                                                      KEY `idx_node_id092302` (`node_id_col`) USING BTREE,
                                                                      KEY `idx_task_id092302` (`task_id_col`) USING BTREE,
                                                                      KEY `idx_tenant_id092302` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户签署合同记录';

CREATE TABLE `flyflow_corp_cert` (
                                     `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                     `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                     `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                     `seal_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章类型',
                                     `corp_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '企业名称',
                                     `admin_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章管理员id',
                                     `admin_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章管理员id',
                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                     `top_text_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '印章顶部文字',
                                     `middle_text_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '印章中间文字',
                                     `cert_subject_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书主题',
                                     `cert_password_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书密码',
                                     `unique_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书唯一编码',
                                     `cert_sn_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书序列化',
                                     `pfx_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件内容',
                                     `effect_start_time_col` datetime NOT NULL COMMENT '证书生效开始日期',
                                     `effect_end_time_col` datetime NOT NULL COMMENT '证书生效结束日期',
                                     `url_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章图片地址',
                                     `type_col` int NOT NULL DEFAULT '1' COMMENT '1生成2上传',
                                     PRIMARY KEY (`id`,`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='企业签章';

CREATE TABLE `flyflow_personal_cert` (
                                         `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                         `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                         `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                         `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                         `cert_subject_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书主题',
                                         `cert_password_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书密码',
                                         `unique_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书唯一编码',
                                         `cert_sn_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书序列化',
                                         `pfx_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件内容',
                                         `effect_start_time_col` datetime NOT NULL COMMENT '证书生效开始日期',
                                         `effect_end_time_col` datetime NOT NULL COMMENT '证书生效结束日期',
                                         PRIMARY KEY (`id`,`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='个人签章证书';
INSERT INTO  `flyflow_dict_type` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `remark_col`, `code_col`, `status_col`, `tenant_id`, `data_type_col`) VALUES ('326980349133971456', 0, '2025-09-20 20:04:10.235', '2025-09-20 20:04:10.235', '印章类型', '系统默认', 'SealType', 1, '1', 'list');

INSERT INTO  `flyflow_dict` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `remark_col`, `status_col`, `tenant_id`, `type_code_col`, `value_col`, `sort_col`, `parent_value_col`) VALUES ('326980430541217792', 0, '2025-09-20 20:04:29.643', '2025-09-20 20:04:29.643', '公章', NULL, 1, '1', 'SealType', 'gz', 1, NULL);


INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`, `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`, `title_col`) VALUES ('328082480486232064', '325772356220448768', 'FinishedContract', 1, '/contract/finished', 'contract/finished/index', NULL, '1533752c18f04bbfaa5e123a45d5d485', 1, 1, 'flyflow:edit-one', NULL, '2025-09-23 21:03:38.825', '2025-09-23 21:03:38.825', 0, NULL, 1, '已签署合同');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`, `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`, `title_col`) VALUES ('325772613922680832', '325772356220448768', 'ContractSeal', 1, '/contract/seal', 'contract/seal/index', NULL, '4720fe23115c4ce29b56a6438490669c', 1, 1, 'flyflow:seal', NULL, '2025-09-17 12:05:03.721', '2025-09-23 21:08:03.379', 0, NULL, 1, '印章管理');
INSERT INTO `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`, `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`, `title_col`) VALUES ('325772356220448768', '0', '', 2, '/contract', 'Layout', NULL, 'cc0d28de9a30463ab61d40a3aa614678', 1, 1, 'flyflow:dianziqian', NULL, '2025-09-17 12:04:02.280', '2025-09-17 12:04:02.280', 0, NULL, 1, '合同管理');


CREATE TABLE `flyflow_process_instance_sign_contract_record` (
                                                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                 `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                 `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                 `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                 `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                 `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                 `file_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署之后的文件url',
                                                                 `file_name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件名称',
                                                                 `sign_start_time_col` datetime DEFAULT NULL COMMENT '签署开始时间',
                                                                 `sign_end_time_col` datetime DEFAULT NULL COMMENT '签署结束时间',
                                                                 PRIMARY KEY (`id`) USING BTREE,
                                                                 KEY `idx_flow_id092303` (`flow_id_col`) USING BTREE,
                                                                 KEY `idx_process_instance_id092303` (`process_instance_id_col`) USING BTREE,
                                                                 KEY `idx_node_id092303` (`node_id_col`) USING BTREE,
                                                                 KEY `idx_tenant_id092303` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='合同记录';

INSERT INTO  `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('328464009882865664', 'ROOT', 'cc0d28de9a30463ab61d40a3aa614678', 0, '2025-09-24 22:19:42.522', '2025-09-24 22:19:42.522', '1');
INSERT INTO  `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('328464009887059968', 'ROOT', '4720fe23115c4ce29b56a6438490669c', 0, '2025-09-24 22:19:42.523', '2025-09-24 22:19:42.523', '1');
INSERT INTO  `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('328464009891254272', 'ROOT', '1533752c18f04bbfaa5e123a45d5d485', 0, '2025-09-24 22:19:42.524', '2025-09-24 22:19:42.524', '1');
