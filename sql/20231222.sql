ALTER TABLE  `process`
ADD COLUMN `version` varchar(50) NULL COMMENT '版本' ;
ALTER TABLE  `process`
    MODIFY COLUMN `version` int NULL DEFAULT NULL COMMENT '版本' ;
