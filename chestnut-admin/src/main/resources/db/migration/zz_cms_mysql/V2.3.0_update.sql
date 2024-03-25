alter table cms_content
    add `timed_tasks` char(1) CHARACTER SET Utf8mb4 COLLATE Utf8mb4_generaL_Ci DEFAULT '0' COMMENT'定时上线开关';