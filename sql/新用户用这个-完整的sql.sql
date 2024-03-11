/*
 Navicat Premium Data Transfer

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80021
 Source Host           : localhost:3307
 Source Schema         : cxygzl_biz_pro

 Target Server Type    : MySQL
 Target Server Version : 80021
 File Encoding         : 65001

 Date: 11/03/2024 22:46:24
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for weixin_user
-- ----------------------------
DROP TABLE IF EXISTS `weixin_user`;
CREATE TABLE `weixin_user`  (
                                `id` bigint NOT NULL COMMENT 'id',
                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户id',
                                `union_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'union_id',
                                `open_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'open_id',
                                `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                PRIMARY KEY (`id`) USING BTREE,
                                INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '微信用户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of weixin_user
-- ----------------------------

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
                              `id` bigint NOT NULL COMMENT 'id',
                              `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                              `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                              `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                              `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                              `role_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色id',
                              `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                              PRIMARY KEY (`id`) USING BTREE,
                              INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户-角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (30, 0, '2023-06-08 23:10:30', '2023-06-08 23:10:33', '13', '1', NULL);
INSERT INTO `user_role` VALUES (31, 0, '2023-06-10 16:22:03', '2023-06-10 16:22:03', '14', '33', NULL);
INSERT INTO `user_role` VALUES (32, 1, '2023-06-10 16:22:03', '2023-06-10 16:22:03', '14', '33', NULL);
INSERT INTO `user_role` VALUES (33, 1, '2023-06-10 16:35:40', '2023-06-10 16:35:40', '15', '33', NULL);
INSERT INTO `user_role` VALUES (34, 1, '2023-06-10 16:59:40', '2023-06-10 16:59:40', '13', '33', NULL);
INSERT INTO `user_role` VALUES (35, 1, '2023-06-10 17:06:12', '2023-06-10 17:06:12', '11', '33', NULL);
INSERT INTO `user_role` VALUES (36, 1, '2023-06-10 18:48:07', '2023-06-10 18:48:07', '7', '33', NULL);
INSERT INTO `user_role` VALUES (37, 0, '2023-06-17 12:54:04', '2023-06-17 12:54:04', '1', '33', NULL);
INSERT INTO `user_role` VALUES (38, 1, '2023-06-20 21:59:37', '2023-06-20 21:59:37', '15', '33', NULL);
INSERT INTO `user_role` VALUES (39, 0, '2023-06-20 21:59:54', '2023-06-20 21:59:54', '10', '33', NULL);
INSERT INTO `user_role` VALUES (40, 0, '2023-06-20 22:00:05', '2023-06-20 22:00:05', '9', '33', NULL);
INSERT INTO `user_role` VALUES (41, 0, '2023-06-20 22:00:22', '2023-06-20 22:00:22', '6', '33', NULL);
INSERT INTO `user_role` VALUES (42, 0, '2023-06-20 22:00:40', '2023-06-20 22:00:40', '5', '33', NULL);
INSERT INTO `user_role` VALUES (43, 0, '2023-06-20 22:00:54', '2023-06-20 22:00:54', '4', '33', NULL);
INSERT INTO `user_role` VALUES (44, 0, '2023-06-20 22:01:09', '2023-06-20 22:01:09', '2', '33', NULL);
INSERT INTO `user_role` VALUES (45, 1, '2023-07-20 21:16:03', '2023-07-20 21:16:03', '15', '33', NULL);
INSERT INTO `user_role` VALUES (46, 1, '2023-07-20 21:16:12', '2023-07-20 21:16:12', '15', '33', NULL);
INSERT INTO `user_role` VALUES (47, 1, '2023-07-20 21:16:32', '2023-07-20 21:16:32', '15', '33', NULL);
INSERT INTO `user_role` VALUES (48, 1, '2023-07-20 21:19:58', '2023-07-20 21:19:58', '15', '33', NULL);
INSERT INTO `user_role` VALUES (49, 1, '2023-07-20 21:20:04', '2023-07-20 21:20:04', '15', '33', NULL);
INSERT INTO `user_role` VALUES (50, 1, '2023-07-20 23:49:05', '2023-07-20 23:49:05', '13', '33', NULL);
INSERT INTO `user_role` VALUES (51, 1, '2023-07-20 23:49:29', '2023-07-20 23:49:29', '15', '33', NULL);
INSERT INTO `user_role` VALUES (52, 1, '2023-07-21 22:55:31', '2023-07-21 22:55:31', '13', '33', NULL);
INSERT INTO `user_role` VALUES (53, 1, '2023-07-21 23:03:33', '2023-07-21 23:03:33', '13', '33', NULL);
INSERT INTO `user_role` VALUES (54, 1, '2023-07-21 23:07:02', '2023-07-21 23:07:02', '13', '33', NULL);
INSERT INTO `user_role` VALUES (55, 1, '2023-07-21 23:19:07', '2023-07-21 23:19:07', '13', '33', NULL);
INSERT INTO `user_role` VALUES (56, 1, '2023-07-21 23:22:42', '2023-07-21 23:22:42', '13', '33', NULL);
INSERT INTO `user_role` VALUES (57, 1, '2023-07-21 23:23:13', '2023-07-21 23:23:13', '13', '33', NULL);
INSERT INTO `user_role` VALUES (58, 1, '2023-07-21 23:24:17', '2023-07-21 23:24:17', '13', '33', NULL);
INSERT INTO `user_role` VALUES (59, 1, '2023-07-21 23:27:58', '2023-07-21 23:27:58', '13', '33', NULL);
INSERT INTO `user_role` VALUES (60, 1, '2023-07-21 23:35:49', '2023-07-21 23:35:49', '13', '33', NULL);
INSERT INTO `user_role` VALUES (61, 1, '2023-07-26 21:40:43', '2023-07-26 21:40:43', '15', '33', NULL);
INSERT INTO `user_role` VALUES (62, 1, '2023-07-26 21:51:42', '2023-07-26 21:51:42', '15', '33', NULL);
INSERT INTO `user_role` VALUES (63, 1, '2023-07-28 23:04:47', '2023-07-28 23:04:47', '13', '33', NULL);
INSERT INTO `user_role` VALUES (64, 1, '2023-07-28 23:16:56', '2023-07-28 23:16:56', '13', '33', NULL);
INSERT INTO `user_role` VALUES (65, 0, '2023-07-30 00:51:57', '2023-07-30 00:51:57', '12', '33', NULL);
INSERT INTO `user_role` VALUES (66, 1, '2023-08-13 20:46:12', '2023-08-13 20:46:12', '13', '33', NULL);
INSERT INTO `user_role` VALUES (67, 0, '2023-08-13 20:54:06', '2023-08-13 20:54:06', '15', '33', NULL);

-- ----------------------------
-- Table structure for user_field_data
-- ----------------------------
DROP TABLE IF EXISTS `user_field_data`;
CREATE TABLE `user_field_data`  (
                                    `id` bigint NOT NULL COMMENT 'id',
                                    `user_id` bigint NOT NULL COMMENT '用户id',
                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                    `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                    `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                    `data` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据',
                                    `key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段',
                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                    PRIMARY KEY (`id`) USING BTREE,
                                    INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户字段-数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_field_data
-- ----------------------------

-- ----------------------------
-- Table structure for user_field
-- ----------------------------
DROP TABLE IF EXISTS `user_field`;
CREATE TABLE `user_field`  (
                               `id` bigint NOT NULL COMMENT 'id',
                               `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
                               `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                               `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                               `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                               `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字段类型',
                               `required` tinyint(1) NOT NULL COMMENT '是否必填',
                               `props` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置json字符串',
                               `key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字段',
                               `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                               PRIMARY KEY (`id`) USING BTREE,
                               INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户字段' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_field
-- ----------------------------

-- ----------------------------
-- Table structure for user_cert
-- ----------------------------
DROP TABLE IF EXISTS `user_cert`;
CREATE TABLE `user_cert`  (
                              `id` bigint NOT NULL COMMENT 'id',
                              `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                              `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                              `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                              `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                              `expire_date` date NULL DEFAULT NULL COMMENT '失效日期',
                              `content` blob NULL COMMENT '证书内容',
                              `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证书密码',
                              PRIMARY KEY (`id`) USING BTREE,
                              INDEX `idx_id`(`id` ASC) USING BTREE,
                              INDEX `idx_dep_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户证书' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_cert
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
                         `id` bigint NOT NULL COMMENT 'id',
                         `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
                         `pinyin` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音  全拼',
                         `py` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拼音, 首字母缩写',
                         `nick_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '昵称',
                         `avatar_url` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像url',
                         `gender` int NULL DEFAULT 1 COMMENT '性别1男2女',
                         `dept_id` bigint NOT NULL COMMENT '部门id',
                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                         `entry_date` date NULL DEFAULT NULL COMMENT '入职日期',
                         `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '登录密码',
                         `phone` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
                         `status` int NOT NULL DEFAULT 0,
                         `parent_id` bigint NULL DEFAULT NULL COMMENT '直属领导id',
                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                         PRIMARY KEY (`id`) USING BTREE,
                         INDEX `idx_id`(`id` ASC) USING BTREE,
                         INDEX `idx_dep_id`(`dept_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '用户1', 'yonghu1', 'yh1', '用户1', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 1, 0, '2023-05-05', '2023-05-05 15:23:40', '2024-03-11 14:45:57', '123456', '15584589856', 1, NULL, NULL);
INSERT INTO `user` VALUES (2, '大幅度', 'dafudu', 'dfd', '大幅度', 'https://pro.cxygzl.com/wj/cxygzl.png', 2, 2, 0, '2023-05-03', '2023-05-05 21:02:30', '2024-03-11 14:45:57', '123456', '13241528569', 1, NULL, NULL);
INSERT INTO `user` VALUES (3, '山东省', NULL, NULL, '山东省', 'https://pro.cxygzl.com/wj/cxygzl.png', 2, 1, 0, '2023-05-05', '2023-05-05 21:03:32', '2024-03-11 14:45:57', '123456', '18754215896', 1, NULL, NULL);
INSERT INTO `user` VALUES (4, '地方', 'difang', 'df', '地方', 'https://pro.cxygzl.com/wj/cxygzl.png', 2, 2, 0, '2023-05-03', '2023-05-05 21:04:33', '2024-03-11 14:45:57', '123456', '13325635214', 1, NULL, NULL);
INSERT INTO `user` VALUES (5, '地方', 'difang', 'df', '地方', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 2, 0, '2023-05-02', '2023-05-05 21:06:11', '2024-03-11 14:45:57', '123456', '13552635263', 1, NULL, NULL);
INSERT INTO `user` VALUES (6, '水电费', 'shuidianfei', 'sdf', '水电费', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 2, 0, '2023-05-02', '2023-05-05 22:25:45', '2024-03-11 14:45:57', '123456', '15885968526', 1, NULL, NULL);
INSERT INTO `user` VALUES (7, '电饭锅', 'dianfanguo', 'dfg', '电饭锅', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 5, 0, '2023-05-05', '2023-05-05 22:26:27', '2024-03-11 14:45:57', '123456', '15265265238', 1, NULL, NULL);
INSERT INTO `user` VALUES (8, 'java1', NULL, NULL, 'java1', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 6, 1, '2023-05-05', '2023-05-05 23:07:39', '2024-03-11 14:45:57', NULL, NULL, 0, NULL, NULL);
INSERT INTO `user` VALUES (9, 'dddd', 'dddd', 'dddd', 'dddd', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 5, 0, '2023-05-02', '2023-05-07 11:40:55', '2024-03-11 14:45:57', '123456', '18755289563', 1, NULL, NULL);
INSERT INTO `user` VALUES (10, 'ttttt', 'ttttt', 'ttttt', 'ttttt', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 1, 0, '2023-05-07', '2023-05-07 11:41:32', '2024-03-11 14:45:57', '123456', '15748568596', 1, NULL, NULL);
INSERT INTO `user` VALUES (11, 'tttew23', 'tttew23', 'tttew23', 'tttew23', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 1, 0, '2023-05-07', '2023-05-07 11:42:31', '2024-03-11 14:45:57', '123456', '15269852365', 1, NULL, NULL);
INSERT INTO `user` VALUES (12, '测试2', 'ceshi2', 'cs2', '测试2', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 1, 0, '2023-05-07', '2023-05-07 11:50:51', '2024-03-11 14:45:57', '123456', '18752859635', 1, NULL, NULL);
INSERT INTO `user` VALUES (13, '超级管理员', 'ceshi111', 'cs111', '超级管理员', 'https://pro.cxygzl.com/wj/cxygzl.png', 2, 8, 0, '2023-05-07', '2023-05-07 11:53:14', '2024-03-11 14:45:57', '12345678', '18888888888', 1, NULL, NULL);
INSERT INTO `user` VALUES (14, '是防辐', 'shifangfu', 'sff', '是防辐', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 2, 1, NULL, '2023-06-10 16:18:20', '2024-03-11 14:45:57', NULL, '15265235412', 1, NULL, NULL);
INSERT INTO `user` VALUES (15, '张三', 'zhangsan', 'zs', '张三', 'https://pro.cxygzl.com/wj/cxygzl.png', 1, 2, 0, NULL, '2023-06-10 16:35:40', '2024-03-11 14:45:57', '123456', '15265235896', 1, NULL, NULL);

-- ----------------------------
-- Table structure for signature_record
-- ----------------------------
DROP TABLE IF EXISTS `signature_record`;
CREATE TABLE `signature_record`  (
                                     `id` bigint NOT NULL COMMENT 'id',
                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                     `create_time` datetime NOT NULL COMMENT '创建时间',
                                     `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片地址',
                                     `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                     PRIMARY KEY (`id`) USING BTREE,
                                     INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '签名记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of signature_record
-- ----------------------------

-- ----------------------------
-- Table structure for role_menu
-- ----------------------------
DROP TABLE IF EXISTS `role_menu`;
CREATE TABLE `role_menu`  (
                              `id` bigint NOT NULL COMMENT 'id',
                              `role_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色ID',
                              `menu_id` bigint NOT NULL COMMENT '菜单ID',
                              `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                              `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                              `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                              `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                              PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role_menu
-- ----------------------------
INSERT INTO `role_menu` VALUES (1, '2', 89, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (2, '2', 91, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (3, '2', 90, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (4, '2', 1, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (5, '2', 2, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (6, '2', 31, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (7, '2', 32, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (8, '2', 33, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (9, '2', 88, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (10, '2', 3, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (11, '2', 70, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (12, '2', 71, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (13, '2', 72, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (14, '2', 4, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (15, '2', 73, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (16, '2', 75, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (17, '2', 74, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (18, '2', 5, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (19, '2', 76, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (20, '2', 77, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (21, '2', 78, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (22, '2', 6, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (23, '2', 79, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (24, '2', 81, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (25, '2', 84, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (26, '2', 85, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (27, '2', 86, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (28, '2', 87, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (29, '2', 40, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (30, '2', 41, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (31, '2', 26, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (32, '2', 30, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (33, '2', 20, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (34, '2', 21, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (35, '2', 22, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (36, '2', 23, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (37, '2', 24, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (38, '2', 36, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (39, '2', 37, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (40, '2', 38, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (41, '2', 39, 1, NULL, NULL, NULL);
INSERT INTO `role_menu` VALUES (42, '33', 89, 1, '2023-06-11 00:14:55', '2023-06-11 00:14:55', NULL);
INSERT INTO `role_menu` VALUES (43, '33', 91, 1, '2023-06-11 00:14:55', '2023-06-11 00:14:55', NULL);
INSERT INTO `role_menu` VALUES (44, '33', 90, 1, '2023-06-11 00:14:55', '2023-06-11 00:14:55', NULL);
INSERT INTO `role_menu` VALUES (45, '2', 89, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (46, '2', 94, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (47, '2', 91, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (48, '2', 90, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (49, '2', 1, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (50, '2', 2, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (51, '2', 31, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (52, '2', 32, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (53, '2', 33, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (54, '2', 88, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (55, '2', 3, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (56, '2', 70, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (57, '2', 71, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (58, '2', 72, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (59, '2', 4, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (60, '2', 73, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (61, '2', 74, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (62, '2', 75, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (63, '2', 5, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (64, '2', 76, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (65, '2', 77, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (66, '2', 78, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (67, '2', 6, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (68, '2', 79, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (69, '2', 81, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (70, '2', 84, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (71, '2', 85, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (72, '2', 86, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (73, '2', 87, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (74, '2', 40, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (75, '2', 41, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (76, '2', 26, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (77, '2', 30, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (78, '2', 36, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (79, '2', 37, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (80, '2', 38, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (81, '2', 39, 1, '2023-06-11 12:57:48', '2023-06-11 12:57:48', NULL);
INSERT INTO `role_menu` VALUES (82, '2', 95, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (83, '2', 90, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (84, '2', 89, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (85, '2', 91, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (86, '2', 94, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (87, '2', 1, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (88, '2', 2, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (89, '2', 31, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (90, '2', 32, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (91, '2', 33, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (92, '2', 88, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (93, '2', 3, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (94, '2', 70, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (95, '2', 71, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (96, '2', 72, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (97, '2', 4, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (98, '2', 73, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (99, '2', 75, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (100, '2', 74, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (101, '2', 5, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (102, '2', 76, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (103, '2', 77, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (104, '2', 78, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (105, '2', 6, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (106, '2', 79, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (107, '2', 81, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (108, '2', 84, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (109, '2', 85, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (110, '2', 86, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (111, '2', 87, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (112, '2', 40, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (113, '2', 41, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (114, '2', 26, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (115, '2', 30, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (116, '2', 36, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (117, '2', 37, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (118, '2', 38, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (119, '2', 39, 1, '2023-06-17 23:14:51', '2023-06-17 23:14:51', NULL);
INSERT INTO `role_menu` VALUES (120, '2', 95, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (121, '2', 90, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (122, '2', 89, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (123, '2', 91, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (124, '2', 94, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (125, '2', 1, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (126, '2', 2, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (127, '2', 31, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (128, '2', 32, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (129, '2', 33, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (130, '2', 88, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (131, '2', 3, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (132, '2', 70, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (133, '2', 71, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (134, '2', 72, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (135, '2', 4, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (136, '2', 73, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (137, '2', 75, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (138, '2', 74, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (139, '2', 5, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (140, '2', 76, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (141, '2', 77, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (142, '2', 78, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (143, '2', 6, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (144, '2', 79, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (145, '2', 81, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (146, '2', 84, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (147, '2', 85, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (148, '2', 86, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (149, '2', 87, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (150, '2', 40, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (151, '2', 41, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (152, '2', 26, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (153, '2', 30, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (154, '2', 36, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (155, '2', 37, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (156, '2', 38, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (157, '2', 39, 1, '2023-06-17 23:19:36', '2023-06-17 23:19:36', NULL);
INSERT INTO `role_menu` VALUES (158, '1', 95, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (159, '1', 90, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (160, '1', 89, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (161, '1', 91, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (162, '1', 94, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (163, '1', 1, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (164, '1', 2, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (165, '1', 31, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (166, '1', 32, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (167, '1', 33, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (168, '1', 88, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (169, '1', 3, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (170, '1', 70, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (171, '1', 71, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (172, '1', 72, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (173, '1', 4, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (174, '1', 73, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (175, '1', 75, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (176, '1', 74, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (177, '1', 5, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (178, '1', 76, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (179, '1', 77, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (180, '1', 78, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (181, '1', 6, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (182, '1', 79, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (183, '1', 81, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (184, '1', 84, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (185, '1', 85, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (186, '1', 86, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (187, '1', 87, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (188, '1', 40, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (189, '1', 41, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (190, '1', 26, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (191, '1', 30, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (192, '1', 36, 1, '2023-06-17 23:20:03', '2023-06-17 23:20:03', NULL);
INSERT INTO `role_menu` VALUES (193, '1', 37, 1, '2023-06-17 23:20:04', '2023-06-17 23:20:04', NULL);
INSERT INTO `role_menu` VALUES (194, '1', 38, 1, '2023-06-17 23:20:04', '2023-06-17 23:20:04', NULL);
INSERT INTO `role_menu` VALUES (195, '1', 39, 1, '2023-06-17 23:20:04', '2023-06-17 23:20:04', NULL);
INSERT INTO `role_menu` VALUES (196, '2', 95, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (197, '2', 96, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (198, '2', 89, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (199, '2', 91, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (200, '2', 94, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (201, '2', 90, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (202, '2', 1, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (203, '2', 2, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (204, '2', 31, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (205, '2', 32, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (206, '2', 33, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (207, '2', 88, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (208, '2', 3, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (209, '2', 70, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (210, '2', 71, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (211, '2', 72, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (212, '2', 4, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (213, '2', 73, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (214, '2', 75, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (215, '2', 74, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (216, '2', 5, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (217, '2', 76, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (218, '2', 77, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (219, '2', 78, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (220, '2', 6, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (221, '2', 79, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (222, '2', 81, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (223, '2', 84, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (224, '2', 85, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (225, '2', 86, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (226, '2', 87, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (227, '2', 40, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (228, '2', 41, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (229, '2', 26, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (230, '2', 30, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (231, '2', 36, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (232, '2', 37, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (233, '2', 38, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (234, '2', 39, 1, '2023-06-18 15:02:10', '2023-06-18 15:02:10', NULL);
INSERT INTO `role_menu` VALUES (235, '2', 95, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (236, '2', 96, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (237, '2', 97, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (238, '2', 89, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (239, '2', 91, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (240, '2', 94, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (241, '2', 90, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (242, '2', 1, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (243, '2', 2, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (244, '2', 31, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (245, '2', 32, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (246, '2', 33, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (247, '2', 88, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (248, '2', 3, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (249, '2', 70, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (250, '2', 71, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (251, '2', 72, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (252, '2', 4, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (253, '2', 73, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (254, '2', 75, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (255, '2', 74, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (256, '2', 5, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (257, '2', 76, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (258, '2', 77, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (259, '2', 78, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (260, '2', 6, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (261, '2', 79, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (262, '2', 81, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (263, '2', 84, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (264, '2', 85, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (265, '2', 86, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (266, '2', 87, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (267, '2', 40, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (268, '2', 41, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (269, '2', 26, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (270, '2', 30, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (271, '2', 36, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (272, '2', 37, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (273, '2', 38, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (274, '2', 39, 1, '2023-06-18 22:08:01', '2023-06-18 22:08:01', NULL);
INSERT INTO `role_menu` VALUES (275, '2', 95, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (276, '2', 96, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (277, '2', 97, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (278, '2', 98, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (279, '2', 89, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (280, '2', 91, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (281, '2', 94, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (282, '2', 90, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (283, '2', 1, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (284, '2', 2, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (285, '2', 31, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (286, '2', 32, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (287, '2', 33, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (288, '2', 88, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (289, '2', 3, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (290, '2', 70, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (291, '2', 71, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (292, '2', 72, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (293, '2', 4, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (294, '2', 73, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (295, '2', 75, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (296, '2', 74, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (297, '2', 5, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (298, '2', 76, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (299, '2', 77, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (300, '2', 78, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (301, '2', 6, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (302, '2', 79, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (303, '2', 81, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (304, '2', 84, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (305, '2', 85, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (306, '2', 86, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (307, '2', 87, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (308, '2', 40, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (309, '2', 41, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (310, '2', 26, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (311, '2', 30, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (312, '2', 36, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (313, '2', 37, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (314, '2', 38, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (315, '2', 39, 1, '2023-06-22 23:39:02', '2023-06-22 23:39:02', NULL);
INSERT INTO `role_menu` VALUES (316, '2', 1, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (317, '2', 2, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (318, '2', 31, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (319, '2', 32, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (320, '2', 33, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (321, '2', 88, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (322, '2', 3, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (323, '2', 70, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (324, '2', 71, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (325, '2', 72, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (326, '2', 4, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (327, '2', 73, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (328, '2', 74, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (329, '2', 75, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (330, '2', 5, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (331, '2', 76, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (332, '2', 77, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (333, '2', 78, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (334, '2', 6, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (335, '2', 79, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (336, '2', 81, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (337, '2', 84, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (338, '2', 85, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (339, '2', 86, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (340, '2', 87, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (341, '2', 89, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (342, '2', 91, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (343, '2', 94, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (344, '2', 90, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (345, '2', 95, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (346, '2', 96, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (347, '2', 97, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (348, '2', 98, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (349, '2', 99, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (350, '2', 40, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (351, '2', 41, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (352, '2', 26, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (353, '2', 30, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (354, '2', 36, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (355, '2', 37, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (356, '2', 38, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (357, '2', 39, 1, '2023-06-23 10:19:17', '2023-06-23 10:19:17', NULL);
INSERT INTO `role_menu` VALUES (358, '2', 95, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (359, '2', 96, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (360, '2', 97, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (361, '2', 98, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (362, '2', 99, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (363, '2', 89, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (364, '2', 91, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (365, '2', 94, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (366, '2', 90, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (367, '2', 1, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (368, '2', 2, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (369, '2', 31, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (370, '2', 32, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (371, '2', 33, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (372, '2', 88, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (373, '2', 100, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (374, '2', 3, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (375, '2', 70, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (376, '2', 71, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (377, '2', 72, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (378, '2', 4, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (379, '2', 73, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (380, '2', 74, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (381, '2', 75, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (382, '2', 5, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (383, '2', 76, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (384, '2', 77, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (385, '2', 78, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (386, '2', 6, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (387, '2', 79, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (388, '2', 81, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (389, '2', 84, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (390, '2', 85, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (391, '2', 86, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (392, '2', 87, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (393, '2', 40, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (394, '2', 41, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (395, '2', 26, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (396, '2', 30, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (397, '2', 36, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (398, '2', 37, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (399, '2', 38, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (400, '2', 39, 1, '2023-07-17 22:17:47', '2023-07-17 22:17:47', NULL);
INSERT INTO `role_menu` VALUES (401, '2', 95, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (402, '2', 96, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (403, '2', 97, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (404, '2', 98, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (405, '2', 99, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (406, '2', 89, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (407, '2', 91, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (408, '2', 94, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (409, '2', 90, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (410, '2', 1, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (411, '2', 2, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (412, '2', 31, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (413, '2', 32, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (414, '2', 33, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (415, '2', 88, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (416, '2', 101, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (417, '2', 100, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (418, '2', 3, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (419, '2', 70, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (420, '2', 71, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (421, '2', 72, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (422, '2', 4, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (423, '2', 73, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (424, '2', 74, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (425, '2', 75, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (426, '2', 5, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (427, '2', 76, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (428, '2', 77, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (429, '2', 78, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (430, '2', 6, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (431, '2', 79, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (432, '2', 81, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (433, '2', 84, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (434, '2', 85, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (435, '2', 86, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (436, '2', 87, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (437, '2', 40, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (438, '2', 41, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (439, '2', 26, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (440, '2', 30, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (441, '2', 36, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (442, '2', 37, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (443, '2', 38, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (444, '2', 39, 1, '2023-07-25 20:37:46', '2023-07-25 20:37:46', NULL);
INSERT INTO `role_menu` VALUES (445, '2', 95, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (446, '2', 96, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (447, '2', 97, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (448, '2', 98, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (449, '2', 99, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (450, '2', 89, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (451, '2', 91, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (452, '2', 94, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (453, '2', 90, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (454, '2', 1, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (455, '2', 2, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (456, '2', 31, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (457, '2', 32, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (458, '2', 33, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (459, '2', 88, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (460, '2', 101, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (461, '2', 100, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (462, '2', 3, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (463, '2', 70, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (464, '2', 71, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (465, '2', 72, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (466, '2', 4, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (467, '2', 73, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (468, '2', 75, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (469, '2', 74, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (470, '2', 5, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (471, '2', 76, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (472, '2', 77, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (473, '2', 78, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (474, '2', 6, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (475, '2', 79, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (476, '2', 81, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (477, '2', 84, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (478, '2', 85, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (479, '2', 86, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (480, '2', 87, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (481, '2', 40, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (482, '2', 41, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (483, '2', 26, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (484, '2', 30, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (485, '2', 36, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (486, '2', 102, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (487, '2', 37, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (488, '2', 38, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (489, '2', 39, 0, '2023-07-25 22:16:07', '2023-07-25 22:16:07', NULL);
INSERT INTO `role_menu` VALUES (1706144314223669259, '2', 1706144197164838914, 0, '2023-09-25 11:11:18', '2023-09-25 11:11:18', NULL);
INSERT INTO `role_menu` VALUES (1716270422453620740, '2', 1716270348700979202, 0, '2023-10-23 09:48:50', '2023-10-23 09:48:50', NULL);
INSERT INTO `role_menu` VALUES (1722242511636373511, '2', 1722242469999517698, 0, '2023-11-08 21:19:47', '2023-11-08 21:19:47', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304962, '1', 95, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304963, '1', 96, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304964, '1', 97, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304965, '1', 98, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304966, '1', 99, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304967, '1', 89, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304968, '1', 1722242469999517698, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304969, '1', 91, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304970, '1', 94, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304971, '1', 90, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304972, '1', 1, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304973, '1', 2, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304974, '1', 31, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304975, '1', 32, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304976, '1', 33, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304977, '1', 88, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263947304978, '1', 1716270348700979202, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442306, '1', 101, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442307, '1', 100, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442308, '1', 3, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442309, '1', 70, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442310, '1', 71, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442311, '1', 72, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442312, '1', 4, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442313, '1', 73, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442314, '1', 75, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442315, '1', 74, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442316, '1', 5, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442317, '1', 76, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442318, '1', 77, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321263993442319, '1', 78, 0, '2023-12-03 22:35:30', '2023-12-03 22:35:30', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315073, '33', 95, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315074, '33', 96, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315075, '33', 97, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315076, '33', 98, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315077, '33', 99, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315078, '33', 89, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315079, '33', 1722242469999517698, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315080, '33', 91, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315081, '33', 94, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315082, '33', 90, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591325315083, '33', 1, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423938, '33', 101, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423939, '33', 100, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423940, '33', 3, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423941, '33', 70, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423942, '33', 71, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423943, '33', 5, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423944, '33', 76, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731321591392423945, '33', 77, 1, '2023-12-03 22:36:48', '2023-12-03 22:36:48', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609025, '33', 95, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609026, '33', 96, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609027, '33', 97, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609028, '33', 98, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609029, '33', 99, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609030, '33', 89, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609031, '33', 1722242469999517698, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609032, '33', 91, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609033, '33', 94, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609034, '33', 90, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609035, '33', 1, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609036, '33', 101, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1731322488436609037, '33', 100, 1, '2023-12-03 22:40:22', '2023-12-03 22:40:22', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059138, '33', 1, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059139, '33', 2, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059140, '33', 31, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059141, '33', 32, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059142, '33', 100, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059143, '33', 101, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059144, '33', 3, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059145, '33', 70, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059146, '33', 71, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059147, '33', 5, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059148, '33', 76, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059149, '33', 77, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059150, '33', 89, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059151, '33', 1722242469999517698, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059152, '33', 91, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059153, '33', 94, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059154, '33', 90, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059155, '33', 95, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059156, '33', 96, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059157, '33', 97, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059158, '33', 98, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732310295044059159, '33', 99, 1, '2023-12-06 16:05:34', '2023-12-06 16:05:34', NULL);
INSERT INTO `role_menu` VALUES (1732311721749164034, '33', 1, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721749164035, '33', 2, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721749164036, '33', 31, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721749164037, '33', 32, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718466, '33', 100, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718467, '33', 101, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718468, '33', 3, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718469, '33', 70, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718470, '33', 5, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718471, '33', 76, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718472, '33', 77, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718473, '33', 89, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718474, '33', 1722242469999517698, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718475, '33', 91, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718476, '33', 94, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718477, '33', 90, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718478, '33', 95, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718479, '33', 96, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718480, '33', 97, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718481, '33', 98, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311721782718482, '33', 99, 1, '2023-12-06 16:11:14', '2023-12-06 16:11:14', NULL);
INSERT INTO `role_menu` VALUES (1732311764476538881, '33', 1, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647746, '33', 2, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647747, '33', 31, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647748, '33', 32, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647749, '33', 100, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647750, '33', 101, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647751, '33', 3, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647752, '33', 71, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647753, '33', 5, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647754, '33', 76, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647755, '33', 77, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647756, '33', 89, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647757, '33', 1722242469999517698, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647758, '33', 91, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647759, '33', 94, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647760, '33', 90, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647761, '33', 95, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647762, '33', 96, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647763, '33', 97, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647764, '33', 98, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311764543647765, '33', 99, 1, '2023-12-06 16:11:24', '2023-12-06 16:11:24', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977410, '33', 1, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977411, '33', 2, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977412, '33', 31, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977413, '33', 32, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977414, '33', 100, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977415, '33', 101, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977416, '33', 3, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977417, '33', 70, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977418, '33', 5, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977419, '33', 76, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977420, '33', 77, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977421, '33', 89, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977422, '33', 1722242469999517698, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977423, '33', 91, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977424, '33', 94, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977425, '33', 90, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977426, '33', 95, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977427, '33', 96, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977428, '33', 97, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977429, '33', 98, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311815256977430, '33', 99, 1, '2023-12-06 16:11:36', '2023-12-06 16:11:36', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803842, '33', 1, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803843, '33', 2, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803844, '33', 31, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803845, '33', 32, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803846, '33', 100, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803847, '33', 101, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803848, '33', 3, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803849, '33', 70, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803850, '33', 71, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803851, '33', 5, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803852, '33', 76, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803853, '33', 77, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803854, '33', 89, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803855, '33', 1722242469999517698, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803856, '33', 91, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803857, '33', 94, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803858, '33', 90, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803859, '33', 95, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803860, '33', 96, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803861, '33', 97, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803862, '33', 98, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);
INSERT INTO `role_menu` VALUES (1732311877680803863, '33', 99, 0, '2023-12-06 16:11:51', '2023-12-06 16:11:51', NULL);

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
                         `id` bigint NOT NULL COMMENT 'id',
                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                         `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                         `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名字',
                         `user_id` bigint NULL DEFAULT NULL COMMENT '创建人',
                         `key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
                         `status` int NULL DEFAULT 1,
                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                         PRIMARY KEY (`id`) USING BTREE,
                         INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 0, '2023-06-08 22:49:41', '2023-06-08 22:49:43', '超级管理员', 13, 'ROOT', 1, NULL);
INSERT INTO `role` VALUES (2, 1, '2023-06-08 23:01:30', '2023-12-03 22:31:39', '系统管理员', NULL, 'ADMIN', 1, NULL);
INSERT INTO `role` VALUES (32, 1, '2023-06-10 23:39:23', '2023-06-10 23:41:17', '测试角色', 13, 'test', 1, NULL);
INSERT INTO `role` VALUES (33, 0, '2023-06-10 23:44:17', '2023-06-10 23:44:17', '测试', 13, 'ts', 1, NULL);

-- ----------------------------
-- Table structure for process_sub_process
-- ----------------------------
DROP TABLE IF EXISTS `process_sub_process`;
CREATE TABLE `process_sub_process`  (
                                        `id` bigint NOT NULL COMMENT 'id',
                                        `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                        `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                        `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                        `flow_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                        `sub_flow_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '子流程id',
                                        `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                        PRIMARY KEY (`id`) USING BTREE,
                                        INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程关联下的子流程' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_sub_process
-- ----------------------------

-- ----------------------------
-- Table structure for process_starter
-- ----------------------------
DROP TABLE IF EXISTS `process_starter`;
CREATE TABLE `process_starter`  (
                                    `id` bigint NOT NULL COMMENT 'id',
                                    `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                    `create_time` datetime NOT NULL COMMENT '创建时间',
                                    `update_time` datetime NOT NULL COMMENT '更新时间',
                                    `type_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id或者部门id',
                                    `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 类型 user dept',
                                    `process_id` bigint NOT NULL COMMENT '流程表id',
                                    `data` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '数据',
                                    `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                    `flow_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                    PRIMARY KEY (`id`) USING BTREE,
                                    INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程发起人' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_starter
-- ----------------------------

-- ----------------------------
-- Table structure for process_node_data
-- ----------------------------
DROP TABLE IF EXISTS `process_node_data`;
CREATE TABLE `process_node_data`  (
                                      `id` bigint NOT NULL COMMENT 'id',
                                      `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                      `create_time` datetime NOT NULL COMMENT '创建时间',
                                      `update_time` datetime NOT NULL COMMENT '更新时间',
                                      `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                      `data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单数据',
                                      `node_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                      `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                      PRIMARY KEY (`id`) USING BTREE,
                                      INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_node_data
-- ----------------------------

-- ----------------------------
-- Table structure for process_main
-- ----------------------------
DROP TABLE IF EXISTS `process_main`;
CREATE TABLE `process_main`  (
                                 `id` bigint NOT NULL COMMENT 'id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                 `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                 `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                                 `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置',
                                 `group_id` bigint NOT NULL COMMENT '分组ID',
                                 `sort` int NOT NULL,
                                 `unique_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id',
                                 `range_show` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 PRIMARY KEY (`id`) USING BTREE,
                                 INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_main
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_user_copy
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_user_copy`;
CREATE TABLE `process_instance_user_copy`  (
                                               `id` bigint NOT NULL COMMENT 'id',
                                               `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                               `create_time` datetime NOT NULL COMMENT '创建时间',
                                               `update_time` datetime NOT NULL COMMENT '更新时间',
                                               `start_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人',
                                               `flow_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                               `process_instance_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                               `group_id` bigint NOT NULL COMMENT '分组id',
                                               `group_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称',
                                               `process_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
                                               `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                               `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                               PRIMARY KEY (`id`) USING BTREE,
                                               INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程抄送数据--用户和实例唯一值' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_user_copy
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_record
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_record`;
CREATE TABLE `process_instance_record`  (
                                            `id` bigint NOT NULL COMMENT 'id',
                                            `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名字',
                                            `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '头像',
                                            `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                            `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                            `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                            `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                            `process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                            `process_instance_biz_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务编码',
                                            `process_instance_biz_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例业务key',
                                            `form_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                            `group_id` bigint NULL DEFAULT NULL COMMENT '组id',
                                            `group_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组名称',
                                            `status` int NULL DEFAULT 1 COMMENT '状态',
                                            `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                            `parent_process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上级流程实例id',
                                            `process` json NULL,
                                            `result` int NULL DEFAULT NULL COMMENT '结果',
                                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                            PRIMARY KEY (`id`) USING BTREE,
                                            INDEX `idx_id`(`id` ASC) USING BTREE,
                                            INDEX `idx_dep_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_record
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_oper_record
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_oper_record`;
CREATE TABLE `process_instance_oper_record`  (
                                                 `id` bigint NOT NULL COMMENT 'id',
                                                 `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                 `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                                 `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                 `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程id',
                                                 `node_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点id',
                                                 `node_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点名称',
                                                 `process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程实例id',
                                                 `comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评论',
                                                 `oper_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型',
                                                 `oper_desc` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作描述',
                                                 `image_list` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图片列表',
                                                 `file_list` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件列表',
                                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                 PRIMARY KEY (`id`) USING BTREE,
                                                 INDEX `idx_id`(`id` ASC) USING BTREE,
                                                 INDEX `idx_dep_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_oper_record
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_node_record
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_node_record`;
CREATE TABLE `process_instance_node_record`  (
                                                 `id` bigint NOT NULL COMMENT 'id',
                                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                 `create_time` datetime NOT NULL COMMENT '创建时间',
                                                 `update_time` datetime NOT NULL COMMENT '更新时间',
                                                 `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                 `process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                 `data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                                 `node_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                 `node_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点类型',
                                                 `node_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名字',
                                                 `status` int NOT NULL COMMENT '节点状态',
                                                 `start_time` datetime NOT NULL COMMENT '开始时间',
                                                 `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                 `execution_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id',
                                                 `parent_node_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上一层级id',
                                                 `flow_unique_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识',
                                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                 PRIMARY KEY (`id`) USING BTREE,
                                                 INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_node_record
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_form_value_change_record
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_form_value_change_record`;
CREATE TABLE `process_instance_form_value_change_record`  (
                                                              `id` bigint NOT NULL COMMENT 'id',
                                                              `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                              `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                                              `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                                              `form_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单名',
                                                              `form_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id',
                                                              `form_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型',
                                                              `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                              `flow_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                                              `process_instance_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                                              `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                                              `old_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '旧值',
                                                              `new_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '新值',
                                                              PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程表单变化记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_form_value_change_record
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_execution
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_execution`;
CREATE TABLE `process_instance_execution`  (
                                               `id` bigint NOT NULL COMMENT 'id',
                                               `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                               `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                               `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                               `execution_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '执行id',
                                               `child_execution_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 子级执行id',
                                               `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                               PRIMARY KEY (`id`) USING BTREE,
                                               INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程-执行id关系' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_execution
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_copy
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_copy`;
CREATE TABLE `process_instance_copy`  (
                                          `id` bigint NOT NULL COMMENT 'id',
                                          `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                          `create_time` datetime NOT NULL COMMENT '创建时间',
                                          `update_time` datetime NOT NULL COMMENT '更新时间',
                                          `start_time` datetime NOT NULL COMMENT ' 流程发起时间',
                                          `node_time` datetime NOT NULL COMMENT '当前节点时间',
                                          `start_user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发起人',
                                          `flow_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                          `process_instance_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '实例id',
                                          `node_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点id',
                                          `group_id` bigint NOT NULL COMMENT '分组id',
                                          `group_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名称',
                                          `process_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
                                          `node_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点 名称',
                                          `form_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单数据',
                                          `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '抄送人id',
                                          `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                          PRIMARY KEY (`id`) USING BTREE,
                                          INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程抄送数据' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_copy
-- ----------------------------

-- ----------------------------
-- Table structure for process_instance_assign_user_record
-- ----------------------------
DROP TABLE IF EXISTS `process_instance_assign_user_record`;
CREATE TABLE `process_instance_assign_user_record`  (
                                                        `id` bigint NOT NULL COMMENT 'id',
                                                        `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                                        `create_time` datetime NOT NULL COMMENT '创建时间',
                                                        `update_time` datetime NOT NULL COMMENT '更新时间',
                                                        `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                                                        `process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                                                        `data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单数据',
                                                        `node_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
                                                        `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT ' 用户id',
                                                        `status` int NOT NULL COMMENT '节点状态',
                                                        `start_time` datetime NOT NULL COMMENT '开始时间',
                                                        `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
                                                        `execution_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '执行id',
                                                        `task_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 任务id',
                                                        `approve_desc` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批意见',
                                                        `node_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT ' 节点名称',
                                                        `task_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '任务类型',
                                                        `local_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '表单本地数据',
                                                        `flow_unique_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流转唯一标识',
                                                        `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                                        `auto` tinyint(1) NULL DEFAULT 0 COMMENT '是否是自动完成',
                                                        PRIMARY KEY (`id`) USING BTREE,
                                                        INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程节点记录-执行人' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_instance_assign_user_record
-- ----------------------------

-- ----------------------------
-- Table structure for process_group
-- ----------------------------
DROP TABLE IF EXISTS `process_group`;
CREATE TABLE `process_group`  (
                                  `id` bigint NOT NULL COMMENT 'id',
                                  `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                  `group_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分组名',
                                  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
                                  `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                  PRIMARY KEY (`id`) USING BTREE,
                                  INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_group
-- ----------------------------

-- ----------------------------
-- Table structure for process_form
-- ----------------------------
DROP TABLE IF EXISTS `process_form`;
CREATE TABLE `process_form`  (
                                 `id` bigint NOT NULL COMMENT 'id',
                                 `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                 `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                 `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                                 `unique_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程唯一id',
                                 `form_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                                 `form_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单id',
                                 `form_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '表单类型',
                                 `props` json NOT NULL COMMENT '表单属性',
                                 `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                 `flow_id` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程id',
                                 PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '流程表单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process_form
-- ----------------------------

-- ----------------------------
-- Table structure for process
-- ----------------------------
DROP TABLE IF EXISTS `process`;
CREATE TABLE `process`  (
                            `id` bigint NOT NULL COMMENT 'id',
                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                            `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                            `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                            `flow_id` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '表单ID',
                            `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '表单名称',
                            `logo` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图标配置',
                            `settings` json NULL COMMENT '设置项',
                            `group_id` bigint NOT NULL COMMENT '分组ID',
                            `form_items` json NOT NULL COMMENT '表单设置内容',
                            `process` json NOT NULL COMMENT '流程设置内容',
                            `remark` varchar(125) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
                            `sort` int NOT NULL,
                            `is_hidden` tinyint(1) NOT NULL COMMENT '0 正常 1=隐藏',
                            `is_stop` tinyint(1) NOT NULL COMMENT '0 正常 1=停用 ',
                            `admin_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '流程管理员',
                            `unique_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '唯一性id',
                            `admin` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员',
                            `range_show` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '范围描述显示',
                            `version` int NULL DEFAULT NULL COMMENT '版本',
                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                            `form_items_pc` json NOT NULL COMMENT '表单设置内容pc',
                            PRIMARY KEY (`id`) USING BTREE,
                            UNIQUE INDEX `idx_form_id`(`flow_id` ASC) USING BTREE,
                            INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of process
-- ----------------------------

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
                            `id` bigint NOT NULL COMMENT 'id',
                            `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                            `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                            `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                            `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '类型',
                            `readed` tinyint(1) NOT NULL COMMENT '是否已读',
                            `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
                            `biz_unique_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务唯一id',
                            `param` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '消息参数',
                            `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息内容',
                            `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '消息头',
                            `flow_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程id',
                            `process_instance_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程实例id',
                            `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                            PRIMARY KEY (`id`) USING BTREE,
                            INDEX `idx_id`(`id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知消息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of message
-- ----------------------------

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu`  (
                         `id` bigint NOT NULL,
                         `parent_id` bigint NOT NULL COMMENT '父菜单ID',
                         `tree_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '父节点ID路径',
                         `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单名称',
                         `type` tinyint NOT NULL COMMENT '菜单类型(1:菜单；2:目录；3:外链；4:按钮)',
                         `path` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由路径(浏览器地址栏路径)',
                         `component` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '组件路径(vue页面完整路径，省略.vue后缀)',
                         `perm` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识',
                         `visible` tinyint(1) NOT NULL DEFAULT 1 COMMENT '显示状态(1-显示;0-隐藏)',
                         `sort` int NULL DEFAULT 0 COMMENT '排序',
                         `icon` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单图标',
                         `redirect` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '跳转路径',
                         `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                         PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单管理' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu
-- ----------------------------
INSERT INTO `menu` VALUES (1, 0, '0', '系统管理', 2, '/system', 'Layout', NULL, 1, 1, 'system', '/system/user', '2021-08-28 09:12:21', '2021-08-28 09:12:21', 0, NULL);
INSERT INTO `menu` VALUES (2, 1, '0,1', '用户管理', 1, 'user', 'system/user/index', NULL, 1, 1, 'user', NULL, '2021-08-28 09:12:21', '2021-08-28 09:12:21', 0, NULL);
INSERT INTO `menu` VALUES (3, 1, '0,1', '角色管理', 1, 'role', 'system/role/index', NULL, 1, 2, 'role', NULL, '2021-08-28 09:12:21', '2021-08-28 09:12:21', 0, NULL);
INSERT INTO `menu` VALUES (4, 1, '0,1', '菜单管理', 1, 'menu', 'system/menu/index', NULL, 1, 3, 'menu', NULL, '2021-08-28 09:12:21', '2021-08-28 09:12:21', 0, NULL);
INSERT INTO `menu` VALUES (5, 1, '0,1', '部门管理', 1, 'dept', 'system/dept/index', NULL, 1, 4, 'tree', NULL, '2021-08-28 09:12:21', '2021-08-28 09:12:21', 0, NULL);
INSERT INTO `menu` VALUES (6, 1, '0,1', '字典管理', 1, 'dict', 'system/dict/index', NULL, 0, 5, 'dict', NULL, '2021-08-28 09:12:21', '2023-06-11 08:59:40', 0, NULL);
INSERT INTO `menu` VALUES (20, 0, '0', '多级菜单', 2, '/multi-level', 'Layout', NULL, 1, 9, 'multi_level', '/multi-level/multi-level1', '2022-02-16 23:11:00', '2023-06-11 09:00:09', 1, NULL);
INSERT INTO `menu` VALUES (21, 20, '0,20', '菜单一级', 2, 'multi-level1', 'demo/multi-level/level1', NULL, 1, 1, '', '/multi-level/multi-level2', '2022-02-16 23:13:38', '2023-06-11 09:00:09', 1, NULL);
INSERT INTO `menu` VALUES (22, 21, '0,20,21', '菜单二级', 2, 'multi-level2', 'demo/multi-level/children/level2', NULL, 1, 1, '', '/multi-level/multi-level2/multi-level3-1', '2022-02-16 23:14:23', '2023-06-11 09:00:09', 1, NULL);
INSERT INTO `menu` VALUES (23, 22, '0,20,21,22', '菜单三级-1', 1, 'multi-level3-1', 'demo/multi-level/children/children/level3-1', NULL, 1, 1, '', '', '2022-02-16 23:14:51', '2023-06-11 09:00:09', 1, NULL);
INSERT INTO `menu` VALUES (24, 22, '0,20,21,22', '菜单三级-2', 1, 'multi-level3-2', 'demo/multi-level/children/children/level3-2', NULL, 1, 2, '', '', '2022-02-16 23:15:08', '2023-06-11 09:00:09', 1, NULL);
INSERT INTO `menu` VALUES (26, 0, '0', '外部链接', 2, '/external-link', 'Layout', NULL, 0, 8, 'link', 'noredirect', '2022-02-17 22:51:20', '2023-06-11 09:03:20', 0, NULL);
INSERT INTO `menu` VALUES (30, 26, '0,26', 'document', 3, 'https://juejin.cn/post/7228990409909108793', '', NULL, 1, 1, 'document', '', '2022-02-18 00:01:40', '2022-02-18 00:01:40', 0, NULL);
INSERT INTO `menu` VALUES (31, 2, '0,1,2', '用户新增', 4, '', NULL, 'sys:user:add', 1, 1, '', '', '2022-10-23 11:04:08', '2022-10-23 11:04:11', 0, NULL);
INSERT INTO `menu` VALUES (32, 2, '0,1,2', '用户编辑', 4, '', NULL, 'sys:user:edit', 1, 2, '', '', '2022-10-23 11:04:08', '2022-10-23 11:04:11', 0, NULL);
INSERT INTO `menu` VALUES (33, 2, '0,1,2', '用户删除', 4, '', NULL, 'sys:user:delete', 1, 3, '', '', '2022-10-23 11:04:08', '2022-10-23 11:04:11', 0, NULL);
INSERT INTO `menu` VALUES (36, 0, '0', '组件封装', 2, '/component', 'Layout', NULL, 1, 10, 'menu', '', '2022-10-31 09:18:44', '2023-07-25 22:15:15', 0, NULL);
INSERT INTO `menu` VALUES (37, 36, '0,36', '富文本编辑器', 1, 'wang-editor', 'demo/wang-editor', NULL, 1, 1, '', '', NULL, NULL, 0, NULL);
INSERT INTO `menu` VALUES (38, 36, '0,36', '图片上传', 1, 'upload', 'demo/upload', NULL, 1, 2, '', '', '2022-11-20 23:16:30', '2022-11-20 23:16:32', 0, NULL);
INSERT INTO `menu` VALUES (39, 36, '0,36', '图标选择器', 1, 'icon-selector', 'demo/icon-selector', NULL, 1, 3, '', '', '2022-11-20 23:16:30', '2022-11-20 23:16:32', 0, NULL);
INSERT INTO `menu` VALUES (40, 0, '0', '接口', 2, '/api', 'Layout', NULL, 0, 7, 'api', '', '2022-02-17 22:51:20', '2023-06-11 09:02:45', 0, NULL);
INSERT INTO `menu` VALUES (41, 40, '0,40', '接口文档', 1, 'apidoc', 'demo/api-doc', NULL, 1, 1, 'api', '', '2022-02-17 22:51:20', '2022-02-17 22:51:20', 0, NULL);
INSERT INTO `menu` VALUES (70, 3, '0,1,3', '角色新增', 4, '', NULL, 'sys:role:add', 1, 1, '', NULL, '2023-05-20 23:39:09', '2023-05-20 23:39:09', 0, NULL);
INSERT INTO `menu` VALUES (71, 3, '0,1,3', '角色编辑', 4, '', NULL, 'sys:role:edit', 1, 2, '', NULL, '2023-05-20 23:40:31', '2023-05-20 23:40:31', 0, NULL);
INSERT INTO `menu` VALUES (72, 3, '0,1,3', '角色删除', 4, '', NULL, 'sys:role:delete', 1, 3, '', NULL, '2023-05-20 23:41:08', '2023-05-20 23:41:08', 0, NULL);
INSERT INTO `menu` VALUES (73, 4, '0,1,4', '菜单新增', 4, '', NULL, 'sys:menu:add', 1, 1, '', NULL, '2023-05-20 23:41:35', '2023-05-20 23:41:35', 0, NULL);
INSERT INTO `menu` VALUES (74, 4, '0,1,4', '菜单编辑', 4, '', NULL, 'sys:menu:edit', 1, 3, '', NULL, '2023-05-20 23:41:58', '2023-05-20 23:41:58', 0, NULL);
INSERT INTO `menu` VALUES (75, 4, '0,1,4', '菜单删除', 4, '', NULL, 'sys:menu:delete', 1, 3, '', NULL, '2023-05-20 23:44:18', '2023-05-20 23:44:18', 0, NULL);
INSERT INTO `menu` VALUES (76, 5, '0,1,5', '部门新增', 4, '', NULL, 'sys:dept:add', 1, 1, '', NULL, '2023-05-20 23:45:00', '2023-05-20 23:45:00', 0, NULL);
INSERT INTO `menu` VALUES (77, 5, '0,1,5', '部门编辑', 4, '', NULL, 'sys:dept:edit', 1, 2, '', NULL, '2023-05-20 23:46:16', '2023-05-20 23:46:16', 0, NULL);
INSERT INTO `menu` VALUES (78, 5, '0,1,5', '部门删除', 4, '', NULL, 'sys:dept:delete', 1, 3, '', NULL, '2023-05-20 23:46:36', '2023-05-20 23:46:36', 0, NULL);
INSERT INTO `menu` VALUES (79, 6, '0,1,6', '字典类型新增', 4, '', NULL, 'sys:dict_type:add', 1, 1, '', NULL, '2023-05-21 00:16:06', '2023-05-21 00:16:06', 0, NULL);
INSERT INTO `menu` VALUES (81, 6, '0,1,6', '字典类型编辑', 4, '', NULL, 'sys:dict_type:edit', 1, 2, '', NULL, '2023-05-21 00:27:37', '2023-05-21 00:27:37', 0, NULL);
INSERT INTO `menu` VALUES (84, 6, '0,1,6', '字典类型删除', 4, '', NULL, 'sys:dict_type:delete', 1, 3, '', NULL, '2023-05-21 00:29:39', '2023-05-21 00:29:39', 0, NULL);
INSERT INTO `menu` VALUES (85, 6, '0,1,6', '字典数据新增', 4, '', NULL, 'sys:dict:add', 1, 4, '', NULL, '2023-05-21 00:46:56', '2023-05-21 00:47:06', 0, NULL);
INSERT INTO `menu` VALUES (86, 6, '0,1,6', '字典数据编辑', 4, '', NULL, 'sys:dict:edit', 1, 5, '', NULL, '2023-05-21 00:47:36', '2023-05-21 00:47:36', 0, NULL);
INSERT INTO `menu` VALUES (87, 6, '0,1,6', '字典数据删除', 4, '', NULL, 'sys:dict:delete', 1, 6, '', NULL, '2023-05-21 00:48:10', '2023-05-21 00:48:20', 0, NULL);
INSERT INTO `menu` VALUES (88, 2, '0,1,2', '重置密码', 4, '', NULL, 'sys:user:reset_pwd', 1, 4, '', NULL, '2023-05-21 00:49:18', '2023-05-21 00:49:18', 0, NULL);
INSERT INTO `menu` VALUES (89, 0, '0', '流程管理', 2, '/flow', 'Layout', NULL, 1, 1, 'multi_level', NULL, '2023-06-09 23:33:13', '2023-06-11 08:37:00', 0, NULL);
INSERT INTO `menu` VALUES (90, 89, '0,89', '流程列表', 1, '/flow/list', 'cxygzl/views/flow/list', NULL, 1, 3, 'menu', '', '2023-06-09 23:35:14', '2023-09-03 00:08:49', 0, NULL);
INSERT INTO `menu` VALUES (91, 89, '0,89', '流程组', 1, '/flow/group', 'cxygzl/views/flow/group', NULL, 1, 1, 'redis', NULL, '2023-06-09 23:37:38', '2023-09-03 00:08:32', 0, NULL);
INSERT INTO `menu` VALUES (92, 0, '0', '订单的1', 1, 'test', 'test/index', NULL, 1, 1, 'cascader', NULL, '2023-06-11 08:08:24', '2023-06-11 08:46:28', 1, NULL);
INSERT INTO `menu` VALUES (93, 92, '0,92', 'asadfffff', 1, 'dept1', 'system/dept/index1', NULL, 1, 1, 'cascader', NULL, '2023-06-11 08:46:12', '2023-06-11 08:46:28', 1, NULL);
INSERT INTO `menu` VALUES (94, 89, '0,89', '创建流程', 1, '/flow/create', 'cxygzl/views/flow/create', NULL, 1, 2, 'tree', NULL, '2023-06-11 12:57:28', '2023-09-03 00:08:42', 0, NULL);
INSERT INTO `menu` VALUES (95, 0, '0', '任务管理', 2, '/task', 'Layout', NULL, 1, 1, 'number', '', '2023-06-17 23:14:09', '2023-06-17 23:16:53', 0, NULL);
INSERT INTO `menu` VALUES (96, 95, '0,95', '待办任务', 1, '/task/pending', 'cxygzl/views/task/pending', NULL, 1, 1, 'edit', NULL, '2023-06-18 15:01:34', '2023-09-03 00:07:56', 0, NULL);
INSERT INTO `menu` VALUES (97, 95, '0,95', '我的发起', 1, 'task/started', 'cxygzl/views/task/started', NULL, 1, 2, 'menu', NULL, '2023-06-18 22:07:38', '2023-09-03 00:08:04', 0, NULL);
INSERT INTO `menu` VALUES (98, 95, '0,95', '抄送给我', 1, '/task/cc', 'cxygzl/views/task/cc', NULL, 1, 3, 'dashboard', NULL, '2023-06-22 23:38:52', '2023-09-03 00:08:12', 0, NULL);
INSERT INTO `menu` VALUES (99, 95, '0,95', '我的已办', 1, '/task/completed', 'cxygzl/views/task/completed', NULL, 1, 4, 'skill', NULL, '2023-06-23 10:19:04', '2023-09-03 00:08:21', 0, NULL);
INSERT INTO `menu` VALUES (100, 1, '0,1', '属性管理', 1, 'prop', 'cxygzl/views/system/prop/index', NULL, 1, 1, 'bug', NULL, '2023-07-17 22:16:44', '2023-07-17 22:17:36', 0, NULL);
INSERT INTO `menu` VALUES (101, 1, '0,1', '消息列表', 1, 'message', 'cxygzl/views/system/message/index', NULL, 1, 1, 'message', NULL, '2023-07-25 20:37:35', '2023-07-25 20:37:35', 0, NULL);
INSERT INTO `menu` VALUES (102, 36, '0,36', '签名', 1, 'signature', 'demo/signature', NULL, 1, 1, 'menu', '', '2023-07-25 22:15:47', '2023-07-25 22:15:47', 0, NULL);
INSERT INTO `menu` VALUES (1706144197164838914, 89, '0,89', '流程报表', 1, '/flow/data', 'cxygzl/views/flow/flowdata', NULL, 0, 1, 'document', NULL, '2023-09-25 11:10:50', '2023-09-25 11:10:50', 0, NULL);
INSERT INTO `menu` VALUES (1716270348700979202, 1, '0,1', '前端版本维护', 1, 'system/version', 'cxygzl/views/system/version', NULL, 1, 1, 'language', NULL, '2023-10-23 09:48:33', '2023-10-23 09:48:33', 0, NULL);
INSERT INTO `menu` VALUES (1722242469999517698, 89, '0,89', '数据管理', 1, '/flow/datamanage', 'cxygzl/views/flow/data', NULL, 1, 1, 'cascader', NULL, '2023-11-08 21:19:37', '2023-11-08 21:20:12', 0, NULL);
INSERT INTO `menu` VALUES (1732310200470892545, 3, '0,1,3', '分配权限', 4, '', NULL, 'sys:role:perm', 1, 1, '', NULL, '2023-12-06 16:05:11', '2023-12-06 16:05:11', 0, NULL);

-- ----------------------------
-- Table structure for dept_leader
-- ----------------------------
DROP TABLE IF EXISTS `dept_leader`;
CREATE TABLE `dept_leader`  (
                                `id` bigint NOT NULL COMMENT '部门id',
                                `dept_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '部门id',
                                `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                `user_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主管user_id',
                                `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                                PRIMARY KEY (`id`) USING BTREE,
                                INDEX `idx_id`(`id` ASC) USING BTREE,
                                INDEX `idx_parent_id`(`dept_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门-主管表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of dept_leader
-- ----------------------------
INSERT INTO `dept_leader` VALUES (1, '1', 0, '1', '2024-01-04 08:16:35', '2024-01-04 08:16:35', NULL);
INSERT INTO `dept_leader` VALUES (2, '2', 0, '1', '2024-01-04 08:16:35', '2024-01-04 08:16:35', NULL);
INSERT INTO `dept_leader` VALUES (5, '5', 0, '2', '2024-01-04 08:16:35', '2024-01-04 08:16:35', NULL);
INSERT INTO `dept_leader` VALUES (6, '6', 0, '3', '2024-01-04 08:16:35', '2024-01-04 08:16:35', NULL);
INSERT INTO `dept_leader` VALUES (8, '8', 0, '3', '2024-01-04 08:16:35', '2024-01-04 08:16:35', NULL);

-- ----------------------------
-- Table structure for dept
-- ----------------------------
DROP TABLE IF EXISTS `dept`;
CREATE TABLE `dept`  (
                         `id` bigint NOT NULL COMMENT '部门id',
                         `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '部门名',
                         `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '上级部门id',
                         `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                         `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                         `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         `status` int NOT NULL DEFAULT 1,
                         `sort` int NOT NULL DEFAULT 1,
                         `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '租户id',
                         PRIMARY KEY (`id`) USING BTREE,
                         INDEX `idx_id`(`id` ASC) USING BTREE,
                         INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of dept
-- ----------------------------
INSERT INTO `dept` VALUES (1, '第一个部门', 0, 0, '2023-05-05 15:22:42', '2023-05-05 15:22:43', 1, 1, NULL);
INSERT INTO `dept` VALUES (2, '刚刚1', 1, 0, '2023-05-05 15:30:10', '2023-05-05 15:50:30', 1, 1, NULL);
INSERT INTO `dept` VALUES (3, '对对对', 2, 1, '2023-05-05 15:32:17', '2023-05-05 15:45:50', 1, 1, NULL);
INSERT INTO `dept` VALUES (4, '后面', 1, 1, '2023-05-05 15:32:26', '2023-05-05 15:45:52', 1, 1, NULL);
INSERT INTO `dept` VALUES (5, '技术部1', 2, 0, '2023-05-05 22:26:07', '2023-08-13 20:52:02', 1, 2, NULL);
INSERT INTO `dept` VALUES (6, '后端组', 5, 0, '2023-05-05 23:07:20', '2023-05-05 23:07:20', 1, 1, NULL);
INSERT INTO `dept` VALUES (7, '阿斯蒂芬', 5, 1, '2023-06-10 23:13:14', '2023-06-10 23:16:00', 1, 2, NULL);
INSERT INTO `dept` VALUES (8, '发发发', 5, 0, '2023-07-07 00:01:54', '2023-07-07 00:01:54', 1, 3, NULL);

SET FOREIGN_KEY_CHECKS = 1;
