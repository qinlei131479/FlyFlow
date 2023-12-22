ALTER TABLE  `process`
    ADD COLUMN `is_main` tinyint(1) NULL DEFAULT 0 COMMENT '是否是主流程' AFTER `range_show`,
ADD COLUMN `version` varchar(50) NULL COMMENT '版本' AFTER `is_main`;
ALTER TABLE  `process`
    MODIFY COLUMN `version` int NULL DEFAULT NULL COMMENT '版本' AFTER `is_main`;
