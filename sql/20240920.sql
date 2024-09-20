ALTER TABLE `flyflow_user`
    MODIFY COLUMN `status` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' ;

ALTER TABLE `flyflow_tenant`
    MODIFY COLUMN `status` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' ;

ALTER TABLE `flyflow_role`
    MODIFY COLUMN `status` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' ;
ALTER TABLE  `flyflow_process_instance_record`
    MODIFY COLUMN `status` int NULL DEFAULT 1 COMMENT '状态1进行中2已结束3已撤销' AFTER `group_name`,
    MODIFY COLUMN `process` json NULL COMMENT '流程实例流程图' AFTER `parent_process_instance_id`,
    MODIFY COLUMN `result` int NULL DEFAULT NULL COMMENT '结果1同意2拒绝3撤销' AFTER `process`;
ALTER TABLE `flyflow_process_instance_node_record`
    MODIFY COLUMN `status` int NOT NULL COMMENT '节点状态0未开始1进行中2已结束3已撤销' AFTER `node_name`;
ALTER TABLE `flyflow_post`
    MODIFY COLUMN `status` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `key`;
ALTER TABLE `flyflow_people_relation_biz`
    MODIFY COLUMN `status` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `code`;
ALTER TABLE `flyflow_label_group`
    MODIFY COLUMN `status` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `key`;
ALTER TABLE `flyflow_dict_type`
    MODIFY COLUMN `status` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `code`;
ALTER TABLE `flyflow_dept`
    MODIFY COLUMN `sort` int NOT NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `status`;
