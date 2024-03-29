ALTER TABLE  `process_starter`
    ADD COLUMN `contain_children_dept` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含下级部门' AFTER `type_id`,
    COMMENT = '流程发起人范围';
