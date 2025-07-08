
ALTER TABLE  `flyflow_process_form`
DROP COLUMN `props_col`,
ADD COLUMN `content_col` json NOT NULL COMMENT '表单属性' AFTER `flow_id_col`,
ADD COLUMN `required_col` tinyint(1) NULL COMMENT '是否必填' AFTER `content_col`,
ADD COLUMN `sort_index` int NULL COMMENT '排序' AFTER `required_col`;