-- 内容属性新增字段
ALTER TABLE cms_content ADD title_html varchar(255) NULL COMMENT '标题样式';
ALTER TABLE cms_content ADD audio varchar(255)  NULL COMMENT '视频';
ALTER TABLE cms_content ADD file varchar(255)  NULL COMMENT '附件';
ALTER TABLE cms_content ADD approve_time datetime NULL COMMENT '审核时间';

-- 菜单重构新增字段
ALTER TABLE sys_menu ADD child_type char(1) DEFAULT 'M' NULL COMMENT '子级标识（M:菜单C:栏目R:分类）';
INSERT INTO `sys_menu` VALUES (4, '信息', 0, 0, 'information', NULL, NULL, 'N', 'Y', 'M', 'Y', '0','information', '#', 'admin', '2023-11-21 15:02:13', 'admin', '2024-01-14 14:16:34', '', 'M');
INSERT INTO `sys_menu` VALUES (401, '信息管理', 4, 1, 'management', 'cms/contentcore/content', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:management:view', '#', 'admin', '2023-11-21 15:04:10', 'admin', '2024-01-14 14:35:27', '', 'C');

-- 个人中心新增字段
ALTER TABLE sys_user ADD landline_number varchar(20) NULL COMMENT '固定电话号码';
ALTER TABLE sys_user ADD fax varchar(100) NULL COMMENT '传真';
ALTER TABLE sys_user ADD qq_number varchar(100) NULL COMMENT 'QQ号';
ALTER TABLE sys_user ADD id_card varchar(100) NULL COMMENT '身份证';
ALTER TABLE sys_user ADD copy_text_auto_clear_flag char(1) DEFAULT 'N' NULL COMMENT '默认复制文本自动清除格式开关(Y：开，N：关)';
ALTER TABLE sys_user ADD first_image_flag char(1) DEFAULT 'N' NULL COMMENT '默认设置首张图片开关（Y：开，N：关）';
ALTER TABLE sys_user ADD image_wrap_flag char(1) DEFAULT 'N' NULL COMMENT '默认图片插入换行开关（Y：开，N：关）';
ALTER TABLE sys_user ADD source_auto_fill_flag char(1) DEFAULT 'N' NULL COMMENT '默认信息来源自动填充(Y：开，N：关)';



