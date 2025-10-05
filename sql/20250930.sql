ALTER TABLE `flyflow_process_instance_assign_user_exception_record`
DROP COLUMN `flow_unique_id_col`;
ALTER TABLE `flyflow_process_instance_assign_user_record`
DROP COLUMN `flow_unique_id_col`;
ALTER TABLE `flyflow_process_instance_node_record`
DROP COLUMN `flow_unique_id_col`;

ALTER TABLE  `flyflow_api_log`
    CHANGE COLUMN `flow_unique_id_col` `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程唯一标识' AFTER `task_id_col`;



ALTER TABLE  `flyflow_process_instance_copy`
    CHANGE COLUMN `execution_id_col` `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id' AFTER `tenant_id`;


ALTER TABLE `flyflow_process_instance_assign_user_exception_record`
DROP COLUMN `parent_execution_id_col`,
MODIFY COLUMN `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id' AFTER `node_id_col`;



ALTER TABLE `flyflow_process_instance_assign_user_record`
DROP COLUMN `execution_id_col`,
DROP COLUMN `parent_execution_id_col`,
MODIFY COLUMN `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id' AFTER `node_id_col`;



ALTER TABLE `flyflow_process_instance_assign_user_exception_record`
    MODIFY COLUMN `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id' AFTER `node_id_col`;


ALTER TABLE `flyflow_process_instance_node_record`
DROP COLUMN `execution_id_col`,
MODIFY COLUMN `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id' AFTER `node_id_col`;


ALTER TABLE `flyflow_process_instance_record`
    CHANGE COLUMN `parent_process_node_execution_id_col` `parent_process_node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点唯一id' AFTER `tenant_id`;




ALTER TABLE  `flyflow_process_instance_oper_record`
    ADD COLUMN `contract_url_col` varchar(255) NULL COMMENT '签署合同的url' AFTER `task_id_col`,
ADD COLUMN `title_col` varchar(50) NULL COMMENT '标题' AFTER `contract_url_col`;


ALTER TABLE  `flyflow_process`
    MODIFY COLUMN `form_items_col` text NOT NULL COMMENT '表单设置内容' AFTER `group_id_col`,
    MODIFY COLUMN `process_col` text NOT NULL COMMENT '流程设置内容' AFTER `form_items_col`,
    MODIFY COLUMN `form_items_pc_col` text NOT NULL COMMENT '表单设置内容pc' AFTER `tenant_id`;


ALTER TABLE  `flyflow_process_instance_record`
    MODIFY COLUMN `process_col` text NULL COMMENT '流程实例流程图' AFTER `parent_process_instance_id_col`;



ALTER TABLE  `flyflow_process_form`
    MODIFY COLUMN `content_col` text NOT NULL COMMENT '表单属性' AFTER `flow_id_col`;




