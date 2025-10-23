
ALTER TABLE  `flyflow_process`
    MODIFY COLUMN `settings_col` text NULL COMMENT '设置项' AFTER `logo_col`;