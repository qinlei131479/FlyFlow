CREATE TABLE `process_instance_form_value_change_record` (
                                                             `id` bigint NOT NULL COMMENT 'id',
                                                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                             `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                                             `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                                             `form_name` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '表单名',
                                                             `form_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id',
                                                             `form_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '表单类型',
                                                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                                             `flow_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                                             `process_instance_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                                             `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                                             `old_value` longtext COLLATE utf8mb4_general_ci COMMENT '旧值',
                                                             `new_value` longtext COLLATE utf8mb4_general_ci COMMENT '新值',
                                                             PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='流程表单变化记录';
