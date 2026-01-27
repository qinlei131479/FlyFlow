

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for flyflow_agent_user
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_agent_user`;
CREATE TABLE `flyflow_agent_user`  (
                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                       `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                       `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '被代理人id',
                                       `target_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '代理人id',
                                       `status_col` int NOT NULL DEFAULT 1 COMMENT '1启用0禁用',
                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                       `start_date_col` datetime NOT NULL COMMENT '生效开始日期',
                                       `end_date_col` datetime NOT NULL COMMENT '生效结束日期',
                                       `user_content_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                       `target_user_content_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                       PRIMARY KEY (`id`) USING BTREE,
                                       INDEX `idx_user_id22`(`user_id_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代理用户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_agent_user
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_api_log
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_api_log`;
CREATE TABLE `flyflow_api_log`  (
                                    `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                    `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                    `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                    `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                    `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                    `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id',
                                    `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 用户id',
                                    `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                    `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程唯一标识',
                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                    `title_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
                                    `desc_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
                                    `platform_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '平台',
                                    `ip_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口请求ip地址',
                                    `os_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作系统',
                                    `os_version_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作系统版本',
                                    `browser_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '浏览器版本',
                                    `success_col` tinyint(1) NULL DEFAULT NULL COMMENT '是否成功了',
                                    `trace_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '链路追踪id',
                                    PRIMARY KEY (`id`) USING BTREE,
                                    INDEX `idx_tenant_id20241126`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'api记录日志' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_api_log
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_corp_cert
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_corp_cert`;
CREATE TABLE `flyflow_corp_cert`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                      `seal_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章类型',
                                      `corp_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业名称',
                                      `admin_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章管理员id',
                                      `admin_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章管理员id',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                      `top_text_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '印章顶部文字',
                                      `middle_text_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '印章中间文字',
                                      `cert_subject_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书主题',
                                      `cert_password_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书密码',
                                      `unique_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书唯一编码',
                                      `cert_sn_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书序列化',
                                      `pfx_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件内容',
                                      `effect_start_time_col` datetime NOT NULL COMMENT '证书生效开始日期',
                                      `effect_end_time_col` datetime NOT NULL COMMENT '证书生效结束日期',
                                      `url_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '印章图片地址',
                                      `type_col` int NOT NULL DEFAULT 1 COMMENT '1生成2上传',
                                      PRIMARY KEY (`id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '企业签章' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_corp_cert
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_dept
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_dept`;
CREATE TABLE `flyflow_dept`  (
                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                 `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '部门名',
                                 `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '上级部门id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `status_col` int NOT NULL DEFAULT 1,
                                 `sort_col` int NOT NULL DEFAULT 1 COMMENT '1启用0禁用',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                 PRIMARY KEY (`id`, `create_time`) USING BTREE,
                                 INDEX `idx_parent_id1`(`parent_id_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_dept
-- ----------------------------
INSERT INTO `flyflow_dept` VALUES ('1', 'FlyFlow', '0', 0, '2023-05-05 15:22:42.000', '2024-06-01 03:31:28.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('2', '研发部', '1', 0, '2023-05-05 15:30:10.000', '2024-06-01 03:31:28.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('3', '市场部', '1', 0, '2023-05-05 22:26:07.000', '2024-06-01 03:31:28.000', 1, 2, '1');
INSERT INTO `flyflow_dept` VALUES ('4', '财务部', '1', 0, '2023-05-05 23:07:20.000', '2024-06-01 03:31:28.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('5', '销售部', '1', 0, '2023-07-07 00:01:54.000', '2024-06-01 03:31:28.000', 1, 3, '1');
INSERT INTO `flyflow_dept` VALUES ('6', '售后部', '1', 0, '2024-12-13 21:34:57.000', '2024-12-13 21:34:59.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('7', '人力资源部', '1', 0, '2024-12-13 21:34:57.000', '2024-12-13 21:34:59.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('8', '采购部', '1', 0, '2024-12-13 21:34:57.000', '2024-12-13 21:34:59.000', 1, 1, '1');
INSERT INTO `flyflow_dept` VALUES ('9', '生产部', '1', 0, '2024-12-13 21:34:57.000', '2024-12-13 21:34:59.000', 1, 1, '1');

-- ----------------------------
-- Table structure for flyflow_dept_leader
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_dept_leader`;
CREATE TABLE `flyflow_dept_leader`  (
                                        `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                        `dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id',
                                        `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                        `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主管user_id',
                                        `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                        `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                        `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                        PRIMARY KEY (`id`) USING BTREE,
                                        INDEX `idx_parent_id2`(`dept_id_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门-主管表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_dept_leader
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_dept_user
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_dept_user`;
CREATE TABLE `flyflow_dept_user`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'user_id',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE,
                                      INDEX `idx_parent_id3`(`dept_id_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门-用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_dept_user
-- ----------------------------
INSERT INTO `flyflow_dept_user` VALUES ('225179800140488704', '5', 0, '225179799905607680', '2024-12-13 22:05:07.991', '2024-12-13 22:05:07.991', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179800392146944', '9', 0, '225179800341815296', '2024-12-13 22:05:08.051', '2024-12-13 22:05:08.051', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179800647999488', '4', 0, '225179800597667840', '2024-12-13 22:05:08.113', '2024-12-13 22:05:08.113', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179800903852032', '3', 0, '225179800845131776', '2024-12-13 22:05:08.173', '2024-12-13 22:05:08.173', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179801147121664', '4', 0, '225179801092595712', '2024-12-13 22:05:08.231', '2024-12-13 22:05:08.231', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179801407168512', '7', 0, '225179801344253952', '2024-12-13 22:05:08.293', '2024-12-13 22:05:08.293', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179801654632448', '9', 0, '225179801604300800', '2024-12-13 22:05:08.352', '2024-12-13 22:05:08.352', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179801918873600', '5', 0, '225179801864347648', '2024-12-13 22:05:08.415', '2024-12-13 22:05:08.415', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179802204086272', '9', 0, '225179802136977408', '2024-12-13 22:05:08.483', '2024-12-13 22:05:08.483', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179802480910336', '8', 0, '225179802422190080', '2024-12-13 22:05:08.549', '2024-12-13 22:05:08.549', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179802732568576', '7', 0, '225179802673848320', '2024-12-13 22:05:08.609', '2024-12-13 22:05:08.609', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179802975838208', '1', 0, '225179802921312256', '2024-12-13 22:05:08.667', '2024-12-13 22:05:08.667', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179803223302144', '4', 0, '225179803164581888', '2024-12-13 22:05:08.726', '2024-12-13 22:05:08.726', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179803479154688', '1', 0, '225179803428823040', '2024-12-13 22:05:08.787', '2024-12-13 22:05:08.787', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179803735007232', '6', 0, '225179803680481280', '2024-12-13 22:05:08.848', '2024-12-13 22:05:08.848', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179803969888256', '6', 0, '225179803919556608', '2024-12-13 22:05:08.904', '2024-12-13 22:05:08.904', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179804200574976', '8', 0, '225179804154437632', '2024-12-13 22:05:08.959', '2024-12-13 22:05:08.959', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179804448038912', '6', 0, '225179804393512960', '2024-12-13 22:05:09.018', '2024-12-13 22:05:09.018', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225179804687114240', '3', 0, '225179804636782592', '2024-12-13 22:05:09.075', '2024-12-13 22:05:09.075', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180619975852032', '3', 0, '225180619703222272', '2024-12-13 22:08:23.455', '2024-12-13 22:08:23.455', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180620231704576', '4', 0, '225180620181372928', '2024-12-13 22:08:23.516', '2024-12-13 22:08:23.516', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180620483362816', '8', 0, '225180620428836864', '2024-12-13 22:08:23.576', '2024-12-13 22:08:23.576', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180620735021056', '8', 0, '225180620680495104', '2024-12-13 22:08:23.636', '2024-12-13 22:08:23.636', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180620995067904', '2', 0, '225180620940541952', '2024-12-13 22:08:23.698', '2024-12-13 22:08:23.698', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180621255114752', '4', 0, '225180621200588800', '2024-12-13 22:08:23.761', '2024-12-13 22:08:23.761', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180621506772992', '5', 0, '225180621456441344', '2024-12-13 22:08:23.820', '2024-12-13 22:08:23.820', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180621754236928', '3', 0, '225180621703905280', '2024-12-13 22:08:23.879', '2024-12-13 22:08:23.879', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180622014283776', '6', 0, '225180621955563520', '2024-12-13 22:08:23.942', '2024-12-13 22:08:23.942', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180622291107840', '7', 0, '225180622228193280', '2024-12-13 22:08:24.007', '2024-12-13 22:08:24.007', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180622551154688', '8', 0, '225180622500823040', '2024-12-13 22:08:24.069', '2024-12-13 22:08:24.069', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180622786035712', '8', 0, '225180622735704064', '2024-12-13 22:08:24.125', '2024-12-13 22:08:24.125', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180623033499648', '2', 0, '225180622970585088', '2024-12-13 22:08:24.184', '2024-12-13 22:08:24.184', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180623301935104', '8', 0, '225180623243214848', '2024-12-13 22:08:24.248', '2024-12-13 22:08:24.248', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180623536816128', '5', 0, '225180623486484480', '2024-12-13 22:08:24.304', '2024-12-13 22:08:24.304', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180623767502848', '5', 0, '225180623717171200', '2024-12-13 22:08:24.359', '2024-12-13 22:08:24.359', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180624006578176', '6', 0, '225180623952052224', '2024-12-13 22:08:24.416', '2024-12-13 22:08:24.416', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180624270819328', '5', 0, '225180624220487680', '2024-12-13 22:08:24.480', '2024-12-13 22:08:24.480', '1');
INSERT INTO `flyflow_dept_user` VALUES ('225180624514088960', '2', 0, '225180624463757312', '2024-12-13 22:08:24.537', '2024-12-13 22:08:24.537', '1');

-- ----------------------------
-- Table structure for flyflow_dict
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_dict`;
CREATE TABLE `flyflow_dict`  (
                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                 `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                                 `status_col` int NULL DEFAULT 1 COMMENT '状态',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 `type_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典类型编码',
                                 `value_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典值',
                                 `sort_col` int NULL DEFAULT 1 COMMENT '排序',
                                 `parent_value_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级字典',
                                 PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_dict
-- ----------------------------
INSERT INTO `flyflow_dict` VALUES ('326980430541217792', 0, '2025-09-20 20:04:29.643', '2025-09-20 20:04:29.643', '公章', NULL, 1, '1', 'SealType', 'gz', 1, NULL);

-- ----------------------------
-- Table structure for flyflow_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_dict_type`;
CREATE TABLE `flyflow_dict_type`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                      `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                                      `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                      `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      `data_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'list' COMMENT '数据类型 普通列表list  树形tree',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典类型' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_dict_type
-- ----------------------------
INSERT INTO `flyflow_dict_type` VALUES ('326980349133971456', 0, '2025-09-20 20:04:10.235', '2025-09-20 20:04:10.235', '印章类型', '系统默认', 'SealType', 1, '1', 'list');

-- ----------------------------
-- Table structure for flyflow_external_tenant_config
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_external_tenant_config`;
CREATE TABLE `flyflow_external_tenant_config`  (
                                                   `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                   `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                   `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                   `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                   `external_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '外部租户id',
                                                   `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用',
                                                   `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                   `task_recipient_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部任务对接人id',
                                                   `task_recipient_info_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部任务对接人信息  包括id和姓名',
                                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '外部租户配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_external_tenant_config
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_label
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_label`;
CREATE TABLE `flyflow_label`  (
                                  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                  `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                  `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                  `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                  `label_group_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标签组key',
                                  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '标签' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_label
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_label_group
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_label_group`;
CREATE TABLE `flyflow_label_group`  (
                                        `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                        `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                        `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                        `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                        `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                        `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                        `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用',
                                        `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                        PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '标签组' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_label_group
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_menu_template
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_menu_template`;
CREATE TABLE `flyflow_menu_template`  (
                                          `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                          `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '父菜单ID',
                                          `name_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单唯一标识',
                                          `type_col` tinyint NOT NULL COMMENT '菜单类型(1:菜单；2:目录；3:外链；4:按钮)',
                                          `path_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由路径(浏览器地址栏路径)',
                                          `component_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径(vue页面完整路径，省略.vue后缀)',
                                          `perm_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识',
                                          `unique_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一id',
                                          `visible_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '显示状态(1-显示;0-隐藏)',
                                          `sort_col` int NULL DEFAULT 0 COMMENT '排序',
                                          `icon_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单图标',
                                          `redirect_col` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转路径',
                                          `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                          `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                          `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                          `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                          `is_tenant_col` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否运行分发给租户',
                                          `title_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单名称',
                                          PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单管理--模板' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_menu_template
-- ----------------------------
INSERT INTO `flyflow_menu_template` VALUES ('1', '0', '/system', 2, '/system', 'Layout', NULL, '4b2bc89a23f34e5585e3eb539294226c', 1, 1, 'flyflow:system', '/system/user', '2021-08-28 09:12:21.000', '2025-01-07 22:19:25.537', 0, NULL, 1, '系统管理');
INSERT INTO `flyflow_menu_template` VALUES ('100', '1', 'UserField', 1, '/system/prop', 'system/userfield/index', NULL, '3eb3be77371b4472bd6dfaad2a48ab94', 1, 1, 'flyflow:file-staff', NULL, '2023-07-17 22:16:44.000', '2025-01-07 22:48:00.304', 0, NULL, 1, '自定义用户字段');
INSERT INTO `flyflow_menu_template` VALUES ('101', '1', 'Message', 1, '/system/message', 'system/message/index', NULL, '70ece89aa2eb4417b798dd13ce776bb0', 1, 1, 'flyflow:communication', NULL, '2023-07-25 20:37:35.000', '2025-01-07 22:43:50.740', 0, NULL, 1, '消息列表');
INSERT INTO `flyflow_menu_template` VALUES ('126d3ff9fa6fbd593eb5d42bfc7471e4', '91', '', 4, '', NULL, 'flowmain:manage', 'f438d04126634917b84924eea27d533a', 1, 1, '', NULL, '2024-06-20 10:57:51.000', '2024-06-20 10:57:51.000', 0, NULL, 1, '查看版本列表');
INSERT INTO `flyflow_menu_template` VALUES ('1716270348700979202', '1', 'Version', 1, '/system/version', 'system/version/index', NULL, '3f61eb138f1f4c59a66ac2674c03ec1e', 1, 1, 'flyflow:branch-two', NULL, '2023-10-23 09:48:33.000', '2025-01-07 22:42:45.739', 0, NULL, 0, '前端版本维护');
INSERT INTO `flyflow_menu_template` VALUES ('1722242469999517698', '89', 'flowManage', 1, '/flow/datamanage', 'flyflow/views/flow/datamanage', NULL, '502b4bc8119946ab9c04eb69044e987a', 1, 1, 'flyflow:data-display', NULL, '2023-11-08 21:19:37.000', '2025-01-07 22:27:32.359', 0, NULL, 1, '数据管理');
INSERT INTO `flyflow_menu_template` VALUES ('1732310200470892545', '3', '', 4, '', NULL, 'sys:role:perm', '0c95fef0133d4547944a134b2ff78a9c', 1, 1, '', NULL, '2023-12-06 16:05:11.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '分配角色权限');
INSERT INTO `flyflow_menu_template` VALUES ('1791032860534558721', '1', 'Post', 1, '/system/post', 'system/post/index', NULL, '8cf32124c97d4edba118717ec6579247', 1, 1, 'flyflow:user-positioning', NULL, '2024-05-16 17:08:04.000', '2025-01-07 22:41:44.243', 0, NULL, 1, '岗位管理');
INSERT INTO `flyflow_menu_template` VALUES ('1791033054936354818', '1791032860534558721', '', 4, '', NULL, 'sys:post:add', '19b2c513a6194b78a15238ead91af2bb', 1, 1, '', NULL, '2024-05-16 17:08:51.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '新增岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1791033124633104385', '1791032860534558721', '', 4, '', NULL, 'sys:post:edit', '56263cd6bda14dc0bd7c167076dccb35', 1, 1, '', NULL, '2024-05-16 17:09:07.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '修改岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1791033200386428929', '1791032860534558721', '', 4, '', NULL, 'sys:post:delete', '710cfa6f1e894159a2ac6bf224b44206', 1, 1, '', NULL, '2024-05-16 17:09:25.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '删除岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1794928523013935106', '1', 'Label', 1, '/system/label', 'system/label/index', NULL, 'ef153859d6cd424ba939d31fdce9dab6', 1, 1, 'flyflow:tag', NULL, '2024-05-27 11:08:03.000', '2025-01-07 22:35:31.444', 0, NULL, 1, '标签管理');
INSERT INTO `flyflow_menu_template` VALUES ('1795991276805861378', '1', 'Tenant', 1, '/system/tenant', 'system/tenant/index', NULL, '3a230d622a6f49d688a82b326c92631a', 1, 1, 'flyflow:every-user', NULL, '2024-05-30 09:31:03.000', '2025-01-07 22:38:53.376', 0, NULL, 1, '租户管理');
INSERT INTO `flyflow_menu_template` VALUES ('1796694330500882433', '91', '', 4, '', NULL, 'flow:group:add', '017a865ef8d140e3997c8e7bf9d8294d', 1, 1, '', NULL, '2024-06-01 08:04:44.000', '2024-06-01 11:02:21.000', 0, '1', 1, '新增分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796694510780456961', '91', '', 4, '', NULL, 'flow:group:edit', '0a8bb8a7a94443c8851b9b5de11c87f6', 1, 1, '', NULL, '2024-06-01 08:05:27.000', '2024-06-01 11:02:21.000', 0, '1', 1, '编辑分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796694716422987778', '91', '', 4, '', NULL, 'flow:group:delete', 'dd64fba3de7d45cc8cfba5eee2058ebe', 1, 1, '', NULL, '2024-06-01 08:06:16.000', '2024-06-01 11:02:21.000', 0, '1', 1, '删除分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796697343114256385', '91', '', 4, '', NULL, 'flow:group:sort', '39a32efb96fe40b094691786bc6c9cdf', 1, 1, '', NULL, '2024-06-01 08:16:42.000', '2024-06-01 11:02:21.000', 0, '1', 1, '分组排序');
INSERT INTO `flyflow_menu_template` VALUES ('1796707433632419841', '91', '', 4, '', NULL, 'flow:edit', '0744cf7a1f554c27b092c65ca3ab7032', 1, 1, '', NULL, '2024-06-01 08:56:48.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '编辑流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796709381148430338', '91', '', 4, '', NULL, 'flow:stop', '2fabd6bd0f894d108ae3fa9027907443', 1, 1, '', NULL, '2024-06-01 09:04:32.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '停用流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796710573542920193', '91', '', 4, '', NULL, 'flow:report', '811f97eb71fa43cab3e1f21a4004ff42', 1, 1, '', NULL, '2024-06-01 09:09:17.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '查看流程报表');
INSERT INTO `flyflow_menu_template` VALUES ('1796719038520815618', '91', '', 4, '', NULL, 'flowmain:delete', 'dcbda6597893487faaabe579cfc6a81d', 1, 1, '', NULL, '2024-06-01 09:42:55.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '删除流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796719500464680962', '91', '', 4, '', NULL, 'flow:clear', '40a7485d7fb644abb9a93da854384e77', 1, 1, '', NULL, '2024-06-01 09:44:45.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '清理流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796746735800197149', '89', 'flowCreate', 1, '/flow/create', 'flyflow/views/flow/create', NULL, '6976632333664fefaaf96faa5151cc5b', 1, 1, 'flyflow:newlybuild', NULL, '2023-06-09 23:37:38.000', '2025-01-07 22:28:17.875', 0, NULL, 1, '创建流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796911038259982337', '1722242469999517698', '', 4, '', NULL, 'admin:data:handover', '168ea183029146e396ea43e04961e3b9', 1, 1, '', NULL, '2024-06-01 22:25:51.000', '2024-06-01 22:25:51.000', 0, NULL, 1, '转交');
INSERT INTO `flyflow_menu_template` VALUES ('1796911117406498818', '1722242469999517698', '', 4, '', NULL, 'admin:data:editform', '77e78bd56fb1415f8d09d2813d2a673f', 1, 1, '', NULL, '2024-06-01 22:26:10.000', '2024-06-01 22:26:10.000', 0, NULL, 1, '修改表单');
INSERT INTO `flyflow_menu_template` VALUES ('1797072831586492418', '2', '', 4, '', NULL, 'sys:user:editstatus', '6b631408043845ef9c9735b633165bbe', 1, 1, '', NULL, '2024-06-02 09:08:46.000', '2024-06-02 09:08:46.000', 0, NULL, 1, '修改状态');
INSERT INTO `flyflow_menu_template` VALUES ('1797077705950625793', '1794928523013935106', '', 4, '', NULL, 'sys:label:add', '17aa2cbc65a842ed868386974fd67bfd', 1, 1, '', NULL, '2024-06-02 09:28:08.000', '2024-06-02 09:28:08.000', 0, NULL, 1, '新增标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797077775882256385', '1794928523013935106', '', 4, '', NULL, 'sys:label:edit', '27ebe61d4de24ec5959da5e14b32dc6b', 1, 1, '', NULL, '2024-06-02 09:28:25.000', '2024-06-02 09:28:25.000', 0, NULL, 1, '修改标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797077853422354433', '1794928523013935106', '', 4, '', NULL, 'sys:label:delete', '37e7a21cbf414c8c89216e88788e64f0', 1, 1, '', NULL, '2024-06-02 09:28:43.000', '2024-06-02 09:28:43.000', 0, NULL, 1, ' 删除标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797079063969853442', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:add', '619d60464c704e12aeeb3bbeb7fed52b', 1, 1, '', NULL, '2024-06-02 09:33:32.000', '2024-06-02 09:33:32.000', 0, NULL, 1, '新增租户');
INSERT INTO `flyflow_menu_template` VALUES ('1797079135214301185', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:edit', 'c73ff23edccc40e08d5b83c6bd88720f', 1, 1, '', NULL, '2024-06-02 09:33:49.000', '2024-06-02 09:33:49.000', 0, NULL, 1, '编辑租户');
INSERT INTO `flyflow_menu_template` VALUES ('1800814900041699329', '1', 'DictType', 1, '/system/dict', 'system/dict/index', NULL, 'c6c64d94f6b441f48268db1bec946ecf', 1, 1, 'flyflow:bookshelf', NULL, '2024-06-12 16:58:24.000', '2025-01-07 22:45:03.510', 0, NULL, 1, '字典管理');
INSERT INTO `flyflow_menu_template` VALUES ('1800815084578492417', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:add', '63ff96be35f64f0bbfa78af3ed1dcc7c', 1, 1, '', NULL, '2024-06-12 16:59:08.000', '2024-06-12 16:59:08.000', 0, NULL, 1, '字典类型新增');
INSERT INTO `flyflow_menu_template` VALUES ('1800815180401561602', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:edit', '4a3a8d4feec841e2b41a2cd21040bd7e', 1, 1, '', NULL, '2024-06-12 16:59:31.000', '2024-06-12 16:59:31.000', 0, NULL, 1, '字典类型编辑');
INSERT INTO `flyflow_menu_template` VALUES ('1800815284697124865', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:delete', 'c70425a044994d5e9aee94ba4f2ff52e', 1, 1, '', NULL, '2024-06-12 16:59:56.000', '2024-06-12 17:00:27.000', 0, NULL, 1, '字典类型删除');
INSERT INTO `flyflow_menu_template` VALUES ('1800815374417481729', '1800814900041699329', '', 4, '', NULL, 'sys:dict:add', 'ecaef2b6b483491faffa8f9d6481612d', 1, 1, '', NULL, '2024-06-12 17:00:17.000', '2024-06-12 17:00:17.000', 0, NULL, 1, '字典数据新增');
INSERT INTO `flyflow_menu_template` VALUES ('1800815503383941121', '1800814900041699329', '', 4, '', NULL, 'sys:dict:edit', '21ecea19099e4e349482335b502cf581', 1, 1, '', NULL, '2024-06-12 17:00:48.000', '2024-06-12 17:00:48.000', 0, NULL, 1, '字典数据编辑');
INSERT INTO `flyflow_menu_template` VALUES ('1800815578562646018', '1800814900041699329', '', 4, '', NULL, 'sys:dict:delete', '4c68ec4ee5b94e2f862c4ec588a31b72', 1, 1, '', NULL, '2024-06-12 17:01:06.000', '2024-06-12 17:01:06.000', 0, NULL, 1, '字典数据删除');
INSERT INTO `flyflow_menu_template` VALUES ('1852717692813230081', '5', '', 4, '', NULL, 'sys:dept:sync', '979f3f3b325e4a37b29dd5f0c32f105a', 1, 1, '', NULL, '2024-11-02 22:21:34.454', '2024-11-02 22:21:34.454', 0, NULL, 1, '同步远程部门数据');
INSERT INTO `flyflow_menu_template` VALUES ('1852718730471464961', '2', '', 4, '', NULL, 'sys:user:sync', 'ce97ba0802af4cbdb6efc08467e7f8ad', 1, 1, '', NULL, '2024-11-02 22:25:41.851', '2024-11-02 22:25:41.851', 0, NULL, 1, '同步远程的用户数据');
INSERT INTO `flyflow_menu_template` VALUES ('1852720339846881282', '1', '', 4, '', NULL, 'sys:remote:sync', '454a654df07f43279b6acfaaaad99b50', 1, 1, '', NULL, '2024-11-02 22:32:05.556', '2024-11-02 22:32:05.556', 1, NULL, 1, '同步远程数据');
INSERT INTO `flyflow_menu_template` VALUES ('1f65962477ffd3a5f2881b2e009d6a12', '91', '', 4, '', NULL, 'flowmain:setmain', '0b6fffe87c4841a182e705fbbbd94870', 1, 1, '', NULL, '2024-06-20 10:58:11.000', '2024-06-20 10:58:11.000', 0, NULL, 1, '设为主流程');
INSERT INTO `flyflow_menu_template` VALUES ('2', '1', 'User', 1, '/system/user', 'system/user/index', NULL, 'a1c1761e2b1f469f9610f4b753f3fd3e', 1, 1, 'flyflow:address-book', NULL, '2021-08-28 09:12:21.000', '2025-01-07 22:39:45.806', 0, NULL, 1, '用户管理');
INSERT INTO `flyflow_menu_template` VALUES ('219369329919442944', '1', 'ApiLog', 1, '/system/apilog', 'system/apilog/list', NULL, 'ce7e911b475d4fe693e9f908f66d1dd2', 1, 1, 'flyflow:log', NULL, '2024-11-27 21:16:23.940', '2025-01-07 22:45:47.338', 0, NULL, 1, '访问日志');
INSERT INTO `flyflow_menu_template` VALUES ('223273989227081728', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:perm', 'ef284cc914aa42858bf13767de63914c', 1, 1, '', NULL, '2024-12-08 15:52:07.262', '2024-12-08 15:52:07.262', 0, NULL, 1, '分配租户权限');
INSERT INTO `flyflow_menu_template` VALUES ('263448477419651072', '1', 'WorkDate', 1, '/system/workdate', 'system/workdate/index', NULL, '8ad8169ff91442deb8586fa00b262be8', 1, 1, 'flyflow:plan', NULL, '2025-03-29 12:31:11.652', '2025-03-29 12:34:35.878', 0, NULL, 1, '工作日管理');
INSERT INTO `flyflow_menu_template` VALUES ('263471810689339392', '263448477419651072', '', 4, '', NULL, 'sys:workdate:add', '942e899c442949e78b58991b9b7b50dd', 1, 1, '', NULL, '2025-03-29 14:03:54.742', '2025-03-29 14:03:54.742', 0, NULL, 1, '新增日期');
INSERT INTO `flyflow_menu_template` VALUES ('263471882911059968', '263448477419651072', '', 4, '', NULL, 'sys:workdate:edit', 'b6ffecf439704f5a984ddcee983bc856', 1, 1, '', NULL, '2025-03-29 14:04:11.956', '2025-03-29 14:04:11.956', 0, NULL, 1, '编辑日期');
INSERT INTO `flyflow_menu_template` VALUES ('263471963441696768', '263448477419651072', '', 4, '', NULL, 'sys:workdate:delete', '6665a262e97745a980935acc2a621801', 1, 1, '', NULL, '2025-03-29 14:04:31.156', '2025-03-29 14:04:31.156', 0, NULL, 1, '删除日期');
INSERT INTO `flyflow_menu_template` VALUES ('265747370530451456', '1', 'MessageTemplate', 1, '/system/messageTemplate', 'system/messageTemplate/index', NULL, '998080c942f347e893b1b3d2f150d347', 1, 1, 'flyflow:text-message', NULL, '2025-04-04 20:46:10.481', '2025-04-04 20:46:10.481', 0, NULL, 1, '消息模板');
INSERT INTO `flyflow_menu_template` VALUES ('266074415701581824', '265747370530451456', '', 4, '', NULL, 'sys:message_template:edit', '524d4d4d974846f1a966dea53b89e6f1', 1, 1, '', NULL, '2025-04-05 18:25:44.126', '2025-04-05 18:25:44.126', 0, NULL, 1, '编辑模板');
INSERT INTO `flyflow_menu_template` VALUES ('295481154321596416', '1', 'CrossTenant', 1, '/system/cross-tenant', 'system/cross_tenant/index', NULL, '992532e166b5461d8d4e0eb138eab05c', 1, 1, 'flyflow:cross-ring', NULL, '2025-06-25 21:57:36.966', '2025-06-25 21:58:06.114', 0, NULL, 1, '跨租户管理');
INSERT INTO `flyflow_menu_template` VALUES ('295684661493657600', '295481154321596416', '', 4, '', NULL, 'sys:tenant:save_task_recipient', '5cb13fb3724a42f989c0d89ef7a4d288', 1, 1, '', NULL, '2025-06-26 11:26:16.855', '2025-06-26 11:26:16.855', 0, NULL, 1, '设置租户默认任务接收人');
INSERT INTO `flyflow_menu_template` VALUES ('295684783002644480', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:save_task_recipient', '97b95bdeee3f43c198da4ceebeb47b68', 1, 1, '', NULL, '2025-06-26 11:26:45.825', '2025-06-26 11:26:45.825', 0, NULL, 1, '添加配置');
INSERT INTO `flyflow_menu_template` VALUES ('295684876061667328', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:delete_task_recipient', 'ba5347be586e40659e75bcdfa7324fff', 1, 1, '', NULL, '2025-06-26 11:27:08.012', '2025-06-26 11:27:08.012', 0, NULL, 1, '删除配置');
INSERT INTO `flyflow_menu_template` VALUES ('295684955296264192', '295481154321596416', '', 4, '', NULL, 'sys:external_tenant_config:update_task_recipient', '8ca0a09274be41c48c7ff943a04ca2ac', 1, 1, '', NULL, '2025-06-26 11:27:26.903', '2025-06-26 11:27:26.903', 0, NULL, 1, '修改配置');
INSERT INTO `flyflow_menu_template` VALUES ('3', '1', 'role', 1, '/system/role', 'system/role/index', NULL, '688c55a7733543e4bff4cdf2e68284ef', 1, 2, 'flyflow:permissions', NULL, '2021-08-28 09:12:21.000', '2025-01-07 22:36:53.302', 0, NULL, 1, '角色管理');
INSERT INTO `flyflow_menu_template` VALUES ('303792422790033408', '1', 'AgentUser', 1, '/system/agent-user', 'system/agent_user/index', NULL, '04248bfb6371439497bd96c3587e9602', 1, 1, 'flyflow:exchange', NULL, '2025-07-18 20:23:37.783', '2025-07-19 09:12:14.450', 0, NULL, 1, '代理用户配置');
INSERT INTO `flyflow_menu_template` VALUES ('303829175517204480', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:add', '8a1ad3eaae3540dd92cd5bdd10cfb208', 1, 1, '', NULL, '2025-07-18 22:49:40.322', '2025-07-18 22:49:40.322', 0, NULL, 1, '新增');
INSERT INTO `flyflow_menu_template` VALUES ('303829315829256192', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:edit', '46b2370fc4b749d18394e54d91c8b004', 1, 1, '', NULL, '2025-07-18 22:50:13.769', '2025-07-18 22:50:13.769', 0, NULL, 1, '编辑');
INSERT INTO `flyflow_menu_template` VALUES ('303829367758934016', '303792422790033408', '', 4, '', NULL, 'sys:agent_user:delete', 'aadcfc5926394daba33fcd4335173eb7', 1, 1, '', NULL, '2025-07-18 22:50:26.150', '2025-07-18 22:50:26.150', 0, NULL, 1, '删除');
INSERT INTO `flyflow_menu_template` VALUES ('31', '2', '', 4, '', NULL, 'sys:user:add', 'c8bf47cc2d6f4c9db00f55b13115f1b8', 1, 1, '', '', '2022-10-23 11:04:08.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '用户新增');
INSERT INTO `flyflow_menu_template` VALUES ('32', '2', '', 4, '', NULL, 'sys:user:edit', '6943b97336544b4780cdad12ee3f40dc', 1, 2, '', '', '2022-10-23 11:04:08.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '用户编辑');
INSERT INTO `flyflow_menu_template` VALUES ('325772356220448768', '0', '', 2, '/contract', 'Layout', NULL, 'cc0d28de9a30463ab61d40a3aa614678', 1, 1, 'flyflow:dianziqian', NULL, '2025-09-17 12:04:02.280', '2025-09-17 12:04:02.280', 0, NULL, 1, '合同管理');
INSERT INTO `flyflow_menu_template` VALUES ('325772613922680832', '325772356220448768', 'ContractSeal', 1, '/contract/seal', 'contract/seal/index', NULL, '4720fe23115c4ce29b56a6438490669c', 1, 1, 'flyflow:seal', NULL, '2025-09-17 12:05:03.721', '2025-09-23 21:08:03.379', 0, NULL, 1, '印章管理');
INSERT INTO `flyflow_menu_template` VALUES ('328082480486232064', '325772356220448768', 'FinishedContract', 1, '/contract/finished', 'contract/finished/index', NULL, '1533752c18f04bbfaa5e123a45d5d485', 1, 1, 'flyflow:edit-one', NULL, '2025-09-23 21:03:38.825', '2025-09-23 21:03:38.825', 0, NULL, 1, '已签署合同');
INSERT INTO `flyflow_menu_template` VALUES ('336777149021794304', '1722242469999517698', '', 4, '', NULL, 'admin:data:cancel', 'd81620976afd485180f1e7cf02364118', 1, 1, '', NULL, '2025-10-17 20:53:09.343', '2025-10-17 20:53:09.343', 0, NULL, 1, '管理员撤销流程');
INSERT INTO `flyflow_menu_template` VALUES ('36684d49802a7b760780bf9c3ab8372e', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:delete', 'a5882605c8504ae4bb3d9f30bc1960e6', 1, 1, '', NULL, '2024-06-28 21:20:48.493', '2024-06-28 21:20:48.493', 0, NULL, 1, '删除人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('4', '1', 'menu', 1, '/system/menu', 'system/menu/index', NULL, 'dd648a3583204d99b243a0c0d020c21a', 1, 3, 'flyflow:application-menu', NULL, '2021-08-28 09:12:21.000', '2025-01-07 22:36:19.343', 0, NULL, 0, '菜单管理');
INSERT INTO `flyflow_menu_template` VALUES ('5', '1', 'dept', 1, '/system/dept', 'system/dept/index', NULL, 'fea6715b201d44d4adcecddb5d48ba18', 1, 4, 'flyflow:branch-one', NULL, '2021-08-28 09:12:21.000', '2025-01-07 23:08:47.877', 0, NULL, 1, '部门管理');
INSERT INTO `flyflow_menu_template` VALUES ('70', '3', '', 4, '', NULL, 'sys:role:add', 'dd829857cb5844f9af6516cb60f1c200', 1, 1, '', NULL, '2023-05-20 23:39:09.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '角色新增');
INSERT INTO `flyflow_menu_template` VALUES ('71', '3', '', 4, '', NULL, 'sys:role:edit', 'fbdb786c428c4d4ea4af3a9cd4530bae', 1, 2, '', NULL, '2023-05-20 23:40:31.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '角色编辑');
INSERT INTO `flyflow_menu_template` VALUES ('72', '3', '', 4, '', NULL, 'sys:role:delete', '09b27c03bdb34e16b089f972acb691e8', 1, 3, '', NULL, '2023-05-20 23:41:08.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '角色删除');
INSERT INTO `flyflow_menu_template` VALUES ('73', '4', '', 4, '', NULL, 'sys:menu:add', '778bb0bd6c094e5b8fe73187c8754f05', 1, 1, '', NULL, '2023-05-20 23:41:35.000', '2024-06-01 11:30:44.000', 0, NULL, 0, '菜单新增');
INSERT INTO `flyflow_menu_template` VALUES ('74', '4', '', 4, '', NULL, 'sys:menu:edit', '1327a37489854dab9e63d593242908a8', 1, 3, '', NULL, '2023-05-20 23:41:58.000', '2024-06-01 11:30:44.000', 0, NULL, 0, '菜单编辑');
INSERT INTO `flyflow_menu_template` VALUES ('75', '4', '', 4, '', NULL, 'sys:menu:delete', 'bd9aac211ab04413bf8e020eef4171fb', 1, 3, '', NULL, '2023-05-20 23:44:18.000', '2024-06-01 11:30:44.000', 0, NULL, 0, '菜单删除');
INSERT INTO `flyflow_menu_template` VALUES ('76', '5', '', 4, '', NULL, 'sys:dept:add', '45fdfaa0c84844eb8f6b5bd9ed2f2555', 1, 1, '', NULL, '2023-05-20 23:45:00.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '部门新增');
INSERT INTO `flyflow_menu_template` VALUES ('77', '5', '', 4, '', NULL, 'sys:dept:edit', '2a42e9ddd7a349d49a5c67086d94eace', 1, 2, '', NULL, '2023-05-20 23:46:16.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '部门编辑');
INSERT INTO `flyflow_menu_template` VALUES ('78', '5', '', 4, '', NULL, 'sys:dept:delete', '64039fc226c347b59a9869fc4f01e59c', 1, 3, '', NULL, '2023-05-20 23:46:36.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '部门删除');
INSERT INTO `flyflow_menu_template` VALUES ('7819ab8be964541bbb800773d5f91382', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_biz:edit', '3b932d01226543fbbcc4d488470e6535', 1, 1, '', NULL, '2024-06-28 16:16:00.199', '2024-06-28 16:16:00.199', 0, NULL, 1, '修改人员关联');
INSERT INTO `flyflow_menu_template` VALUES ('88', '2', '', 4, '', NULL, 'sys:user:reset_pwd', '1c4c899639fa47eabf0efbb9685685fa', 1, 4, '', NULL, '2023-05-21 00:49:18.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '重置密码');
INSERT INTO `flyflow_menu_template` VALUES ('89', '0', 'flow', 2, '/flow', 'Layout', NULL, 'daf54935aca5400aa8582f1e6dd9c8b5', 1, 2, 'flyflow:clue', NULL, '2023-06-09 23:33:13.000', '2025-01-07 22:21:10.664', 0, NULL, 1, '流程管理');
INSERT INTO `flyflow_menu_template` VALUES ('90', '89', 'flowList', 1, '/flow/list', 'flyflow/views/flow/list', NULL, 'a8a25b842a164e1886bc70bc2a6aee06', 1, 3, 'flyflow:list-view', '', '2023-06-09 23:35:14.000', '2025-01-07 22:29:21.589', 0, NULL, 1, '流程列表');
INSERT INTO `flyflow_menu_template` VALUES ('91', '89', 'flowGroup', 1, '/flow/group', 'flyflow/views/flow/group', NULL, '6976632333664fefaaf96faa5151cc5a', 1, 1, 'flyflow:connection-box', NULL, '2023-06-09 23:37:38.000', '2025-01-07 22:26:37.588', 0, NULL, 1, '流程组');
INSERT INTO `flyflow_menu_template` VALUES ('920', '89', 'report', 1, '/report/index', 'flyflow/views/report/index', NULL, 'a8a25b842a164e1886bc702c2a6aee06', 0, 3, '', '', '2023-06-09 23:35:14.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '流程报表');
INSERT INTO `flyflow_menu_template` VALUES ('95', '0', 'task', 2, '/task', 'Layout', NULL, '065e772414ca4d79af29128e35ee7ec0', 1, 3, 'flyflow:list', '', '2023-06-17 23:14:09.000', '2025-01-07 22:21:51.060', 0, NULL, 1, '任务管理');
INSERT INTO `flyflow_menu_template` VALUES ('96', '95', 'taskPending', 1, '/task/pending', 'flyflow/views/task/pending', NULL, '1c8bfba8eb7c41c4a7a3e52c02be6173', 1, 1, 'flyflow:file-editing', NULL, '2023-06-18 15:01:34.000', '2025-01-07 22:30:59.854', 0, NULL, 1, '待办任务');
INSERT INTO `flyflow_menu_template` VALUES ('97', '95', 'taskStarted', 1, '/task/started', 'flyflow/views/task/started', NULL, 'bd7490f33c7748a29ff651a20b204345', 1, 2, 'flyflow:folder-success-one', NULL, '2023-06-18 22:07:38.000', '2025-01-07 22:32:32.360', 0, NULL, 1, '我的发起');
INSERT INTO `flyflow_menu_template` VALUES ('98', '95', 'taskCC', 1, '/task/cc', 'flyflow/views/task/cc', NULL, '433234e2db04462cb7226b2d0dc0b70e', 1, 3, 'flyflow:send', NULL, '2023-06-22 23:38:52.000', '2025-01-07 22:33:00.703', 0, NULL, 1, '抄送给我');
INSERT INTO `flyflow_menu_template` VALUES ('99', '95', 'taskCompleted', 1, '/task/completed', 'flyflow/views/task/completed', NULL, '0e58d537ef3543e29ed2575f288fae5f', 1, 4, 'flyflow:file-success', NULL, '2023-06-23 10:19:04.000', '2025-01-07 22:31:37.078', 0, NULL, 1, '我的已办');
INSERT INTO `flyflow_menu_template` VALUES ('a937d7b648f5ce7c7b4bc0ba92933072', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:add', '475c6f94703e4f0f8d898386a5304b64', 1, 1, '', NULL, '2024-06-28 21:20:15.895', '2024-06-28 21:20:15.895', 0, NULL, 1, '新增人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('b0c14a2f6ec3a46b88ae50a05445f4e9', '1', 'PeopleRelation', 1, '/system/people_relation', 'system/people_relation/index', NULL, '6f0b742898ed4c3dae57ed2af5ebe862', 1, 1, 'flyflow:user-to-user-transmission', NULL, '2024-06-28 10:06:05.890', '2025-01-07 22:46:55.049', 0, NULL, 1, '业务人员关联');
INSERT INTO `flyflow_menu_template` VALUES ('b52880fc045e34f74b9b7f83e6d5fb99', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:edit', '6e27f8094b1b423f821abca94aee8641', 1, 1, '', NULL, '2024-06-28 21:20:32.718', '2024-06-28 21:20:32.718', 0, NULL, 1, '编辑人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('f365d76da94cea50af4ea7042dcb6cb8', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_biz:add', 'fcb40c810d2645839870ded3b12a6985', 1, 1, '', NULL, '2024-06-28 16:15:39.192', '2024-06-28 16:15:39.192', 0, NULL, 1, '新增人员关联');
INSERT INTO `flyflow_menu_template` VALUES ('f53bca2cfaae884842dd1989f1135cb1', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_biz:delete', 'fe29763fa3e84bf1b660aafee668bfd5', 1, 1, '', NULL, '2024-06-28 16:16:19.129', '2024-06-28 16:16:19.129', 0, NULL, 1, '删除人员关联');

-- ----------------------------
-- Table structure for flyflow_message
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_message`;
CREATE TABLE `flyflow_message`  (
                                    `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                    `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                    `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                    `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型',
                                    `readed_col` tinyint(1) NOT NULL COMMENT '是否已读',
                                    `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                    `biz_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务唯一id',
                                    `param_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息参数',
                                    `content_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息内容',
                                    `title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息头',
                                    `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                    `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                    `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程所属租户id',
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知消息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_message
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_message_template
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_message_template`;
CREATE TABLE `flyflow_message_template`  (
                                             `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                             `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                             `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                             `title_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
                                             `content_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内容',
                                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                             `type_col` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
                                             PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息模板' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_message_template
-- ----------------------------
INSERT INTO `flyflow_message_template` VALUES ('1', 0, '2025-04-04 22:42:39.000', '2025-04-04 22:42:42.000', '『${startUser.name}』提交的『${processInstanceRecord.name}』待您处理', '『${startUser.name}』提交的任务『${processInstanceRecord.name}』需要您来处理，请及时查看', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template` VALUES ('2', 0, '2025-04-04 22:59:59.923', '2025-04-04 23:00:23.206', '『${startUser.name}』提交的『${processInstanceRecord.name}』抄送给您', '『${startUser.name}』提交的任务『${processInstanceRecord.name}』抄送给您，请及时查看', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template` VALUES ('3', 0, '2025-04-04 23:01:58.000', '2025-04-04 23:02:01.000', '任务超时提醒', '『${startUser.name}』提交给您的的任务『${processInstanceRecord.name}』已超时，请及时处理', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template` VALUES ('4', 0, '2025-04-04 23:02:46.000', '2025-04-04 23:02:48.000', '您提交的流程『${processInstanceRecord.name}』已结束', '您发起的流程『${processInstanceRecord.name}』已结束，请查看', 'default', 'ProcessEndAlertStarter');
INSERT INTO `flyflow_message_template` VALUES ('5', 0, '2025-04-04 23:03:29.000', '2025-04-04 23:03:31.000', '催办任务', '『${startUser.name}』提醒您审批他的『${processInstanceRecord.name}』:『${remark}』', 'default', 'UrgeTask');
INSERT INTO `flyflow_message_template` VALUES ('6', 0, '2025-05-14 23:04:32.201', '2025-05-14 23:04:32.201', '您收到一条新的评论', '『${currentUser.name}』在流程『${processInstanceRecord.name}』中添加评论:${remark}，请查看', 'default', 'ProcessComment');

-- ----------------------------
-- Table structure for flyflow_message_template_variable
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_message_template_variable`;
CREATE TABLE `flyflow_message_template_variable`  (
                                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                      `name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变量名称',
                                                      `key_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '变量key',
                                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                      `type_col` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型',
                                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '消息模板-变量' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_message_template_variable
-- ----------------------------
INSERT INTO `flyflow_message_template_variable` VALUES ('1', 0, '2025-04-05 11:27:28.766', '2025-04-05 11:27:28.766', '发起人', 'startUser.name', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('10', 0, '2025-04-05 11:28:22.639', '2025-04-05 11:28:22.639', '催办意见', 'remark', 'default', 'UrgeTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('11', 0, '2025-05-14 23:04:32.352', '2025-05-14 23:04:32.352', '评论人', 'currentUser.name', 'default', 'ProcessComment');
INSERT INTO `flyflow_message_template_variable` VALUES ('12', 0, '2025-05-14 23:04:32.385', '2025-05-14 23:04:32.385', '流程名称', 'processInstanceRecord.name', 'default', 'ProcessComment');
INSERT INTO `flyflow_message_template_variable` VALUES ('13', 0, '2025-05-14 23:04:32.409', '2025-05-14 23:04:32.409', '评论内容', 'remark', 'default', 'ProcessComment');
INSERT INTO `flyflow_message_template_variable` VALUES ('2', 0, '2025-04-05 11:27:28.773', '2025-04-05 11:27:28.773', '流程名称', 'processInstanceRecord.name', 'default', 'TodoTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('3', 0, '2025-04-05 11:27:51.247', '2025-04-05 11:27:51.247', '发起人', 'startUser.name', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('4', 0, '2025-04-05 11:27:51.295', '2025-04-05 11:27:51.295', '流程名称', 'processInstanceRecord.name', 'default', 'CopyTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('5', 0, '2025-04-05 11:27:59.876', '2025-04-05 11:27:59.876', '发起人', 'startUser.name', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('6', 0, '2025-04-05 11:27:59.881', '2025-04-05 11:27:59.881', '流程名称', 'processInstanceRecord.name', 'default', 'ExpiredTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('7', 0, '2025-04-05 11:28:07.392', '2025-04-05 11:28:07.392', '流程名称', 'processInstanceRecord.name', 'default', 'ProcessEndAlertStarter');
INSERT INTO `flyflow_message_template_variable` VALUES ('8', 0, '2025-04-05 11:28:22.630', '2025-04-05 11:28:22.630', '发起人', 'startUser.name', 'default', 'UrgeTask');
INSERT INTO `flyflow_message_template_variable` VALUES ('9', 0, '2025-04-05 11:28:22.635', '2025-04-05 11:28:22.635', '流程名称', 'processInstanceRecord.name', 'default', 'UrgeTask');

-- ----------------------------
-- Table structure for flyflow_param_data
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_param_data`;
CREATE TABLE `flyflow_param_data`  (
                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                       `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                       `param_group_key_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参数组key',
                                       `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据',
                                       `param_key_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参数key',
                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       UNIQUE INDEX `idx_uniqueid_key5`(`param_group_key_col` ASC, `param_key_col` ASC) USING BTREE,
                                       INDEX `idx_tenant_id5`(`tenant_id` ASC) USING BTREE,
                                       INDEX `idx_param_group_key5`(`param_group_key_col` ASC) USING BTREE,
                                       INDEX `idx_param_key5`(`param_key_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_param_data
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_people_relation_biz
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_people_relation_biz`;
CREATE TABLE `flyflow_people_relation_biz`  (
                                                `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                                `remark_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                                                `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                                `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用',
                                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '业务人员关联业务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_people_relation_biz
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_people_relation_detail
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_people_relation_detail`;
CREATE TABLE `flyflow_people_relation_detail`  (
                                                   `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                   `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                   `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                   `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                   `type_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id或者部门id',
                                                   `contain_children_dept_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含下级部门',
                                                   `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept',
                                                   `biz_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务类型 参与人 join 经办人 handle',
                                                   `main_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务关联编码',
                                                   `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                   `biz_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '业务编码',
                                                   PRIMARY KEY (`id`) USING BTREE,
                                                   INDEX `idx_biz_code6`(`biz_code_col` ASC) USING BTREE,
                                                   INDEX `idx_biz_type6`(`biz_type_col` ASC) USING BTREE,
                                                   INDEX `idx_tenant_id6`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '业务人员关联具体明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_people_relation_detail
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_people_relation_main
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_people_relation_main`;
CREATE TABLE `flyflow_people_relation_main`  (
                                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                 `handle_title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '经办标题',
                                                 `code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                 `biz_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '业务编码',
                                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                 `join_title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '参与标题',
                                                 PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '业务人员关联--人员主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_people_relation_main
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_personal_cert
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_personal_cert`;
CREATE TABLE `flyflow_personal_cert`  (
                                          `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                          `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                          `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                          `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                          `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                          `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                          `cert_subject_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书主题',
                                          `cert_password_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书密码',
                                          `unique_code_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书唯一编码',
                                          `cert_sn_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '证书序列化',
                                          `pfx_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件内容',
                                          `effect_start_time_col` datetime NOT NULL COMMENT '证书生效开始日期',
                                          `effect_end_time_col` datetime NOT NULL COMMENT '证书生效结束日期',
                                          PRIMARY KEY (`id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '个人签章证书' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_personal_cert
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_post
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_post`;
CREATE TABLE `flyflow_post`  (
                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                 `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                 `status_col` int NULL DEFAULT 1 COMMENT '1启用0禁用',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_post
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process`;
CREATE TABLE `flyflow_process`  (
                                    `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                    `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                    `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                    `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程ID，关联Flowable的',
                                    `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
                                    `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置',
                                    `settings_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '设置项',
                                    `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组ID',
                                    `form_items_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单设置内容',
                                    `content_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程设置内容',
                                    `remark_col` varchar(125) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                                    `sort_col` int NOT NULL,
                                    `is_hidden_col` tinyint(1) NOT NULL COMMENT '0 正常 1=隐藏',
                                    `is_stop_col` tinyint(1) NOT NULL COMMENT '0 正常 1=停用 ',
                                    `admin_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程管理员',
                                    `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id',
                                    `admin_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员',
                                    `range_show_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示',
                                    `version_col` int NULL DEFAULT NULL COMMENT '版本',
                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                    `form_items_pc_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单设置内容pc',
                                    PRIMARY KEY (`id`) USING BTREE,
                                    INDEX `idx_flow_id7`(`flow_id_col` ASC) USING BTREE,
                                    INDEX `idx_unique_id7`(`unique_id_col` ASC) USING BTREE,
                                    INDEX `idx_tenant_id7`(`tenant_id` ASC) USING BTREE,
                                    INDEX `idx_update_time7`(`update_time` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_form
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_form`;
CREATE TABLE `flyflow_process_form`  (
                                         `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                         `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                         `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                         `unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程唯一id',
                                         `form_name_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                                         `form_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id',
                                         `form_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型',
                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                         `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                         `content_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单属性',
                                         `sort_index` int NULL DEFAULT NULL COMMENT '排序',
                                         PRIMARY KEY (`id`) USING BTREE,
                                         INDEX `idx_flow_id`(`flow_id_col` ASC) USING BTREE,
                                         INDEX `idx_unique_id`(`unique_id_col` ASC) USING BTREE,
                                         INDEX `idx_tenant_id`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程表单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_form
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_group
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_group`;
CREATE TABLE `flyflow_process_group`  (
                                          `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                          `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                          `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                          `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                          `group_name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名',
                                          `sort_col` int NOT NULL DEFAULT 0 COMMENT '排序',
                                          `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                          PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_group
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_assign_user_exception_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_assign_user_exception_record`;
CREATE TABLE `flyflow_process_instance_assign_user_exception_record`  (
                                                                          `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                          `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                          `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                          `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                          `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                          `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                          `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id',
                                                                          `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                          `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点id',
                                                                          `main_node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点唯一id',
                                                                          `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                                          `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                                          `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                          `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程所属租户id',
                                                                          `type_col` int NOT NULL COMMENT '类型',
                                                                          `content_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '描述内容',
                                                                          `target_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 目标关联用户id',
                                                                          `biz_type_col` int NOT NULL COMMENT '业务类型',
                                                                          PRIMARY KEY (`id`) USING BTREE,
                                                                          INDEX `idx_flow_id21`(`flow_id_col` ASC) USING BTREE,
                                                                          INDEX `idx_process_instance_id21`(`process_instance_id_col` ASC) USING BTREE,
                                                                          INDEX `idx_user_id21`(`user_id_col` ASC) USING BTREE,
                                                                          INDEX `idx_node_id21`(`node_id_col` ASC) USING BTREE,
                                                                          INDEX `idx_task_id21`(`task_id_col` ASC) USING BTREE,
                                                                          INDEX `idx_tenant_id21`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '执行人异常记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_assign_user_exception_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_assign_user_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_assign_user_record`;
CREATE TABLE `flyflow_process_instance_assign_user_record`  (
                                                                `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                                `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                                                `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点id',
                                                                `main_node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点唯一id',
                                                                `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                                `status_col` int NOT NULL COMMENT '节点状态',
                                                                `start_time_col` datetime NOT NULL COMMENT '开始时间',
                                                                `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                                `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                                `approve_desc_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见',
                                                                `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 节点名称',
                                                                `task_type_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型',
                                                                `local_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单本地数据',
                                                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                                `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程所属租户id',
                                                                `auto_col` tinyint(1) NULL DEFAULT 0 COMMENT '是否是自动完成',
                                                                `due_date_col` datetime NULL DEFAULT NULL COMMENT '任务过期时间',
                                                                PRIMARY KEY (`id`) USING BTREE,
                                                                INDEX `idx_flow_id8`(`flow_id_col` ASC) USING BTREE,
                                                                INDEX `idx_process_instance_id8`(`process_instance_id_col` ASC) USING BTREE,
                                                                INDEX `idx_user_id8`(`user_id_col` ASC) USING BTREE,
                                                                INDEX `idx_node_id8`(`node_id_col` ASC) USING BTREE,
                                                                INDEX `idx_task_id8`(`task_id_col` ASC) USING BTREE,
                                                                INDEX `idx_tenant_id8`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点记录-执行人' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_assign_user_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_comment
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_comment`;
CREATE TABLE `flyflow_process_instance_comment`  (
                                                     `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                     `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '回复的上级id',
                                                     `parent_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '回复的上级用户id',
                                                     `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                     `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                     `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                     `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                                     `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                                     `content_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论',
                                                     `image_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片列表',
                                                     `file_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文件列表',
                                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                     `parent_user_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '回复的上级租户id',
                                                     `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程所属租户id',
                                                     PRIMARY KEY (`id`) USING BTREE,
                                                     INDEX `idx_user_id13`(`user_id_col` ASC) USING BTREE,
                                                     INDEX `idx_flow_id13`(`flow_id_col` ASC) USING BTREE,
                                                     INDEX `idx_process_instance_id13`(`process_instance_id_col` ASC) USING BTREE,
                                                     INDEX `idx_tenant_id13`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程评论' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_comment
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_copy
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_copy`;
CREATE TABLE `flyflow_process_instance_copy`  (
                                                  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                  `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                  `start_time_col` datetime NOT NULL COMMENT ' 流程发起时间',
                                                  `node_time_col` datetime NOT NULL COMMENT '当前节点时间',
                                                  `start_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人',
                                                  `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                  `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                                  `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id',
                                                  `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组id',
                                                  `group_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称',
                                                  `process_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
                                                  `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点 名称',
                                                  `form_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单数据',
                                                  `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                  `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                  PRIMARY KEY (`id`) USING BTREE,
                                                  INDEX `idx_flow_id9`(`flow_id_col` ASC) USING BTREE,
                                                  INDEX `idx_process_instance_id9`(`process_instance_id_col` ASC) USING BTREE,
                                                  INDEX `idx_user_id9`(`user_id_col` ASC) USING BTREE,
                                                  INDEX `idx_tenant_id9`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程抄送数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_copy
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_form_value_change_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_form_value_change_record`;
CREATE TABLE `flyflow_process_instance_form_value_change_record`  (
                                                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                                      `form_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单名',
                                                                      `form_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id',
                                                                      `form_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型',
                                                                      `tenant_id` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                                      `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程所属租户id',
                                                                      `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                                                      `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                                                      `old_value_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '旧值',
                                                                      `new_value_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '新值',
                                                                      PRIMARY KEY (`id`) USING BTREE,
                                                                      INDEX `idx_flow_id11`(`flow_id_col` ASC) USING BTREE,
                                                                      INDEX `idx_process_instance_id11`(`process_instance_id_col` ASC) USING BTREE,
                                                                      INDEX `idx_user_id11`(`user_id_col` ASC) USING BTREE,
                                                                      INDEX `idx_tenant_id11`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程表单变化记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_form_value_change_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_node_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_node_record`;
CREATE TABLE `flyflow_process_instance_node_record`  (
                                                         `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                         `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                         `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                         `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                         `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                         `data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                                         `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                         `node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                         `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主节点id',
                                                         `start_end_main_node_type_col` int NULL DEFAULT NULL COMMENT '开始结束节点类型  1 开始节点 2结束节点',
                                                         `main_node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点唯一id',
                                                         `approve_result_col` int NULL DEFAULT NULL COMMENT '审批结果 1通过2拒绝',
                                                         `node_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点类型',
                                                         `node_name_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字',
                                                         `status_col` int NOT NULL COMMENT '节点状态0未开始1进行中2已结束3已撤销',
                                                         `auto_jump_to_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '要自动跳到的节点--现在只针对驳回后的审批通过',
                                                         `start_time_col` datetime NOT NULL COMMENT '开始时间',
                                                         `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                         `parent_node_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一层级id',
                                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                         PRIMARY KEY (`id`) USING BTREE,
                                                         INDEX `idx_flow_id12`(`flow_id_col` ASC) USING BTREE,
                                                         INDEX `idx_process_instance_id12`(`process_instance_id_col` ASC) USING BTREE,
                                                         INDEX `idx_node_id12`(`node_id_col` ASC) USING BTREE,
                                                         INDEX `idx_tenant_id12`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_node_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_oper_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_oper_record`;
CREATE TABLE `flyflow_process_instance_oper_record`  (
                                                         `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                         `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                         `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                         `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                         `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                                         `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id',
                                                         `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务主节点id',
                                                         `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点名称',
                                                         `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                                         `comment_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论',
                                                         `oper_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型',
                                                         `oper_desc_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作描述',
                                                         `image_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片列表',
                                                         `file_list_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '文件列表',
                                                         `sign_url_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签名的url',
                                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                         `process_tenant_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程所属租户id',
                                                         `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                         `contract_url_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签署合同的url',
                                                         `title_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标题',
                                                         PRIMARY KEY (`id`) USING BTREE,
                                                         INDEX `idx_user_id15`(`user_id_col` ASC) USING BTREE,
                                                         INDEX `idx_flow_id15`(`flow_id_col` ASC) USING BTREE,
                                                         INDEX `idx_process_instance_id15`(`process_instance_id_col` ASC) USING BTREE,
                                                         INDEX `idx_node_id15`(`node_id_col` ASC) USING BTREE,
                                                         INDEX `idx_tenant_id15`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程人员操作记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_oper_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_record`;
CREATE TABLE `flyflow_process_instance_record`  (
                                                    `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                    `name_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名字',
                                                    `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '头像',
                                                    `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人的用户id',
                                                    `main_dept_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发起人主部门id',
                                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                    `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                    `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                    `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                                    `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                                    `process_instance_biz_code_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务编码',
                                                    `process_instance_biz_key_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务key',
                                                    `suspend_col` tinyint(1) NULL DEFAULT 0 COMMENT '是否挂起了',
                                                    `form_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                                    `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组id',
                                                    `group_name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名称',
                                                    `status_col` int NULL DEFAULT 1 COMMENT '状态1进行中2已结束3已撤销',
                                                    `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                    `parent_process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级流程实例id',
                                                    `content_col` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '流程实例流程图',
                                                    `result_col` int NULL DEFAULT NULL COMMENT '结果1同意2拒绝3撤销',
                                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                    `parent_process_node_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点唯一id',
                                                    `parent_process_node_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点id',
                                                    PRIMARY KEY (`id`) USING BTREE,
                                                    INDEX `idx_flow_id14`(`flow_id_col` ASC) USING BTREE,
                                                    INDEX `idx_process_instance_id14`(`process_instance_id_col` ASC) USING BTREE,
                                                    INDEX `idx_user_id14`(`user_id_col` ASC) USING BTREE,
                                                    INDEX `idx_tenant_id14`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_sign_contract_node_file_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_sign_contract_node_file_record`;
CREATE TABLE `flyflow_process_instance_sign_contract_node_file_record`  (
                                                                            `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                            `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                            `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                            `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                            `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                            `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                            `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                            `file_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签署之后的文件url',
                                                                            `file_name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                                                                            PRIMARY KEY (`id`) USING BTREE,
                                                                            INDEX `idx_flow_id092301`(`flow_id_col` ASC) USING BTREE,
                                                                            INDEX `idx_process_instance_id092301`(`process_instance_id_col` ASC) USING BTREE,
                                                                            INDEX `idx_node_id092301`(`node_id_col` ASC) USING BTREE,
                                                                            INDEX `idx_tenant_id092301`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '签署合同节点下的文件记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_sign_contract_node_file_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_sign_contract_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_sign_contract_record`;
CREATE TABLE `flyflow_process_instance_sign_contract_record`  (
                                                                  `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                  `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                  `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                  `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                  `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                  `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                  `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                  `file_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签署之后的文件url',
                                                                  `file_name_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件名称',
                                                                  `sign_start_time_col` datetime NULL DEFAULT NULL COMMENT '签署开始时间',
                                                                  `sign_end_time_col` datetime NULL DEFAULT NULL COMMENT '签署结束时间',
                                                                  PRIMARY KEY (`id`) USING BTREE,
                                                                  INDEX `idx_flow_id092303`(`flow_id_col` ASC) USING BTREE,
                                                                  INDEX `idx_process_instance_id092303`(`process_instance_id_col` ASC) USING BTREE,
                                                                  INDEX `idx_node_id092303`(`node_id_col` ASC) USING BTREE,
                                                                  INDEX `idx_tenant_id092303`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '合同记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_sign_contract_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_sign_contract_user_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_sign_contract_user_record`;
CREATE TABLE `flyflow_process_instance_sign_contract_user_record`  (
                                                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                                       `update_time` datetime(3) NOT NULL COMMENT '更新时间',
                                                                       `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                                       `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                                       `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                                       `node_unique_id_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点唯一id',
                                                                       `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                                       `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                                       `sign_result_col` int NOT NULL COMMENT '签署结果  1未签署2已签署3拒签4签署中',
                                                                       `seal_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '签章类型',
                                                                       `sign_url_col` varchar(250) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签署之后的文件url',
                                                                       `config_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '签署配置',
                                                                       PRIMARY KEY (`id`) USING BTREE,
                                                                       INDEX `idx_flow_id092302`(`flow_id_col` ASC) USING BTREE,
                                                                       INDEX `idx_process_instance_id092302`(`process_instance_id_col` ASC) USING BTREE,
                                                                       INDEX `idx_user_id092302`(`user_id_col` ASC) USING BTREE,
                                                                       INDEX `idx_node_id092302`(`node_id_col` ASC) USING BTREE,
                                                                       INDEX `idx_task_id092302`(`task_id_col` ASC) USING BTREE,
                                                                       INDEX `idx_tenant_id092302`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户签署合同记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_sign_contract_user_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_instance_user_copy
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_user_copy`;
CREATE TABLE `flyflow_process_instance_user_copy`  (
                                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                       `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                       `start_user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人',
                                                       `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                       `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                                       `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组id',
                                                       `group_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称',
                                                       `process_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
                                                       `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                       PRIMARY KEY (`id`) USING BTREE,
                                                       INDEX `idx_flow_id16`(`flow_id_col` ASC) USING BTREE,
                                                       INDEX `idx_process_instance_id16`(`process_instance_id_col` ASC) USING BTREE,
                                                       INDEX `idx_user_id16`(`user_id_col` ASC) USING BTREE,
                                                       INDEX `idx_tenant_id16`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程抄送数据--用户和实例唯一值' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_user_copy
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_main
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_main`;
CREATE TABLE `flyflow_process_main`  (
                                         `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                         `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                         `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                         `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                                         `logo_col` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置',
                                         `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组ID',
                                         `sort_col` int NOT NULL,
                                         `unique_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id',
                                         `range_show_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示',
                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                         PRIMARY KEY (`id`) USING BTREE,
                                         INDEX `idx_unique_id17`(`unique_id_col` ASC) USING BTREE,
                                         INDEX `idx_group_id17`(`group_id_col` ASC) USING BTREE,
                                         INDEX `idx_tenant_id17`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_main
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_starter
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_starter`;
CREATE TABLE `flyflow_process_starter`  (
                                            `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                            `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                            `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                            `type_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id或者部门id',
                                            `contain_children_dept_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否包含下级部门',
                                            `type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept',
                                            `process_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程表id',
                                            `data_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据',
                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                            `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                            PRIMARY KEY (`id`) USING BTREE,
                                            INDEX `idx_flow_id18`(`flow_id_col` ASC) USING BTREE,
                                            INDEX `idx_process_id18`(`process_id_col` ASC) USING BTREE,
                                            INDEX `idx_tenant_id18`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程发起人范围' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_starter
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_process_sub_process
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_sub_process`;
CREATE TABLE `flyflow_process_sub_process`  (
                                                `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                `sub_flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '子流程id',
                                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                PRIMARY KEY (`id`) USING BTREE,
                                                INDEX `idx_flow_id19`(`flow_id_col` ASC) USING BTREE,
                                                INDEX `idx_tenant_id19`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程关联下的子流程' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_sub_process
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_role
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_role`;
CREATE TABLE `flyflow_role`  (
                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名字',
                                 `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                                 `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 PRIMARY KEY (`id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_role
-- ----------------------------
INSERT INTO `flyflow_role` VALUES ('1', 0, '2023-06-08 22:49:41.000', '2023-06-08 22:49:43.000', '超级管理员', 'ROOT', 1, '1');
INSERT INTO `flyflow_role` VALUES ('2', 1, '2023-06-08 23:01:30.000', '2023-12-03 22:31:39.000', '系统管理员', 'ADMIN', 1, '1');
INSERT INTO `flyflow_role` VALUES ('32', 1, '2023-06-10 23:39:23.000', '2023-06-10 23:41:17.000', '测试角色', 'test', 1, '1');
INSERT INTO `flyflow_role` VALUES ('33', 0, '2023-06-10 23:44:17.000', '2023-06-10 23:44:17.000', '测试', 'ts', 1, '1');

-- ----------------------------
-- Table structure for flyflow_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_role_menu`;
CREATE TABLE `flyflow_role_menu`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `role_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色ID',
                                      `menu_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单ID',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_role_menu
-- ----------------------------
INSERT INTO `flyflow_role_menu` VALUES ('02b68544480bd1b331071491a3577899', 'ROOT', '45fdfaa0c84844eb8f6b5bd9ed2f2555', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('03d92ca19da3a6e8d8505bba3031a979', 'ROOT', 'ef153859d6cd424ba939d31fdce9dab6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('06bca8f6ab8d36430d4bb519f1dcf74e', 'ROOT', '6b631408043845ef9c9735b633165bbe', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('0e9cbf5e0b6932a0028f1c6392dd7aae', 'ROOT', 'c70425a044994d5e9aee94ba4f2ff52e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('1452f266e0641a8bc4b26d540ad23896', 'ROOT', 'fea6715b201d44d4adcecddb5d48ba18', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('172eb2d0d15db695925bc5d3ffc2267d', 'ROOT', '619d60464c704e12aeeb3bbeb7fed52b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('1b44036d8428d7d48ae83a595e852bc5', 'ROOT', '3eb3be77371b4472bd6dfaad2a48ab94', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('1b5f4a5c24ce3b1e39a8eec424f12752', 'ROOT', '6943b97336544b4780cdad12ee3f40dc', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('2058a7dbc641fec6b665db5a147946de', 'ROOT', '17aa2cbc65a842ed868386974fd67bfd', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('21d671005000a01422e593e7df2a9137', 'ROOT', '4a3a8d4feec841e2b41a2cd21040bd7e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('223352602e12dd8bc641e49882df7351', 'ROOT', '811f97eb71fa43cab3e1f21a4004ff42', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('23a72de2867c8086215eb1714906a45d', 'ROOT', 'a1c1761e2b1f469f9610f4b753f3fd3e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('25163de9012f208f56ad50038dbeb615', 'ROOT', 'bd9aac211ab04413bf8e020eef4171fb', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('263472055418589186', 'ROOT', '8ad8169ff91442deb8586fa00b262be8', 0, '2025-03-29 14:04:53.085', '2025-03-29 14:04:53.085', '1');
INSERT INTO `flyflow_role_menu` VALUES ('263472055422783488', 'ROOT', '942e899c442949e78b58991b9b7b50dd', 0, '2025-03-29 14:04:53.086', '2025-03-29 14:04:53.086', '1');
INSERT INTO `flyflow_role_menu` VALUES ('263472055422783489', 'ROOT', 'b6ffecf439704f5a984ddcee983bc856', 0, '2025-03-29 14:04:53.086', '2025-03-29 14:04:53.086', '1');
INSERT INTO `flyflow_role_menu` VALUES ('263472055422783490', 'ROOT', '6665a262e97745a980935acc2a621801', 0, '2025-03-29 14:04:53.086', '2025-03-29 14:04:53.086', '1');
INSERT INTO `flyflow_role_menu` VALUES ('266074804224155650', 'ROOT', '998080c942f347e893b1b3d2f150d347', 0, '2025-04-05 18:27:16.757', '2025-04-05 18:27:16.757', '1');
INSERT INTO `flyflow_role_menu` VALUES ('266074804228349952', 'ROOT', '524d4d4d974846f1a966dea53b89e6f1', 0, '2025-04-05 18:27:16.758', '2025-04-05 18:27:16.758', '1');
INSERT INTO `flyflow_role_menu` VALUES ('2828e59d8c3476563e383e744f2b2dc2', 'ROOT', 'dd648a3583204d99b243a0c0d020c21a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('295481335641358337', 'ROOT', '992532e166b5461d8d4e0eb138eab05c', 0, '2025-06-25 21:58:20.194', '2025-06-25 21:58:20.194', '1');
INSERT INTO `flyflow_role_menu` VALUES ('295685002117279746', 'ROOT', '5cb13fb3724a42f989c0d89ef7a4d288', 0, '2025-06-26 11:27:38.066', '2025-06-26 11:27:38.066', '1');
INSERT INTO `flyflow_role_menu` VALUES ('295685002117279747', 'ROOT', '97b95bdeee3f43c198da4ceebeb47b68', 0, '2025-06-26 11:27:38.067', '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` VALUES ('295685002121474048', 'ROOT', 'ba5347be586e40659e75bcdfa7324fff', 0, '2025-06-26 11:27:38.067', '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` VALUES ('295685002121474049', 'ROOT', '8ca0a09274be41c48c7ff943a04ca2ac', 0, '2025-06-26 11:27:38.067', '2025-06-26 11:27:38.067', '1');
INSERT INTO `flyflow_role_menu` VALUES ('303829445018013698', 'ROOT', '04248bfb6371439497bd96c3587e9602', 0, '2025-07-18 22:50:44.570', '2025-07-18 22:50:44.570', '1');
INSERT INTO `flyflow_role_menu` VALUES ('303829445022208000', 'ROOT', '8a1ad3eaae3540dd92cd5bdd10cfb208', 0, '2025-07-18 22:50:44.571', '2025-07-18 22:50:44.571', '1');
INSERT INTO `flyflow_role_menu` VALUES ('303829445022208001', 'ROOT', '46b2370fc4b749d18394e54d91c8b004', 0, '2025-07-18 22:50:44.571', '2025-07-18 22:50:44.571', '1');
INSERT INTO `flyflow_role_menu` VALUES ('303829445022208002', 'ROOT', 'aadcfc5926394daba33fcd4335173eb7', 0, '2025-07-18 22:50:44.571', '2025-07-18 22:50:44.571', '1');
INSERT INTO `flyflow_role_menu` VALUES ('30a4cd93cf5a6bda59585c4fbdd22129', 'ROOT', '454a654df07f43279b6acfaaaad99b50', 1, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('315cdc03229832665494173a05643e1d', 'ROOT', '502b4bc8119946ab9c04eb69044e987a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('328464009882865664', 'ROOT', 'cc0d28de9a30463ab61d40a3aa614678', 0, '2025-09-24 22:19:42.522', '2025-09-24 22:19:42.522', '1');
INSERT INTO `flyflow_role_menu` VALUES ('328464009887059968', 'ROOT', '4720fe23115c4ce29b56a6438490669c', 0, '2025-09-24 22:19:42.523', '2025-09-24 22:19:42.523', '1');
INSERT INTO `flyflow_role_menu` VALUES ('328464009891254272', 'ROOT', '1533752c18f04bbfaa5e123a45d5d485', 0, '2025-09-24 22:19:42.524', '2025-09-24 22:19:42.524', '1');
INSERT INTO `flyflow_role_menu` VALUES ('32c44d4954c73ac00342a6b3ad61e5fd', 'ROOT', 'fbdb786c428c4d4ea4af3a9cd4530bae', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('336777221990100994', 'ROOT', 'd81620976afd485180f1e7cf02364118', 0, '2025-10-17 20:53:26.740', '2025-10-17 20:53:26.740', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3390dc162a83c053ca788077e4cd62c0', 'ROOT', '6e27f8094b1b423f821abca94aee8641', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('344f029f3f4668059a524ec88919c315', 'ROOT', '6f0b742898ed4c3dae57ed2af5ebe862', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('39257d7cbea68dd0e702875cf4214cef', 'ROOT', '3b932d01226543fbbcc4d488470e6535', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3983dabcd50d3b8233af238e1775599a', 'ROOT', '168ea183029146e396ea43e04961e3b9', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3b243ff62fc8a517df86e43d8ac760f4', 'ROOT', 'daf54935aca5400aa8582f1e6dd9c8b5', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3cb0a6fa4985b666d20ea33714e8cda9', 'ROOT', '64039fc226c347b59a9869fc4f01e59c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3cef654c357404b55b3e30db4c241d3b', 'ROOT', 'a5882605c8504ae4bb3d9f30bc1960e6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3dc8d15a4340a6ec4cf739d46212363f', 'ROOT', '56263cd6bda14dc0bd7c167076dccb35', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3e913a08671b2be1a136c3ef0c32b26c', 'ROOT', '39a32efb96fe40b094691786bc6c9cdf', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3eb28be103c4a62b1f4c320f458f39e0', 'ROOT', '6976632333664fefaaf96faa5151cc5b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('3f6706c5bcc15fecd99d346eb0da4e24', 'ROOT', '0b6fffe87c4841a182e705fbbbd94870', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('40f9079c0b1ab09dbd17fefb0c164df7', 'ROOT', 'a8a25b842a164e1886bc702c2a6aee06', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('4414fddcae6ba507f3032c345da780e1', 'ROOT', '4c68ec4ee5b94e2f862c4ec588a31b72', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('4576c7b56ff4b3fea50bd70397c03e02', 'ROOT', '1c8bfba8eb7c41c4a7a3e52c02be6173', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('497d7cf2bb9d0d5ae4fad0208a07468d', 'ROOT', 'fe29763fa3e84bf1b660aafee668bfd5', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('52dd6bf2bb87c60b35799cf936bfc937', 'ROOT', '19b2c513a6194b78a15238ead91af2bb', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('59f79767cf0959d17cfc9c6c1cd8b1cf', 'ROOT', '4b2bc89a23f34e5585e3eb539294226c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('5ee4e7734987f21ea9203fcc8ae72aef', 'ROOT', 'c8bf47cc2d6f4c9db00f55b13115f1b8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('65b4a304b720180bd3412688bdd4f558', 'ROOT', '688c55a7733543e4bff4cdf2e68284ef', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('66e5415d141b72d9947499631a6922f4', 'ROOT', '6976632333664fefaaf96faa5151cc5a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('682cf449850b13d3006a17f7365cfdef', 'ROOT', '0e58d537ef3543e29ed2575f288fae5f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('69faa0bf0f6f08f58eddbad4b73c552c', 'ROOT', 'fcb40c810d2645839870ded3b12a6985', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('6b2b398b80c926f0bc44f430db26a504', 'ROOT', '0a8bb8a7a94443c8851b9b5de11c87f6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('774e98b1264d6d40ec2562a2b373a64b', 'ROOT', 'ecaef2b6b483491faffa8f9d6481612d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('7d02d0ddcec785e9270f20a5dcc5e6b4', 'ROOT', 'c73ff23edccc40e08d5b83c6bd88720f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('7ea25e9028ddb2bccf46350f38e49206', 'ROOT', '0c95fef0133d4547944a134b2ff78a9c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('8165123e85ab786c7c79d9a9a520f9d7', 'ROOT', '21ecea19099e4e349482335b502cf581', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('874d58cca6ff46321cf4cb415dd3fe14', 'ROOT', 'dd829857cb5844f9af6516cb60f1c200', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('8f561f9f947f56adbed2a308ae896275', 'ROOT', 'c6c64d94f6b441f48268db1bec946ecf', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('8f57d381b58c2e2978355f8643529e57', 'ROOT', '979f3f3b325e4a37b29dd5f0c32f105a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('90681fc707f7abb33c1c1abd0021f303', 'ROOT', '70ece89aa2eb4417b798dd13ce776bb0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('924a96d0bb502b520f0fe5c95dd64196', 'ROOT', '77e78bd56fb1415f8d09d2813d2a673f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('94bb1821ec6be847f11e35efd5e6e6fb', 'ROOT', '065e772414ca4d79af29128e35ee7ec0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('98525814c7368339acedc89c320b7fa6', 'ROOT', 'dd64fba3de7d45cc8cfba5eee2058ebe', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('9ea1e5af1329761f289a42bbdfd30db4', 'ROOT', '433234e2db04462cb7226b2d0dc0b70e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('a08866fc6fb1dc4b19b81ea11ac06cb1', 'ROOT', '27ebe61d4de24ec5959da5e14b32dc6b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('a819e028bce3c2b6b06df5547d5ebe4e', 'ROOT', '8cf32124c97d4edba118717ec6579247', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('af0ba60f4d5b9e3193eebda867110158', 'ROOT', '2a42e9ddd7a349d49a5c67086d94eace', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('b377f1ea3ce16069311fdc213f4218d5', 'ROOT', '475c6f94703e4f0f8d898386a5304b64', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('b771932b40ab2c99870b1a6f22a50de6', 'ROOT', '2fabd6bd0f894d108ae3fa9027907443', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('b86a35b32ec12bd310fd7bfac8eb0606', 'ROOT', 'a8a25b842a164e1886bc70bc2a6aee06', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('b8b60c969da735bb0b1b3456690ea7e1', 'ROOT', '1327a37489854dab9e63d593242908a8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('bf62091fb29880e1dbcaae2e413e9fd8', 'ROOT', '63ff96be35f64f0bbfa78af3ed1dcc7c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('c069ec0b7a3369c4213dbde86ba84dc2', 'ROOT', '1c4c899639fa47eabf0efbb9685685fa', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('c46a53528b3c8391089f753bfc12b8ae', 'ROOT', '0744cf7a1f554c27b092c65ca3ab7032', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('cabc18ee9110c8b19564e471a06abeca', 'ROOT', '37e7a21cbf414c8c89216e88788e64f0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('d14da8feace8428fd5c3473542bdf036', 'ROOT', '3f61eb138f1f4c59a66ac2674c03ec1e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('d26e03651d4d39749cd8efb30d77a0df', 'ROOT', '09b27c03bdb34e16b089f972acb691e8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('d62b8811014048924269a70a939b3108', 'ROOT', '40a7485d7fb644abb9a93da854384e77', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('d6ef462d96c9efabf8589e482e0e3f1d', 'ROOT', 'dcbda6597893487faaabe579cfc6a81d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('e17169e57c75a6bb6bad3a765320cf09', 'ROOT', 'bd7490f33c7748a29ff651a20b204345', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('e7e72c01de75a72543d44e9474918808', 'ROOT', '017a865ef8d140e3997c8e7bf9d8294d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('e92bee703d505ee5fa44555747ca79d7', 'ROOT', 'ce97ba0802af4cbdb6efc08467e7f8ad', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('ef72d808a9974e8151765fe64990412b', 'ROOT', '778bb0bd6c094e5b8fe73187c8754f05', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('f1a75c738ba06d36a6f75d18511708ed', 'ROOT', '3a230d622a6f49d688a82b326c92631a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('f5ea4611ae2feb96e40c8e10b87b72ae', 'ROOT', 'f438d04126634917b84924eea27d533a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('f87dda789dfa48be6c31e04ac9f3054b', 'ROOT', '710cfa6f1e894159a2ac6bf224b44206', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('fb0eeeecfa87804ab1cc77748b29bf09', 'ROOT', 'ce7e911b475d4fe693e9f908f66d1dd2', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');
INSERT INTO `flyflow_role_menu` VALUES ('ffe2cec5ad49f86f8a66d65734de97e4', 'ROOT', 'ef284cc914aa42858bf13767de63914c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '1');

-- ----------------------------
-- Table structure for flyflow_signature_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_signature_record`;
CREATE TABLE `flyflow_signature_record`  (
                                             `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                             `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                             `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                             `url_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片地址',
                                             `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                             PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '签名记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_signature_record
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_tenant
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_tenant`;
CREATE TABLE `flyflow_tenant`  (
                                   `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                   `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                   `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                   `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                   `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '名字',
                                   `admin_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员id',
                                   `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用',
                                   `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                   `admin_phone_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员手机号',
                                   `admin_name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员姓名',
                                   `default_external_task_recipient_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '默认的外部任务对接人id',
                                   `default_external_task_recipient_content_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '默认的外部任务对接人信息  包括id和姓名',
                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '租户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_tenant
-- ----------------------------
INSERT INTO `flyflow_tenant` VALUES ('1795267175501979649', 0, '2024-05-28 09:33:44.000', '2024-05-28 09:33:44.000', 'FlyFlow', '225179802422190080', 1, '1', '18912914889', '宇文荒雪', NULL, NULL);

-- ----------------------------
-- Table structure for flyflow_user
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user`;
CREATE TABLE `flyflow_user`  (
                                 `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                 `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
                                 `pinyin_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音  全拼',
                                 `py_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音, 首字母缩写',
                                 `avatar_url_col` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像url',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                 `password_key_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录密码校验key',
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `password_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录密码',
                                 `email_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电子邮箱',
                                 `phone_col` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
                                 `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用',
                                 `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '直属领导id',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 `is_fs_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是飞书账号，只有飞书账号才会给飞书发消息',
                                 `is_dd_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是钉钉账号',
                                 `is_qw_account_col` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否是企微账号',
                                 PRIMARY KEY (`id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user
-- ----------------------------
INSERT INTO `flyflow_user` VALUES ('225179799905607680', '段博雅', 'duanboya', 'dby', NULL, 0, '2024-12-13 22:05:07.940', '126e0d365dcb45e89d8035d27779e7ce', '2024-12-13 22:05:07.940', '8dc6182d36d1085f00e69236f68cd2d5', NULL, '18959010160', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179800341815296', '陆淮宁', 'luhuaining', 'lhn', NULL, 0, '2024-12-13 22:05:08.039', 'c44fcc51e24d4633aed5020d616c64c1', '2024-12-13 22:05:08.039', '5e3408144a07a4aa5cd05c4811083e93', NULL, '18927141271', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179800597667840', '骆成言', 'luochengyan', 'lcy', NULL, 0, '2024-12-13 22:05:08.100', '812294eea8c84799982d6c62bac1de2c', '2024-12-13 22:05:08.100', '41f784a1aafa6b2cee89b878b661cf72', NULL, '18956632480', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179800845131776', '晏不寐', 'yanbumei', 'ybm', NULL, 0, '2024-12-13 22:05:08.159', '9623ab08f3364b3ca1b7392cb639cd33', '2024-12-13 22:05:08.159', '41aab0e2b49b332a47d3bd2509ad5bd8', NULL, '18944948844', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179801092595712', '唐贞翌', 'tangzhenyi', 'tzy', NULL, 0, '2024-12-13 22:05:08.218', '3495e8d966a34b7ca1af68db1e1eeb10', '2024-12-13 22:05:08.218', 'e351571af51d82c21d6ca3c48c89ae8a', NULL, '18925883861', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179801344253952', '程恨风', 'chenghenfeng', 'chf', NULL, 0, '2024-12-13 22:05:08.278', '9e6dde10bcae4789821f56604c09ddd1', '2024-12-13 22:05:08.278', 'a56152382b870fe4b2aca07b23ef3923', NULL, '18994612969', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179801604300800', '苏瑾珏', 'sujinjue', 'sjj', NULL, 0, '2024-12-13 22:05:08.340', '6dba91da07a94e7c8634d3aa8edeafee', '2024-12-13 22:05:08.340', '0dac3f9ae3ec8b214d5e931267dfed50', NULL, '18953151296', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179801864347648', '顾潇然', 'guxiaoran', 'gxr', NULL, 0, '2024-12-13 22:05:08.402', '5a8069c2003146589691425e55b55082', '2024-12-13 22:05:08.402', 'a23ac822b640bdec848bffade21683cb', NULL, '18912825929', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179802136977408', '柳云', 'liuyun', 'ly', NULL, 0, '2024-12-13 22:05:08.467', '77be887d9cfb472abb9d8c6169a1c8cc', '2024-12-13 22:05:08.467', '32c4c763148ee8260192aa013d5b2822', NULL, '18974514487', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179802422190080', '宇文荒雪', 'yuwenhuangxue', 'ywhx', NULL, 0, '2024-12-13 22:05:08.535', '42a6d63876184ed6ba36b5d4ca4045e6', '2024-12-13 22:05:08.535', 'c7ca691af59ce491196413fe9a9479f0', NULL, '18912914889', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179802673848320', '神傲冥', 'shenaoming', 'sam', NULL, 0, '2024-12-13 22:05:08.597', 'c090287a75744edcad60192a95d78ac3', '2024-12-13 22:05:08.597', '7f82fc20d78e0eff6ceb0d7a8d7bb628', NULL, '18973658999', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179802921312256', '习羽皇', 'xiyuhuang', 'xyh', NULL, 0, '2024-12-13 22:05:08.654', 'c3d6488a37b84875a6488e5ac069a9ee', '2024-12-13 22:05:08.654', 'b6ceeb5ec7370bbef594fd84a5269f1c', NULL, '18957524902', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179803164581888', '温子然', 'wenziran', 'wzr', NULL, 0, '2024-12-13 22:05:08.712', '6f99f199d70f4c89955d923c3d1e6b53', '2024-12-13 22:05:08.712', '0502832e40e4a0eb4c3cc3691ee66b6c', NULL, '18951710470', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179803428823040', '温止陌', 'wenzhimo', 'wzm', NULL, 0, '2024-12-13 22:05:08.775', 'af21e970dce54f8e92f38d234faf4dbb', '2024-12-13 22:05:08.775', '74629a1b99412e9974142c18bf7c8af3', NULL, '18979476728', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179803680481280', '君澜殇', 'junlanshang', 'jls', NULL, 0, '2024-12-13 22:05:08.835', '2b553d08ecfa412a8e856830dd834a19', '2024-12-13 22:05:08.835', '38f5e59314b1015b2f80cd42acee90da', NULL, '18967207881', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179803919556608', '公冶胤画', 'gongyeyinhua', 'gyyh', NULL, 0, '2024-12-13 22:05:08.892', '8e1835cb102d4b4486c4d336a67771ac', '2024-12-13 22:05:08.892', '28718f33d5f3b14888025808cff134f8', NULL, '18984538949', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179804154437632', '冷孤烟', 'lengguyan', 'lgy', NULL, 0, '2024-12-13 22:05:08.948', '3c3425ae1e4b4d02a2f73a5506ae9572', '2024-12-13 22:05:08.948', '3d1c7ae745f6cc4f5611f63773713fbd', NULL, '18993723057', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179804393512960', '南宫夜', 'nangongye', 'ngy', NULL, 0, '2024-12-13 22:05:09.005', '53d780c17b6d4309b64eb33aa53145bb', '2024-12-13 22:05:09.005', 'b64c0d8daf620df1ce7e5a2f440b328f', NULL, '18912511883', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225179804636782592', '百里宸渊', 'bailichenyuan', 'blcy', NULL, 0, '2024-12-13 22:05:09.063', '3f764ee7a6e0462c8a5a1d830e435983', '2024-12-13 22:05:09.063', '7d195f524c5b462a66bb5fd7d4951979', NULL, '18924016361', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180619703222272', '段博雅', 'duanboya', 'dby', NULL, 0, '2024-12-13 22:08:23.395', '420bc2340bd3419dbd9ea790bff636cc', '2024-12-13 22:08:23.395', '91fb3df71a9fc9820c9f5761a7f0734e', NULL, '18925200618', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180620181372928', '陆淮宁', 'luhuaining', 'lhn', NULL, 0, '2024-12-13 22:08:23.504', '37ebc6c866c84ad7b9428951956d984b', '2024-12-13 22:08:23.504', '3f6889aba0fd8f433aae27037e32ed1e', NULL, '18980373140', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180620428836864', '骆成言', 'luochengyan', 'lcy', NULL, 0, '2024-12-13 22:08:23.563', 'f21e4e11cc54462baf1b0f175e13bc65', '2024-12-13 22:08:23.563', 'ccfb95049f9a310a37421fe64c15700c', NULL, '18982647071', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180620680495104', '晏不寐', 'yanbumei', 'ybm', NULL, 0, '2024-12-13 22:08:23.623', '7d41531ffb10449d9c1cab78fb85db1a', '2024-12-13 22:08:23.623', '718dd5e7135b81c8998c01f575520bf8', NULL, '18951837171', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180620940541952', '唐贞翌', 'tangzhenyi', 'tzy', NULL, 0, '2024-12-13 22:08:23.685', 'a2a6406dcc7b4f8bb2682dd4e41cdb24', '2024-12-13 22:08:23.685', '77f0a268047b7408b04458665b12ec0b', NULL, '18955022168', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180621200588800', '程恨风', 'chenghenfeng', 'chf', NULL, 0, '2024-12-13 22:08:23.747', '0646d84691ed42a9980fd615f52d69ca', '2024-12-13 22:08:23.747', '1504adf98d83345ce517a1e8b7b8ef90', NULL, '18946013453', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180621456441344', '苏瑾珏', 'sujinjue', 'sjj', NULL, 0, '2024-12-13 22:08:23.808', '995adf8ce9964274b8deedb5819bc598', '2024-12-13 22:08:23.808', 'bfde5129a53c0995778fb3bab529786e', NULL, '18932083282', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180621703905280', '顾潇然', 'guxiaoran', 'gxr', NULL, 0, '2024-12-13 22:08:23.867', '74cb31bb1f02493ab7c09e0379c8c25f', '2024-12-13 22:08:23.867', 'ad2e41334d43e3d7581db8099acbf3ce', NULL, '18939792929', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180621955563520', '柳云', 'liuyun', 'ly', NULL, 0, '2024-12-13 22:08:23.927', '50d6f319d8b0495e8be259940bfbf0f5', '2024-12-13 22:08:23.927', '68807207d5d5e7ee342705a7525e4c29', NULL, '18925359748', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180622228193280', '宇文荒雪', 'yuwenhuangxue', 'ywhx', NULL, 0, '2024-12-13 22:08:23.992', 'd5c87293db934b17bf7357e31a3bd8b6', '2024-12-13 22:08:23.992', 'b1adc43f3c956cc93e09047af951cb88', NULL, '18980104276', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180622500823040', '神傲冥', 'shenaoming', 'sam', NULL, 0, '2024-12-13 22:08:24.057', '572dcec11fe94431add9c6918fcf82f5', '2024-12-13 22:08:24.057', 'd84f3df02458dee52fda5192825af714', NULL, '18915418174', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180622735704064', '习羽皇', 'xiyuhuang', 'xyh', NULL, 0, '2024-12-13 22:08:24.113', '20fa6856ed55417ca8297541299339b8', '2024-12-13 22:08:24.113', 'dc9930bf6f3d8f9bf3c72c7c709b2f24', NULL, '18969218391', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180622970585088', '温子然', 'wenziran', 'wzr', NULL, 0, '2024-12-13 22:08:24.169', '4f689f100178415499fef4875b91764a', '2024-12-13 22:08:24.169', '8a4832afa2678e46def28ed23b58ca4e', NULL, '18954142024', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180623243214848', '温止陌', 'wenzhimo', 'wzm', NULL, 0, '2024-12-13 22:08:24.234', 'f6c4b3f19b9649b981c4ec58efddb419', '2024-12-13 22:08:24.234', '456d70013a870f6dfed6fd1e312004bd', NULL, '18934885365', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180623486484480', '君澜殇', 'junlanshang', 'jls', NULL, 0, '2024-12-13 22:08:24.292', '27f830818d7141c48f140d0ca0ddf252', '2024-12-13 22:08:24.292', '1e66f0636f923c1cd20b71491c8d8f34', NULL, '18950764586', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180623717171200', '公冶胤画', 'gongyeyinhua', 'gyyh', NULL, 0, '2024-12-13 22:08:24.347', '61adcea5ff1140c1886dbf3f9b95e1e2', '2024-12-13 22:08:24.347', 'dd4711a18bb318acf9213a060db926ab', NULL, '18912822326', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180623952052224', '冷孤烟', 'lengguyan', 'lgy', NULL, 0, '2024-12-13 22:08:24.403', '9ba107b286944eb298608e5c01735c18', '2024-12-13 22:08:24.403', 'b530b924c77eaabed9b91dc3fa061d3c', NULL, '18974705792', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180624220487680', '南宫夜', 'nangongye', 'ngy', NULL, 0, '2024-12-13 22:08:24.467', '7b5c2ed06ad24831a3343b73c33e2b99', '2024-12-13 22:08:24.467', '5b9f0e47df69a68559cd5f42e7d13593', NULL, '18970767241', 1, NULL, '1', 0, 0, 0);
INSERT INTO `flyflow_user` VALUES ('225180624463757312', '百里宸渊', 'bailichenyuan', 'blcy', NULL, 0, '2024-12-13 22:08:24.525', '82b0b1c1c5d74eee89400b4f1014a4f5', '2024-12-13 22:08:24.525', '7e1fcc15466ef234566c2edaa13d9dfc', NULL, '18993033579', 1, NULL, '1', 0, 0, 0);

-- ----------------------------
-- Table structure for flyflow_user_field
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_field`;
CREATE TABLE `flyflow_user_field`  (
                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                       `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                       `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                       `type_col` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字段类型',
                                       `required_col` tinyint(1) NOT NULL COMMENT '是否必填',
                                       `props_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置json字符串',
                                       `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段',
                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                       PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_field
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_user_field_data
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_field_data`;
CREATE TABLE `flyflow_user_field_data`  (
                                            `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                            `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                            `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                            `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                            `data_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据',
                                            `key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段',
                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                            PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户字段-数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_field_data
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_user_label
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_label`;
CREATE TABLE `flyflow_user_label`  (
                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                       `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                       `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                       `label_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签key',
                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                       `label_group_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签组key',
                                       `query_label_key_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签查询key',
                                       PRIMARY KEY (`id`) USING BTREE,
                                       INDEX `idx_user_id20`(`user_id_col` ASC) USING BTREE,
                                       INDEX `idx_query_label_key20`(`query_label_key_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户-标签' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_label
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_user_post
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_post`;
CREATE TABLE `flyflow_user_post`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                      `post_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '岗位id',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户-岗位' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_post
-- ----------------------------

-- ----------------------------
-- Table structure for flyflow_user_role
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_role`;
CREATE TABLE `flyflow_user_role`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                      `role_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户-角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_role
-- ----------------------------
INSERT INTO `flyflow_user_role` VALUES ('225179800111128576', 0, '2024-12-13 22:05:07.984', '2024-12-13 22:05:07.984', '225179799905607680', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179800371175424', 0, '2024-12-13 22:05:08.046', '2024-12-13 22:05:08.046', '225179800341815296', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179800627027968', 0, '2024-12-13 22:05:08.107', '2024-12-13 22:05:08.107', '225179800597667840', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179800878686208', 0, '2024-12-13 22:05:08.167', '2024-12-13 22:05:08.167', '225179800845131776', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179801121955840', 0, '2024-12-13 22:05:08.225', '2024-12-13 22:05:08.225', '225179801092595712', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179801377808384', 0, '2024-12-13 22:05:08.286', '2024-12-13 22:05:08.286', '225179801344253952', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179801633660928', 0, '2024-12-13 22:05:08.347', '2024-12-13 22:05:08.347', '225179801604300800', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179801897902080', 0, '2024-12-13 22:05:08.410', '2024-12-13 22:05:08.410', '225179801864347648', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179802170531840', 0, '2024-12-13 22:05:08.476', '2024-12-13 22:05:08.476', '225179802136977408', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179802455744512', 0, '2024-12-13 22:05:08.543', '2024-12-13 22:05:08.543', '225179802422190080', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179802711597056', 0, '2024-12-13 22:05:08.604', '2024-12-13 22:05:08.604', '225179802673848320', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179802954866688', 0, '2024-12-13 22:05:08.662', '2024-12-13 22:05:08.662', '225179802921312256', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179803198136320', 0, '2024-12-13 22:05:08.720', '2024-12-13 22:05:08.720', '225179803164581888', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179803458183168', 0, '2024-12-13 22:05:08.782', '2024-12-13 22:05:08.782', '225179803428823040', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179803714035712', 0, '2024-12-13 22:05:08.844', '2024-12-13 22:05:08.844', '225179803680481280', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179803944722432', 0, '2024-12-13 22:05:08.899', '2024-12-13 22:05:08.899', '225179803919556608', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179804179603456', 0, '2024-12-13 22:05:08.954', '2024-12-13 22:05:08.954', '225179804154437632', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179804427067392', 0, '2024-12-13 22:05:09.013', '2024-12-13 22:05:09.013', '225179804393512960', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225179804661948416', 0, '2024-12-13 22:05:09.070', '2024-12-13 22:05:09.070', '225179804636782592', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180619946491904', 0, '2024-12-13 22:08:23.448', '2024-12-13 22:08:23.448', '225180619703222272', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180620210733056', 0, '2024-12-13 22:08:23.511', '2024-12-13 22:08:23.511', '225180620181372928', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180620462391296', 0, '2024-12-13 22:08:23.572', '2024-12-13 22:08:23.572', '225180620428836864', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180620714049536', 0, '2024-12-13 22:08:23.631', '2024-12-13 22:08:23.631', '225180620680495104', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180620974096384', 0, '2024-12-13 22:08:23.693', '2024-12-13 22:08:23.693', '225180620940541952', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180621229948928', 0, '2024-12-13 22:08:23.755', '2024-12-13 22:08:23.755', '225180621200588800', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180621485801472', 0, '2024-12-13 22:08:23.815', '2024-12-13 22:08:23.815', '225180621456441344', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180621733265408', 0, '2024-12-13 22:08:23.874', '2024-12-13 22:08:23.874', '225180621703905280', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180621989117952', 0, '2024-12-13 22:08:23.935', '2024-12-13 22:08:23.935', '225180621955563520', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180622265942016', 0, '2024-12-13 22:08:24.001', '2024-12-13 22:08:24.001', '225180622228193280', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180622530183168', 0, '2024-12-13 22:08:24.064', '2024-12-13 22:08:24.064', '225180622500823040', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180622765064192', 0, '2024-12-13 22:08:24.120', '2024-12-13 22:08:24.120', '225180622735704064', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180623004139520', 0, '2024-12-13 22:08:24.177', '2024-12-13 22:08:24.177', '225180622970585088', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180623280963584', 0, '2024-12-13 22:08:24.243', '2024-12-13 22:08:24.243', '225180623243214848', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180623515844608', 0, '2024-12-13 22:08:24.300', '2024-12-13 22:08:24.300', '225180623486484480', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180623746531328', 0, '2024-12-13 22:08:24.354', '2024-12-13 22:08:24.354', '225180623717171200', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180623981412352', 0, '2024-12-13 22:08:24.410', '2024-12-13 22:08:24.410', '225180623952052224', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180624249847808', 0, '2024-12-13 22:08:24.474', '2024-12-13 22:08:24.474', '225180624220487680', 'ROOT', '1');
INSERT INTO `flyflow_user_role` VALUES ('225180624488923136', 0, '2024-12-13 22:08:24.532', '2024-12-13 22:08:24.532', '225180624463757312', 'ROOT', '1');

-- ----------------------------
-- Table structure for flyflow_work_date
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_work_date`;
CREATE TABLE `flyflow_work_date`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `date_col` date NULL DEFAULT NULL COMMENT '日期',
                                      `type_col` int NULL DEFAULT 1 COMMENT '类型 1工作日 2休息日',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '工作日配置' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_work_date
-- ----------------------------
INSERT INTO `flyflow_work_date` VALUES ('259905708105293824', 0, '2025-03-19 17:53:29.627', '2025-03-19 17:53:29.627', '2025-01-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708180791296', 0, '2025-03-19 17:53:29.644', '2025-03-19 17:53:29.644', '2025-01-26', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708214345728', 1, '2025-03-19 17:53:29.652', '2025-03-19 17:53:29.652', '2025-01-27', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708243705856', 0, '2025-03-19 17:53:29.659', '2025-03-19 17:53:29.659', '2025-01-28', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708268871680', 0, '2025-03-19 17:53:29.665', '2025-03-19 17:53:29.665', '2025-01-29', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708289843200', 0, '2025-03-19 17:53:29.670', '2025-03-19 17:53:29.670', '2025-01-30', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708323397632', 0, '2025-03-19 17:53:29.678', '2025-03-19 17:53:29.678', '2025-01-31', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708344369152', 0, '2025-03-19 17:53:29.683', '2025-03-19 17:53:29.683', '2025-02-03', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708365340672', 0, '2025-03-19 17:53:29.688', '2025-03-19 17:53:29.688', '2025-02-04', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708386312192', 0, '2025-03-19 17:53:29.693', '2025-03-19 17:53:29.693', '2025-02-08', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708419866624', 0, '2025-03-19 17:53:29.701', '2025-03-19 17:53:29.701', '2025-04-04', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708453421056', 0, '2025-03-19 17:53:29.709', '2025-03-19 17:53:29.709', '2025-04-27', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708478586880', 0, '2025-03-19 17:53:29.715', '2025-03-19 17:53:29.715', '2025-05-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708507947008', 0, '2025-03-19 17:53:29.722', '2025-03-19 17:53:29.722', '2025-05-02', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708537307136', 0, '2025-03-19 17:53:29.730', '2025-03-19 17:53:29.730', '2025-05-05', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708579250176', 0, '2025-03-19 17:53:29.739', '2025-03-19 17:53:29.739', '2025-06-02', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708621193216', 0, '2025-03-19 17:53:29.749', '2025-03-19 17:53:29.749', '2025-09-28', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708650553344', 0, '2025-03-19 17:53:29.756', '2025-03-19 17:53:29.756', '2025-10-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708679913472', 0, '2025-03-19 17:53:29.763', '2025-03-19 17:53:29.763', '2025-10-02', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708700884992', 0, '2025-03-19 17:53:29.768', '2025-03-19 17:53:29.768', '2025-10-03', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708721856512', 0, '2025-03-19 17:53:29.773', '2025-03-19 17:53:29.773', '2025-10-06', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708742828032', 0, '2025-03-19 17:53:29.779', '2025-03-19 17:53:29.779', '2025-10-07', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708767993856', 0, '2025-03-19 17:53:29.784', '2025-03-19 17:53:29.784', '2025-10-08', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('259905708788965376', 0, '2025-03-19 17:53:29.789', '2025-03-19 17:53:29.789', '2025-10-11', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758122596761600', 0, '2025-11-19 22:21:16.043', '2025-11-19 22:21:16.043', '2026-01-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758179639296000', 0, '2025-11-19 22:21:29.639', '2025-11-19 22:21:29.639', '2026-01-02', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679296', 0, '2025-11-19 22:21:53.413', '2025-11-19 22:21:53.413', '2026-01-04', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679297', 0, '2025-11-19 22:23:40.000', '2025-11-19 22:23:40.000', '2026-02-14', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679298', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-16', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679299', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-17', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679300', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-18', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679301', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-19', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679302', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-20', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679303', 0, '2025-11-19 22:25:50.000', '2025-11-19 22:25:50.000', '2026-02-23', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679304', 0, '2025-11-19 22:26:30.000', '2025-11-19 22:26:30.000', '2026-02-28', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679305', 0, '2025-11-19 22:27:14.000', '2025-11-19 22:27:14.000', '2026-04-06', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679306', 0, '2025-11-19 22:28:27.000', '2025-11-19 22:28:27.000', '2026-05-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679307', 0, '2025-11-19 22:28:27.000', '2025-11-19 22:28:27.000', '2026-05-04', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679308', 0, '2025-11-19 22:28:27.000', '2025-11-19 22:28:27.000', '2026-05-05', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679309', 0, '2025-11-19 22:28:27.000', '2025-11-19 22:28:27.000', '2026-05-09', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679310', 0, '2025-11-19 22:29:35.000', '2025-11-19 22:29:35.000', '2026-06-19', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679311', 0, '2025-11-19 22:30:04.000', '2025-11-19 22:30:04.000', '2026-09-20', 1, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679312', 0, '2025-11-19 22:30:32.000', '2025-11-19 22:30:32.000', '2026-09-25', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679313', 0, '2025-11-19 22:31:47.000', '2025-11-19 22:31:47.000', '2026-10-01', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679314', 0, '2025-11-19 22:31:47.000', '2025-11-19 22:31:47.000', '2026-10-02', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679315', 0, '2025-11-19 22:31:47.000', '2025-11-19 22:31:47.000', '2026-10-05', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679316', 0, '2025-11-19 22:31:47.000', '2025-11-19 22:31:47.000', '2026-10-06', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679317', 0, '2025-11-19 22:31:47.000', '2025-11-19 22:31:47.000', '2026-10-07', 2, '1');
INSERT INTO `flyflow_work_date` VALUES ('348758279354679318', 0, '2025-11-19 22:32:08.000', '2025-11-19 22:32:08.000', '2026-10-10', 1, '1');

SET FOREIGN_KEY_CHECKS = 1;


INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433783341056', 0, '2025-11-21 21:31:44.262', '2025-11-21 21:31:44.262', '2025-01-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433833672704', 0, '2025-11-21 21:31:44.273', '2025-11-21 21:31:44.273', '2025-01-26', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433846255616', 0, '2025-11-21 21:31:44.275', '2025-11-21 21:31:44.275', '2025-01-28', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433858838528', 0, '2025-11-21 21:31:44.278', '2025-11-21 21:31:44.278', '2025-01-29', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433871421440', 0, '2025-11-21 21:31:44.281', '2025-11-21 21:31:44.281', '2025-01-30', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433879810048', 0, '2025-11-21 21:31:44.283', '2025-11-21 21:31:44.283', '2025-01-31', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433896587264', 0, '2025-11-21 21:31:44.287', '2025-11-21 21:31:44.287', '2025-02-03', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433904975872', 0, '2025-11-21 21:31:44.289', '2025-11-21 21:31:44.289', '2025-02-04', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433909170176', 0, '2025-11-21 21:31:44.290', '2025-11-21 21:31:44.290', '2025-02-08', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433913364480', 0, '2025-11-21 21:31:44.291', '2025-11-21 21:31:44.291', '2025-04-04', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433930141696', 0, '2025-11-21 21:31:44.295', '2025-11-21 21:31:44.295', '2025-04-27', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433938530304', 0, '2025-11-21 21:31:44.297', '2025-11-21 21:31:44.297', '2025-05-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433946918912', 0, '2025-11-21 21:31:44.299', '2025-11-21 21:31:44.299', '2025-05-02', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433951113216', 0, '2025-11-21 21:31:44.300', '2025-11-21 21:31:44.300', '2025-05-05', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433963696128', 0, '2025-11-21 21:31:44.303', '2025-11-21 21:31:44.303', '2025-06-02', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433972084736', 0, '2025-11-21 21:31:44.305', '2025-11-21 21:31:44.305', '2025-09-28', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433984667648', 0, '2025-11-21 21:31:44.308', '2025-11-21 21:31:44.308', '2025-10-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470433993056256', 0, '2025-11-21 21:31:44.310', '2025-11-21 21:31:44.310', '2025-10-02', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434001444864', 0, '2025-11-21 21:31:44.312', '2025-11-21 21:31:44.312', '2025-10-03', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434009833472', 0, '2025-11-21 21:31:44.314', '2025-11-21 21:31:44.314', '2025-10-06', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434018222080', 0, '2025-11-21 21:31:44.316', '2025-11-21 21:31:44.316', '2025-10-07', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434026610688', 0, '2025-11-21 21:31:44.318', '2025-11-21 21:31:44.318', '2025-10-08', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434034999296', 0, '2025-11-21 21:31:44.320', '2025-11-21 21:31:44.320', '2025-10-11', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434039193600', 0, '2025-11-21 21:31:44.321', '2025-11-21 21:31:44.321', '2026-01-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434051776512', 0, '2025-11-21 21:31:44.324', '2025-11-21 21:31:44.324', '2026-01-02', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434060165120', 0, '2025-11-21 21:31:44.326', '2025-11-21 21:31:44.326', '2026-01-04', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434068553728', 0, '2025-11-21 21:31:44.328', '2025-11-21 21:31:44.328', '2026-02-14', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434076942336', 0, '2025-11-21 21:31:44.330', '2025-11-21 21:31:44.330', '2026-02-16', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434085330944', 0, '2025-11-21 21:31:44.332', '2025-11-21 21:31:44.332', '2026-02-17', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434097913856', 0, '2025-11-21 21:31:44.335', '2025-11-21 21:31:44.335', '2026-02-18', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434106302464', 0, '2025-11-21 21:31:44.337', '2025-11-21 21:31:44.337', '2026-02-19', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434114691072', 0, '2025-11-21 21:31:44.339', '2025-11-21 21:31:44.339', '2026-02-20', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434123079680', 0, '2025-11-21 21:31:44.341', '2025-11-21 21:31:44.341', '2026-02-23', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434135662592', 0, '2025-11-21 21:31:44.344', '2025-11-21 21:31:44.344', '2026-02-28', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434144051200', 0, '2025-11-21 21:31:44.346', '2025-11-21 21:31:44.346', '2026-04-06', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434148245504', 0, '2025-11-21 21:31:44.347', '2025-11-21 21:31:44.347', '2026-05-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434160828416', 0, '2025-11-21 21:31:44.350', '2025-11-21 21:31:44.350', '2026-05-04', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434165022720', 0, '2025-11-21 21:31:44.351', '2025-11-21 21:31:44.351', '2026-05-05', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434173411328', 0, '2025-11-21 21:31:44.353', '2025-11-21 21:31:44.353', '2026-05-09', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434181799936', 0, '2025-11-21 21:31:44.355', '2025-11-21 21:31:44.355', '2026-06-19', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434194382848', 0, '2025-11-21 21:31:44.358', '2025-11-21 21:31:44.358', '2026-09-20', 1, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434206965760', 0, '2025-11-21 21:31:44.361', '2025-11-21 21:31:44.361', '2026-09-25', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434215354368', 0, '2025-11-21 21:31:44.363', '2025-11-21 21:31:44.363', '2026-10-01', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434223742976', 0, '2025-11-21 21:31:44.365', '2025-11-21 21:31:44.365', '2026-10-02', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434232131584', 0, '2025-11-21 21:31:44.367', '2025-11-21 21:31:44.367', '2026-10-05', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434244714496', 0, '2025-11-21 21:31:44.370', '2025-11-21 21:31:44.370', '2026-10-06', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434253103104', 0, '2025-11-21 21:31:44.372', '2025-11-21 21:31:44.372', '2026-10-07', 2, 'default');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('349470434261491712', 0, '2025-11-21 21:31:44.374', '2025-11-21 21:31:44.374', '2026-10-10', 1, 'default');



INSERT INTO `flyflow_dict` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `remark_col`, `status_col`, `tenant_id`, `type_code_col`, `value_col`, `sort_col`, `parent_value_col`) VALUES ('326980430541217793', 0, '2025-09-20 20:04:29.643', '2025-09-20 20:04:29.643', '公章', NULL, 1, 'default', 'SealType', 'gz', 1, NULL);

INSERT INTO `flyflow_dict_type` (`id`, `del_flag`, `create_time`, `update_time`, `name_col`, `remark_col`, `code_col`, `status_col`, `tenant_id`, `data_type_col`) VALUES ('326980349133971457', 0, '2025-09-20 20:04:10.235', '2025-09-20 20:04:10.235', '印章类型', '系统默认', 'SealType', 1, 'default', 'list');




ALTER TABLE `flyflow_process_instance_copy`
    ADD COLUMN `main_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主节点id' AFTER `node_unique_id_col`,
ADD COLUMN `main_node_unique_id_col` varchar(255) NULL COMMENT '主节点唯一id' AFTER `main_node_id_col`;

ALTER TABLE  `flyflow_process_instance_record`
    ADD UNIQUE INDEX `idx_process_instance_biz_code`(`process_instance_biz_code_col`) USING BTREE;

ALTER TABLE  `flyflow_process_instance_record`
DROP INDEX `idx_process_instance_id14`,
ADD UNIQUE INDEX `idx_process_instance_id14`(`process_instance_id_col` ASC) USING BTREE;

ALTER TABLE  `flyflow_process`
    ADD COLUMN `form_type_col` int NOT NULL DEFAULT 1 COMMENT '表单类型 1 设计表单 2外部表单' AFTER `form_items_pc_col`,
ADD COLUMN `step2_out_form_addr_col` varchar(255) NULL COMMENT 'step2_out_form_addr_col' AFTER `form_type_col`;