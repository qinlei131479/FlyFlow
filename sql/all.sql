/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80021
 Source Host           : localhost:3307
 Source Schema         : flyflow_pro

 Target Server Type    : MySQL
 Target Server Version : 80021
 File Encoding         : 65001

 Date: 27/11/2024 21:28:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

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
                                    `flow_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程唯一标识',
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
INSERT INTO `flyflow_dept` VALUES ('1', '第一个部门', '0', 0, '2023-05-05 15:22:42.000', '2024-06-01 03:31:28.000', 1, 1, '-1');
INSERT INTO `flyflow_dept` VALUES ('2', '刚刚1', '1', 0, '2023-05-05 15:30:10.000', '2024-06-01 03:31:28.000', 1, 1, '-1');
INSERT INTO `flyflow_dept` VALUES ('3', '对对对', '2', 1, '2023-05-05 15:32:17.000', '2024-06-01 03:31:28.000', 1, 1, '-1');
INSERT INTO `flyflow_dept` VALUES ('4', '后面', '1', 1, '2023-05-05 15:32:26.000', '2024-06-01 03:31:28.000', 1, 1, '-1');
INSERT INTO `flyflow_dept` VALUES ('5', '技术部1', '2', 0, '2023-05-05 22:26:07.000', '2024-06-01 03:31:28.000', 1, 2, '-1');
INSERT INTO `flyflow_dept` VALUES ('6', '后端组', '5', 0, '2023-05-05 23:07:20.000', '2024-06-01 03:31:28.000', 1, 1, '-1');
INSERT INTO `flyflow_dept` VALUES ('7', '阿斯蒂芬', '5', 1, '2023-06-10 23:13:14.000', '2024-06-01 03:31:28.000', 1, 2, '-1');
INSERT INTO `flyflow_dept` VALUES ('8', '发发发', '5', 0, '2023-07-07 00:01:54.000', '2024-06-01 03:31:28.000', 1, 3, '-1');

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
INSERT INTO `flyflow_dept_leader` VALUES ('1', '1', 0, '1', '2024-01-04 08:16:35.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_leader` VALUES ('2', '2', 0, '1', '2024-01-04 08:16:35.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_leader` VALUES ('5', '5', 0, '2', '2024-01-04 08:16:35.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_leader` VALUES ('6', '6', 0, '3', '2024-01-04 08:16:35.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_leader` VALUES ('8', '8', 0, '3', '2024-01-04 08:16:35.000', '2024-06-01 03:31:28.000', '-1');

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
INSERT INTO `flyflow_dept_user` VALUES ('1', '1', 0, '1', '2023-05-05 15:23:40.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('10', '1', 0, '10', '2023-05-07 11:41:32.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('11', '1', 0, '11', '2023-05-07 11:42:31.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('12', '1', 0, '12', '2023-05-07 11:50:51.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('13', '8', 0, '13', '2023-05-07 11:53:14.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('15', '2', 0, '15', '2023-06-10 16:35:40.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('2', '2', 0, '2', '2023-05-05 21:02:30.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('3', '1', 0, '3', '2023-05-05 21:03:32.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('4', '2', 0, '4', '2023-05-05 21:04:33.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('5', '2', 0, '5', '2023-05-05 21:06:11.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('6', '2', 0, '6', '2023-05-05 22:25:45.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('7', '5', 0, '7', '2023-05-05 22:26:27.000', '2024-06-01 03:31:28.000', '-1');
INSERT INTO `flyflow_dept_user` VALUES ('9', '5', 0, '9', '2023-05-07 11:40:55.000', '2024-06-01 03:31:28.000', '-1');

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
                                    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知消息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_message
-- ----------------------------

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
                                    `settings_col` json NULL COMMENT '设置项',
                                    `group_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组ID',
                                    `form_items_col` json NOT NULL COMMENT '表单设置内容',
                                    `process_col` json NOT NULL COMMENT '流程设置内容',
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
                                    `form_items_pc_col` json NOT NULL COMMENT '表单设置内容pc',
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
                                         `props_col` json NOT NULL COMMENT '表单属性',
                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                         `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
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
                                                                `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                                `status_col` int NOT NULL COMMENT '节点状态',
                                                                `start_time_col` datetime NOT NULL COMMENT '开始时间',
                                                                `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                                `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id',
                                                                `task_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                                `approve_desc_col` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见',
                                                                `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 节点名称',
                                                                `task_type_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型',
                                                                `local_data_col` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单本地数据',
                                                                `flow_unique_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识',
                                                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                                `auto_col` tinyint(1) NULL DEFAULT 0 COMMENT '是否是自动完成',
                                                                `parent_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点执行id',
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
                                                  `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id',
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
-- Table structure for flyflow_process_instance_execution
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_execution`;
CREATE TABLE `flyflow_process_instance_execution`  (
                                                       `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                       `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                       `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                       `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                       `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                       `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                       `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id',
                                                       `execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id',
                                                       `parent_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级执行id',
                                                       `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                                       PRIMARY KEY (`id`) USING BTREE,
                                                       INDEX `idx_flow_id10`(`flow_id_col` ASC) USING BTREE,
                                                       INDEX `idx_process_instance_id10`(`process_instance_id_col` ASC) USING BTREE,
                                                       INDEX `idx_node_id10`(`node_id_col` ASC) USING BTREE,
                                                       INDEX `idx_tenant_id10`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程执行id数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_execution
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
                                                         `node_type_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点类型',
                                                         `node_name_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字',
                                                         `status_col` int NOT NULL COMMENT '节点状态0未开始1进行中2已结束3已撤销',
                                                         `auto_jump_to_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '要自动跳到的节点--现在只针对驳回后的审批通过',
                                                         `start_time_col` datetime NOT NULL COMMENT '开始时间',
                                                         `end_time_col` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                         `execution_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id',
                                                         `parent_node_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一层级id',
                                                         `flow_unique_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识',
                                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                         PRIMARY KEY (`id`) USING BTREE,
                                                         INDEX `idx_flow_id12`(`flow_id_col` ASC) USING BTREE,
                                                         INDEX `idx_process_instance_id12`(`process_instance_id_col` ASC) USING BTREE,
                                                         INDEX `idx_flow_unique_id12`(`flow_unique_id_col` ASC) USING BTREE,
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
                                                         `node_name_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点名称',
                                                         `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                                         `comment_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论',
                                                         `oper_type_col` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型',
                                                         `oper_desc_col` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作描述',
                                                         `image_list_col` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片列表',
                                                         `file_list_col` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件列表',
                                                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                         PRIMARY KEY (`id`) USING BTREE,
                                                         INDEX `idx_user_id13`(`user_id_col` ASC) USING BTREE,
                                                         INDEX `idx_flow_id13`(`flow_id_col` ASC) USING BTREE,
                                                         INDEX `idx_process_instance_id13`(`process_instance_id_col` ASC) USING BTREE,
                                                         INDEX `idx_node_id13`(`node_id_col` ASC) USING BTREE,
                                                         INDEX `idx_tenant_id13`(`tenant_id` ASC) USING BTREE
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
                                                    `name_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名字',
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
                                                    `process_col` json NULL COMMENT '流程实例流程图',
                                                    `result_col` int NULL DEFAULT NULL COMMENT '结果1同意2拒绝3撤销',
                                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                    `parent_process_node_execution_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主流程的节点执行id',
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
-- Table structure for flyflow_process_instance_sequence_record
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_process_instance_sequence_record`;
CREATE TABLE `flyflow_process_instance_sequence_record`  (
                                                             `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                                             `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                             `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                                             `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                                             `flow_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                             `process_instance_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                             `node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                             `node_name_col` varchar(305) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字',
                                                             `execution_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id',
                                                             `source_node_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源节点id',
                                                             `branch_index_col` int NULL DEFAULT NULL COMMENT '如果是分支的则填充顺序',
                                                             `flow_unique_id_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流转唯一标识',
                                                             `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '租户id',
                                                             `target_node_id_col` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '目标节点id',
                                                             PRIMARY KEY (`id`) USING BTREE,
                                                             INDEX `idx_flow_id15`(`flow_id_col` ASC) USING BTREE,
                                                             INDEX `idx_process_instance_id15`(`process_instance_id_col` ASC) USING BTREE,
                                                             INDEX `idx_flow_unique_id15`(`flow_unique_id_col` ASC) USING BTREE,
                                                             INDEX `idx_node_id15`(`node_id_col` ASC) USING BTREE,
                                                             INDEX `idx_tenant_id15`(`tenant_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程连线记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_process_instance_sequence_record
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
INSERT INTO `flyflow_role` VALUES ('1', 0, '2023-06-08 22:49:41.000', '2023-06-08 22:49:43.000', '超级管理员', 'ROOT', 1, '-1');
INSERT INTO `flyflow_role` VALUES ('2', 1, '2023-06-08 23:01:30.000', '2023-12-03 22:31:39.000', '系统管理员', 'ADMIN', 1, '-1');
INSERT INTO `flyflow_role` VALUES ('32', 1, '2023-06-10 23:39:23.000', '2023-06-10 23:41:17.000', '测试角色', 'test', 1, '-1');
INSERT INTO `flyflow_role` VALUES ('33', 0, '2023-06-10 23:44:17.000', '2023-06-10 23:44:17.000', '测试', 'ts', 1, '-1');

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
INSERT INTO `flyflow_menu_template` VALUES ('1', '0', '/system', 2, '/system', 'Layout', NULL, '4b2bc89a23f34e5585e3eb539294226c', 1, 1, 'IF-icon-xitongguanli', '/system/user', '2021-08-28 09:12:21.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '系统管理');
INSERT INTO `flyflow_menu_template` VALUES ('100', '1', 'UserField', 1, 'prop', 'system/userfield/index', NULL, '3eb3be77371b4472bd6dfaad2a48ab94', 1, 1, 'IF-icon-zidingyiziduan', NULL, '2023-07-17 22:16:44.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '自定义用户字段');
INSERT INTO `flyflow_menu_template` VALUES ('101', '1', 'Message', 1, '/message/index', 'system/message/index', NULL, '70ece89aa2eb4417b798dd13ce776bb0', 1, 1, 'IF-icon-xiaoxiliebiao', NULL, '2023-07-25 20:37:35.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '消息列表');
INSERT INTO `flyflow_menu_template` VALUES ('126d3ff9fa6fbd593eb5d42bfc7471e4', '91', '', 4, '', NULL, 'flowmain:manage', 'f438d04126634917b84924eea27d533a', 1, 1, '', NULL, '2024-06-20 10:57:51.000', '2024-06-20 10:57:51.000', 0, NULL, 1, '查看版本列表');
INSERT INTO `flyflow_menu_template` VALUES ('1716270348700979202', '1', 'Version', 1, '/system/version', 'system/version/index', NULL, '3f61eb138f1f4c59a66ac2674c03ec1e', 1, 1, 'IF-icon-banbenguanli', NULL, '2023-10-23 09:48:33.000', '2024-06-01 11:30:44.000', 0, NULL, 0, '前端版本维护');
INSERT INTO `flyflow_menu_template` VALUES ('1722242469999517698', '89', 'flowManage', 1, '/flow/datamanage', 'flyflow/views/flow/data', NULL, '502b4bc8119946ab9c04eb69044e987a', 1, 1, 'IF-icon-liuchengguanli', NULL, '2023-11-08 21:19:37.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '数据管理');
INSERT INTO `flyflow_menu_template` VALUES ('1732310200470892545', '3', '', 4, '', NULL, 'sys:role:perm', '0c95fef0133d4547944a134b2ff78a9c', 1, 1, '', NULL, '2023-12-06 16:05:11.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '分配角色权限');
INSERT INTO `flyflow_menu_template` VALUES ('1791032860534558721', '1', 'Post', 1, 'post', 'system/post/index', NULL, '8cf32124c97d4edba118717ec6579247', 1, 1, 'IF-icon-gangweiguanli', NULL, '2024-05-16 17:08:04.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '岗位管理');
INSERT INTO `flyflow_menu_template` VALUES ('1791033054936354818', '1791032860534558721', '', 4, '', NULL, 'sys:post:add', '19b2c513a6194b78a15238ead91af2bb', 1, 1, '', NULL, '2024-05-16 17:08:51.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '新增岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1791033124633104385', '1791032860534558721', '', 4, '', NULL, 'sys:post:edit', '56263cd6bda14dc0bd7c167076dccb35', 1, 1, '', NULL, '2024-05-16 17:09:07.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '修改岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1791033200386428929', '1791032860534558721', '', 4, '', NULL, 'sys:post:delete', '710cfa6f1e894159a2ac6bf224b44206', 1, 1, '', NULL, '2024-05-16 17:09:25.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '删除岗位');
INSERT INTO `flyflow_menu_template` VALUES ('1794928523013935106', '1', 'Label', 1, 'label', 'system/label/index', NULL, 'ef153859d6cd424ba939d31fdce9dab6', 1, 1, 'IF-icon-biaoqianguanli', NULL, '2024-05-27 11:08:03.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '标签管理');
INSERT INTO `flyflow_menu_template` VALUES ('1795991276805861378', '1', 'Tenant', 1, 'tenant', 'system/tenant/index', NULL, '3a230d622a6f49d688a82b326c92631a', 1, 1, 'IF-icon-zaizuzuhu', NULL, '2024-05-30 09:31:03.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '租户管理');
INSERT INTO `flyflow_menu_template` VALUES ('1796694330500882433', '91', '', 4, '', NULL, 'flow:group:add', '017a865ef8d140e3997c8e7bf9d8294d', 1, 1, '', NULL, '2024-06-01 08:04:44.000', '2024-06-01 11:02:21.000', 0, '1', 1, '新增分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796694510780456961', '91', '', 4, '', NULL, 'flow:group:edit', '0a8bb8a7a94443c8851b9b5de11c87f6', 1, 1, '', NULL, '2024-06-01 08:05:27.000', '2024-06-01 11:02:21.000', 0, '1', 1, '编辑分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796694716422987778', '91', '', 4, '', NULL, 'flow:group:delete', 'dd64fba3de7d45cc8cfba5eee2058ebe', 1, 1, '', NULL, '2024-06-01 08:06:16.000', '2024-06-01 11:02:21.000', 0, '1', 1, '删除分组');
INSERT INTO `flyflow_menu_template` VALUES ('1796697343114256385', '91', '', 4, '', NULL, 'flow:group:sort', '39a32efb96fe40b094691786bc6c9cdf', 1, 1, '', NULL, '2024-06-01 08:16:42.000', '2024-06-01 11:02:21.000', 0, '1', 1, '分组排序');
INSERT INTO `flyflow_menu_template` VALUES ('1796707433632419841', '91', '', 4, '', NULL, 'flow:edit', '0744cf7a1f554c27b092c65ca3ab7032', 1, 1, '', NULL, '2024-06-01 08:56:48.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '编辑流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796709381148430338', '91', '', 4, '', NULL, 'flow:stop', '2fabd6bd0f894d108ae3fa9027907443', 1, 1, '', NULL, '2024-06-01 09:04:32.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '停用流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796710183963381762', '91', 'flow', 2, 'flow', 'Layout', NULL, '5ceddde0dc3844b6837261d9759e03f1', 0, 1, 'exit-fullscreen', NULL, '2024-06-01 09:07:44.000', '2024-06-01 11:02:21.000', 1, NULL, 1, '流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796710573542920193', '91', '', 4, '', NULL, 'flow:report', '811f97eb71fa43cab3e1f21a4004ff42', 1, 1, '', NULL, '2024-06-01 09:09:17.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '查看流程报表');
INSERT INTO `flyflow_menu_template` VALUES ('1796718957625274369', '91', 'flowmain', 2, 'flowmain', 'Layout', NULL, '9596d7bd83fb4fe1b9ce38ee5cbcf747', 0, 1, '', NULL, '2024-06-01 09:42:36.000', '2024-06-01 11:02:21.000', 1, NULL, 1, '主流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796719038520815618', '91', '', 4, '', NULL, 'flowmain:delete', 'dcbda6597893487faaabe579cfc6a81d', 1, 1, '', NULL, '2024-06-01 09:42:55.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '删除流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796719500464680962', '91', '', 4, '', NULL, 'flow:clear', '40a7485d7fb644abb9a93da854384e77', 1, 1, '', NULL, '2024-06-01 09:44:45.000', '2024-06-01 11:02:21.000', 0, NULL, 1, '清理流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796746735800197149', '89', 'flowCreate', 1, '/flow/create', 'flyflow/views/flow/create', NULL, '6976632333664fefaaf96faa5151cc5b', 1, 1, 'IF-icon-faqiliucheng', NULL, '2023-06-09 23:37:38.000', '2024-06-29 09:09:55.373', 0, '-1', 1, '创建流程');
INSERT INTO `flyflow_menu_template` VALUES ('1796911038259982337', '1722242469999517698', '', 4, '', NULL, 'admin:data:handover', '168ea183029146e396ea43e04961e3b9', 1, 1, '', NULL, '2024-06-01 22:25:51.000', '2024-06-01 22:25:51.000', 0, NULL, 1, '转交');
INSERT INTO `flyflow_menu_template` VALUES ('1796911117406498818', '1722242469999517698', '', 4, '', NULL, 'admin:data:editform', '77e78bd56fb1415f8d09d2813d2a673f', 1, 1, '', NULL, '2024-06-01 22:26:10.000', '2024-06-01 22:26:10.000', 0, NULL, 1, '修改表单');
INSERT INTO `flyflow_menu_template` VALUES ('1797072831586492418', '2', '', 4, '', NULL, 'sys:user:editstatus', '6b631408043845ef9c9735b633165bbe', 1, 1, '', NULL, '2024-06-02 09:08:46.000', '2024-06-02 09:08:46.000', 0, NULL, 1, '修改状态');
INSERT INTO `flyflow_menu_template` VALUES ('1797077705950625793', '1794928523013935106', '', 4, '', NULL, 'sys:label:add', '17aa2cbc65a842ed868386974fd67bfd', 1, 1, '', NULL, '2024-06-02 09:28:08.000', '2024-06-02 09:28:08.000', 0, NULL, 1, '新增标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797077775882256385', '1794928523013935106', '', 4, '', NULL, 'sys:label:edit', '27ebe61d4de24ec5959da5e14b32dc6b', 1, 1, '', NULL, '2024-06-02 09:28:25.000', '2024-06-02 09:28:25.000', 0, NULL, 1, '修改标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797077853422354433', '1794928523013935106', '', 4, '', NULL, 'sys:label:delete', '37e7a21cbf414c8c89216e88788e64f0', 1, 1, '', NULL, '2024-06-02 09:28:43.000', '2024-06-02 09:28:43.000', 0, NULL, 1, ' 删除标签');
INSERT INTO `flyflow_menu_template` VALUES ('1797078779839311874', '1791032860534558721', '', 4, '', NULL, 'sys:post:list', '8cb10a88b8ea4997999ffc3067edc9be', 1, 1, '', NULL, '2024-06-02 09:32:24.000', '2024-06-02 09:32:38.000', 1, NULL, 1, '查询列表');
INSERT INTO `flyflow_menu_template` VALUES ('1797079063969853442', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:add', '619d60464c704e12aeeb3bbeb7fed52b', 1, 1, '', NULL, '2024-06-02 09:33:32.000', '2024-06-02 09:33:32.000', 0, NULL, 1, '新增租户');
INSERT INTO `flyflow_menu_template` VALUES ('1797079135214301185', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:edit', 'c73ff23edccc40e08d5b83c6bd88720f', 1, 1, '', NULL, '2024-06-02 09:33:49.000', '2024-06-02 09:33:49.000', 0, NULL, 1, '编辑租户');
INSERT INTO `flyflow_menu_template` VALUES ('1797079212246888449', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:syncmenu', '9f5e1e6f9a8a43b9a9888894aa0b1f99', 1, 1, '', NULL, '2024-06-02 09:34:07.000', '2024-06-02 09:34:07.000', 1, NULL, 1, '同步菜单到租户');
INSERT INTO `flyflow_menu_template` VALUES ('1800814900041699329', '1', 'DictType', 1, '/dict/index', 'system/dict/index', NULL, 'c6c64d94f6b441f48268db1bec946ecf', 1, 1, 'IF-icon-zidianguanli', NULL, '2024-06-12 16:58:24.000', '2024-06-12 16:58:24.000', 0, NULL, 1, '字典管理');
INSERT INTO `flyflow_menu_template` VALUES ('1800815084578492417', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:add', '63ff96be35f64f0bbfa78af3ed1dcc7c', 1, 1, '', NULL, '2024-06-12 16:59:08.000', '2024-06-12 16:59:08.000', 0, NULL, 1, '字典类型新增');
INSERT INTO `flyflow_menu_template` VALUES ('1800815180401561602', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:edit', '4a3a8d4feec841e2b41a2cd21040bd7e', 1, 1, '', NULL, '2024-06-12 16:59:31.000', '2024-06-12 16:59:31.000', 0, NULL, 1, '字典类型编辑');
INSERT INTO `flyflow_menu_template` VALUES ('1800815284697124865', '1800814900041699329', '', 4, '', NULL, 'sys:dict_type:delete', 'c70425a044994d5e9aee94ba4f2ff52e', 1, 1, '', NULL, '2024-06-12 16:59:56.000', '2024-06-12 17:00:27.000', 0, NULL, 1, '字典类型删除');
INSERT INTO `flyflow_menu_template` VALUES ('1800815374417481729', '1800814900041699329', '', 4, '', NULL, 'sys:dict:add', 'ecaef2b6b483491faffa8f9d6481612d', 1, 1, '', NULL, '2024-06-12 17:00:17.000', '2024-06-12 17:00:17.000', 0, NULL, 1, '字典数据新增');
INSERT INTO `flyflow_menu_template` VALUES ('1800815503383941121', '1800814900041699329', '', 4, '', NULL, 'sys:dict:edit', '21ecea19099e4e349482335b502cf581', 1, 1, '', NULL, '2024-06-12 17:00:48.000', '2024-06-12 17:00:48.000', 0, NULL, 1, '字典数据编辑');
INSERT INTO `flyflow_menu_template` VALUES ('1800815578562646018', '1800814900041699329', '', 4, '', NULL, 'sys:dict:delete', '4c68ec4ee5b94e2f862c4ec588a31b72', 1, 1, '', NULL, '2024-06-12 17:01:06.000', '2024-06-12 17:01:06.000', 0, NULL, 1, '字典数据删除');
INSERT INTO `flyflow_menu_template` VALUES ('1852717692813230081', '5', '', 4, '', NULL, 'sys:dept:sync', '979f3f3b325e4a37b29dd5f0c32f105a', 1, 1, '', NULL, '2024-11-02 22:21:34.454', '2024-11-02 22:21:34.454', 0, NULL, 1, '同步远程部门数据');
INSERT INTO `flyflow_menu_template` VALUES ('1852718730471464961', '2', '', 4, '', NULL, 'sys:user:sync', 'ce97ba0802af4cbdb6efc08467e7f8ad', 1, 1, '', NULL, '2024-11-02 22:25:41.851', '2024-11-02 22:25:41.851', 0, NULL, 1, '同步远程的用户数据');
INSERT INTO `flyflow_menu_template` VALUES ('1852720339846881282', '1', '', 4, '', NULL, 'sys:remote:sync', '454a654df07f43279b6acfaaaad99b50', 1, 1, '', NULL, '2024-11-02 22:32:05.556', '2024-11-02 22:32:05.556', 0, NULL, 1, '同步远程数据');
INSERT INTO `flyflow_menu_template` VALUES ('1f65962477ffd3a5f2881b2e009d6a12', '91', '', 4, '', NULL, 'flowmain:setmain', '0b6fffe87c4841a182e705fbbbd94870', 1, 1, '', NULL, '2024-06-20 10:58:11.000', '2024-06-20 10:58:11.000', 0, NULL, 1, '设为主流程');
INSERT INTO `flyflow_menu_template` VALUES ('2', '1', 'User', 1, '/user/index', 'system/user/index', NULL, 'a1c1761e2b1f469f9610f4b753f3fd3e', 1, 1, 'IF-icon-yonghuguanli', NULL, '2021-08-28 09:12:21.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '用户管理');
INSERT INTO `flyflow_menu_template` VALUES ('219369329919442944', '1', 'ApiLog', 1, '/apilog/list', 'system/apilog/list', NULL, 'ce7e911b475d4fe693e9f908f66d1dd2', 1, 1, 'IF-icon-fuwufangwenrizhi', NULL, '2024-11-27 21:16:23.940', '2024-11-27 21:22:57.136', 0, NULL, 1, '访问日志');
INSERT INTO `flyflow_menu_template` VALUES ('223273989227081728', '1795991276805861378', '', 4, '', NULL, 'sys:tenant:perm', 'ef284cc914aa42858bf13767de63914c', 1, 1, '', NULL, '2024-12-08 15:52:07.262', '2024-12-08 15:52:07.262', 0, NULL, 1, '分配租户权限');
INSERT INTO `flyflow_menu_template` VALUES ('3', '1', 'role', 1, 'role', 'system/role/index', NULL, '688c55a7733543e4bff4cdf2e68284ef', 1, 2, 'IF-icon-a-jiaoseguanli2', NULL, '2021-08-28 09:12:21.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '角色管理');
INSERT INTO `flyflow_menu_template` VALUES ('31', '2', '', 4, '', NULL, 'sys:user:add', 'c8bf47cc2d6f4c9db00f55b13115f1b8', 1, 1, '', '', '2022-10-23 11:04:08.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '用户新增');
INSERT INTO `flyflow_menu_template` VALUES ('32', '2', '', 4, '', NULL, 'sys:user:edit', '6943b97336544b4780cdad12ee3f40dc', 1, 2, '', '', '2022-10-23 11:04:08.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '用户编辑');
INSERT INTO `flyflow_menu_template` VALUES ('33', '2', '', 4, '', NULL, 'sys:user:delete', 'af2ad9e6c9a34a7992834b6ad2e0f990', 1, 3, '', '', '2022-10-23 11:04:08.000', '2024-06-02 09:10:12.000', 1, NULL, 1, '用户删除');
INSERT INTO `flyflow_menu_template` VALUES ('36684d49802a7b760780bf9c3ab8372e', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:delete', 'a5882605c8504ae4bb3d9f30bc1960e6', 1, 1, '', NULL, '2024-06-28 21:20:48.493', '2024-06-28 21:20:48.493', 0, NULL, 1, '删除人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('4', '1', 'menu', 1, 'menu', 'system/menu/index', NULL, 'dd648a3583204d99b243a0c0d020c21a', 1, 3, 'IF-icon-caidanguanli', NULL, '2021-08-28 09:12:21.000', '2024-06-01 11:30:44.000', 0, NULL, 0, '菜单管理');
INSERT INTO `flyflow_menu_template` VALUES ('5', '1', 'dept', 1, 'dept', 'system/dept/index', NULL, 'fea6715b201d44d4adcecddb5d48ba18', 1, 4, 'IF-icon-bumenguanli1', NULL, '2021-08-28 09:12:21.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '部门管理');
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
INSERT INTO `flyflow_menu_template` VALUES ('89', '0', 'flow', 2, '/flow', 'Layout', NULL, 'daf54935aca5400aa8582f1e6dd9c8b5', 1, 2, 'IF-icon-jurassic_process', NULL, '2023-06-09 23:33:13.000', '2024-12-08 16:14:57.912', 0, NULL, 1, '流程管理');
INSERT INTO `flyflow_menu_template` VALUES ('90', '89', 'flowList', 1, '/flow/list', 'flyflow/views/flow/list', NULL, 'a8a25b842a164e1886bc70bc2a6aee06', 1, 3, 'IF-icon-liuchengliebiao', '', '2023-06-09 23:35:14.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '流程列表');
INSERT INTO `flyflow_menu_template` VALUES ('91', '89', 'flowGroup', 1, '/flow/group', 'flyflow/views/flow/group', NULL, '6976632333664fefaaf96faa5151cc5a', 1, 1, 'IF-icon-quanbuliuchengzu', NULL, '2023-06-09 23:37:38.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '流程组');
INSERT INTO `flyflow_menu_template` VALUES ('920', '89', 'report', 1, '/report/index', 'flyflow/views/report/index', NULL, 'a8a25b842a164e1886bc702c2a6aee06', 0, 3, 'IF-icon-liuchengliebiao', '', '2023-06-09 23:35:14.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '流程报表');
INSERT INTO `flyflow_menu_template` VALUES ('95', '0', 'task', 2, '/task', 'Layout', NULL, '065e772414ca4d79af29128e35ee7ec0', 1, 3, 'IF-icon-renwuguanli', '', '2023-06-17 23:14:09.000', '2024-12-08 16:15:09.964', 0, NULL, 1, '任务管理');
INSERT INTO `flyflow_menu_template` VALUES ('96', '95', 'taskPending', 1, '/task/pending', 'flyflow/views/task/pending', NULL, '1c8bfba8eb7c41c4a7a3e52c02be6173', 1, 1, 'IF-icon-daibanrenwu', NULL, '2023-06-18 15:01:34.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '待办任务');
INSERT INTO `flyflow_menu_template` VALUES ('966', '95', 'taskShow', 1, '/task/show', 'flyflow/views/task/show', NULL, '1c8bfba8eb7c41c4a7a3e52c03be6173', 0, 1, 'IF-icon-daibanrenwu', NULL, '2023-06-18 15:01:34.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '任务显示');
INSERT INTO `flyflow_menu_template` VALUES ('97', '95', 'taskStarted', 1, '/task/started', 'flyflow/views/task/started', NULL, 'bd7490f33c7748a29ff651a20b204345', 1, 2, 'IF-icon-wofaqide1', NULL, '2023-06-18 22:07:38.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '我的发起');
INSERT INTO `flyflow_menu_template` VALUES ('98', '95', 'taskCC', 1, '/task/cc', 'flyflow/views/task/cc', NULL, '433234e2db04462cb7226b2d0dc0b70e', 1, 3, 'IF-icon-chaosongrenwu', NULL, '2023-06-22 23:38:52.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '抄送给我');
INSERT INTO `flyflow_menu_template` VALUES ('99', '95', 'taskCompleted', 1, '/task/completed', 'flyflow/views/task/completed', NULL, '0e58d537ef3543e29ed2575f288fae5f', 1, 4, 'IF-icon-yiban-moren', NULL, '2023-06-23 10:19:04.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '我的已办');
INSERT INTO `flyflow_menu_template` VALUES ('990', '89', 'flowStart', 1, '/flow/start', 'flyflow/views/flow/start', NULL, 'a8a25b842a164e1886bc70bc3a6aee06', 0, 3, 'IF-icon-liuchengliebiao', '', '2023-06-09 23:35:14.000', '2024-06-01 11:30:44.000', 0, NULL, 1, '发起流程');
INSERT INTO `flyflow_menu_template` VALUES ('a937d7b648f5ce7c7b4bc0ba92933072', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:add', '475c6f94703e4f0f8d898386a5304b64', 1, 1, '', NULL, '2024-06-28 21:20:15.895', '2024-06-28 21:20:15.895', 0, NULL, 1, '新增人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('b0c14a2f6ec3a46b88ae50a05445f4e9', '1', 'PeopleRelation', 1, '/people_relation/index', 'system/people_relation/index', NULL, '6f0b742898ed4c3dae57ed2af5ebe862', 1, 1, 'IF-icon-network', NULL, '2024-06-28 10:06:05.890', '2024-06-28 16:16:51.151', 0, NULL, 1, '业务人员关联');
INSERT INTO `flyflow_menu_template` VALUES ('b52880fc045e34f74b9b7f83e6d5fb99', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_detail:edit', '6e27f8094b1b423f821abca94aee8641', 1, 1, '', NULL, '2024-06-28 21:20:32.718', '2024-06-28 21:20:32.718', 0, NULL, 1, '编辑人员数据');
INSERT INTO `flyflow_menu_template` VALUES ('f365d76da94cea50af4ea7042dcb6cb8', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_biz:add', 'fcb40c810d2645839870ded3b12a6985', 1, 1, '', NULL, '2024-06-28 16:15:39.192', '2024-06-28 16:15:39.192', 0, NULL, 1, '新增人员关联');
INSERT INTO `flyflow_menu_template` VALUES ('f53bca2cfaae884842dd1989f1135cb1', 'b0c14a2f6ec3a46b88ae50a05445f4e9', '', 4, '', NULL, 'sys:people_relation_biz:delete', 'fe29763fa3e84bf1b660aafee668bfd5', 1, 1, '', NULL, '2024-06-28 16:16:19.129', '2024-06-28 16:16:19.129', 0, NULL, 1, '删除人员关联');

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
INSERT INTO `flyflow_role_menu` VALUES ('02b68544480bd1b331071491a3577899', 'ROOT', '45fdfaa0c84844eb8f6b5bd9ed2f2555', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('03d92ca19da3a6e8d8505bba3031a979', 'ROOT', 'ef153859d6cd424ba939d31fdce9dab6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('06bca8f6ab8d36430d4bb519f1dcf74e', 'ROOT', '6b631408043845ef9c9735b633165bbe', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('0a9c19e27ca559bb45d4814844933a36', 'ROOT', '1c8bfba8eb7c41c4a7a3e52c03be6173', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('0e9cbf5e0b6932a0028f1c6392dd7aae', 'ROOT', 'c70425a044994d5e9aee94ba4f2ff52e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('1452f266e0641a8bc4b26d540ad23896', 'ROOT', 'fea6715b201d44d4adcecddb5d48ba18', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('172eb2d0d15db695925bc5d3ffc2267d', 'ROOT', '619d60464c704e12aeeb3bbeb7fed52b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('1b44036d8428d7d48ae83a595e852bc5', 'ROOT', '3eb3be77371b4472bd6dfaad2a48ab94', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('1b5f4a5c24ce3b1e39a8eec424f12752', 'ROOT', '6943b97336544b4780cdad12ee3f40dc', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('2058a7dbc641fec6b665db5a147946de', 'ROOT', '17aa2cbc65a842ed868386974fd67bfd', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('21d671005000a01422e593e7df2a9137', 'ROOT', '4a3a8d4feec841e2b41a2cd21040bd7e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('223352602e12dd8bc641e49882df7351', 'ROOT', '811f97eb71fa43cab3e1f21a4004ff42', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('23a72de2867c8086215eb1714906a45d', 'ROOT', 'a1c1761e2b1f469f9610f4b753f3fd3e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('25163de9012f208f56ad50038dbeb615', 'ROOT', 'bd9aac211ab04413bf8e020eef4171fb', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('2828e59d8c3476563e383e744f2b2dc2', 'ROOT', 'dd648a3583204d99b243a0c0d020c21a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('30a4cd93cf5a6bda59585c4fbdd22129', 'ROOT', '454a654df07f43279b6acfaaaad99b50', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('315cdc03229832665494173a05643e1d', 'ROOT', '502b4bc8119946ab9c04eb69044e987a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('32c44d4954c73ac00342a6b3ad61e5fd', 'ROOT', 'fbdb786c428c4d4ea4af3a9cd4530bae', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3390dc162a83c053ca788077e4cd62c0', 'ROOT', '6e27f8094b1b423f821abca94aee8641', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('344f029f3f4668059a524ec88919c315', 'ROOT', '6f0b742898ed4c3dae57ed2af5ebe862', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('39257d7cbea68dd0e702875cf4214cef', 'ROOT', '3b932d01226543fbbcc4d488470e6535', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3983dabcd50d3b8233af238e1775599a', 'ROOT', '168ea183029146e396ea43e04961e3b9', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3b243ff62fc8a517df86e43d8ac760f4', 'ROOT', 'daf54935aca5400aa8582f1e6dd9c8b5', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3cb0a6fa4985b666d20ea33714e8cda9', 'ROOT', '64039fc226c347b59a9869fc4f01e59c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3cef654c357404b55b3e30db4c241d3b', 'ROOT', 'a5882605c8504ae4bb3d9f30bc1960e6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3dc8d15a4340a6ec4cf739d46212363f', 'ROOT', '56263cd6bda14dc0bd7c167076dccb35', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3e913a08671b2be1a136c3ef0c32b26c', 'ROOT', '39a32efb96fe40b094691786bc6c9cdf', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3eb28be103c4a62b1f4c320f458f39e0', 'ROOT', '6976632333664fefaaf96faa5151cc5b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('3f6706c5bcc15fecd99d346eb0da4e24', 'ROOT', '0b6fffe87c4841a182e705fbbbd94870', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('40f9079c0b1ab09dbd17fefb0c164df7', 'ROOT', 'a8a25b842a164e1886bc702c2a6aee06', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('4414fddcae6ba507f3032c345da780e1', 'ROOT', '4c68ec4ee5b94e2f862c4ec588a31b72', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('4576c7b56ff4b3fea50bd70397c03e02', 'ROOT', '1c8bfba8eb7c41c4a7a3e52c02be6173', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('497d7cf2bb9d0d5ae4fad0208a07468d', 'ROOT', 'fe29763fa3e84bf1b660aafee668bfd5', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('52dd6bf2bb87c60b35799cf936bfc937', 'ROOT', '19b2c513a6194b78a15238ead91af2bb', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('59f79767cf0959d17cfc9c6c1cd8b1cf', 'ROOT', '4b2bc89a23f34e5585e3eb539294226c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('5ee4e7734987f21ea9203fcc8ae72aef', 'ROOT', 'c8bf47cc2d6f4c9db00f55b13115f1b8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('65b4a304b720180bd3412688bdd4f558', 'ROOT', '688c55a7733543e4bff4cdf2e68284ef', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('66e5415d141b72d9947499631a6922f4', 'ROOT', '6976632333664fefaaf96faa5151cc5a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('682cf449850b13d3006a17f7365cfdef', 'ROOT', '0e58d537ef3543e29ed2575f288fae5f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('69faa0bf0f6f08f58eddbad4b73c552c', 'ROOT', 'fcb40c810d2645839870ded3b12a6985', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('6b2b398b80c926f0bc44f430db26a504', 'ROOT', '0a8bb8a7a94443c8851b9b5de11c87f6', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('774e98b1264d6d40ec2562a2b373a64b', 'ROOT', 'ecaef2b6b483491faffa8f9d6481612d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('7d02d0ddcec785e9270f20a5dcc5e6b4', 'ROOT', 'c73ff23edccc40e08d5b83c6bd88720f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('7ea25e9028ddb2bccf46350f38e49206', 'ROOT', '0c95fef0133d4547944a134b2ff78a9c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('8165123e85ab786c7c79d9a9a520f9d7', 'ROOT', '21ecea19099e4e349482335b502cf581', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('874d58cca6ff46321cf4cb415dd3fe14', 'ROOT', 'dd829857cb5844f9af6516cb60f1c200', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('8f561f9f947f56adbed2a308ae896275', 'ROOT', 'c6c64d94f6b441f48268db1bec946ecf', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('8f57d381b58c2e2978355f8643529e57', 'ROOT', '979f3f3b325e4a37b29dd5f0c32f105a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('90681fc707f7abb33c1c1abd0021f303', 'ROOT', '70ece89aa2eb4417b798dd13ce776bb0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('924a96d0bb502b520f0fe5c95dd64196', 'ROOT', '77e78bd56fb1415f8d09d2813d2a673f', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('94bb1821ec6be847f11e35efd5e6e6fb', 'ROOT', '065e772414ca4d79af29128e35ee7ec0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('98525814c7368339acedc89c320b7fa6', 'ROOT', 'dd64fba3de7d45cc8cfba5eee2058ebe', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('9ea1e5af1329761f289a42bbdfd30db4', 'ROOT', '433234e2db04462cb7226b2d0dc0b70e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('a08866fc6fb1dc4b19b81ea11ac06cb1', 'ROOT', '27ebe61d4de24ec5959da5e14b32dc6b', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('a819e028bce3c2b6b06df5547d5ebe4e', 'ROOT', '8cf32124c97d4edba118717ec6579247', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('af0ba60f4d5b9e3193eebda867110158', 'ROOT', '2a42e9ddd7a349d49a5c67086d94eace', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('b377f1ea3ce16069311fdc213f4218d5', 'ROOT', '475c6f94703e4f0f8d898386a5304b64', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('b771932b40ab2c99870b1a6f22a50de6', 'ROOT', '2fabd6bd0f894d108ae3fa9027907443', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('b86a35b32ec12bd310fd7bfac8eb0606', 'ROOT', 'a8a25b842a164e1886bc70bc2a6aee06', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('b8b60c969da735bb0b1b3456690ea7e1', 'ROOT', '1327a37489854dab9e63d593242908a8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('bf62091fb29880e1dbcaae2e413e9fd8', 'ROOT', '63ff96be35f64f0bbfa78af3ed1dcc7c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('c069ec0b7a3369c4213dbde86ba84dc2', 'ROOT', '1c4c899639fa47eabf0efbb9685685fa', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('c46a53528b3c8391089f753bfc12b8ae', 'ROOT', '0744cf7a1f554c27b092c65ca3ab7032', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('cabc18ee9110c8b19564e471a06abeca', 'ROOT', '37e7a21cbf414c8c89216e88788e64f0', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('d14da8feace8428fd5c3473542bdf036', 'ROOT', '3f61eb138f1f4c59a66ac2674c03ec1e', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('d26e03651d4d39749cd8efb30d77a0df', 'ROOT', '09b27c03bdb34e16b089f972acb691e8', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('d62b8811014048924269a70a939b3108', 'ROOT', '40a7485d7fb644abb9a93da854384e77', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('d6ef462d96c9efabf8589e482e0e3f1d', 'ROOT', 'dcbda6597893487faaabe579cfc6a81d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('e17169e57c75a6bb6bad3a765320cf09', 'ROOT', 'bd7490f33c7748a29ff651a20b204345', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('e7e72c01de75a72543d44e9474918808', 'ROOT', '017a865ef8d140e3997c8e7bf9d8294d', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('e92bee703d505ee5fa44555747ca79d7', 'ROOT', 'ce97ba0802af4cbdb6efc08467e7f8ad', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('ef72d808a9974e8151765fe64990412b', 'ROOT', '778bb0bd6c094e5b8fe73187c8754f05', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('f1a75c738ba06d36a6f75d18511708ed', 'ROOT', '3a230d622a6f49d688a82b326c92631a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('f5ea4611ae2feb96e40c8e10b87b72ae', 'ROOT', 'f438d04126634917b84924eea27d533a', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('f66d6d2160ca20aa0ca6e556bbf9e093', 'ROOT', 'a8a25b842a164e1886bc70bc3a6aee06', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('f87dda789dfa48be6c31e04ac9f3054b', 'ROOT', '710cfa6f1e894159a2ac6bf224b44206', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('fb0eeeecfa87804ab1cc77748b29bf09', 'ROOT', 'ce7e911b475d4fe693e9f908f66d1dd2', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
INSERT INTO `flyflow_role_menu` VALUES ('ffe2cec5ad49f86f8a66d65734de97e4', 'ROOT', 'ef284cc914aa42858bf13767de63914c', 0, '2024-12-08 10:11:36.000', '2024-12-08 10:11:36.000', '-1');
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
                                   PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '租户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_tenant
-- ----------------------------
INSERT INTO `flyflow_tenant` VALUES ('1795267175501979649', 0, '2024-05-28 09:33:44.000', '2024-05-28 09:33:44.000', '第一个部门', '13', 1, '-1', '18888888888', '超级管理员');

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
                                 `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                 `password_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录密码',
                                 `phone_col` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
                                 `status_col` int NOT NULL DEFAULT 0 COMMENT '1启用0禁用',
                                 `parent_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '直属领导id',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 PRIMARY KEY (`id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user
-- ----------------------------
INSERT INTO `flyflow_user` VALUES ('1', '用户1', 'yonghu1', 'yh1', NULL, 0, '2023-05-05 15:23:40.000', '2024-06-29 09:09:25.946', 'e10adc3949ba59abbe56e057f20f883e', '15584589856', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('10', 'ttttt', 'ttttt', 'ttttt', NULL, 0, '2023-05-07 11:41:32.000', '2024-06-29 09:09:26.022', 'e10adc3949ba59abbe56e057f20f883e', '15748568596', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('11', 'tttew23', 'tttew23', 'tttew23', NULL, 0, '2023-05-07 11:42:31.000', '2024-06-29 09:09:26.101', 'e10adc3949ba59abbe56e057f20f883e', '15269852365', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('12', '测试2', 'ceshi2', 'cs2', NULL, 0, '2023-05-07 11:50:51.000', '2024-06-29 09:09:26.388', 'e10adc3949ba59abbe56e057f20f883e', '18752859635', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('13', '超级管理员', 'ceshi111', 'cs111', NULL, 0, '2023-05-07 11:53:14.000', '2024-06-29 09:09:26.469', 'e10adc3949ba59abbe56e057f20f883e', '18888888888', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('15', '张三', 'zhangsan', 'zs', NULL, 0, '2023-06-10 16:35:40.000', '2024-06-29 09:09:26.544', 'e10adc3949ba59abbe56e057f20f883e', '15265235896', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('2', '大幅度', 'dafudu', 'dfd', NULL, 0, '2023-05-05 21:02:30.000', '2024-06-29 09:09:26.647', 'e10adc3949ba59abbe56e057f20f883e', '13241528569', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('3', '山东省', NULL, NULL, NULL, 0, '2023-05-05 21:03:32.000', '2024-06-29 09:09:26.901', 'e10adc3949ba59abbe56e057f20f883e', '18754215896', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('4', '地方', 'difang', 'df', NULL, 0, '2023-05-05 21:04:33.000', '2024-06-29 09:09:26.989', 'e10adc3949ba59abbe56e057f20f883e', '13325635214', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('5', '地方', 'difang', 'df', NULL, 0, '2023-05-05 21:06:11.000', '2024-06-29 09:09:27.072', 'e10adc3949ba59abbe56e057f20f883e', '13552635263', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('6', '水电费', 'shuidianfei', 'sdf', NULL, 0, '2023-05-05 22:25:45.000', '2024-06-29 09:09:27.163', 'e10adc3949ba59abbe56e057f20f883e', '15885968526', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('7', '电饭锅', 'dianfanguo', 'dfg', NULL, 0, '2023-05-05 22:26:27.000', '2024-06-29 09:09:27.258', 'e10adc3949ba59abbe56e057f20f883e', '15265265238', 1, NULL, '-1');
INSERT INTO `flyflow_user` VALUES ('9', 'dddd', 'dddd', 'dddd', NULL, 0, '2023-05-07 11:40:55.000', '2024-06-29 09:09:27.396', 'e10adc3949ba59abbe56e057f20f883e', '18755289563', 1, NULL, '-1');

-- ----------------------------
-- Table structure for flyflow_user_cert
-- ----------------------------
DROP TABLE IF EXISTS `flyflow_user_cert`;
CREATE TABLE `flyflow_user_cert`  (
                                      `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                      `user_id_col` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                      `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      `expire_date_col` date NULL DEFAULT NULL COMMENT '失效日期',
                                      `content_col` blob NULL COMMENT '证书内容',
                                      `password_col` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证书密码',
                                      PRIMARY KEY (`id`) USING BTREE,
                                      INDEX `idx_user_id`(`user_id_col` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户证书' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of flyflow_user_cert
-- ----------------------------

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
INSERT INTO `flyflow_user_role` VALUES ('30', 0, '2023-06-08 23:10:30.000', '2023-06-08 23:10:33.000', '13', 'ROOT', '-1');
INSERT INTO `flyflow_user_role` VALUES ('31', 0, '2023-06-10 16:22:03.000', '2023-06-10 16:22:03.000', '14', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('37', 0, '2023-06-17 12:54:04.000', '2023-06-17 12:54:04.000', '1', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('39', 0, '2023-06-20 21:59:54.000', '2023-06-20 21:59:54.000', '10', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('40', 0, '2023-06-20 22:00:05.000', '2023-06-20 22:00:05.000', '9', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('41', 0, '2023-06-20 22:00:22.000', '2023-06-20 22:00:22.000', '6', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('42', 0, '2023-06-20 22:00:40.000', '2023-06-20 22:00:40.000', '5', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('43', 0, '2023-06-20 22:00:54.000', '2023-06-20 22:00:54.000', '4', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('44', 0, '2023-06-20 22:01:09.000', '2023-06-20 22:01:09.000', '2', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('65', 0, '2023-07-30 00:51:57.000', '2023-07-30 00:51:57.000', '12', 'ts', '-1');
INSERT INTO `flyflow_user_role` VALUES ('67', 0, '2023-08-13 20:54:06.000', '2023-08-13 20:54:06.000', '15', 'ts', '-1');

SET FOREIGN_KEY_CHECKS = 1;
