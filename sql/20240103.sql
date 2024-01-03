CREATE TABLE `user_cert` (
                             `id` bigint NOT NULL COMMENT 'id',
                             `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                             `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                             `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                             `expire_date` date DEFAULT NULL COMMENT '失效日期',
                             `content` blob COMMENT '证书内容',
                             `password` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '证书密码',
                             PRIMARY KEY (`id`) USING BTREE,
                             KEY `idx_id` (`id`) USING BTREE,
                             KEY `idx_dep_id` (`user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='用户证书';
