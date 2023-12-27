CREATE TABLE `dept_leader` (
                               `id` bigint NOT NULL COMMENT '部门id',
                               `dept_id` varchar(50) COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id',
                               `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                               `user_id` varchar(50) COLLATE utf8mb4_general_ci NOT NULL COMMENT '主管user_id',
                               `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                               `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (`id`) USING BTREE,
                               KEY `idx_id` (`id`) USING BTREE,
                               KEY `idx_parent_id` (`dept_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='部门-主管表';

INSERT into dept_leader select id,id,0,leader_user_id,NOW(),now() from dept where del_flag=0;
ALTER TABLE  `dept`
DROP COLUMN `leader_user_id`;


CREATE TABLE `process_main` (
                                `id` bigint NOT NULL COMMENT 'id',
                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                                `update_time` datetime DEFAULT NULL COMMENT '更新时间',
                                `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                                `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置',
                                `group_id` bigint NOT NULL COMMENT '分组ID',
                                `sort` int NOT NULL,
                                `unique_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '唯一性id',
                                `range_show` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '范围描述显示',
                                PRIMARY KEY (`id`) USING BTREE,
                                KEY `idx_id` (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='流程主表';

insert into process_main select id,0,now(),now(),name,logo,group_id,sort,unique_id,range_show from process where
                                                                                                               del_flag=0 and is_hidden=0;
