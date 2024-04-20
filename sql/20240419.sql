ALTER TABLE  `process_instance_node_record`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `data`,
    MODIFY COLUMN `node_name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字' AFTER `node_type`;


ALTER TABLE `process_instance_oper_record`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id' AFTER `flow_id`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id' AFTER `node_name`;
ALTER TABLE `process_sub_process`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `sub_flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '子流程id' AFTER `flow_id`;
ALTER TABLE `process_starter`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`;
ALTER TABLE `process_node_data`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL AFTER `data`;
ALTER TABLE `process_instance_user_copy`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `start_user_id`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id`;
ALTER TABLE `process_instance_record`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id' AFTER `flow_id`,
    MODIFY COLUMN `process_instance_biz_code` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务编码' AFTER `process_instance_id`,
    MODIFY COLUMN `process_instance_biz_key` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务key' AFTER `process_instance_biz_code`,
    MODIFY COLUMN `parent_process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级流程实例id' AFTER `end_time`,
    MODIFY COLUMN `parent_process_node_execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点执行id' AFTER `tenant_id`;
ALTER TABLE `process_instance_form_value_change_record`
    MODIFY COLUMN `form_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '表单id' AFTER `form_name`,
    MODIFY COLUMN `tenant_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `form_type`,
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id`;
ALTER TABLE `process_instance_execution`
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `tenant_id`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id' AFTER `process_instance_id`,
    MODIFY COLUMN `execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id' AFTER `node_id`,
    MODIFY COLUMN `parent_execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级执行id' AFTER `execution_id`,
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `parent_execution_id`;
ALTER TABLE `process_instance_copy`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `start_user_id`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id' AFTER `process_instance_id`;
ALTER TABLE `process_instance_assign_user_record`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `update_time`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id`,
    MODIFY COLUMN `node_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL AFTER `data`,
    MODIFY COLUMN `execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id' AFTER `end_time`,
    MODIFY COLUMN `task_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id' AFTER `execution_id`,
    MODIFY COLUMN `flow_unique_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识' AFTER `local_data`,
    MODIFY COLUMN `parent_execution_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点执行id' AFTER `auto`;
ALTER TABLE `process_form`
    MODIFY COLUMN `unique_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程唯一id' AFTER `update_time`,
    MODIFY COLUMN `form_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '表单id' AFTER `form_name`,
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`;
ALTER TABLE `process`
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '表单ID' AFTER `update_time`,
    MODIFY COLUMN `unique_id` varchar(150) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id' AFTER `admin_id`;
ALTER TABLE `message`
    MODIFY COLUMN `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型' AFTER `update_time`,
    MODIFY COLUMN `biz_unique_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务唯一id' AFTER `user_id`,
    MODIFY COLUMN `flow_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `title`,
    MODIFY COLUMN `process_instance_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id`;
