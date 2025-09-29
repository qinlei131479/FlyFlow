INSERT INTO `flyflow_message_template` (`id`, `del_flag`, `create_time`, `update_time`, `title_col`, `content_col`,
                                        `tenant_id`, `type_col`)
VALUES ('6', 0, '2025-05-14 23:04:32.201', '2025-05-14 23:04:32.201', '您收到一条新的评论',
        '『${startUser.name}』在流程『${processInstanceRecord.name}』中添加评论:${remark}，请查看', 'default',
        'ProcessComment');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`,
                                                 `tenant_id`, `type_col`)
VALUES ('11', 0, '2025-05-14 23:04:32.352', '2025-05-14 23:04:32.352', '评论人', 'startUser.name', 'default',
        'ProcessComment');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`,
                                                 `tenant_id`, `type_col`)
VALUES ('12', 0, '2025-05-14 23:04:32.385', '2025-05-14 23:04:32.385', '流程名称', 'processInstanceRecord.name',
        'default', 'ProcessComment');
INSERT INTO `flyflow_message_template_variable` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `key_col`,
                                                 `tenant_id`, `type_col`)
VALUES ('13', 0, '2025-05-14 23:04:32.409', '2025-05-14 23:04:32.409', '评论内容', 'remark', 'default',
        'ProcessComment');
