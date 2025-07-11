
ALTER TABLE  `flyflow_process_instance_record`
    MODIFY COLUMN `name_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名字' AFTER `id`;