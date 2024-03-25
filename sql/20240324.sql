CREATE TABLE `dept_user` (
                             `id` bigint NOT NULL COMMENT '部门id',
                             `dept_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id',
                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                             `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'user_id',
                             `create_time` datetime DEFAULT NULL COMMENT '创建时间',
                             `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                             PRIMARY KEY (`id`) USING BTREE,
                             KEY `idx_id` (`id`) USING BTREE,
                             KEY `idx_parent_id` (`dept_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='部门-主管表';


INSERT INTO  `dept_user` (`id`, `dept_id`, `del_flag`, `user_id`, `create_time`, `update_time`, `tenant_id`)  select id,dept_id,del_flag,id,create_time,update_time,tenant_id from user where del_flag=0;


ALTER TABLE  `process_instance_record`
    ADD COLUMN `main_dept_id` varchar(50) NULL COMMENT '发起人主部门id' AFTER `logo`,
    MODIFY COLUMN `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人的用户id' AFTER `logo`;

update process_instance_record a,`user` b set a.main_dept_id=b.dept_id where a.user_id=b.id and a.main_dept_id is null;

ALTER TABLE  `user`
    DROP COLUMN `dept_id`;
