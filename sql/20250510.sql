CREATE TABLE `flyflow_process_instance_comment`
(
    `id`                      varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
    `parent_id_col`           varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '回复的上级id',
    `parent_user_id_col`      varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '回复的上级用户id',
    `user_id_col`             varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
    `del_flag`                tinyint(1) NOT NULL COMMENT '逻辑删除字段',
    `create_time`             datetime(3) NOT NULL COMMENT '创建时间',
    `update_time`             datetime(3) DEFAULT NULL COMMENT '更新时间',
    `flow_id_col`             varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '流程id',
    `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '流程实例id',
    `content_col`             varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '评论',
    `image_list_col`          text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '图片列表',
    `file_list_col`           text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文件列表',
    `tenant_id`               varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
    PRIMARY KEY (`id`) USING BTREE,
    KEY                       `idx_user_id13` (`user_id_col`) USING BTREE,
    KEY                       `idx_flow_id13` (`flow_id_col`) USING BTREE,
    KEY                       `idx_process_instance_id13` (`process_instance_id_col`) USING BTREE,
    KEY                       `idx_tenant_id13` (`tenant_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='流程评论';