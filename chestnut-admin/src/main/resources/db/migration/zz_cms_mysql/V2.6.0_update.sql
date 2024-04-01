ALTER TABLE cms_catalog ADD approve_flag char(1) DEFAULT 'N' NULL COMMENT '信息审核开关（Y：打开N：关闭）';
ALTER TABLE cms_catalog ADD approve_id bigint NULL COMMENT '流程ID';


-- ry_cms.cms_approve definition
DROP TABLE IF EXISTS `cms_approve`;
CREATE TABLE `cms_approve` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流程主键',
    `approve_name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
    `status` varchar(1) NOT NULL COMMENT '状态（0：启用 1：冻结）',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    `remark` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '流程备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程信息表';


-- ry_cms.cms_approve_node definition

CREATE TABLE `cms_approve_node` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `approve_id` bigint NOT NULL COMMENT '关联流程表主键',
    `node_name` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名称',
    `node_level` int NOT NULL COMMENT '对象流程级别',
    `node_type` int NOT NULL COMMENT '节点类型（0：开始节点1：审核节点2：结束节点）',
    `pass_ope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'Y' COMMENT '节点通过操作（Y：允许N：不允许）',
    `send_back_ope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '节点退回操作（Y：允许N：不允许）',
    `terminate_ope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '节点终止操作（Y：允许N：不允许）',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程具体步骤表';


-- ry_cms.cms_approve_node_detail definition

CREATE TABLE `cms_approve_node_detail` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `node_id` bigint NOT NULL COMMENT '节点ID',
    `catalog_id` bigint NOT NULL COMMENT '栏目ID',
    `object_type` int NOT NULL COMMENT '节点关联对象类型（0：用户1：角色）',
    `object_id` bigint NOT NULL COMMENT '节点关联对象ID',
    `edit_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '允许修改（Y：允许N：不允许）',
    `same_dept_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'N' COMMENT '同机构（Y：允许N：不允许）',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_by` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核节点关联站点或者栏目详情表';

-- ry_cms.cms_content_approve definition
DROP TABLE IF EXISTS `cms_content_approve`;
CREATE TABLE `cms_content_approve` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `content_id` bigint NOT NULL COMMENT '内容ID',
    `approve_id` bigint NOT NULL COMMENT '流程主键',
    `process_status` int NOT NULL COMMENT '处理状态（0：正在处理1：已退回2：申请退回3：处理完毕）',
    `process_result` int NOT NULL COMMENT '处理结果（0：同意1：不同意）',
    `remark` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '驳回原因',
    `version` int DEFAULT NULL COMMENT '乐观锁',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    `last_history_id` bigint NOT NULL COMMENT '当前审批详情ID',
    `deleted` tinyint NOT NULL DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=73 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批流程表';


-- ry_cms.cms_content_approve_history definition
DROP TABLE IF EXISTS `cms_content_approve_history`;
CREATE TABLE `cms_content_approve_history` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `content_id` bigint NOT NULL COMMENT '内容ID',
    `content_approve_id` bigint NOT NULL COMMENT '内容审批ID',
    `can_approve_user` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '允许审核用户ID集（逗号分隔）',
    `user_id` bigint DEFAULT NULL COMMENT '用户ID',
    `approve_level` int NOT NULL COMMENT '审批层级',
    `approve_operate` int DEFAULT NULL COMMENT '用户审批操作（0：申请1：退回2：通过3：终止4：重新申请）',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    `remark` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=91 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批历史记录表';


ALTER TABLE sys_role ADD COLUMN `site_id` bigint NULL COMMENT '站点ID';


INSERT INTO sys_dict_type
(dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time,
 remark)
VALUES (178, '工作流节点类型', 'ApproveNodeType', 'admin',
        '2024-02-10 22:05:01', '', NULL, NULL);
INSERT INTO sys_dict_type
(dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time,
 remark)
VALUES (179, '处理状态', 'processStatus', 'admin', '2024-02-26 16:48:27', '',
        NULL, NULL);
INSERT INTO sys_dict_type
(dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time,
 remark)
VALUES (180, '处理结果', 'processResult', 'admin', '2024-02-26 18:46:30', '',
        NULL, NULL);
INSERT INTO sys_dict_type
(dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time,
 remark)
VALUES (181, '节点操作', 'approveOperate', 'admin', '2024-02-28 17:57:01', '',
        NULL, NULL);

INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(182, '内容发布状态（黑色文字）', 'CMSContentPublishStatusBlack', 'admin', '2024-04-01 09:32:39', '', NULL, NULL);



INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (374, 0, '正在处理', '0', 'processStatus', NULL, 'success', 'N', 'admin',
        '2024-02-26 16:49:28', '', '2024-02-26 16:49:39', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (375, 1, '已退回', '1', 'processStatus', NULL, 'info', 'N', 'admin',
        '2024-02-26 16:49:58', '', '2024-02-26 16:50:36', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (376, 2, '申请退回', '2', 'processStatus', NULL, 'info', 'N', 'admin',
        '2024-02-26 16:50:26', '', '2024-02-26 16:50:41', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (377, 3, '处理完毕', '3', 'processStatus', NULL, 'default', 'N', 'admin',
        '2024-02-26 16:51:02', '', NULL, NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (378, 0, '同意', '0', 'processResult', NULL, 'default', 'N', 'admin',
        '2024-02-26 18:46:52', '', NULL, NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (379, 1, '不同意', '1', 'processResult', NULL, 'default', 'N', 'admin',
        '2024-02-26 18:47:08', '', NULL, NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (380, 0, '申请', '0', 'approveOperate', NULL, 'default', 'N', 'admin',
        '2024-02-28 17:57:52', '', '2024-02-28 18:03:43', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (381, 1, '退回', '1', 'approveOperate', NULL, 'default', 'N', 'admin',
        '2024-02-28 17:58:12', '', '2024-02-28 18:03:46', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (382, 2, '通过', '2', 'approveOperate', NULL, 'default', 'N', 'admin',
        '2024-02-28 17:58:29', '', '2024-02-28 18:03:49', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (383, 3, '终止', '3', 'approveOperate', NULL, 'default', 'N', 'admin',
        '2024-02-28 17:58:45', '', '2024-02-28 18:03:53', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (384, 4, '重新申请', '4', 'approveOperate', NULL, 'default', 'N',
        'admin', '2024-02-28 17:59:11', '', '2024-02-28 18:03:57', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (385, 5, '待处理', '5', 'approveOperate', NULL, 'default', 'N', 'admin',
        '2024-02-28 17:59:27', '', '2024-02-28 18:04:00', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (386, 0, '未申请', '3', 'CMSContentApporveStatus', NULL, 'primary', 'N',
        'admin', '2024-03-01 15:07:19', '', NULL, NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (387, 0, '开始节点', '0', 'ApproveNodeType', 'nodes-button bg-begin',
        'default', 'N', 'admin', '2024-02-10 22:24:25', '',
        '2024-02-21 13:59:02', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (388, 1, '审核节点', '1', 'ApproveNodeType', 'nodes-button', 'default',
        'N', 'admin', '2024-02-10 22:24:35', '', '2024-02-21 13:59:23', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (389, 2, '结束节点', '2', 'ApproveNodeType', 'nodes-button bg-end',
        'default', 'N', 'admin', '2024-02-10 22:24:56', '',
        '2024-02-21 13:59:41', NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (390, 1, '审核中', '0', 'CMSContentApproveStatus', NULL, NULL, 'N',
        '_system', '2024-02-22 19:13:15', '_system', '2024-03-01 15:02:11',
        NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (391, 2, '通过', '1', 'CMSContentApproveStatus', NULL, 'success', 'N',
        '_system', '2024-02-22 19:13:15', '_system', '2024-03-01 15:02:15',
        NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (392, 3, '未通过', '2', 'CMSContentApproveStatus', NULL, 'danger', 'N',
        '_system', '2024-02-22 19:13:15', '_system', '2024-03-01 15:02:19',
        NULL);
INSERT INTO sys_dict_data
(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class,
 is_default, create_by, create_time, update_by, update_time, remark)
VALUES (393, 0, '未申请', '3', 'CMSContentApproveStatus', NULL, 'warning', 'N',
        'admin', '2024-03-01 15:07:19', '', NULL, NULL);



INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(394, 1, '未发布', '0', 'CMSContentPublishStatusBlack', NULL, 'default', 'N', 'admin', '2024-04-01 09:33:04', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(395, 2, '已发布', '30', 'CMSContentPublishStatusBlack', NULL, 'default', 'N', 'admin', '2024-04-01 09:34:19', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(396, 3, '已撤稿', '40', 'CMSContentPublishStatusBlack', NULL, 'default', 'N', 'admin', '2024-04-01 09:34:32', '', NULL, NULL);
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES(397, 4, '已修改', '60', 'CMSContentPublishStatusBlack', NULL, 'default', 'N', 'admin', '2024-04-01 09:34:48', '', NULL, NULL);


INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES(517520435806277, '流程定义', 1, 0, 'approve', 'system/approve/index', NULL, 'N', 'Y', 'C', 'Y', '0', NULL, '#', 'admin', '2024-02-21 10:56:05', '', NULL, '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (402, '待办事项', 4, 2, 'todo', '', NULL, 'N', 'Y', 'M', 'Y', '0', '', '#', 'admin', '2023-11-21 15:05:59', 'admin', '2024-02-26 16:33:15', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4001, '我的信息', 402, 1, 'myInfo', 'cms/toDoList/myInfo/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:myContent:view', '#', 'admin', '2024-02-26 16:10:29', 'admin', '2024-02-26 19:04:58', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4002, '我的申请', 402, 2, 'myApply', 'cms/toDoList/myApply/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:myApplication:view', '#', 'admin', '2024-02-26 16:12:24', 'admin', '2024-02-26 19:05:03', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4003, '待办事宜', 402, 3, 'pending', 'cms/toDoList/pending/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:waitFromApprove:view', '#', 'admin', '2024-02-26 16:13:37', 'admin', '2024-02-26 19:05:10', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4004, '已办事宜', 402, 4, 'done', 'cms/toDoList/done/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:finish:view', '#', 'admin', '2024-02-26 16:14:31', 'admin', '2024-02-26 19:05:15', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4005, '管理事宜', 402, 5, 'manage', 'cms/toDoList/manage/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:management:view', '#', 'admin', '2024-03-07 15:18:32', 'admin', '2024-03-07 16:20:49', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4006, '退回事宜', 402, 6, 'sendBack', 'cms/toDoList/sendBack/list', NULL, 'N', 'Y', 'C', 'Y', '0',  'approve:return:view', '#', 'admin', '2024-02-26 19:00:46', 'admin',  '2024-02-26 19:07:43', '', 'M');