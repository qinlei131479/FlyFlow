ALTER TABLE `flyflow_dict_type`
    ADD COLUMN `data_type` varchar(50) CHARACTER SET utf8mb4 NOT NULL DEFAULT 'list' COMMENT '数据类型 普通列表list  树形tree'
        AFTER `tenant_id`;
ALTER TABLE  `flyflow_dict`
    MODIFY COLUMN `value` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典值' AFTER `type_code`,
    ADD COLUMN `parent_value` varchar(50) NULL COMMENT '上级字典' AFTER `sort`;
