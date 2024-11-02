INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('1852717692813230081', '5', '同步远程部门数据', 4, '', NULL, 'sys:dept:sync', '979f3f3b325e4a37b29dd5f0c32f105a', 1, 1, '', NULL, '2024-11-02 22:21:34.454', '2024-11-02 22:21:34.454', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('1852718730471464961', '2', '同步远程的用户数据', 4, '', NULL, 'sys:user:sync', 'ce97ba0802af4cbdb6efc08467e7f8ad', 1, 1, '', NULL, '2024-11-02 22:25:41.851', '2024-11-02 22:25:41.851', 0, NULL, 1);
INSERT INTO `flyflow_menu_template` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant`) VALUES ('1852720339846881282', '1', '同步远程数据', 4, '', NULL, 'sys:remote:sync', '454a654df07f43279b6acfaaaad99b50', 1, 1, '', NULL, '2024-11-02 22:32:05.556', '2024-11-02 22:32:05.556', 0, NULL, 1);
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1852717816352260098', '1796746735800197126', '同步远程部门数据', 4, '', NULL, 'sys:dept:sync', '979f3f3b325e4a37b29dd5f0c32f105a', 1, 1, '', NULL, '2024-11-02 22:21:34.454', '2024-11-02 22:32:10.300', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1852718828735619074', '1796746735800197123', '同步远程的用户数据', 4, '', NULL, 'sys:user:sync', 'ce97ba0802af4cbdb6efc08467e7f8ad', 1, 1, '', NULL, '2024-11-02 22:25:41.851', '2024-11-02 22:32:10.304', 0, '-1');
INSERT INTO `flyflow_menu` (`id`, `parent_id`, `name`, `type`, `path`, `component`, `perm`, `unique_id`, `visible`, `sort`, `icon`, `redirect`, `create_time`, `update_time`, `del_flag`, `tenant_id`) VALUES ('1852720359224565762', '1796746735800197122', '同步远程数据', 4, '', NULL, 'sys:remote:sync', '454a654df07f43279b6acfaaaad99b50', 1, 1, '', NULL, '2024-11-02 22:32:10.306', '2024-11-02 22:32:10.306', 0, '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('1852720359740465154', 'ROOT', '454a654df07f43279b6acfaaaad99b50', 0, '2024-11-02 22:32:10.309', '2024-11-02 22:32:10.309', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('1852718830023270401', 'ROOT', 'ce97ba0802af4cbdb6efc08467e7f8ad', 0, '2024-11-02 22:26:05.590', '2024-11-02 22:26:05.590', '-1');
INSERT INTO `flyflow_role_menu` (`id`, `role_id`, `menu_id`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('1852717817639911425', 'ROOT', '979f3f3b325e4a37b29dd5f0c32f105a', 0, '2024-11-02 22:22:04.228', '2024-11-02 22:22:04.228', '-1');


CREATE TABLE `flyflow_process_instance_sequence_record` (
                                                            `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                            `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                            `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                                            `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                            `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                            `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                            `node_name` varchar(305) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字',
                                                            `execution_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id',
                                                            `source_node_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源节点id',
                                                            `branch_index` int DEFAULT NULL COMMENT '如果是分支的则填充顺序',
                                                            `flow_unique_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流转唯一标识',
                                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                            `target_node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '目标节点id',
                                                            PRIMARY KEY (`id`) USING BTREE,
                                                            KEY `idx_id` (`id`) USING BTREE,
                                                            KEY `idx_flow_id` (`flow_id`) USING BTREE,
                                                            KEY `idx_process_instance_id` (`process_instance_id`) USING BTREE,
                                                            KEY `idx_flow_unique_id` (`flow_unique_id`) USING BTREE,
                                                            KEY `idx_node_id` (`node_id`) USING BTREE,
                                                            KEY `idx_tenant_id` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='流程连线记录';
