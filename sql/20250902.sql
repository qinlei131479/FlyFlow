

ALTER TABLE  `flyflow_user`
    ADD COLUMN `email_col` varchar(255) NULL COMMENT '电子邮箱' AFTER `password_col`;