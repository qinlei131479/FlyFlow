ALTER TABLE  `flyflow_process`
    ADD COLUMN `form_type_col` int NOT NULL DEFAULT 1 COMMENT '表单类型 1 设计表单 2外部表单' AFTER `form_items_pc_col`,
ADD COLUMN `step2_out_form_addr_col` varchar(255) NULL COMMENT 'step2_out_form_addr_col' AFTER `form_type_col`;