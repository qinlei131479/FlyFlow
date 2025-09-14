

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
                                                                           PRIMARY KEY (`id`) USING BTREE,
                                                                           KEY `idx_flow_id0914` (`flow_id_col`) USING BTREE,
                                                                           KEY `idx_process_instance_id0914` (`process_instance_id_col`) USING BTREE,
                                                                           KEY `idx_node_id0914` (`node_id_col`) USING BTREE,
                                                                           KEY `idx_tenant_id0914` (`tenant_id`) USING BTREE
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
                                                                      `seal_type_col` int NOT NULL DEFAULT '0' COMMENT '签章类型',
                                                                      `sign_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署之后的文件url',
                                                                      `config_col` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署配置',
                                                                      PRIMARY KEY (`id`) USING BTREE,
                                                                      KEY `idx_flow_id091401` (`flow_id_col`) USING BTREE,
                                                                      KEY `idx_process_instance_id091401` (`process_instance_id_col`) USING BTREE,
                                                                      KEY `idx_user_id091401` (`user_id_col`) USING BTREE,
                                                                      KEY `idx_node_id091401` (`node_id_col`) USING BTREE,
                                                                      KEY `idx_task_id091401` (`task_id_col`) USING BTREE,
                                                                      KEY `idx_tenant_id091401` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户签署合同记录';