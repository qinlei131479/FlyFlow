ALTER TABLE  `flyflow_process_instance_oper_record`
    MODIFY COLUMN `image_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片列表' AFTER `oper_desc_col`,
    ADD COLUMN `sign_url_col` varchar(500) NULL COMMENT '签名的url' AFTER `image_list_col`,
    MODIFY COLUMN `file_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文件列表' AFTER `image_list_col`;
ALTER TABLE  `flyflow_process_instance_oper_record`
    ADD COLUMN `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id' AFTER `tenant_id`;
UPDATE flyflow_menu_template
SET sort_col = 100
WHERE
    id = '966';
