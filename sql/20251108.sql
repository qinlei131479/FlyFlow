ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `main_node_unique_id_col` varchar(150) NULL COMMENT '业务主节点唯一id' AFTER `main_node_id_col`;
ALTER TABLE  `flyflow_process_instance_assign_user_record`
    ADD COLUMN `main_node_unique_id_col` varchar(150) NULL COMMENT '业务主节点唯一id' AFTER `node_unique_id_col`;
ALTER TABLE  `flyflow_process_instance_assign_user_record`
    ADD COLUMN `main_node_id_col` varchar(150) NULL COMMENT '业务主节点id' AFTER `node_unique_id_col`;


ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `start_end_main_node_type_col` int(11) NULL COMMENT '开始结束节点类型  1 开始节点 2结束节点' AFTER `main_node_id_col`;




ALTER TABLE  `flyflow_process_instance_assign_user_exception_record`
    ADD COLUMN `main_node_unique_id_col` varchar(150) NULL COMMENT '业务主节点唯一id' AFTER `node_unique_id_col`;
ALTER TABLE  `flyflow_process_instance_assign_user_exception_record`
    ADD COLUMN `main_node_id_col` varchar(150) NULL COMMENT '业务主节点id' AFTER `node_unique_id_col`;

ALTER TABLE  `flyflow_process_instance_oper_record`
    ADD COLUMN `main_node_id_col` varchar(150) NULL COMMENT '业务主节点id' AFTER `node_id_col`;


ALTER TABLE  `flyflow_process_instance_node_record`
    ADD COLUMN `approve_result_col` int NULL COMMENT '审批结果 1通过2拒绝' AFTER `main_node_unique_id_col`;



ALTER TABLE  `flyflow_process_form`
DROP COLUMN `required_col`;
