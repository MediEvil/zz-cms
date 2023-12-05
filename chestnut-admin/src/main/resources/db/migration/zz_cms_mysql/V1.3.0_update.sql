--增加数据库备用字段
alter table cms_catalog modify visible_flag char default 'Y' not null comment '栏目是否可见，Y-显示、N-隐藏';
alter table cms_catalog add publish_date datetime null comment '发布时间';
alter table cms_catalog add enable_flag char null comment '栏目是否启用，Y-启用、N-禁用';
alter table cms_catalog add publish_type tinyint null comment '栏目下的信息发布类型，0-立即发布、1-定时发布、2-手工发布';
alter table cms_catalog add sync_type tinyint null comment '信息同步时,同步的方式,要审核的栏目才有此选项，0-录入时同步、1-审核时发布';
alter table cms_catalog add unapproved_item_audit_type tinyint null comment '同步过来的未审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过';
alter table cms_catalog add approved_item_audit_type tinyint null comment '同步过来的已审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过';
ALTER TABLE cms_catalog ADD information_disclosure_flag1 char(1)  DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开，Y-开启、N-关闭';
alter table cms_catalog add index_code tinyint null comment '索引号规则，0-国标、1-其他';
alter table cms_content add quote_title varchar(180) null comment '引题';
alter table cms_content add link_title varchar(180) null comment '链接标题';
alter table cms_content add display_time datetime null comment '显示时间';
alter table cms_content add information_disclosure_flag char null comment '是否是政府信息公开类型信息，Y-是、N-否';
alter table cms_content add display_time_type tinyint null comment '显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义';
alter table cms_content add public_index varchar(255) null comment '公开索引号';
alter table cms_site add identification_code varchar(255) null comment '站点标识码';



--资源分类相关
-- ry_cms.cms_resource_classification definition

CREATE TABLE `cms_resource_classification` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
   `parent_id` bigint NOT NULL COMMENT '父级Id',
   `site_id` bigint NOT NULL COMMENT '所属站点ID',
   `class_name` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类名称',
   `class_path` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类路径',
   `sort` int NOT NULL COMMENT '分类排序',
   `create_time` datetime DEFAULT NULL COMMENT '创建时间',
   `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
   `update_time` datetime DEFAULT NULL COMMENT '更新时间',
   `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=482489186385990 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资源分类表';


ALTER TABLE cms_resource ADD class_path varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '/' NOT NULL COMMENT '分类路径';

ALTER TABLE ry_cms.cms_site ADD identification_code1 bigint NULL COMMENT '站点识别码';


INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(480407921524805, '资源分类管理', 2025, 0, 'resourceClass', 'cms/contentcore/file', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:resourceClass:view', 'bug', 'admin', '2023-11-08 14:04:52', 'admin', '2023-11-13 09:47:27', '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(480409205903429, '新增资源分类', 480407921524805, 0, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:resourceClass:add', '#', 'admin', '2023-11-08 14:10:06', 'admin', '2023-11-08 14:10:47', '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(480409655971909, '修改资源分类', 480407921524805, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:resourceClass:edit', '#', 'admin', '2023-11-08 14:11:56', '', NULL, '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(480409728843845, '移动资源分类', 480407921524805, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:resourceClass:move', '#', 'admin', '2023-11-08 14:12:13', '', NULL, '');
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(480409840148549, '删除资源分类', 480407921524805, 5, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:resourceClass:delete', '#', 'admin', '2023-11-08 14:12:41', '', NULL, '');