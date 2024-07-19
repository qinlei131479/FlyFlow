update flyflow_menu set visible=0 where parent_id='1796746735800197130';
update flyflow_menu set visible=0 where unique_id='506b4cc0c7574377acb8fda2f718d095';

update flyflow_menu_template set visible=0 where parent_id='36';
update flyflow_menu_template set visible=0 where id='36';

update flyflow_role_menu set del_flag=1 ,update_time=now() where menu_id in(

    select unique_id from flyflow_menu where parent_id='1796746735800197130' or unique_id='506b4cc0c7574377acb8fda2f718d095'
);
