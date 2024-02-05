ALTER TABLE  `process`
    ADD COLUMN `form_items_pc` json NOT NULL COMMENT '表单设置内容pc' ;
update process set form_items_pc=form_items;
