ALTER TABLE  `flyflow_tenant`
    ADD COLUMN `default_external_task_recipient_id_col` varchar(50) NULL COMMENT '默认的外部任务对接人id' AFTER `admin_name_col`,
ADD COLUMN `default_external_task_recipient_content_col` varchar(500) NULL COMMENT '默认的外部任务对接人信息  包括id和姓名' AFTER `default_external_task_recipient_id_col`;


CREATE TABLE `flyflow_external_tenant_config` (
                                                  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                  `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                  `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                  `external_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '外部租户id',
                                                  `status_col` int NOT NULL DEFAULT '0' COMMENT '1启用0禁用',
                                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                  `task_recipient_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '外部任务对接人id',
                                                  `task_recipient_info_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '外部任务对接人信息  包括id和姓名',
                                                  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='外部租户配置';


UPDATE  `flyflow_message_template` SET  `content_col` = '『${currentUser.name}』在流程『${processInstanceRecord.name}』中添加评论:${remark}，请查看' WHERE `id` = '6';
UPDATE  `flyflow_message_template_variable` SET   `key_col` = 'currentUser.name'   WHERE `id` = '11';



INSERT INTO  `flyflow_menu_template` (`id`, `parent_id_col`, `name_col`, `type_col`, `path_col`, `component_col`, `perm_col`, `unique_id_col`, `visible_col`, `sort_col`, `icon_col`, `redirect_col`, `create_time`, `update_time`, `del_flag`, `tenant_id`, `is_tenant_col`, `title_col`) VALUES ('295481154321596416', '1', 'CrossTenant', 1, '/system/cross-tenant', 'system/cross_tenant/index', NULL, '992532e166b5461d8d4e0eb138eab05c', 1, 1, 'flyflow:cross-ring', NULL, '2025-06-25 21:57:36.966', '2025-06-25 21:58:06.114', 0, NULL, 1, '跨租户管理');
INSERT INTO  `flyflow_role_menu` (`id`, `role_id_col`, `menu_id_col`, `del_flag`, `create_time`, `update_time`, `tenant_id`) VALUES ('295481335641358337', 'ROOT', '992532e166b5461d8d4e0eb138eab05c', 0, '2025-06-25 21:58:20.194', '2025-06-25 21:58:20.194', '1');
