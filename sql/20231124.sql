update menu set component='cxygzl/views/system/prop/index' where component='system/prop/index';
update menu set component='cxygzl/views/system/message/index' where component='system/message/index';

ALTER TABLE  `user`
    ADD COLUMN `parent_id` bigint NULL COMMENT '直属领导id' AFTER `status`;
