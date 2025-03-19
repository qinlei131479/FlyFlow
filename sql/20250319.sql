CREATE TABLE `flyflow_work_date` (
                                     `id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'id',
                                     `del_flag` tinyint(1) NOT NULL COMMENT '逻辑删除字段',
                                     `create_time` datetime(3) NOT NULL COMMENT '创建时间',
                                     `update_time` datetime(3) DEFAULT NULL COMMENT '更新时间',
                                     `date_col` date DEFAULT NULL COMMENT '日期',
                                     `type_col` int DEFAULT '1' COMMENT '类型 1工作日 2休息日',
                                     `tenant_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
                                     PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='工作日配置';
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708105293824', 0, '2025-03-19 17:53:29.627', '2025-03-19 17:53:29.627', '2025-01-01', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708180791296', 0, '2025-03-19 17:53:29.644', '2025-03-19 17:53:29.644', '2025-01-26', 1, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708214345728', 1, '2025-03-19 17:53:29.652', '2025-03-19 17:53:29.652', '2025-01-27', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708243705856', 0, '2025-03-19 17:53:29.659', '2025-03-19 17:53:29.659', '2025-01-28', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708268871680', 0, '2025-03-19 17:53:29.665', '2025-03-19 17:53:29.665', '2025-01-29', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708289843200', 0, '2025-03-19 17:53:29.670', '2025-03-19 17:53:29.670', '2025-01-30', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708323397632', 0, '2025-03-19 17:53:29.678', '2025-03-19 17:53:29.678', '2025-01-31', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708344369152', 0, '2025-03-19 17:53:29.683', '2025-03-19 17:53:29.683', '2025-02-03', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708365340672', 0, '2025-03-19 17:53:29.688', '2025-03-19 17:53:29.688', '2025-02-04', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708386312192', 0, '2025-03-19 17:53:29.693', '2025-03-19 17:53:29.693', '2025-02-08', 1, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708419866624', 0, '2025-03-19 17:53:29.701', '2025-03-19 17:53:29.701', '2025-04-04', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708453421056', 0, '2025-03-19 17:53:29.709', '2025-03-19 17:53:29.709', '2025-04-27', 1, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708478586880', 0, '2025-03-19 17:53:29.715', '2025-03-19 17:53:29.715', '2025-05-01', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708507947008', 0, '2025-03-19 17:53:29.722', '2025-03-19 17:53:29.722', '2025-05-02', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708537307136', 0, '2025-03-19 17:53:29.730', '2025-03-19 17:53:29.730', '2025-05-05', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708579250176', 0, '2025-03-19 17:53:29.739', '2025-03-19 17:53:29.739', '2025-06-02', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708621193216', 0, '2025-03-19 17:53:29.749', '2025-03-19 17:53:29.749', '2025-09-28', 1, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708650553344', 0, '2025-03-19 17:53:29.756', '2025-03-19 17:53:29.756', '2025-10-01', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708679913472', 0, '2025-03-19 17:53:29.763', '2025-03-19 17:53:29.763', '2025-10-02', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708700884992', 0, '2025-03-19 17:53:29.768', '2025-03-19 17:53:29.768', '2025-10-03', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708721856512', 0, '2025-03-19 17:53:29.773', '2025-03-19 17:53:29.773', '2025-10-06', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708742828032', 0, '2025-03-19 17:53:29.779', '2025-03-19 17:53:29.779', '2025-10-07', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708767993856', 0, '2025-03-19 17:53:29.784', '2025-03-19 17:53:29.784', '2025-10-08', 2, '-1');
INSERT INTO `flyflow_work_date` (`id`, `del_flag`, `create_time`, `update_time`, `date_col`, `type_col`, `tenant_id`) VALUES ('259905708788965376', 0, '2025-03-19 17:53:29.789', '2025-03-19 17:53:29.789', '2025-10-11', 1, '-1');
