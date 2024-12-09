ALTER TABLE  `flyflow_menu_template`
    ADD COLUMN `title_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单名称' AFTER `is_tenant_col`;
update flyflow_menu_template set title_col=name_col;
update flyflow_menu_template set name_col=path_col;


ALTER TABLE  `flyflow_menu_template`
    MODIFY COLUMN `name_col` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '菜单唯一标识' AFTER `parent_id_col`;

INSERT INTO flyflow_role_menu(id,role_id_col,menu_id_col,del_flag,create_time,update_time,tenant_id)
SELECT md5(rand()),'ROOT',unique_id_col,0,now(),now(),'-1' from flyflow_menu_template where del_flag=0 and is_tenant_col=1
