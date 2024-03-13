ALTER TABLE sys_oper_log
    ADD COLUMN content_id BIGINT COMMENT '内容ID',
    ADD COLUMN content LONGTEXT COMMENT '文章正文';

