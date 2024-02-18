ALTER TABLE  `user_role`
    MODIFY COLUMN `user_id` varchar(50) NOT NULL COMMENT '用户id' AFTER `update_time`,
    MODIFY COLUMN `role_id` varchar(50) NOT NULL COMMENT '角色id' AFTER `user_id`;


ALTER TABLE  `role`
    DROP COLUMN `desc`,
    DROP COLUMN `sort`,
    DROP COLUMN `data_scope`;


ALTER TABLE `role_menu`
    MODIFY COLUMN `id` bigint NOT NULL COMMENT 'id' FIRST,
    MODIFY COLUMN `role_id` varchar(50) NOT NULL COMMENT '角色ID' AFTER `id`;
