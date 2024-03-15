ALTER TABLE cms_content ADD online_date datetime NULL;

-- 增加数据库备用字段
alter table cms_catalog modify visible_flag char default 'Y' not null comment '栏目是否可见，Y-显示、N-隐藏';
alter table cms_catalog add publish_date datetime null comment '发布时间';
alter table cms_catalog add enable_flag char null comment '栏目是否启用，Y-启用、N-禁用';
alter table cms_catalog add publish_type tinyint null comment '栏目下的信息发布类型，0-立即发布、1-定时发布、2-手工发布';
alter table cms_catalog add sync_type tinyint null comment '信息同步时,同步的方式,要审核的栏目才有此选项，0-录入时同步、1-审核时发布';
alter table cms_catalog add unapproved_item_audit_type tinyint null comment '同步过来的未审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过';
alter table cms_catalog add approved_item_audit_type tinyint null comment '同步过来的已审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过';
ALTER TABLE cms_catalog ADD information_disclosure_flag char(1)  DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开，Y-开启、N-关闭';
alter table cms_catalog add index_code tinyint null comment '索引号规则，0-国标、1-其他';
alter table cms_content add quote_title varchar(180) null comment '引题';
alter table cms_content add link_title varchar(180) null comment '链接标题';
alter table cms_content add display_time datetime null comment '显示时间';
alter table cms_content add information_disclosure_flag char null comment '是否是政府信息公开类型信息，Y-是、N-否';
alter table cms_content add display_time_type tinyint null comment '显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义';
alter table cms_site add identification_code varchar(255) null comment '站点标识码';

-- todo: delete below 缺少了以下字段，不知道在哪个版本加入的，等找到后挪到正确的位置
alter table cms_content add `timed_tasks` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '0' COMMENT '定时上线开关';