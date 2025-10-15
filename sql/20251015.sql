ALTER TABLE  `flyflow_process`
    CHANGE COLUMN `process_col` `content_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程设置内容' AFTER `form_items_col`;

ALTER TABLE `flyflow_process_instance_record`
    CHANGE COLUMN `process_col` `content_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '流程实例流程图' AFTER `parent_process_instance_id_col`;