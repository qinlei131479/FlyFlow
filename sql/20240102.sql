ALTER TABLE  `dept`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `dept_leader`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `menu`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `role`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `role_menu`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `user`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `user_field`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `user_field_data`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `user_role`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;



ALTER TABLE  `weixin_user`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;
