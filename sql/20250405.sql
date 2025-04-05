CREATE TABLE `flyflow_message_template_variable` (
                                                     `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                     `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                     `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                                     `name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '变量名称',
                                                     `key_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '变量key',
                                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                                     `type_col` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '类型',
                                                     PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='消息模板-变量';
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969158132789248', 0, '2025-04-05 11:27:28.766', '2025-04-05 11:27:28.766', '发起人', 'startUser.name', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969158157955072', 0, '2025-04-05 11:27:28.773', '2025-04-05 11:27:28.773', '流程名称', 'processInstanceRecord.name', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969252424937472', 0, '2025-04-05 11:27:51.247', '2025-04-05 11:27:51.247', '发起人', 'startUser.name', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969252626264064', 0, '2025-04-05 11:27:51.295', '2025-04-05 11:27:51.295', '流程名称', 'processInstanceRecord.name', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969288613392384', 0, '2025-04-05 11:27:59.876', '2025-04-05 11:27:59.876', '发起人', 'startUser.name', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969288638558208', 0, '2025-04-05 11:27:59.881', '2025-04-05 11:27:59.881', '流程名称', 'processInstanceRecord.name', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969320141975552', 0, '2025-04-05 11:28:07.392', '2025-04-05 11:28:07.392', '流程名称', 'processInstanceRecord.name', 'default', 'ProcessEndAlertStarter');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969384054779904', 0, '2025-04-05 11:28:22.630', '2025-04-05 11:28:22.630', '发起人', 'startUser.name', 'default', 'UrgeTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969384075751424', 0, '2025-04-05 11:28:22.635', '2025-04-05 11:28:22.635', '流程名称', 'processInstanceRecord.name', 'default', 'UrgeTask');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`, `tenant_id`, `type_col`) VALUES ('265969384092528640', 0, '2025-04-05 11:28:22.639', '2025-04-05 11:28:22.639', '催办意见', 'remark', 'default', 'UrgeTask');

CREATE TABLE `flyflow_message_template` (
                                            `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                            `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                            `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                            `title_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标题',
                                            `content_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '内容',
                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                            `type_col` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '类型',
                                            PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='消息模板';
INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`, `tenant_id`, `type_col`) VALUES ('1', 0, '2025-04-04 22:42:39.000', '2025-04-04 22:42:42.000', '『${startUser.name}』提交的『${processInstanceRecord.name}』待您处理', '『${startUser.name}』提交的任务『${processInstanceRecord.name}』需要您来处理，请及时查看', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`, `tenant_id`, `type_col`) VALUES ('2', 0, '2025-04-04 22:59:59.923', '2025-04-04 23:00:23.206', '『${startUser.name}』提交的『${processInstanceRecord.name}』抄送给您', '『${startUser.name}』提交的任务『${processInstanceRecord.name}』抄送给您，请及时查看', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`, `tenant_id`, `type_col`) VALUES ('3', 0, '2025-04-04 23:01:58.000', '2025-04-04 23:02:01.000', '任务超时提醒', '『${startUser.name}』提交给您的的任务『${processInstanceRecord.name}』已超时，请及时处理', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`, `tenant_id`, `type_col`) VALUES ('4', 0, '2025-04-04 23:02:46.000', '2025-04-04 23:02:48.000', '您提交的流程『${processInstanceRecord.name}』已结束', '您发起的流程『${processInstanceRecord.name}』已结束，请查看', 'default', 'ProcessEndAlertStarter');
INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`, `tenant_id`, `type_col`) VALUES ('5', 0, '2025-04-04 23:03:29.000', '2025-04-04 23:03:31.000', '催办任务', '『${startUser.name}』提醒您审批他的『${processInstanceRecord.name}』:『${remark}』', 'default', 'UrgeTask');
