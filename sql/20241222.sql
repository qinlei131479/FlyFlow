ALTER TABLE  `flyflow_user`
    ADD COLUMN `is_fs_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是飞书账号，只有飞书账号才会给飞书发消息' AFTER `tenant_id`,
    ADD COLUMN `is_dd_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是钉钉账号' AFTER `is_fs_account_col`,
    ADD COLUMN `is_qw_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是企微账号' AFTER `is_dd_account_col`;
