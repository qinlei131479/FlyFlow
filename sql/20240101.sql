ALTER TABLE  `process`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;

ALTER TABLE  `process_group`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id';

ALTER TABLE  `message`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_assign_user_record`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_copy`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_execution`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_oper_record`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_node_record`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;

ALTER TABLE  `process_instance_record`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;


ALTER TABLE  `process_instance_user_copy`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `process_main`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `process_node_data`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `process_starter`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `process_sub_process`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;




ALTER TABLE  `signature_record`
    ADD COLUMN `tenant_id` varchar(100) NULL COMMENT '租户id' ;
