create  table flyflow_dept(
                              id  varchar(50)  not null,
                              name  varchar(50)  not null,
                              parent_id  varchar(50) default '0' not null,
                              del_flag  tinyint  not null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              status  int default 1 not null,
                              sort  int default 1 not null,
                              tenant_id  varchar(100)  not null,
                              primary key(id, create_time));

CREATE  INDEX idx_id ON flyflow_dept(id);

CREATE  INDEX idx_parent_id ON flyflow_dept(parent_id);

comment on table flyflow_dept is '部门表';

comment on column flyflow_dept.id is 'id';

comment on column flyflow_dept.name is '部门名';

comment on column flyflow_dept.parent_id is '上级部门id';

comment on column flyflow_dept.del_flag is '逻辑删除字段';

comment on column flyflow_dept.create_time is '创建时间';

comment on column flyflow_dept.update_time is '更新时间';

comment on column flyflow_dept.sort is '1启用0禁用';

comment on column flyflow_dept.tenant_id is '租户id';



create  table flyflow_dept_leader(
                                     id  varchar(50)  not null,
                                     dept_id  varchar(50) default '0' not null,
                                     del_flag  tinyint  not null,
                                     user_id  varchar(50)  not null,
                                     create_time  timestamp(3)  not null,
                                     update_time  timestamp(3)  null,
                                     tenant_id  varchar(100)  null,
                                     primary key(id));

CREATE  INDEX idx_dept_id ON flyflow_dept_leader(dept_id);

comment on table flyflow_dept_leader is '部门-主管表';

comment on column flyflow_dept_leader.id is 'id';

comment on column flyflow_dept_leader.dept_id is '部门id';

comment on column flyflow_dept_leader.del_flag is '逻辑删除字段';

comment on column flyflow_dept_leader.user_id is '主管user_id';

comment on column flyflow_dept_leader.create_time is '创建时间';

comment on column flyflow_dept_leader.update_time is '更新时间';

comment on column flyflow_dept_leader.tenant_id is '租户id';


create  table flyflow_dept_user(
                                   id  varchar(50)  not null,
                                   dept_id  varchar(50) default '0' not null,
                                   del_flag  tinyint  not null,
                                   user_id  varchar(50)  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   tenant_id  varchar(100)  null,
                                   primary key(id));

CREATE  INDEX idx_dept_id1 ON flyflow_dept_user(dept_id);

comment on table flyflow_dept_user is '部门-用户表';

comment on column flyflow_dept_user.id is 'id';

comment on column flyflow_dept_user.dept_id is '部门id';

comment on column flyflow_dept_user.del_flag is '逻辑删除字段';

comment on column flyflow_dept_user.user_id is 'user_id';

comment on column flyflow_dept_user.create_time is '创建时间';

comment on column flyflow_dept_user.update_time is '更新时间';

comment on column flyflow_dept_user.tenant_id is '租户id';

create  table flyflow_dict(
                              id  varchar(50)  not null,
                              del_flag  tinyint  not null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              name  varchar(50)  null,
                              remark  varchar(500)  null,
                              status  int default 1 null,
                              tenant_id  varchar(100)  null,
                              type_code  varchar(50)  null,
                              "value"  varchar(50)  null,
                              sort  int default 1 null,
                              parent_value  varchar(50)  null,
                              primary key(id));

comment on table flyflow_dict is '字典数据';

comment on column flyflow_dict.id is 'id';

comment on column flyflow_dict.del_flag is '逻辑删除字段';

comment on column flyflow_dict.create_time is '创建时间';

comment on column flyflow_dict.update_time is '更新时间';

comment on column flyflow_dict.name is '名字';

comment on column flyflow_dict.remark is '备注';

comment on column flyflow_dict.status is '状态';

comment on column flyflow_dict.tenant_id is '租户id';

comment on column flyflow_dict.type_code is '字典类型编码';

comment on column flyflow_dict."value" is '字典值';

comment on column flyflow_dict.sort is '排序';

comment on column flyflow_dict.parent_value is '上级字典';

create  table flyflow_dict_type(
                                   id  varchar(50)  not null,
                                   del_flag  tinyint  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   name  varchar(50)  null,
                                   remark  varchar(500)  null,
                                   code  varchar(50)  null,
                                   status  int default 1 null,
                                   tenant_id  varchar(100)  null,
                                   data_type  varchar(50) default 'list' not null,
                                   primary key(id));

comment on table flyflow_dict_type is '字典类型';

comment on column flyflow_dict_type.id is 'id';

comment on column flyflow_dict_type.del_flag is '逻辑删除字段';

comment on column flyflow_dict_type.create_time is '创建时间';

comment on column flyflow_dict_type.update_time is '更新时间';

comment on column flyflow_dict_type.name is '名字';

comment on column flyflow_dict_type.remark is '备注';

comment on column flyflow_dict_type.status is '1启用0禁用';

comment on column flyflow_dict_type.tenant_id is '租户id';

comment on column flyflow_dict_type.data_type is '数据类型 普通列表list  树形tree';


create  table flyflow_label(
                               id  varchar(50)  not null,
                               del_flag  tinyint  not null,
                               create_time  timestamp(3)  not null,
                               update_time  timestamp(3)  null,
                               name  varchar(50)  null,
                               "key"  varchar(50)  null,
                               tenant_id  varchar(100)  null,
                               label_group_key  varchar(50)  null,
                               primary key(id));

comment on table flyflow_label is '标签';

comment on column flyflow_label.id is 'id';

comment on column flyflow_label.del_flag is '逻辑删除字段';

comment on column flyflow_label.create_time is '创建时间';

comment on column flyflow_label.update_time is '更新时间';

comment on column flyflow_label.name is '名字';

comment on column flyflow_label.tenant_id is '租户id';

comment on column flyflow_label.label_group_key is '标签组key';


create  table flyflow_label_group(
                                     id  varchar(50)  not null,
                                     del_flag  tinyint  not null,
                                     create_time  timestamp(3)  not null,
                                     update_time  timestamp(3)  null,
                                     name  varchar(50)  null,
                                     "key"  varchar(50)  null,
                                     status  int default 1 null,
                                     tenant_id  varchar(100)  null,
                                     primary key(id));

comment on table flyflow_label_group is '标签组';

comment on column flyflow_label_group.id is 'id';

comment on column flyflow_label_group.del_flag is '逻辑删除字段';

comment on column flyflow_label_group.create_time is '创建时间';

comment on column flyflow_label_group.update_time is '更新时间';

comment on column flyflow_label_group.name is '名字';

comment on column flyflow_label_group.status is '1启用0禁用';

comment on column flyflow_label_group.tenant_id is '租户id';


create  table flyflow_menu(
                              id  varchar(50)  not null,
                              parent_id  varchar(50)  not null,
                              name  varchar(64)  not null,
                              "type"  tinyint  not null,
                              "path"  varchar(128)  null,
                              component  varchar(128)  null,
                              perm  varchar(128)  null,
                              unique_id  varchar(50)  null,
                              "visible"  tinyint default 1 not null,
                              sort  int default 0 null,
                              icon  varchar(64)  null,
                              redirect  varchar(128)  null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              del_flag  tinyint  not null,
                              tenant_id  varchar(100)  null,
                              primary key(id));

comment on table flyflow_menu is '菜单管理';

comment on column flyflow_menu.id is 'id';

comment on column flyflow_menu.parent_id is '父菜单ID';

comment on column flyflow_menu.name is '菜单名称';

comment on column flyflow_menu."type" is '菜单类型(1:菜单；2:目录；3:外链；4:按钮)';

comment on column flyflow_menu."path" is '路由路径(浏览器地址栏路径)';

comment on column flyflow_menu.component is '组件路径(vue页面完整路径，省略.vue后缀)';

comment on column flyflow_menu.perm is '权限标识';

comment on column flyflow_menu.unique_id is '唯一id';

comment on column flyflow_menu.sort is '排序';

comment on column flyflow_menu.icon is '菜单图标';

comment on column flyflow_menu.redirect is '跳转路径';

comment on column flyflow_menu.create_time is '创建时间';

comment on column flyflow_menu.update_time is '更新时间';

comment on column flyflow_menu.del_flag is '逻辑删除字段';

comment on column flyflow_menu.tenant_id is '租户id';


create  table flyflow_menu_template(
                                       id  varchar(50)  not null,
                                       parent_id  varchar(50)  not null,
                                       name  varchar(64)  not null,
                                       "type"  tinyint  not null,
                                       "path"  varchar(128)  null,
                                       component  varchar(128)  null,
                                       perm  varchar(128)  null,
                                       unique_id  varchar(50)  null,
                                       "visible"  tinyint default 1 not null,
                                       sort  int default 0 null,
                                       icon  varchar(64)  null,
                                       redirect  varchar(128)  null,
                                       create_time  timestamp(3)  not null,
                                       update_time  timestamp(3)  null,
                                       del_flag  tinyint  not null,
                                       tenant_id  varchar(100)  null,
                                       is_tenant  tinyint default 1 not null,
                                       primary key(id));

comment on table flyflow_menu_template is '菜单管理--模板';

comment on column flyflow_menu_template.id is 'id';

comment on column flyflow_menu_template.parent_id is '父菜单ID';

comment on column flyflow_menu_template.name is '菜单名称';

comment on column flyflow_menu_template."type" is '菜单类型(1:菜单；2:目录；3:外链；4:按钮)';

comment on column flyflow_menu_template."path" is '路由路径(浏览器地址栏路径)';

comment on column flyflow_menu_template.component is '组件路径(vue页面完整路径，省略.vue后缀)';

comment on column flyflow_menu_template.perm is '权限标识';

comment on column flyflow_menu_template.unique_id is '唯一id';

comment on column flyflow_menu_template.sort is '排序';

comment on column flyflow_menu_template.icon is '菜单图标';

comment on column flyflow_menu_template.redirect is '跳转路径';

comment on column flyflow_menu_template.create_time is '创建时间';

comment on column flyflow_menu_template.update_time is '更新时间';

comment on column flyflow_menu_template.del_flag is '逻辑删除字段';

comment on column flyflow_menu_template.tenant_id is '租户id';

comment on column flyflow_menu_template.is_tenant is '是否运行分发给租户';


create  table flyflow_message(
                                 id  varchar(50)  not null,
                                 del_flag  tinyint  not null,
                                 create_time  timestamp(3)  not null,
                                 update_time  timestamp(3)  null,
                                 "type"  varchar(50)  not null,
                                 readed  tinyint  not null,
                                 user_id  varchar(50)  not null,
                                 biz_unique_id  varchar(150)  null,
                                 param  text  null,
                                 content  varchar(1000)  null,
                                 title  varchar(50)  null,
                                 flow_id  varchar(150)  not null,
                                 process_instance_id  varchar(150)  not null,
                                 tenant_id  varchar(100)  null,
                                 primary key(id));

comment on table flyflow_message is '通知消息';

comment on column flyflow_message.id is 'id';

comment on column flyflow_message.del_flag is '逻辑删除字段';

comment on column flyflow_message.create_time is '创建时间';

comment on column flyflow_message.update_time is '更新时间';

comment on column flyflow_message."type" is '类型';

comment on column flyflow_message.readed is '是否已读';

comment on column flyflow_message.user_id is '用户id';

comment on column flyflow_message.biz_unique_id is '业务唯一id';

comment on column flyflow_message.param is '消息参数';

comment on column flyflow_message.content is '消息内容';

comment on column flyflow_message.title is '消息头';

comment on column flyflow_message.flow_id is '流程id';

comment on column flyflow_message.process_instance_id is '流程实例id';

comment on column flyflow_message.tenant_id is '租户id';


create  table flyflow_param_data(
                                    id  varchar(50)  not null,
                                    del_flag  tinyint  not null,
                                    create_time  timestamp(3)  not null,
                                    update_time  timestamp(3)  null,
                                    param_group_key  varchar(500)  not null,
                                    "data"  text  not null,
                                    param_key  varchar(200)  not null,
                                    tenant_id  varchar(100)  null,
                                    primary key(id));

CREATE  INDEX idx_uniqueid_key ON flyflow_param_data(param_group_key, param_key);

CREATE  INDEX idx_param_group_key ON flyflow_param_data(param_group_key);

CREATE  INDEX idx_param_key ON flyflow_param_data(param_key);

CREATE  INDEX idx_tenant_id ON flyflow_param_data(tenant_id);

comment on table flyflow_param_data is '流程节点数据';

comment on column flyflow_param_data.id is 'id';

comment on column flyflow_param_data.del_flag is '逻辑删除字段';

comment on column flyflow_param_data.create_time is '创建时间';

comment on column flyflow_param_data.update_time is '更新时间';

comment on column flyflow_param_data.param_group_key is '参数组key';

comment on column flyflow_param_data."data" is '数据';

comment on column flyflow_param_data.param_key is '参数key';

comment on column flyflow_param_data.tenant_id is '租户id';


create  table flyflow_people_relation_biz(
                                             id  varchar(50)  not null,
                                             del_flag  tinyint  not null,
                                             create_time  timestamp(3)  not null,
                                             update_time  timestamp(3)  null,
                                             name  varchar(50)  null,
                                             remark  varchar(500)  null,
                                             code  varchar(50)  null,
                                             status  int default 1 null,
                                             tenant_id  varchar(100)  null,
                                             primary key(id));

comment on table flyflow_people_relation_biz is '业务人员关联业务表';

comment on column flyflow_people_relation_biz.id is 'id';

comment on column flyflow_people_relation_biz.del_flag is '逻辑删除字段';

comment on column flyflow_people_relation_biz.create_time is '创建时间';

comment on column flyflow_people_relation_biz.update_time is '更新时间';

comment on column flyflow_people_relation_biz.name is '名字';

comment on column flyflow_people_relation_biz.remark is '备注';

comment on column flyflow_people_relation_biz.status is '1启用0禁用';

comment on column flyflow_people_relation_biz.tenant_id is '租户id';


create  table flyflow_people_relation_detail(
                                                id  varchar(50)  not null,
                                                del_flag  tinyint  not null,
                                                create_time  timestamp(3)  not null,
                                                update_time  timestamp(3)  null,
                                                type_id  varchar(50)  not null,
                                                contain_children_dept  tinyint default 0 not null,
                                                "type"  varchar(50)  not null,
                                                biz_type  varchar(50)  not null,
                                                main_code  varchar(50)  null,
                                                tenant_id  varchar(100)  null,
                                                biz_code  varchar(50)  not null,
                                                primary key(id));

CREATE  INDEX idx_flow_id ON flyflow_people_relation_detail(biz_code);

CREATE  INDEX idx_process_id ON flyflow_people_relation_detail(biz_type);

comment on table flyflow_people_relation_detail is '业务人员关联具体明细';

comment on column flyflow_people_relation_detail.id is 'id';

comment on column flyflow_people_relation_detail.del_flag is '逻辑删除字段';

comment on column flyflow_people_relation_detail.create_time is '创建时间';

comment on column flyflow_people_relation_detail.update_time is '更新时间';

comment on column flyflow_people_relation_detail.type_id is '用户id或者部门id';

comment on column flyflow_people_relation_detail.contain_children_dept is '是否包含下级部门';

comment on column flyflow_people_relation_detail."type" is ' 类型 user dept';

comment on column flyflow_people_relation_detail.biz_type is '业务类型 参与人 join 经办人 handle';

comment on column flyflow_people_relation_detail.main_code is '业务关联编码';

comment on column flyflow_people_relation_detail.tenant_id is '租户id';

comment on column flyflow_people_relation_detail.biz_code is '业务编码';


create  table flyflow_people_relation_main(
                                              id  varchar(50)  not null,
                                              del_flag  tinyint  not null,
                                              create_time  timestamp(3)  not null,
                                              update_time  timestamp(3)  null,
                                              handle_title  varchar(50)  not null,
                                              code  varchar(50)  not null,
                                              biz_code  varchar(50) default '1' not null,
                                              tenant_id  varchar(100)  null,
                                              join_title  varchar(50)  not null,
                                              primary key(id));

comment on table flyflow_people_relation_main is '业务人员关联--人员主表';

comment on column flyflow_people_relation_main.id is 'id';

comment on column flyflow_people_relation_main.del_flag is '逻辑删除字段';

comment on column flyflow_people_relation_main.create_time is '创建时间';

comment on column flyflow_people_relation_main.update_time is '更新时间';

comment on column flyflow_people_relation_main.handle_title is '经办标题';

comment on column flyflow_people_relation_main.biz_code is '业务编码';

comment on column flyflow_people_relation_main.tenant_id is '租户id';

comment on column flyflow_people_relation_main.join_title is '参与标题';


create  table flyflow_post(
                              id  varchar(50)  not null,
                              del_flag  tinyint  not null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              name  varchar(50)  null,
                              "key"  varchar(50)  null,
                              status  int default 1 null,
                              tenant_id  varchar(100)  null,
                              primary key(id));

comment on table flyflow_post is '岗位';

comment on column flyflow_post.id is 'id';

comment on column flyflow_post.del_flag is '逻辑删除字段';

comment on column flyflow_post.create_time is '创建时间';

comment on column flyflow_post.update_time is '更新时间';

comment on column flyflow_post.name is '名字';

comment on column flyflow_post.status is '1启用0禁用';

comment on column flyflow_post.tenant_id is '租户id';


create  table flyflow_process(
                                 id  varchar(50)  not null,
                                 del_flag  tinyint  not null,
                                 create_time  timestamp(3)  not null,
                                 update_time  timestamp(3)  null,
                                 flow_id  varchar(150)  not null,
                                 name  varchar(50)  not null,
                                 logo  varchar(200)  not null,
                                 settings  text  null,
                                 group_id  varchar(50)  not null,
                                 form_items  text  not null,
                                 process  text  not null,
                                 remark  varchar(125)  null,
                                 sort  int  not null,
                                 is_hidden  tinyint  not null,
                                 is_stop  tinyint  not null,
                                 admin_id  varchar(100)  null,
                                 unique_id  varchar(150)  null,
                                 "admin"  varchar(255)  null,
                                 range_show  varchar(255)  null,
                                 version  int  null,
                                 tenant_id  varchar(100)  null,
                                 form_items_pc  text  not null,
                                 primary key(id));

CREATE  INDEX idx_form_id ON flyflow_process(flow_id);

CREATE  INDEX idx_tenant_id1 ON flyflow_process(tenant_id);

CREATE  INDEX idx_unique_id ON flyflow_process(unique_id);

CREATE  INDEX idx_update_time ON flyflow_process(update_time);

comment on column flyflow_process.id is 'id';

comment on column flyflow_process.del_flag is '逻辑删除字段';

comment on column flyflow_process.create_time is '创建时间';

comment on column flyflow_process.update_time is '更新时间';

comment on column flyflow_process.flow_id is '表单ID';

comment on column flyflow_process.name is '表单名称';

comment on column flyflow_process.logo is '图标配置';

comment on column flyflow_process.settings is '设置项';

comment on column flyflow_process.group_id is '分组ID';

comment on column flyflow_process.form_items is '表单设置内容';

comment on column flyflow_process.process is '流程设置内容';

comment on column flyflow_process.remark is '备注';

comment on column flyflow_process.is_hidden is '0 正常 1=隐藏';

comment on column flyflow_process.is_stop is '0 正常 1=停用 ';

comment on column flyflow_process.admin_id is '流程管理员';

comment on column flyflow_process.unique_id is '唯一性id';

comment on column flyflow_process."admin" is '管理员';

comment on column flyflow_process.range_show is '范围描述显示';

comment on column flyflow_process.version is '版本';

comment on column flyflow_process.tenant_id is '租户id';

comment on column flyflow_process.form_items_pc is '表单设置内容pc';

create  table flyflow_process_form(
                                      id  varchar(50)  not null,
                                      del_flag  tinyint  not null,
                                      create_time  timestamp(3)  not null,
                                      update_time  timestamp(3)  null,
                                      unique_id  varchar(150)  not null,
                                      form_name  varchar(200)  not null,
                                      form_id  varchar(150)  not null,
                                      form_type  varchar(20)  null,
                                      props  text  not null,
                                      tenant_id  varchar(100)  null,
                                      flow_id  varchar(150)  not null,
                                      primary key(id));

CREATE  INDEX idx_flow_id2 ON flyflow_process_form(flow_id);

CREATE  INDEX idx_tenant_id2 ON flyflow_process_form(tenant_id);

CREATE  INDEX idx_unique_id2 ON flyflow_process_form(unique_id);

comment on table flyflow_process_form is '流程表单';

comment on column flyflow_process_form.id is 'id';

comment on column flyflow_process_form.del_flag is '逻辑删除字段';

comment on column flyflow_process_form.create_time is '创建时间';

comment on column flyflow_process_form.update_time is '更新时间';

comment on column flyflow_process_form.unique_id is '流程唯一id';

comment on column flyflow_process_form.form_name is '表单名称';

comment on column flyflow_process_form.form_id is '表单id';

comment on column flyflow_process_form.form_type is '表单类型';

comment on column flyflow_process_form.props is '表单属性';

comment on column flyflow_process_form.tenant_id is '租户id';

comment on column flyflow_process_form.flow_id is '流程id';

create  table flyflow_process_group(
                                       id  varchar(50)  not null,
                                       del_flag  tinyint  not null,
                                       create_time  timestamp(3)  not null,
                                       update_time  timestamp(3)  null,
                                       group_name  varchar(50)  not null,
                                       sort  int default 0 not null,
                                       tenant_id  varchar(100)  null,
                                       primary key(id));

comment on column flyflow_process_group.id is 'id';

comment on column flyflow_process_group.del_flag is '逻辑删除字段';

comment on column flyflow_process_group.create_time is '创建时间';

comment on column flyflow_process_group.update_time is '更新时间';

comment on column flyflow_process_group.group_name is '分组名';

comment on column flyflow_process_group.sort is '排序';

comment on column flyflow_process_group.tenant_id is '租户id';


create  table flyflow_process_instance_assign_user_record(
                                                             id  varchar(50)  not null,
                                                             del_flag  tinyint  not null,
                                                             create_time  timestamp(3)  not null,
                                                             update_time  timestamp(3)  null,
                                                             flow_id  varchar(150)  not null,
                                                             process_instance_id  varchar(150)  not null,
                                                             "data"  text  null,
                                                             node_id  varchar(150)  not null,
                                                             user_id  varchar(50)  not null,
                                                             status  int  not null,
                                                             start_time  timestamp(0)  not null,
                                                             end_time  timestamp(0)  null,
                                                             execution_id  varchar(150)  null,
                                                             task_id  varchar(150)  null,
                                                             approve_desc  varchar(1000)  null,
                                                             node_name  varchar(255)  null,
                                                             task_type  varchar(255)  null,
                                                             local_data  text  null,
                                                             flow_unique_id  varchar(150)  null,
                                                             tenant_id  varchar(100)  null,
                                                             "auto"  tinyint default 0 null,
                                                             parent_execution_id  varchar(150)  null,
                                                             primary key(id));

CREATE  INDEX idx_flow_id3 ON flyflow_process_instance_assign_user_record(flow_id);

CREATE  INDEX idx_node_id3 ON flyflow_process_instance_assign_user_record(node_id);

CREATE  INDEX idx_process_instance_id3 ON flyflow_process_instance_assign_user_record(process_instance_id);

CREATE  INDEX idx_task_id3 ON flyflow_process_instance_assign_user_record(task_id);

CREATE  INDEX idx_tenant_id3 ON flyflow_process_instance_assign_user_record(tenant_id);

CREATE  INDEX idx_user_id3 ON flyflow_process_instance_assign_user_record(user_id);

comment on table flyflow_process_instance_assign_user_record is '流程节点记录-执行人';

comment on column flyflow_process_instance_assign_user_record.id is 'id';

comment on column flyflow_process_instance_assign_user_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_assign_user_record.create_time is '创建时间';

comment on column flyflow_process_instance_assign_user_record.update_time is '更新时间';

comment on column flyflow_process_instance_assign_user_record.flow_id is '流程id';

comment on column flyflow_process_instance_assign_user_record.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_assign_user_record."data" is '表单数据';

comment on column flyflow_process_instance_assign_user_record.user_id is ' 用户id';

comment on column flyflow_process_instance_assign_user_record.status is '节点状态';

comment on column flyflow_process_instance_assign_user_record.start_time is '开始时间';

comment on column flyflow_process_instance_assign_user_record.end_time is '结束时间';

comment on column flyflow_process_instance_assign_user_record.execution_id is '执行id';

comment on column flyflow_process_instance_assign_user_record.task_id is ' 任务id';

comment on column flyflow_process_instance_assign_user_record.approve_desc is '审批意见';

comment on column flyflow_process_instance_assign_user_record.node_name is ' 节点名称';

comment on column flyflow_process_instance_assign_user_record.task_type is '任务类型';

comment on column flyflow_process_instance_assign_user_record.local_data is '表单本地数据';

comment on column flyflow_process_instance_assign_user_record.flow_unique_id is '流转唯一标识';

comment on column flyflow_process_instance_assign_user_record.tenant_id is '租户id';

comment on column flyflow_process_instance_assign_user_record."auto" is '是否是自动完成';

comment on column flyflow_process_instance_assign_user_record.parent_execution_id is '节点执行id';


create  table flyflow_process_instance_copy(
                                               id  varchar(50)  not null,
                                               del_flag  tinyint  not null,
                                               create_time  timestamp(3)  not null,
                                               update_time  timestamp(3)  null,
                                               start_time  timestamp(0)  not null,
                                               node_time  timestamp(0)  not null,
                                               start_user_id  varchar(50)  not null,
                                               flow_id  varchar(150)  not null,
                                               process_instance_id  varchar(150)  not null,
                                               node_id  varchar(150)  not null,
                                               group_id  varchar(50)  not null,
                                               group_name  varchar(255)  not null,
                                               process_name  varchar(255)  not null,
                                               node_name  varchar(255)  not null,
                                               form_data  text  not null,
                                               user_id  varchar(50)  not null,
                                               tenant_id  varchar(100)  null,
                                               execution_id  varchar(150)  null,
                                               primary key(id));

CREATE  INDEX idx_flow_id4 ON flyflow_process_instance_copy(flow_id);

CREATE  INDEX idx_process_instance_id4 ON flyflow_process_instance_copy(process_instance_id);

CREATE  INDEX idx_tenant_id4 ON flyflow_process_instance_copy(tenant_id);

CREATE  INDEX idx_user_id4 ON flyflow_process_instance_copy(user_id);

comment on table flyflow_process_instance_copy is '流程抄送数据';

comment on column flyflow_process_instance_copy.id is 'id';

comment on column flyflow_process_instance_copy.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_copy.create_time is '创建时间';

comment on column flyflow_process_instance_copy.update_time is '更新时间';

comment on column flyflow_process_instance_copy.start_time is ' 流程发起时间';

comment on column flyflow_process_instance_copy.node_time is '当前节点时间';

comment on column flyflow_process_instance_copy.start_user_id is '发起人';

comment on column flyflow_process_instance_copy.flow_id is '流程id';

comment on column flyflow_process_instance_copy.process_instance_id is '实例id';

comment on column flyflow_process_instance_copy.node_id is '节点id';

comment on column flyflow_process_instance_copy.group_id is '分组id';

comment on column flyflow_process_instance_copy.group_name is '分组名称';

comment on column flyflow_process_instance_copy.process_name is '流程名称';

comment on column flyflow_process_instance_copy.node_name is '节点 名称';

comment on column flyflow_process_instance_copy.form_data is '表单数据';

comment on column flyflow_process_instance_copy.user_id is '抄送人id';

comment on column flyflow_process_instance_copy.tenant_id is '租户id';

comment on column flyflow_process_instance_copy.execution_id is '执行id';


create  table flyflow_process_instance_execution(
                                                    id  varchar(50)  not null,
                                                    del_flag  tinyint  not null,
                                                    create_time  timestamp(3)  not null,
                                                    update_time  timestamp(3)  null,
                                                    tenant_id  varchar(100)  null,
                                                    process_instance_id  varchar(150)  not null,
                                                    node_id  varchar(150)  not null,
                                                    execution_id  varchar(150)  not null,
                                                    parent_execution_id  varchar(150)  null,
                                                    flow_id  varchar(150)  not null,
                                                    primary key(id));

CREATE  INDEX idx_flow_id5 ON flyflow_process_instance_execution(flow_id);

CREATE  INDEX idx_node_id5 ON flyflow_process_instance_execution(node_id);

CREATE  INDEX idx_process_instance_id5 ON flyflow_process_instance_execution(process_instance_id);

CREATE  INDEX idx_tenant_id5 ON flyflow_process_instance_execution(tenant_id);

comment on table flyflow_process_instance_execution is '流程执行id数据';

comment on column flyflow_process_instance_execution.id is 'id';

comment on column flyflow_process_instance_execution.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_execution.create_time is '创建时间';

comment on column flyflow_process_instance_execution.update_time is '更新时间';

comment on column flyflow_process_instance_execution.tenant_id is '租户id';

comment on column flyflow_process_instance_execution.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_execution.node_id is '节点id';

comment on column flyflow_process_instance_execution.execution_id is '执行id';

comment on column flyflow_process_instance_execution.parent_execution_id is '上级执行id';

comment on column flyflow_process_instance_execution.flow_id is '流程id';



create  table flyflow_process_instance_form_value_change_record(
                                                                   id  varchar(50)  not null,
                                                                   del_flag  tinyint  not null,
                                                                   create_time  timestamp(3)  not null,
                                                                   update_time  timestamp(3)  null,
                                                                   form_name  varchar(255)  null,
                                                                   form_id  varchar(150)  not null,
                                                                   form_type  varchar(20)  null,
                                                                   tenant_id  varchar(150)  null,
                                                                   flow_id  varchar(150)  not null,
                                                                   process_instance_id  varchar(150)  not null,
                                                                   user_id  varchar(50)  not null,
                                                                   old_value  text  null,
                                                                   new_value  text  null,
                                                                   primary key(id));

CREATE  INDEX idx_flow_id6 ON flyflow_process_instance_form_value_change_record(flow_id);

CREATE  INDEX idx_process_instance_id6 ON flyflow_process_instance_form_value_change_record(process_instance_id);

CREATE  INDEX idx_tenant_id6 ON flyflow_process_instance_form_value_change_record(tenant_id);

CREATE  INDEX idx_user_id6 ON flyflow_process_instance_form_value_change_record(user_id);

comment on table flyflow_process_instance_form_value_change_record is '流程表单变化记录';

comment on column flyflow_process_instance_form_value_change_record.id is 'id';

comment on column flyflow_process_instance_form_value_change_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_form_value_change_record.create_time is '创建时间';

comment on column flyflow_process_instance_form_value_change_record.update_time is '更新时间';

comment on column flyflow_process_instance_form_value_change_record.form_name is '表单名';

comment on column flyflow_process_instance_form_value_change_record.form_id is '表单id';

comment on column flyflow_process_instance_form_value_change_record.form_type is '表单类型';

comment on column flyflow_process_instance_form_value_change_record.tenant_id is '租户id';

comment on column flyflow_process_instance_form_value_change_record.flow_id is '流程id';

comment on column flyflow_process_instance_form_value_change_record.process_instance_id is '实例id';

comment on column flyflow_process_instance_form_value_change_record.user_id is '抄送人id';

comment on column flyflow_process_instance_form_value_change_record.old_value is '旧值';

comment on column flyflow_process_instance_form_value_change_record.new_value is '新值';
create  table flyflow_process_instance_node_record(
                                                      id  varchar(50)  not null,
                                                      del_flag  tinyint  not null,
                                                      create_time  timestamp(3)  not null,
                                                      update_time  timestamp(3)  null,
                                                      flow_id  varchar(150)  not null,
                                                      process_instance_id  varchar(150)  not null,
                                                      "data"  text  null,
                                                      node_id  varchar(150)  not null,
                                                      node_type  varchar(50)  null,
                                                      node_name  varchar(150)  not null,
                                                      status  int  not null,
                                                      auto_jump_to_node_id  varchar(150)  null,
                                                      start_time  timestamp(0)  not null,
                                                      end_time  timestamp(0)  null,
                                                      execution_id  varchar(255)  null,
                                                      parent_node_id  varchar(255)  null,
                                                      flow_unique_id  varchar(255)  null,
                                                      tenant_id  varchar(100)  null,
                                                      primary key(id));

CREATE  INDEX idx_flow_id7 ON flyflow_process_instance_node_record(flow_id);

CREATE  INDEX idx_flow_unique_id7 ON flyflow_process_instance_node_record(flow_unique_id);

CREATE  INDEX idx_node_id7 ON flyflow_process_instance_node_record(node_id);

CREATE  INDEX idx_process_instance_id7 ON flyflow_process_instance_node_record(process_instance_id);

CREATE  INDEX idx_tenant_id7 ON flyflow_process_instance_node_record(tenant_id);

comment on table flyflow_process_instance_node_record is '流程节点记录';

comment on column flyflow_process_instance_node_record.id is 'id';

comment on column flyflow_process_instance_node_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_node_record.create_time is '创建时间';

comment on column flyflow_process_instance_node_record.update_time is '更新时间';

comment on column flyflow_process_instance_node_record.flow_id is '流程id';

comment on column flyflow_process_instance_node_record.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_node_record."data" is '表单数据';

comment on column flyflow_process_instance_node_record.node_type is '节点类型';

comment on column flyflow_process_instance_node_record.node_name is '节点名字';

comment on column flyflow_process_instance_node_record.status is '节点状态0未开始1进行中2已结束3已撤销';

comment on column flyflow_process_instance_node_record.auto_jump_to_node_id is '要自动跳到的节点--现在只针对驳回后的审批通过';

comment on column flyflow_process_instance_node_record.start_time is '开始时间';

comment on column flyflow_process_instance_node_record.end_time is '结束时间';

comment on column flyflow_process_instance_node_record.execution_id is '执行id';

comment on column flyflow_process_instance_node_record.parent_node_id is '上一层级id';

comment on column flyflow_process_instance_node_record.flow_unique_id is '流转唯一标识';

comment on column flyflow_process_instance_node_record.tenant_id is '租户id';


create  table flyflow_process_instance_oper_record(
                                                      id  varchar(50)  not null,
                                                      user_id  varchar(50)  not null,
                                                      del_flag  tinyint  not null,
                                                      create_time  timestamp(3)  not null,
                                                      update_time  timestamp(3)  null,
                                                      flow_id  varchar(150)  null,
                                                      node_id  varchar(150)  null,
                                                      node_name  varchar(255)  null,
                                                      process_instance_id  varchar(150)  null,
                                                      "comment"  varchar(500)  null,
                                                      oper_type  varchar(20)  null,
                                                      oper_desc  varchar(500)  null,
                                                      image_list  varchar(2000)  null,
                                                      file_list  varchar(2000)  null,
                                                      tenant_id  varchar(100)  null,
                                                      primary key(id));

CREATE  INDEX idx_dep_id8 ON flyflow_process_instance_oper_record(user_id);

CREATE  INDEX idx_flow_id8 ON flyflow_process_instance_oper_record(flow_id);

CREATE  INDEX idx_node_id8 ON flyflow_process_instance_oper_record(node_id);

CREATE  INDEX idx_process_instance_id8 ON flyflow_process_instance_oper_record(process_instance_id);

CREATE  INDEX idx_tenant_id8 ON flyflow_process_instance_oper_record(tenant_id);

comment on table flyflow_process_instance_oper_record is '流程人员操作记录';

comment on column flyflow_process_instance_oper_record.id is 'id';

comment on column flyflow_process_instance_oper_record.user_id is '用户id';

comment on column flyflow_process_instance_oper_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_oper_record.create_time is '创建时间';

comment on column flyflow_process_instance_oper_record.update_time is '更新时间';

comment on column flyflow_process_instance_oper_record.flow_id is '流程id';

comment on column flyflow_process_instance_oper_record.node_id is '节点id';

comment on column flyflow_process_instance_oper_record.node_name is '节点名称';

comment on column flyflow_process_instance_oper_record.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_oper_record."comment" is '评论';

comment on column flyflow_process_instance_oper_record.oper_type is '操作类型';

comment on column flyflow_process_instance_oper_record.oper_desc is '操作描述';

comment on column flyflow_process_instance_oper_record.image_list is '图片列表';

comment on column flyflow_process_instance_oper_record.file_list is '文件列表';

comment on column flyflow_process_instance_oper_record.tenant_id is '租户id';


create  table flyflow_process_instance_record(
                                                 id  varchar(50)  not null,
                                                 name  varchar(50)  not null,
                                                 logo  varchar(200)  not null,
                                                 user_id  varchar(50)  not null,
                                                 main_dept_id  varchar(50)  null,
                                                 del_flag  tinyint  not null,
                                                 create_time  timestamp(3)  not null,
                                                 update_time  timestamp(3)  null,
                                                 flow_id  varchar(150)  null,
                                                 process_instance_id  varchar(150)  null,
                                                 process_instance_biz_code  varchar(150)  null,
                                                 process_instance_biz_key  varchar(150)  null,
                                                 "suspend"  tinyint default 0 null,
                                                 form_data  text  null,
                                                 group_id  varchar(50)  null,
                                                 group_name  varchar(100)  null,
                                                 status  int default 1 null,
                                                 end_time  timestamp(0)  null,
                                                 parent_process_instance_id  varchar(150)  null,
                                                 process  text  null,
                                                 "result"  int  null,
                                                 tenant_id  varchar(100)  null,
                                                 parent_process_node_execution_id  varchar(150)  null,
                                                 primary key(id));

CREATE  INDEX idx_dep_id9 ON flyflow_process_instance_record(user_id);

CREATE  INDEX idx_flow_id9 ON flyflow_process_instance_record(flow_id);

CREATE  INDEX idx_process_instance_id9 ON flyflow_process_instance_record(process_instance_id);

CREATE  INDEX idx_tenant_id9 ON flyflow_process_instance_record(tenant_id);

comment on table flyflow_process_instance_record is '流程记录';

comment on column flyflow_process_instance_record.id is 'id';

comment on column flyflow_process_instance_record.name is '流程名字';

comment on column flyflow_process_instance_record.logo is '头像';

comment on column flyflow_process_instance_record.user_id is '发起人的用户id';

comment on column flyflow_process_instance_record.main_dept_id is '发起人主部门id';

comment on column flyflow_process_instance_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_record.create_time is '创建时间';

comment on column flyflow_process_instance_record.update_time is '更新时间';

comment on column flyflow_process_instance_record.flow_id is '流程id';

comment on column flyflow_process_instance_record.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_record.process_instance_biz_code is '流程实例业务编码';

comment on column flyflow_process_instance_record.process_instance_biz_key is '流程实例业务key';

comment on column flyflow_process_instance_record."suspend" is '是否挂起了';

comment on column flyflow_process_instance_record.form_data is '表单数据';

comment on column flyflow_process_instance_record.group_id is '组id';

comment on column flyflow_process_instance_record.group_name is '组名称';

comment on column flyflow_process_instance_record.status is '状态1进行中2已结束3已撤销';

comment on column flyflow_process_instance_record.end_time is '结束时间';

comment on column flyflow_process_instance_record.parent_process_instance_id is '上级流程实例id';

comment on column flyflow_process_instance_record.process is '流程实例流程图';

comment on column flyflow_process_instance_record."result" is '结果1同意2拒绝3撤销';

comment on column flyflow_process_instance_record.tenant_id is '租户id';

comment on column flyflow_process_instance_record.parent_process_node_execution_id is '主流程的节点执行id';



create  table flyflow_process_instance_sequence_record(
                                                          id  varchar(50)  not null,
                                                          del_flag  tinyint  not null,
                                                          create_time  timestamp(3)  not null,
                                                          update_time  timestamp(3)  null,
                                                          flow_id  varchar(150)  not null,
                                                          process_instance_id  varchar(150)  not null,
                                                          node_id  varchar(150)  not null,
                                                          node_name  varchar(305)  not null,
                                                          execution_id  varchar(255)  not null,
                                                          source_node_id  varchar(255)  not null,
                                                          branch_index  int  null,
                                                          flow_unique_id  varchar(255)  not null,
                                                          tenant_id  varchar(100)  not null,
                                                          target_node_id  varchar(150)  not null,
                                                          primary key(id));

CREATE  INDEX idx_flow_id10 ON flyflow_process_instance_sequence_record(flow_id);

CREATE  INDEX idx_flow_unique_id10 ON flyflow_process_instance_sequence_record(flow_unique_id);

CREATE  INDEX idx_node_id10 ON flyflow_process_instance_sequence_record(node_id);

CREATE  INDEX idx_process_instance_id10 ON flyflow_process_instance_sequence_record(process_instance_id);

CREATE  INDEX idx_tenant_id10 ON flyflow_process_instance_sequence_record(tenant_id);

comment on table flyflow_process_instance_sequence_record is '流程连线记录';

comment on column flyflow_process_instance_sequence_record.id is 'id';

comment on column flyflow_process_instance_sequence_record.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_sequence_record.create_time is '创建时间';

comment on column flyflow_process_instance_sequence_record.update_time is '更新时间';

comment on column flyflow_process_instance_sequence_record.flow_id is '流程id';

comment on column flyflow_process_instance_sequence_record.process_instance_id is '流程实例id';

comment on column flyflow_process_instance_sequence_record.node_name is '节点名字';

comment on column flyflow_process_instance_sequence_record.execution_id is '执行id';

comment on column flyflow_process_instance_sequence_record.source_node_id is '来源节点id';

comment on column flyflow_process_instance_sequence_record.branch_index is '如果是分支的则填充顺序';

comment on column flyflow_process_instance_sequence_record.flow_unique_id is '流转唯一标识';

comment on column flyflow_process_instance_sequence_record.tenant_id is '租户id';

comment on column flyflow_process_instance_sequence_record.target_node_id is '目标节点id';

create  table flyflow_process_instance_user_copy(
                                                    id  varchar(50)  not null,
                                                    del_flag  tinyint  not null,
                                                    create_time  timestamp(3)  not null,
                                                    update_time  timestamp(3)  null,
                                                    start_user_id  varchar(50)  not null,
                                                    flow_id  varchar(150)  not null,
                                                    process_instance_id  varchar(150)  not null,
                                                    group_id  varchar(50)  not null,
                                                    group_name  varchar(255)  not null,
                                                    process_name  varchar(255)  not null,
                                                    user_id  varchar(50)  not null,
                                                    tenant_id  varchar(100)  null,
                                                    primary key(id));

CREATE  INDEX idx_flow_id11 ON flyflow_process_instance_user_copy(flow_id);

CREATE  INDEX idx_process_instance_id11 ON flyflow_process_instance_user_copy(process_instance_id);

CREATE  INDEX idx_tenant_id11 ON flyflow_process_instance_user_copy(tenant_id);

CREATE  INDEX idx_user_id11 ON flyflow_process_instance_user_copy(user_id);

comment on table flyflow_process_instance_user_copy is '流程抄送数据--用户和实例唯一值';

comment on column flyflow_process_instance_user_copy.id is 'id';

comment on column flyflow_process_instance_user_copy.del_flag is '逻辑删除字段';

comment on column flyflow_process_instance_user_copy.create_time is '创建时间';

comment on column flyflow_process_instance_user_copy.update_time is '更新时间';

comment on column flyflow_process_instance_user_copy.start_user_id is '发起人';

comment on column flyflow_process_instance_user_copy.flow_id is '流程id';

comment on column flyflow_process_instance_user_copy.process_instance_id is '实例id';

comment on column flyflow_process_instance_user_copy.group_id is '分组id';

comment on column flyflow_process_instance_user_copy.group_name is '分组名称';

comment on column flyflow_process_instance_user_copy.process_name is '流程名称';

comment on column flyflow_process_instance_user_copy.user_id is '抄送人id';

comment on column flyflow_process_instance_user_copy.tenant_id is '租户id';

create  table flyflow_process_main(
                                      id  varchar(50)  not null,
                                      del_flag  tinyint  not null,
                                      create_time  timestamp(3)  not null,
                                      update_time  timestamp(3)  null,
                                      name  varchar(50)  not null,
                                      logo  varchar(200)  not null,
                                      group_id  varchar(50)  not null,
                                      sort  int  not null,
                                      unique_id  varchar(50)  null,
                                      range_show  varchar(255)  null,
                                      tenant_id  varchar(100)  null,
                                      primary key(id));

CREATE  INDEX idx_group_id12 ON flyflow_process_main(group_id);

CREATE  INDEX idx_tenant_id12 ON flyflow_process_main(tenant_id);

CREATE  INDEX idx_unique_id12 ON flyflow_process_main(unique_id);

comment on table flyflow_process_main is '流程主表';

comment on column flyflow_process_main.id is 'id';

comment on column flyflow_process_main.del_flag is '逻辑删除字段';

comment on column flyflow_process_main.create_time is '创建时间';

comment on column flyflow_process_main.update_time is '更新时间';

comment on column flyflow_process_main.name is '表单名称';

comment on column flyflow_process_main.logo is '图标配置';

comment on column flyflow_process_main.group_id is '分组ID';

comment on column flyflow_process_main.unique_id is '唯一性id';

comment on column flyflow_process_main.range_show is '范围描述显示';

comment on column flyflow_process_main.tenant_id is '租户id';

create  table flyflow_process_starter(
                                         id  varchar(50)  not null,
                                         del_flag  tinyint  not null,
                                         create_time  timestamp(3)  not null,
                                         update_time  timestamp(3)  null,
                                         type_id  varchar(50)  not null,
                                         contain_children_dept  tinyint default 0 not null,
                                         "type"  varchar(50)  not null,
                                         process_id  varchar(50)  not null,
                                         "data"  varchar(500)  null,
                                         tenant_id  varchar(100)  null,
                                         flow_id  varchar(150)  not null,
                                         primary key(id));

CREATE  INDEX idx_flow_id13 ON flyflow_process_starter(flow_id);

CREATE  INDEX idx_process_id13 ON flyflow_process_starter(process_id);

CREATE  INDEX idx_tenant_id13 ON flyflow_process_starter(tenant_id);

comment on table flyflow_process_starter is '流程发起人范围';

comment on column flyflow_process_starter.id is 'id';

comment on column flyflow_process_starter.del_flag is '逻辑删除字段';

comment on column flyflow_process_starter.create_time is '创建时间';

comment on column flyflow_process_starter.update_time is '更新时间';

comment on column flyflow_process_starter.type_id is '用户id或者部门id';

comment on column flyflow_process_starter.contain_children_dept is '是否包含下级部门';

comment on column flyflow_process_starter."type" is ' 类型 user dept';

comment on column flyflow_process_starter.process_id is '流程表id';

comment on column flyflow_process_starter."data" is '数据';

comment on column flyflow_process_starter.tenant_id is '租户id';

comment on column flyflow_process_starter.flow_id is '流程id';

create  table flyflow_process_sub_process(
                                             id  varchar(50)  not null,
                                             del_flag  tinyint  not null,
                                             create_time  timestamp(3)  not null,
                                             update_time  timestamp(3)  null,
                                             flow_id  varchar(150)  not null,
                                             sub_flow_id  varchar(150)  not null,
                                             tenant_id  varchar(100)  null,
                                             primary key(id));

CREATE  INDEX idx_flow_id14 ON flyflow_process_sub_process(flow_id);

CREATE  INDEX idx_tenant_id14 ON flyflow_process_sub_process(tenant_id);

comment on table flyflow_process_sub_process is '流程关联下的子流程';

comment on column flyflow_process_sub_process.id is 'id';

comment on column flyflow_process_sub_process.del_flag is '逻辑删除字段';

comment on column flyflow_process_sub_process.create_time is '创建时间';

comment on column flyflow_process_sub_process.update_time is '更新时间';

comment on column flyflow_process_sub_process.flow_id is '流程id';

comment on column flyflow_process_sub_process.sub_flow_id is '子流程id';

comment on column flyflow_process_sub_process.tenant_id is '租户id';


create  table flyflow_role(
                              id  varchar(50)  not null,
                              del_flag  tinyint  not null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              name  varchar(50)  null,
                              "key"  varchar(50)  null,
                              status  int default 0 not null,
                              tenant_id  varchar(100)  null,
                              primary key(id, create_time));

CREATE  INDEX idx_id15 ON flyflow_role(id);

comment on table flyflow_role is '角色';

comment on column flyflow_role.id is 'id';

comment on column flyflow_role.del_flag is '逻辑删除字段';

comment on column flyflow_role.create_time is '创建时间';

comment on column flyflow_role.update_time is '更新时间';

comment on column flyflow_role.name is '角色名字';

comment on column flyflow_role.status is '1启用0禁用';

comment on column flyflow_role.tenant_id is '租户id';

create  table flyflow_role_menu(
                                   id  varchar(50)  not null,
                                   role_id  varchar(50)  not null,
                                   menu_id  varchar(50)  not null,
                                   del_flag  tinyint  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   tenant_id  varchar(100)  null,
                                   primary key(id));

comment on table flyflow_role_menu is '角色和菜单关联表';

comment on column flyflow_role_menu.id is 'id';

comment on column flyflow_role_menu.role_id is '角色ID';

comment on column flyflow_role_menu.menu_id is '菜单ID';

comment on column flyflow_role_menu.del_flag is '逻辑删除字段';

comment on column flyflow_role_menu.create_time is '创建时间';

comment on column flyflow_role_menu.update_time is '更新时间';

comment on column flyflow_role_menu.tenant_id is '租户id';



create  table flyflow_signature_record(
                                          id  varchar(50)  not null,
                                          del_flag  tinyint  not null,
                                          create_time  timestamp(3)  not null,
                                          update_time  timestamp(3)  null,
                                          url  varchar(500)  not null,
                                          user_id  varchar(50)  not null,
                                          tenant_id  varchar(100)  null,
                                          primary key(id));

comment on table flyflow_signature_record is '签名记录';

comment on column flyflow_signature_record.id is 'id';

comment on column flyflow_signature_record.del_flag is '逻辑删除字段';

comment on column flyflow_signature_record.create_time is '创建时间';

comment on column flyflow_signature_record.update_time is '更新时间';

comment on column flyflow_signature_record.url is '图片地址';

comment on column flyflow_signature_record.user_id is '用户id';

comment on column flyflow_signature_record.tenant_id is '租户id';


create  table flyflow_tenant(
                                id  varchar(50)  not null,
                                del_flag  tinyint  not null,
                                create_time  timestamp(3)  not null,
                                update_time  timestamp(3)  null,
                                name  varchar(50)  null,
                                admin_id  varchar(50)  null,
                                status  int default 0 not null,
                                tenant_id  varchar(100)  null,
                                admin_phone  varchar(50)  null,
                                admin_name  varchar(50)  null,
                                primary key(id));

comment on table flyflow_tenant is '租户表';

comment on column flyflow_tenant.id is 'id';

comment on column flyflow_tenant.del_flag is '逻辑删除字段';

comment on column flyflow_tenant.create_time is '创建时间';

comment on column flyflow_tenant.update_time is '更新时间';

comment on column flyflow_tenant.name is '名字';

comment on column flyflow_tenant.admin_id is '管理员id';

comment on column flyflow_tenant.status is '1启用0禁用';

comment on column flyflow_tenant.tenant_id is '租户id';

comment on column flyflow_tenant.admin_phone is '管理员手机号';

comment on column flyflow_tenant.admin_name is '管理员姓名';

create  table flyflow_user(
                              id  varchar(50)  not null,
                              name  varchar(50)  not null,
                              pinyin  varchar(50)  null,
                              py  varchar(50)  null,
                              avatar_url  varchar(1024)  null,
                              del_flag  tinyint  not null,
                              create_time  timestamp(3)  not null,
                              update_time  timestamp(3)  null,
                              password  varchar(255)  null,
                              phone  varchar(18)  null,
                              status  int default 0 not null,
                              parent_id  varchar(50)  null,
                              tenant_id  varchar(100)  null,
                              primary key(id, create_time));

CREATE  INDEX idx_id17 ON flyflow_user(id);

comment on table flyflow_user is '用户表';

comment on column flyflow_user.id is 'id';

comment on column flyflow_user.name is '用户名';

comment on column flyflow_user.pinyin is '拼音  全拼';

comment on column flyflow_user.py is '拼音, 首字母缩写';

comment on column flyflow_user.avatar_url is '头像url';

comment on column flyflow_user.del_flag is '逻辑删除字段';

comment on column flyflow_user.create_time is '创建时间';

comment on column flyflow_user.update_time is '更新时间';

comment on column flyflow_user.password is '登录密码';

comment on column flyflow_user.phone is '手机号';

comment on column flyflow_user.status is '1启用0禁用';

comment on column flyflow_user.parent_id is '直属领导id';

comment on column flyflow_user.tenant_id is '租户id';

create  table flyflow_user_cert(
                                   id  varchar(50)  not null,
                                   user_id  varchar(50)  not null,
                                   del_flag  tinyint  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   tenant_id  varchar(100)  null,
                                   expire_date  date  null,
                                   content  image  null,
                                   password  varchar(255)  null,
                                   primary key(id));

CREATE  INDEX idx_dep_id19 ON flyflow_user_cert(user_id);

comment on table flyflow_user_cert is '用户证书';

comment on column flyflow_user_cert.id is 'id';

comment on column flyflow_user_cert.user_id is '用户id';

comment on column flyflow_user_cert.del_flag is '逻辑删除字段';

comment on column flyflow_user_cert.create_time is '创建时间';

comment on column flyflow_user_cert.update_time is '更新时间';

comment on column flyflow_user_cert.tenant_id is '租户id';

comment on column flyflow_user_cert.expire_date is '失效日期';

comment on column flyflow_user_cert.content is '证书内容';

comment on column flyflow_user_cert.password is '证书密码';


create  table flyflow_user_field(
                                    id  varchar(50)  not null,
                                    name  varchar(50)  not null,
                                    del_flag  tinyint  not null,
                                    create_time  timestamp(3)  not null,
                                    update_time  timestamp(3)  null,
                                    "type"  varchar(100)  not null,
                                    required  tinyint  not null,
                                    props  varchar(1000)  null,
                                    "key"  varchar(50)  null,
                                    tenant_id  varchar(100)  null,
                                    primary key(id));

comment on table flyflow_user_field is '用户字段';

comment on column flyflow_user_field.id is 'id';

comment on column flyflow_user_field.name is '用户名';

comment on column flyflow_user_field.del_flag is '逻辑删除字段';

comment on column flyflow_user_field.create_time is '创建时间';

comment on column flyflow_user_field.update_time is '更新时间';

comment on column flyflow_user_field."type" is '字段类型';

comment on column flyflow_user_field.required is '是否必填';

comment on column flyflow_user_field.props is '配置json字符串';

comment on column flyflow_user_field."key" is '字段';

comment on column flyflow_user_field.tenant_id is '租户id';

create  table flyflow_user_field_data(
                                         id  varchar(50)  not null,
                                         user_id  varchar(50)  not null,
                                         del_flag  tinyint  not null,
                                         create_time  timestamp(3)  not null,
                                         update_time  timestamp(3)  null,
                                         "data"  varchar(1000)  null,
                                         "key"  varchar(50)  null,
                                         tenant_id  varchar(100)  null,
                                         primary key(id));

comment on table flyflow_user_field_data is '用户字段-数据';

comment on column flyflow_user_field_data.id is 'id';

comment on column flyflow_user_field_data.user_id is '用户id';

comment on column flyflow_user_field_data.del_flag is '逻辑删除字段';

comment on column flyflow_user_field_data.create_time is '创建时间';

comment on column flyflow_user_field_data.update_time is '更新时间';

comment on column flyflow_user_field_data."data" is '数据';

comment on column flyflow_user_field_data."key" is '字段';

comment on column flyflow_user_field_data.tenant_id is '租户id';

create  table flyflow_user_label(
                                    id  varchar(50)  not null,
                                    del_flag  tinyint  not null,
                                    create_time  timestamp(3)  not null,
                                    update_time  timestamp(3)  null,
                                    user_id  varchar(50)  not null,
                                    label_key  varchar(50)  not null,
                                    tenant_id  varchar(100)  null,
                                    label_group_key  varchar(50)  not null,
                                    query_label_key  varchar(50)  not null,
                                    primary key(id));

CREATE  INDEX idx_query_label_key ON flyflow_user_label(query_label_key);

CREATE  INDEX idx_user_id19 ON flyflow_user_label(user_id);

comment on table flyflow_user_label is '用户-标签';

comment on column flyflow_user_label.id is 'id';

comment on column flyflow_user_label.del_flag is '逻辑删除字段';

comment on column flyflow_user_label.create_time is '创建时间';

comment on column flyflow_user_label.update_time is '更新时间';

comment on column flyflow_user_label.user_id is '用户id';

comment on column flyflow_user_label.label_key is '标签key';

comment on column flyflow_user_label.tenant_id is '租户id';

comment on column flyflow_user_label.label_group_key is '标签组key';

comment on column flyflow_user_label.query_label_key is '标签查询key';

create  table flyflow_user_post(
                                   id  varchar(50)  not null,
                                   del_flag  tinyint  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   user_id  varchar(50)  not null,
                                   post_id  varchar(50)  not null,
                                   tenant_id  varchar(100)  null,
                                   primary key(id));

comment on table flyflow_user_post is '用户-岗位';

comment on column flyflow_user_post.id is 'id';

comment on column flyflow_user_post.del_flag is '逻辑删除字段';

comment on column flyflow_user_post.create_time is '创建时间';

comment on column flyflow_user_post.update_time is '更新时间';

comment on column flyflow_user_post.user_id is '用户id';

comment on column flyflow_user_post.post_id is '岗位id';

comment on column flyflow_user_post.tenant_id is '租户id';

create  table flyflow_user_role(
                                   id  varchar(50)  not null,
                                   del_flag  tinyint  not null,
                                   create_time  timestamp(3)  not null,
                                   update_time  timestamp(3)  null,
                                   user_id  varchar(50)  not null,
                                   role_id  varchar(50)  not null,
                                   tenant_id  varchar(100)  null,
                                   primary key(id));

comment on table flyflow_user_role is '用户-角色';

comment on column flyflow_user_role.id is 'id';

comment on column flyflow_user_role.del_flag is '逻辑删除字段';

comment on column flyflow_user_role.create_time is '创建时间';

comment on column flyflow_user_role.update_time is '更新时间';

comment on column flyflow_user_role.user_id is '用户id';

comment on column flyflow_user_role.role_id is '角色id';

comment on column flyflow_user_role.tenant_id is '租户id';

