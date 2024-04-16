-- content表新增字段
ALTER TABLE cms_content ADD disclosure_group_class_id bigint NULL COMMENT '信息公开组配分类id';
ALTER TABLE cms_content ADD disclosure_group_class_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开组配分类名称';
ALTER TABLE cms_content ADD disclosure_node_id bigint NULL COMMENT '信息公开节点id';
ALTER TABLE cms_content ADD disclosure_node_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开节点名称';
ALTER TABLE cms_content ADD disclosure_theme_class_id varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开主题分类id集';
ALTER TABLE cms_content ADD disclosure_theme_class_name varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开主题分类名称集';
ALTER TABLE cms_content ADD disclosure_server_object_value varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开服务对象分类value集';
ALTER TABLE cms_content ADD disclosure_server_object_name varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开服务对象名称集';
ALTER TABLE cms_content ADD disclosure_genre_class_value varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开体裁分类value集';
ALTER TABLE cms_content ADD disclosure_genre_class_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开体裁分类名称集';
ALTER TABLE cms_content ADD disclosure_publish_agency_id bigint NULL COMMENT '信息公开发布机构id';
ALTER TABLE cms_content ADD disclosure_publish_agency_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开发布机构名称';
ALTER TABLE cms_content ADD disclosure_five_public_value varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开五公开分类value集';
ALTER TABLE cms_content ADD disclosure_five_public_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开五公开分类名称集';
ALTER TABLE cms_content ADD disclosure_project_value varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开项目公开分类value集';
ALTER TABLE cms_content ADD disclosure_project_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开项目公开分类名称集';
ALTER TABLE cms_content ADD disclosure_validity_value int NULL COMMENT '信息公开有效性value集';
ALTER TABLE cms_content ADD disclosure_validity_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开有效性名称';
ALTER TABLE cms_content ADD disclosure_way_value int NULL COMMENT '信息公开公开方式value';
ALTER TABLE cms_content ADD disclosure_way_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开公开方式名称';
ALTER TABLE cms_content ADD disclosure_approve_system_value int NULL COMMENT '信息公开审核程序value';
ALTER TABLE cms_content ADD disclosure_approve_system_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开审核程序名称';
ALTER TABLE cms_content ADD disclosure_file_code varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开文件编号';
ALTER TABLE cms_content ADD disclosure_standard_file_code varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开规范性文件登记号';
ALTER TABLE cms_content ADD written_date datetime NULL COMMENT '成文日期';
ALTER TABLE cms_content ADD abolish_date datetime NULL COMMENT '废止日期';
ALTER TABLE cms_content ADD disclosure_html longblob NULL COMMENT '信息公开专用html';
ALTER TABLE cms_content ADD editor_id bigint NULL COMMENT '编辑id';

-- catalog表新增字段
ALTER TABLE cms_catalog ADD disclosure_group_class_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开组配分类名称';
ALTER TABLE cms_catalog ADD disclosure_node_id bigint NULL COMMENT '信息公开节点id';
ALTER TABLE cms_catalog ADD disclosure_node_name varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '信息公开节点名称';
ALTER TABLE cms_catalog ADD information_disclosure_five_public_flag char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开五公开分类，Y-开启、N-关闭';
ALTER TABLE cms_catalog ADD information_disclosure_project_flag char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开项目公开分类，Y-开启、N-关闭';
ALTER TABLE cms_catalog ADD information_disclosure_standard_code_flag char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开规范性文件登记号，Y-开启、N-关闭';
ALTER TABLE cms_catalog ADD information_disclosure_validity_flag char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' NULL COMMENT '栏目是否开启信息公开有效性，Y-开启、N-关闭';
ALTER TABLE cms_catalog ADD disclosure_group_jump_flag char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '栏目是否开启默认组配跳转（Y：打开N：关闭）';

-- 信息公开基础设置表
-- ry_cms.cms_information_disclosure_basic_setting definition
CREATE TABLE `cms_information_disclosure_basic_setting` (
    `id` bigint NOT NULL COMMENT '主键',
    `group_classification_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '组配分类必填',
    `theme_classification_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '主题分类必填',
    `genre_classification_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '体裁分类必填',
    `five_public_classification_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '五公开分类必填',
    `project_public_classification_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '项目公开分类必填',
    `validity_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '有效性必填',
    `normative_file_code_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '规范性文件登记号必填',
    `xxgk_sort_order_column` int NOT NULL DEFAULT '0' COMMENT '站点下所有xxgk信息排序方式（0：索引库默认1：成文日期2：显示时间3：信息顺序号）',
    `xxgk_sort_order_type` int NOT NULL DEFAULT '0' COMMENT '按成文日期排序（0：倒序1：正序）',
    `disclosure_term` int NOT NULL DEFAULT '20' COMMENT '及时公开期限',
    `festival_holiday` varchar(1000) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '节假日',
    `sat_sun` varchar(1000) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '作为工作日的周六周日',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
    `create_time` datetime NOT NULL COMMENT '创建时间',
    `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
    `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开基础设置表';

-- 信息公开组配分类表
-- ry_cms.cms_information_disclosure_group_classification definition

CREATE TABLE `cms_information_disclosure_group_classification` (
   `id` bigint NOT NULL COMMENT '主键',
   `parent_id` bigint NOT NULL COMMENT '父级ID',
   `classify_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '组配分类名称',
   `classify_code` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '组配分类编码',
   `source_classify_code` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '源分类编码',
   `file_type` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '文件类型',
   `classify_sort_order` int NOT NULL DEFAULT '0' COMMENT '该组配排序方式（0：索引库默认1：成文日期2：显示时间3：信息顺序号）',
   `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
   `create_time` datetime NOT NULL COMMENT '创建时间',
   `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后修改人',
   `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
   `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开组配分类表';

-- 信息公开节点表
-- ry_cms.cms_information_disclosure_node definition

CREATE TABLE `cms_information_disclosure_node` (
    `id` bigint NOT NULL COMMENT '主键',
    `parent_id` bigint NOT NULL COMMENT '父级ID',
    `node_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名称',
    `agency_short_name` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '机构简称',
    `area_code` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '地区编码',
    `source_area_code` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '源地区编码',
    `address` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '地址',
    `zip_code` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '邮编',
    `telephone` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话',
    `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
    `create_time` datetime NOT NULL COMMENT '创建时间',
    `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
    `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开节点表';

-- 信息公开发布机构表
-- ry_cms.cms_information_disclosure_publish_agency definition

CREATE TABLE `cms_information_disclosure_publish_agency` (
     `id` bigint NOT NULL COMMENT '主键',
     `parent_id` bigint NOT NULL COMMENT '父级ID',
     `agency_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构名称',
     `agency_abbreviation` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构简称',
     `agency_code` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构代码',
     `organization_agency_code` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '组织机构代码',
     `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
     `create_time` datetime NOT NULL COMMENT '创建时间',
     `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后修改人',
     `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
     `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
     PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开发布机构表';


-- 信息公开样式表
-- ry_cms.cms_information_disclosure_style definition

CREATE TABLE `cms_information_disclosure_style` (
    `id` bigint NOT NULL COMMENT '主键',
    `content_label_style` longblob COMMENT '文章标签样式设置',
    `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
    `create_time` datetime NOT NULL COMMENT '创建时间',
    `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最近修改人',
    `update_time` datetime DEFAULT NULL COMMENT '最近修改时间',
    `remark` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开样式';

INSERT INTO cms_information_disclosure_style (id, content_label_style, create_by, create_time, update_by, update_time, remark) VALUES(1, 0x203C6469763E0A20203C756C20636C6173733D22756C2D626F7822207374796C653D27646973706C61793A666C65783B666C65782D777261703A20777261703B273E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B206261636B67726F756E643A20234632463246323B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE7B4A2E5BC95E58FB73A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B206261636B67726F756E643A20234632463246323B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE69687E4BBB6E7BC96E58FB73A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A20202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE68890E69687E697A5E69C9F3A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE58F91E5B883E69CBAE69E843A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B206261636B67726F756E643A20234632463246323B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE58F91E5B883E697A5E69C9F3A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B272069643D277075626C69736844617465273E3C2F7370616E3E0A202020203C2F6C693E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B206261636B67726F756E643A20234632463246323B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE69C89E69588E680A73A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE585ACE5BC80E696B9E5BC8F3A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A20202020203C6C69207374796C653D27646973706C61793A666C65783B77696474683A203530253B70616464696E673A2038707820333070783B616C69676E2D6974656D733A2063656E7465723B273E0A20202020202020203C70207374796C653D2777696474683A3330253B636F6C6F723A20233939393B746578742D616C69676E3A2063656E7465723B273EE585ACE5BC80E88C83E59BB43A3C2F703E0A20202020202020203C7370616E207374796C653D27666C65783A313B746578742D696E64656E743A2032656D3B636F6C6F723A20233131313B273E3C2F7370616E3E0A202020203C2F6C693E0A20203C2F756C3E0A3C2F6469763E, 'admin', '2024-04-07 16:47:13', 'admin', '2024-04-08 16:48:06', NULL);


-- 信息公开主题分类表
-- ry_cms.cms_information_disclosure_theme_classification definition

CREATE TABLE `cms_information_disclosure_theme_classification` (
   `id` bigint NOT NULL COMMENT '主键',
   `parent_id` bigint NOT NULL COMMENT '父级ID',
   `theme_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '主题分类名称',
   `theme_code` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '主题分类编码',
   `source_theme_code` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '源分类编码',
   `written_date_sort` int NOT NULL DEFAULT '0' COMMENT '按成文日期排序（0：倒序1：正序）',
   `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '创建人',
   `create_time` datetime NOT NULL COMMENT '创建时间',
   `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '最后修改人',
   `update_time` datetime DEFAULT NULL COMMENT '最后修改时间',
   `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
   PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='信息公开主题公开表';


-- menu表新增记录
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5, '扩展', 0, 11, 'extend', NULL, NULL, 'N', 'Y', 'M', 'Y', '0', 'extend', '#', 'admin', '2024-03-13 18:32:24', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(501, '信息公开', 5, 1, 'discource', NULL, NULL, 'N', 'Y', 'M', 'Y', '0', NULL, '#', 'admin', '2024-03-13 18:32:49', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5001, '基础设置', 501, 1, 'basicSettings', 'extend/basicSettings', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:basicSetting:view', '#', 'admin', '2024-03-13 18:33:38', 'admin', '2024-04-07 15:52:36', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5002, '基础样式', 501, 2, 'stylesSetting', 'extend/stylesSetting', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:style:view', '#', 'admin', '2024-03-13 19:36:44', 'admin', '2024-04-07 16:48:58', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5003, '节点', 501, 3, 'nodes', 'extend/nodes', NULL, 'N', 'Y', 'C', 'Y', '0', ' information:node:view', '#', 'admin', '2024-03-13 19:37:07', 'admin', '2024-04-08 15:02:04', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5004, '组配分类', 501, 4, 'groupClassification', 'extend/groupClassification', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:groupClassification:view', '#', 'admin', '2024-03-13 19:37:32', 'admin', '2024-04-08 09:38:27', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5005, '基础主题', 501, 5, 'themeClassification', 'extend/themeClassification', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:themeClassification:view', '#', 'admin', '2024-03-13 19:38:03', 'admin', '2024-04-09 09:33:27', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(5006, '发布机构', 501, 6, 'publihsAgency', 'extend/publishAgency', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:publishAgency:view', '#', 'admin', '2024-03-13 19:38:27', 'admin', '2024-04-09 13:10:21', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(502, '扩展功能列表', 5, 0, 'basicSettings', NULL, NULL, 'N', 'Y', 'M', 'Y', '0', 'extend/basicSettings', '#', 'admin', '2024-03-13 20:21:53', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50001, '保存', 5001, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:basicSetting:edit', '#', 'admin', '2024-04-07 15:58:33', 'admin', '2024-04-07 15:59:01', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50002, '保存', 5002, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:style:edit', '#', 'admin', '2024-04-07 16:51:33', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50003, '新增', 5004, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:groupClassification:add', '#', 'admin', '2024-04-08 15:03:00', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50004, '编辑', 5004, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:groupClassification:edit', '#', 'admin', '2024-04-08 15:03:25', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50005, '新增', 5003, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:node:add', '#', 'admin', '2024-04-08 15:03:51', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50006, '编辑', 5003, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:node:edit', '#', 'admin', '2024-04-08 15:04:08', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50007, '删除', 5003, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:node:delete', '#', 'admin', '2024-04-08 15:04:38', 'admin', '2024-04-08 15:04:50', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50008, '删除', 5004, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:groupClassification:delete', '#', 'admin', '2024-04-08 15:05:10', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50009, '新增', 5005, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:themeClassification:add', '#', 'admin', '2024-04-09 09:32:34', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50010, '编辑', 5005, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:themeClassification:edit', '#', 'admin', '2024-04-09 09:32:49', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50011, '删除', 5005, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:themeClassification:add', '#', 'admin', '2024-04-09 09:34:27', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50012, '新增', 5006, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:publishAgency:add', '#', 'admin', '2024-04-09 13:10:37', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50013, '编辑', 5006, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:publishAgency:edit', '#', 'admin', '2024-04-09 13:10:53', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(50014, '删除', 5006, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'information:publishAgency:delete', '#', 'admin', '2024-04-09 13:11:06', '', NULL, '', 'M');

--dict表新增数据
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(182, '内容发布状态（黑色文字）', 'CMSContentPublishStatusBlack', 'admin', '2024-04-01 09:32:39', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(183, '体裁分类', 'genreClass', 'admin', '2024-04-02 13:29:19', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(184, '五公开分类', 'fiveInfoClass', 'admin', '2024-04-02 13:33:00', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(185, '项目公开分类', 'projectPublicClass', 'admin', '2024-04-02 13:33:51', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(186, '有效性', 'Validity', 'admin', '2024-04-02 13:34:41', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(187, '公开方式', 'disclosureWay', 'admin', '2024-04-02 13:35:36', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(188, '审核程序', 'approveSystem', 'admin', '2024-04-02 13:36:06', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(189, '服务对象分类', 'serverObjectClass', 'admin', '2024-04-02 14:19:46', '', NULL, NULL);

INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(398, 0, '其他', '1', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:36:44', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(399, 1, '命令', '2', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:36:57', '', '2024-04-02 13:37:17', NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(400, 2, '决定', '3', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:37:10', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(401, 3, '公告', '4', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:37:30', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(402, 4, '通告', '5', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:37:41', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(403, 5, '通知', '6', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:37:53', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(404, 6, '通报', '7', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:38:13', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(405, 7, '议案', '8', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:38:29', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(406, 8, '报告', '9', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:38:54', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(407, 9, '请示', '10', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:39:08', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(408, 10, '批复', '11', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:39:19', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(409, 11, '意见', '12', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:39:38', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(410, 12, '函', '13', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:39:53', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(411, 13, ' 会议纪要', '14', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:40:02', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(412, 14, '规范性文件', '15', 'genreClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:40:15', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(413, 0, '决策公开', '1', 'fiveInfoClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:40:45', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(414, 1, '管理公开', '2', 'fiveInfoClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:40:54', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(415, 2, '执行公开', '3', 'fiveInfoClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:41:02', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(416, 3, '服务公开', '4', 'fiveInfoClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:41:12', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(417, 4, '结果公开', '5', 'fiveInfoClass', NULL, 'default', 'N', 'admin', '2024-04-02 13:41:27', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(418, 0, '有效', '0', 'Validity', NULL, 'default', 'N', 'admin', '2024-04-02 13:41:49', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(419, 1, '失效', '1', 'Validity', NULL, 'default', 'N', 'admin', '2024-04-02 13:41:58', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(420, 0, '主动公开', '0', 'disclosureWay', NULL, 'default', 'N', 'admin', '2024-04-02 13:42:19', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(421, 1, '依申请公开', '1', 'disclosureWay', NULL, 'default', 'N', 'admin', '2024-04-02 13:42:30', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(422, 2, '不公开', '2', 'disclosureWay', NULL, 'default', 'N', 'admin', '2024-04-02 13:42:39', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(423, 0, '单位审核公开', '0', 'approveSystem', NULL, 'default', 'N', 'admin', '2024-04-02 13:43:04', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(424, 1, '与其他单位共同审核公开', '1', 'approveSystem', NULL, 'default', 'N', 'admin', '2024-04-02 13:43:12', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(425, 0, '个人', '1', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:20:07', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(426, 1, '企业', '2', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:20:18', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(427, 2, '事业', '3', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:20:28', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(428, 3, '行政机关', '4', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:20:41', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(429, 4, '社会团体', '5', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:20:54', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(430, 5, '其他', '6', 'serverObjectClass', NULL, 'default', 'N', 'admin', '2024-04-02 14:21:04', '', NULL, NULL);

--国际化数据
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(297, 'zh-CN', 'MENU.NAME.5', '扩展');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(298, 'zh-CN', 'MENU.NAME.501', '信息公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(299, 'zh-CN', 'MENU.NAME.5001', '基础设置');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(300, 'zh-CN', 'MENU.NAME.5002', '基础样式');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(301, 'zh-CN', 'MENU.NAME.5003', '节点');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(302, 'zh-CN', 'MENU.NAME.5004', '组配分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(303, 'zh-CN', 'MENU.NAME.5005', '基础主题');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(304, 'zh-CN', 'MENU.NAME.5006', '发布机构');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(305, 'zh-CN', 'MENU.NAME.502', '扩展功能列表');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(306, 'en', 'MENU.NAME.502', '扩展功能列表');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(307, 'zh-CN', 'DICT.genreClassification', '体裁分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(308, 'en', 'DICT.genreClassification', '体裁分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(309, 'zh-CN', 'DICT.genreClass', '体裁分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(310, 'zh-CN', 'DICT.fivePublicClass', '五公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(311, 'en', 'DICT.fivePublicClass', '五公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(312, 'zh-CN', 'DICT.fiveInfoClass', '五公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(313, 'zh-CN', 'DICT.projectPublicClassification', '项目公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(314, 'en', 'DICT.projectPublicClassification', '项目公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(315, 'zh-CN', 'DICT.projectPublicClass', '项目公开分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(316, 'zh-CN', 'DICT.Validate', '有效性');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(317, 'en', 'DICT.Validate', '有效性');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(318, 'zh-CN', 'DICT.Validity', '有效性');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(319, 'zh-CN', 'DICT.disclosureMethod', '公开方式');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(320, 'en', 'DICT.disclosureMethod', '公开方式');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(321, 'zh-CN', 'DICT.disclosureWay', '公开方式');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(322, 'zh-CN', 'DICT.approveSys', '审核程序');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(323, 'en', 'DICT.approveSys', '审核程序');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(324, 'zh-CN', 'DICT.approveSystem', '审核程序');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(325, 'zh-CN', 'DICT.genreClass.1', '其他');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(326, 'zh-CN', 'DICT.genreClass.2', '命令');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(327, 'zh-CN', 'DICT.genreClass.3', '决定');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(328, 'zh-CN', 'DICT.genreClass.4', '公告');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(329, 'zh-CN', 'DICT.genreClass.5', '通告');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(330, 'zh-CN', 'DICT.genreClass.6', '通知');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(331, 'zh-CN', 'DICT.genreClass.7', '通报');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(332, 'zh-CN', 'DICT.genreClass.8', '议案');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(333, 'zh-CN', 'DICT.genreClass.9', '报告');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(334, 'zh-CN', 'DICT.genreClass.10', '请示');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(335, 'zh-CN', 'DICT.genreClass.11', '批复');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(336, 'zh-CN', 'DICT.genreClass.12', '意见');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(337, 'zh-CN', 'DICT.genreClass.13', '函');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(338, 'zh-CN', 'DICT.genreClass.14', ' 会议纪要');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(339, 'zh-CN', 'DICT.genreClass.15', '规范性文件');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(340, 'zh-CN', 'DICT.fiveInfoClass.1', '决策公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(341, 'zh-CN', 'DICT.fiveInfoClass.2', '管理公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(342, 'zh-CN', 'DICT.fiveInfoClass.3', '执行公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(343, 'zh-CN', 'DICT.fiveInfoClass.4', '服务公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(344, 'zh-CN', 'DICT.fiveInfoClass.5', '结果公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(345, 'zh-CN', 'DICT.Validity.0', '有效');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(346, 'zh-CN', 'DICT.Validity.1', '失效');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(347, 'zh-CN', 'DICT.disclosureWay.0', '主动公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(348, 'zh-CN', 'DICT.disclosureWay.1', '依申请公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(349, 'zh-CN', 'DICT.disclosureWay.2', '不公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(350, 'zh-CN', 'DICT.approveSystem.0', '单位审核公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(351, 'zh-CN', 'DICT.approveSystem.1', '与其他单位共同审核公开');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(352, 'zh-CN', 'DICT.serverObjectClassification', '服务对象分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(353, 'en', 'DICT.serverObjectClassification', '服务对象分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(354, 'zh-CN', 'DICT.serverObjectClass', '服务对象分类');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(355, 'zh-CN', 'DICT.serverObjectClass.1', '个人');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(356, 'zh-CN', 'DICT.serverObjectClass.2', '企业');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(357, 'zh-CN', 'DICT.serverObjectClass.3', '事业');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(358, 'zh-CN', 'DICT.serverObjectClass.4', '行政机关');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(359, 'zh-CN', 'DICT.serverObjectClass.5', '社会团体');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(360, 'zh-CN', 'DICT.serverObjectClass.6', '其他');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(361, 'zh-CN', 'MENU.NAME.533873913630789', '保存');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(362, 'zh-CN', 'MENU.NAME.533886939607109', '保存');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(363, 'zh-CN', 'MENU.NAME.534214155542597', '新增');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(364, 'zh-CN', 'MENU.NAME.534214257655877', '编辑');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(365, 'zh-CN', 'MENU.NAME.534214364819525', '新增');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(366, 'zh-CN', 'MENU.NAME.534214436245573', '编辑');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(367, 'zh-CN', 'MENU.NAME.534214557593669', '删除');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(368, 'zh-CN', 'MENU.NAME.534214689882181', '删除');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(369, 'zh-CN', 'MENU.NAME.534486844260421', '新增');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(370, 'zh-CN', 'MENU.NAME.534486906548293', '编辑');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(371, 'zh-CN', 'MENU.NAME.534487306338373', '删除');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(372, 'zh-CN', 'MENU.NAME.534540431908933', '新增');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(373, 'zh-CN', 'MENU.NAME.534540495020101', '编辑');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(374, 'zh-CN', 'MENU.NAME.534540551958597', '删除');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value) VALUES(375, 'en', 'MENU.NAME.502', '扩展功能列表');