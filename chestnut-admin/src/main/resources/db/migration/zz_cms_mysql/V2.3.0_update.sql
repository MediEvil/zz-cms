alter table cms_content
    add `timed_tasks` char(1) CHARACTER SET Utf8mb4 COLLATE Utf8mb4_generaL_Ci DEFAULT '0' COMMENT'定时上线开关';

-- 填充历史数据editor字段
update cms_content cc set editor = (select nick_name from sys_user where user_name = cc.create_by) where editor is null;

-- 填充历史数据display_time,display_time_type字段
update cms_content set display_time = create_time,display_time_type = 0 where display_time is null;