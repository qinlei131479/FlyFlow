
ALTER TABLE `flyflow_user_role`
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `update_time`,
    CHANGE COLUMN `role_id` `role_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id' AFTER `user_id_col`;

ALTER TABLE `flyflow_user_post`
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `update_time`,
    CHANGE COLUMN `post_id` `post_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位id' AFTER `user_id_col`;



ALTER TABLE `flyflow_user_label`

    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `update_time`,
    CHANGE COLUMN `label_key` `label_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签key' AFTER `user_id_col`,
    CHANGE COLUMN `label_group_key` `label_group_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签组key' AFTER `tenant_id`,
    CHANGE COLUMN `query_label_key` `query_label_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签查询key' AFTER `label_group_key_col`;
ALTER TABLE `flyflow_user_post`
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `post_id_col`;
ALTER TABLE `flyflow_user_role`

    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `role_id_col`;


ALTER TABLE `flyflow_user_field_data`
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `id`,
    CHANGE COLUMN `data` `data_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT
        NULL COMMENT '数据' AFTER `update_time`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段' AFTER `data_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `key_col`;

ALTER TABLE `flyflow_user_field`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名' AFTER `id`,
    CHANGE COLUMN `type` `type_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT
        '字段类型' AFTER `update_time`,
    CHANGE COLUMN `required` `required_col` tinyint(1) NOT NULL COMMENT '是否必填' AFTER `type_col`,
    CHANGE COLUMN `props` `props_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置json字符串' AFTER `required_col`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段' AFTER `props_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `key_col`;

ALTER TABLE `flyflow_user_cert`
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `id`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `update_time`,
    CHANGE COLUMN `expire_date` `expire_date_col` date NULL DEFAULT NULL COMMENT '失效日期' AFTER `tenant_id`,
    CHANGE COLUMN `content` `content_col` blob NULL COMMENT '证书内容' AFTER `expire_date_col`,
    CHANGE COLUMN `password` `password_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证书密码' AFTER `content_col`;

ALTER TABLE `flyflow_user`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名' AFTER `id`,
    CHANGE COLUMN `pinyin` `pinyin_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音  全拼' AFTER `name_col`,
    CHANGE COLUMN `py` `py_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音, 首字母缩写' AFTER `pinyin_col`,
    CHANGE COLUMN `avatar_url` `avatar_url_col` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像url' AFTER `py_col`,
    CHANGE COLUMN `password` `password_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '登录密码' AFTER `update_time`,
    CHANGE COLUMN `phone` `phone_col` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号' AFTER `password_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' AFTER `phone_col`,
    CHANGE COLUMN `parent_id` `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '直属领导id' AFTER `status_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `parent_id_col`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;

ALTER TABLE `flyflow_tenant`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `admin_id` `admin_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员id' AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' AFTER `admin_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`,
    CHANGE COLUMN `admin_phone` `admin_phone_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员手机号' AFTER `tenant_id`,
    CHANGE COLUMN `admin_name` `admin_name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员姓名' AFTER `admin_phone_col`;

ALTER TABLE `flyflow_signature_record`
    CHANGE COLUMN `url` `url_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT
        '图片地址' AFTER `update_time`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `url_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `user_id_col`;

ALTER TABLE `flyflow_role_menu`
    CHANGE COLUMN `role_id` `role_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色ID' AFTER `id`,
    CHANGE COLUMN `menu_id` `menu_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单ID' AFTER `role_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `update_time`;
ALTER TABLE `flyflow_role`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '角色名字' AFTER `update_time`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用' AFTER `key_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;
ALTER TABLE `flyflow_process_sub_process`
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `sub_flow_id` `sub_flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '子流程id' AFTER `flow_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `sub_flow_id_col`;
ALTER TABLE `flyflow_process_starter`
    CHANGE COLUMN `type_id` `type_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '用户id或者部门id' AFTER `update_time`,
    CHANGE COLUMN `contain_children_dept` `contain_children_dept_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含下级部门' AFTER `type_id_col`,
    CHANGE COLUMN `type` `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept' AFTER `contain_children_dept_col`,
    CHANGE COLUMN `process_id` `process_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程表id' AFTER `type_col`,
    CHANGE COLUMN `data` `data_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据' AFTER `process_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `data_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`;

ALTER TABLE `flyflow_process_main`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT
        '表单名称' AFTER `update_time`,
    CHANGE COLUMN `logo` `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置' AFTER `name_col`,
    CHANGE COLUMN `group_id` `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组ID' AFTER `logo_col`,
    CHANGE COLUMN `sort` `sort_col` int NOT NULL AFTER `group_id_col`,
    CHANGE COLUMN `unique_id` `unique_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id' AFTER `sort_col`,
    CHANGE COLUMN `range_show` `range_show_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示' AFTER `unique_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `range_show_col`;
ALTER TABLE `flyflow_process_instance_user_copy`
    CHANGE COLUMN `start_user_id` `start_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci
        NOT NULL COMMENT '发起人' AFTER `update_time`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `start_user_id_col`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `group_id` `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组id' AFTER `process_instance_id_col`,
    CHANGE COLUMN `group_name` `group_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称' AFTER `group_id_col`,
    CHANGE COLUMN `process_name` `process_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称' AFTER `group_name_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id' AFTER `process_name_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `user_id_col`;

ALTER TABLE `flyflow_process_instance_sequence_record`
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `process_instance_id_col`,
    CHANGE COLUMN `node_name` `node_name_col` varchar(305) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字' AFTER `node_id_col`,
    CHANGE COLUMN `execution_id` `execution_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id' AFTER `node_name_col`,
    CHANGE COLUMN `source_node_id` `source_node_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源节点id' AFTER `execution_id_col`,
    CHANGE COLUMN `branch_index` `branch_index_col` int NULL DEFAULT NULL COMMENT '如果是分支的则填充顺序' AFTER `source_node_id_col`,
    CHANGE COLUMN `flow_unique_id` `flow_unique_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流转唯一标识' AFTER `branch_index_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id' AFTER `flow_unique_id_col`,
    CHANGE COLUMN `target_node_id` `target_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '目标节点id' AFTER `tenant_id`;

ALTER TABLE `flyflow_process_instance_record`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名字' AFTER `id`,
    CHANGE COLUMN `logo` `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '头像' AFTER `name_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人的用户id' AFTER `logo_col`,
    CHANGE COLUMN `main_dept_id` `main_dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发起人主部门id' AFTER `user_id_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT
        NULL COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `process_instance_biz_code` `process_instance_biz_code_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务编码' AFTER `process_instance_id_col`,
    CHANGE COLUMN `process_instance_biz_key` `process_instance_biz_key_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务key' AFTER `process_instance_biz_code_col`,
    CHANGE COLUMN `suspend` `suspend_col` tinyint(1) NULL DEFAULT 0 COMMENT '是否挂起了' AFTER `process_instance_biz_key_col`,
    CHANGE COLUMN `form_data` `form_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据' AFTER `suspend_col`,
    CHANGE COLUMN `group_id` `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组id' AFTER `form_data_col`,
    CHANGE COLUMN `group_name` `group_name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名称' AFTER `group_id_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '状态1进行中2已结束3已撤销' AFTER `group_name_col`,
    CHANGE COLUMN `end_time` `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间' AFTER `status_col`,
    CHANGE COLUMN `parent_process_instance_id` `parent_process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级流程实例id' AFTER `end_time_col`,
    CHANGE COLUMN `process` `process_col` json NULL COMMENT '流程实例流程图' AFTER `parent_process_instance_id_col`,
    CHANGE COLUMN `result` `result_col` int NULL DEFAULT NULL COMMENT '结果1同意2拒绝3撤销' AFTER `process_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `result_col`,
    CHANGE COLUMN `parent_process_node_execution_id` `parent_process_node_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点执行id' AFTER `tenant_id`;

ALTER TABLE `flyflow_process_instance_oper_record`
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `id`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT
        NULL COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id' AFTER `flow_id_col`,
    CHANGE COLUMN `node_name` `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点名称' AFTER `node_id_col`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id' AFTER `node_name_col`,
    CHANGE COLUMN `comment` `comment_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论' AFTER `process_instance_id_col`,
    CHANGE COLUMN `oper_type` `oper_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型' AFTER `comment_col`,
    CHANGE COLUMN `oper_desc` `oper_desc_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作描述' AFTER `oper_type_col`,
    CHANGE COLUMN `image_list` `image_list_col` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片列表' AFTER `oper_desc_col`,
    CHANGE COLUMN `file_list` `file_list_col` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件列表' AFTER `image_list_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `file_list_col`;

ALTER TABLE `flyflow_process_instance_node_record`
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `data` `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据' AFTER `process_instance_id_col`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `data_col`,
    CHANGE COLUMN `node_type` `node_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点类型' AFTER `node_id_col`,
    CHANGE COLUMN `node_name` `node_name_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字' AFTER `node_type_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL COMMENT '节点状态0未开始1进行中2已结束3已撤销' AFTER `node_name_col`,
    CHANGE COLUMN `auto_jump_to_node_id` `auto_jump_to_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '要自动跳到的节点--现在只针对驳回后的审批通过' AFTER `status_col`,
    CHANGE COLUMN `start_time` `start_time_col` datetime NOT NULL COMMENT '开始时间' AFTER `auto_jump_to_node_id_col`,
    CHANGE COLUMN `end_time` `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间' AFTER `start_time_col`,
    CHANGE COLUMN `execution_id` `execution_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id' AFTER `end_time_col`,
    CHANGE COLUMN `parent_node_id` `parent_node_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一层级id' AFTER `execution_id_col`,
    CHANGE COLUMN `flow_unique_id` `flow_unique_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识' AFTER `parent_node_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `flow_unique_id_col`;

ALTER TABLE `flyflow_process_instance_form_value_change_record`
    CHANGE COLUMN `form_name` `form_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '表单名' AFTER `update_time`,
    CHANGE COLUMN `form_id` `form_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id' AFTER `form_name_col`,
    CHANGE COLUMN `form_type` `form_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型' AFTER `form_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `form_type_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id' AFTER `process_instance_id_col`,
    CHANGE COLUMN `old_value` `old_value_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '旧值' AFTER `user_id_col`,
    CHANGE COLUMN `new_value` `new_value_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '新值' AFTER `old_value_col`;
ALTER TABLE `flyflow_process_instance_execution`
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `update_time`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `tenant_id`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id' AFTER `process_instance_id_col`,
    CHANGE COLUMN `execution_id` `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id' AFTER `node_id_col`,
    CHANGE COLUMN `parent_execution_id` `parent_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级执行id' AFTER `execution_id_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `parent_execution_id_col`;
ALTER TABLE `flyflow_process_instance_copy`
    CHANGE COLUMN `start_time` `start_time_col` datetime NOT NULL COMMENT ' 流程发起时间' AFTER `update_time`,
    CHANGE COLUMN `node_time` `node_time_col` datetime NOT NULL COMMENT '当前节点时间' AFTER `start_time_col`,
    CHANGE COLUMN `start_user_id` `start_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人' AFTER `node_time_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `start_user_id_col`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id' AFTER `process_instance_id_col`,
    CHANGE COLUMN `group_id` `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组id' AFTER `node_id_col`,
    CHANGE COLUMN `group_name` `group_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称' AFTER `group_id_col`,
    CHANGE COLUMN `process_name` `process_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称' AFTER `group_name_col`,
    CHANGE COLUMN `node_name` `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点 名称' AFTER `process_name_col`,
    CHANGE COLUMN `form_data` `form_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单数据' AFTER `node_name_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id' AFTER `form_data_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `user_id_col`,
    CHANGE COLUMN `execution_id` `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id' AFTER `tenant_id`;
ALTER TABLE `flyflow_process_instance_assign_user_record`
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '流程id' AFTER `update_time`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `data` `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据' AFTER `process_instance_id_col`,
    CHANGE COLUMN `node_id` `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `data_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id' AFTER `node_id_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL COMMENT '节点状态' AFTER `user_id_col`,
    CHANGE COLUMN `start_time` `start_time_col` datetime NOT NULL COMMENT '开始时间' AFTER `status_col`,
    CHANGE COLUMN `end_time` `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间' AFTER `start_time_col`,
    CHANGE COLUMN `execution_id` `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id' AFTER `end_time_col`,
    CHANGE COLUMN `task_id` `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id' AFTER `execution_id_col`,
    CHANGE COLUMN `approve_desc` `approve_desc_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见' AFTER `task_id_col`,
    CHANGE COLUMN `node_name` `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 节点名称' AFTER `approve_desc_col`,
    CHANGE COLUMN `task_type` `task_type_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型' AFTER `node_name_col`,
    CHANGE COLUMN `local_data` `local_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单本地数据' AFTER `task_type_col`,
    CHANGE COLUMN `flow_unique_id` `flow_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识' AFTER `local_data_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `flow_unique_id_col`,
    CHANGE COLUMN `auto` `auto_col` tinyint(1) NULL DEFAULT 0 COMMENT '是否是自动完成' AFTER `tenant_id`,
    CHANGE COLUMN `parent_execution_id` `parent_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点执行id' AFTER `auto_col`;

ALTER TABLE `flyflow_process_group`
    CHANGE COLUMN `group_name` `group_name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '分组名' AFTER `update_time`,
    CHANGE COLUMN `sort` `sort_col` int NOT NULL DEFAULT 0 COMMENT '排序' AFTER `group_name_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `sort_col`;

ALTER TABLE `flyflow_process_form`
    CHANGE COLUMN `unique_id` `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        DEFAULT '' COMMENT '流程唯一id' AFTER `update_time`,
    CHANGE COLUMN `form_name` `form_name_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称' AFTER `unique_id_col`,
    CHANGE COLUMN `form_id` `form_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id' AFTER `form_name_col`,
    CHANGE COLUMN `form_type` `form_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型' AFTER `form_id_col`,
    CHANGE COLUMN `props` `props_col` json NOT NULL COMMENT '表单属性' AFTER `form_type_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `props_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id' AFTER `tenant_id`;
ALTER TABLE `flyflow_process`
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        DEFAULT '' COMMENT '表单ID' AFTER `update_time`,
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称' AFTER `flow_id_col`,
    CHANGE COLUMN `logo` `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置' AFTER `name_col`,
    CHANGE COLUMN `settings` `settings_col` json NULL COMMENT '设置项' AFTER `logo_col`,
    CHANGE COLUMN `group_id` `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组ID' AFTER `settings_col`,
    CHANGE COLUMN `form_items` `form_items_col` json NOT NULL COMMENT '表单设置内容' AFTER `group_id_col`,
    CHANGE COLUMN `process` `process_col` json NOT NULL COMMENT '流程设置内容' AFTER `form_items_col`,
    CHANGE COLUMN `remark` `remark_col` varchar(125) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注' AFTER `process_col`,
    CHANGE COLUMN `sort` `sort_col` int NOT NULL AFTER `remark_col`,
    CHANGE COLUMN `is_hidden` `is_hidden_col` tinyint(1) NOT NULL COMMENT '0 正常 1=隐藏' AFTER `sort_col`,
    CHANGE COLUMN `is_stop` `is_stop_col` tinyint(1) NOT NULL COMMENT '0 正常 1=停用 ' AFTER `is_hidden_col`,
    CHANGE COLUMN `admin_id` `admin_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程管理员' AFTER `is_stop_col`,
    CHANGE COLUMN `unique_id` `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id' AFTER `admin_id_col`,
    CHANGE COLUMN `admin` `admin_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员' AFTER `unique_id_col`,
    CHANGE COLUMN `range_show` `range_show_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示' AFTER `admin_col`,
    CHANGE COLUMN `version` `version_col` int NULL DEFAULT NULL COMMENT '版本' AFTER `range_show_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `version_col`,
    CHANGE COLUMN `form_items_pc` `form_items_pc_col` json NOT NULL COMMENT '表单设置内容pc' AFTER `tenant_id`;
ALTER TABLE `flyflow_post`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `key_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`;
ALTER TABLE `flyflow_people_relation_main`
    CHANGE COLUMN `handle_title` `handle_title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT
        NULL COMMENT '经办标题' AFTER `update_time`,
    CHANGE COLUMN `code` `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL AFTER `handle_title_col`,
    CHANGE COLUMN `biz_code` `biz_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '业务编码' AFTER `code_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `biz_code_col`,
    CHANGE COLUMN `join_title` `join_title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参与标题' AFTER `tenant_id`;
ALTER TABLE `flyflow_people_relation_detail`
    CHANGE COLUMN `type_id` `type_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL
        COMMENT '用户id或者部门id' AFTER `update_time`,
    CHANGE COLUMN `contain_children_dept` `contain_children_dept_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含下级部门' AFTER `type_id_col`,
    CHANGE COLUMN `type` `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept' AFTER `contain_children_dept_col`,
    CHANGE COLUMN `biz_type` `biz_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务类型 参与人 join 经办人 handle' AFTER `type_col`,
    CHANGE COLUMN `main_code` `main_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务关联编码' AFTER `biz_type_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `main_code_col`,
    CHANGE COLUMN `biz_code` `biz_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '业务编码' AFTER `tenant_id`;
ALTER TABLE `flyflow_people_relation_biz`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `remark` `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注' AFTER `name_col`,
    CHANGE COLUMN `code` `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `remark_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `code_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`;

ALTER TABLE `flyflow_param_data`
    CHANGE COLUMN `param_group_key` `param_group_key_col` varchar(500) CHARACTER SET utf8mb4 COLLATE
        utf8mb4_general_ci NOT NULL COMMENT '参数组key' AFTER `update_time`,
    CHANGE COLUMN `data` `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据' AFTER `param_group_key_col`,
    CHANGE COLUMN `param_key` `param_key_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参数key' AFTER `data_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `param_key_col`;

ALTER TABLE `flyflow_message`
    CHANGE COLUMN `type` `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT
        '类型' AFTER `update_time`,
    CHANGE COLUMN `readed` `readed_col` tinyint(1) NOT NULL COMMENT '是否已读' AFTER `type_col`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id' AFTER `readed_col`,
    CHANGE COLUMN `biz_unique_id` `biz_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务唯一id' AFTER `user_id_col`,
    CHANGE COLUMN `param` `param_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息参数' AFTER `biz_unique_id_col`,
    CHANGE COLUMN `content` `content_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息内容' AFTER `param_col`,
    CHANGE COLUMN `title` `title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息头' AFTER `content_col`,
    CHANGE COLUMN `flow_id` `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id' AFTER `title_col`,
    CHANGE COLUMN `process_instance_id` `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id' AFTER `flow_id_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `process_instance_id_col`;

ALTER TABLE `flyflow_menu_template`
    CHANGE COLUMN `parent_id` `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '父菜单ID' AFTER `id`,
    CHANGE COLUMN `name` `name_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单名称' AFTER `parent_id_col`,
    CHANGE COLUMN `type` `type_col` tinyint NOT NULL COMMENT '菜单类型(1:菜单；2:目录；3:外链；4:按钮)' AFTER `name_col`,
    CHANGE COLUMN `path` `path_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由路径(浏览器地址栏路径)' AFTER `type_col`,
    CHANGE COLUMN `component` `component_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径(vue页面完整路径，省略.vue后缀)' AFTER `path_col`,
    CHANGE COLUMN `perm` `perm_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识' AFTER `component_col`,
    CHANGE COLUMN `unique_id` `unique_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一id' AFTER `perm_col`,
    CHANGE COLUMN `visible` `visible_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '显示状态(1-显示;0-隐藏)' AFTER `unique_id_col`,
    CHANGE COLUMN `sort` `sort_col` int NULL DEFAULT 0 COMMENT '排序' AFTER `visible_col`,
    CHANGE COLUMN `icon` `icon_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单图标' AFTER `sort_col`,
    CHANGE COLUMN `redirect` `redirect_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转路径' AFTER `icon_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `del_flag`,
    CHANGE COLUMN `is_tenant` `is_tenant_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否运行分发给租户' AFTER `tenant_id`;

ALTER TABLE `flyflow_menu`
    CHANGE COLUMN `parent_id` `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '父菜单ID' AFTER `id`,
    CHANGE COLUMN `name` `name_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单名称' AFTER `parent_id_col`,
    CHANGE COLUMN `type` `type_col` tinyint NOT NULL COMMENT '菜单类型(1:菜单；2:目录；3:外链；4:按钮)' AFTER `name_col`,
    CHANGE COLUMN `path` `path_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由路径(浏览器地址栏路径)' AFTER `type_col`,
    CHANGE COLUMN `component` `component_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径(vue页面完整路径，省略.vue后缀)' AFTER `path_col`,
    CHANGE COLUMN `perm` `perm_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识' AFTER `component_col`,
    CHANGE COLUMN `unique_id` `unique_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一id' AFTER `perm_col`,
    CHANGE COLUMN `visible` `visible_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '显示状态(1-显示;0-隐藏)' AFTER `unique_id_col`,
    CHANGE COLUMN `sort` `sort_col` int NULL DEFAULT 0 COMMENT '排序' AFTER `visible_col`,
    CHANGE COLUMN `icon` `icon_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单图标' AFTER `sort_col`,
    CHANGE COLUMN `redirect` `redirect_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转路径' AFTER `icon_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `del_flag`;

ALTER TABLE `flyflow_label_group`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `key_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`;
ALTER TABLE `flyflow_label`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `key` `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `name_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `key_col`,
    CHANGE COLUMN `label_group_key` `label_group_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签组key' AFTER `tenant_id`;
ALTER TABLE `flyflow_dict_type`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `remark` `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注' AFTER `name_col`,
    CHANGE COLUMN `code` `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL AFTER `remark_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `code_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`,
    CHANGE COLUMN `data_type` `data_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'list' COMMENT '数据类型 普通列表list  树形tree' AFTER `tenant_id`;
ALTER TABLE `flyflow_dict`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL
        COMMENT '名字' AFTER `update_time`,
    CHANGE COLUMN `remark` `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注' AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NULL DEFAULT 1 COMMENT '状态' AFTER `remark_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `status_col`,
    CHANGE COLUMN `type_code` `type_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典类型编码' AFTER `tenant_id`,
    CHANGE COLUMN `value` `value_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典值' AFTER `type_code_col`,
    CHANGE COLUMN `sort` `sort_col` int NULL DEFAULT 1 COMMENT '排序' AFTER `value_col`,
    CHANGE COLUMN `parent_value` `parent_value_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级字典' AFTER `sort_col`;
ALTER TABLE `flyflow_dept_user`
    CHANGE COLUMN `dept_id` `dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id' AFTER `id`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'user_id' AFTER `del_flag`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id' AFTER `update_time`;
ALTER TABLE `flyflow_dept_leader`
    CHANGE COLUMN `dept_id` `dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id' AFTER `id`,
    CHANGE COLUMN `user_id` `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主管user_id' AFTER `del_flag`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL
        DEFAULT NULL COMMENT '租户id' AFTER `update_time`;
ALTER TABLE `flyflow_dept`
    CHANGE COLUMN `name` `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '部门名' AFTER `id`,
    CHANGE COLUMN `parent_id` `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '上级部门id' AFTER `name_col`,
    CHANGE COLUMN `status` `status_col` int NOT NULL DEFAULT 1 AFTER `update_time`,
    CHANGE COLUMN `sort` `sort_col` int NOT NULL DEFAULT 1 COMMENT '1启用0禁用' AFTER `status_col`,
    CHANGE COLUMN `tenant_id` `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id' AFTER `sort_col`,
    DROP PRIMARY KEY,
    ADD PRIMARY KEY (`id`, `create_time`) USING BTREE;
ALTER TABLE `flyflow_menu_template`
    CHANGE COLUMN `is_tenant_col` `tenant_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否运行分发给租户' AFTER `tenant_id`;

ALTER TABLE `flyflow_menu_template`
    CHANGE COLUMN `tenant_col` `is_tenant_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否运行分发给租户' AFTER `tenant_id`;
