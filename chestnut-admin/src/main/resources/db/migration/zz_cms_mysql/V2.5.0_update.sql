CREATE TABLE `cms_file_download_record`
(
    `id`          bigint                                                       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `file_name`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件名称',
    `resource_id` bigint NOT NULL COMMENT '文件id',
    `ip`          varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT 'IP地址',
    `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
    `remark`      varchar(255)                                                  DEFAULT NULL COMMENT '备注',
    `create_by`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
    `update_by`   varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '修改人',
    `update_time` timestamp NULL DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1749256378816262147 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件下载记录表';

ALTER TABLE cms_resource_classification
    ADD COLUMN resource_regular_type CHAR(1) DEFAULT '0' COMMENT '固定分类 1=个人类别  2=其他类别 3=一级栏目',
    ADD COLUMN resource_type VARCHAR(100) COMMENT '文件类型',
    ADD COLUMN illustrate VARCHAR(100) COMMENT '说明';

ALTER TABLE cms_resource_classification MODIFY COLUMN sort BIGINT;

ALTER TABLE cms_resource
    ADD COLUMN resource_classification_id bigint COMMENT '文件所属类别',
    ADD COLUMN download bigint DEFAULT 0 COMMENT '资源的下载量',
    ADD COLUMN deleted tinyint DEFAULT 0 COMMENT '逻辑删除';

INSERT INTO `sys_menu` VALUES (403, '文档管理', 4, 3, 'file', 'cms/contentcore/resourceClass', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:file:view', '#', 'admin', '2023-11-21 15:06:51', 'admin', '2024-01-14 16:00:14', '', 'R');

INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (171, '内容搜索范围', 'CMSContentSearchRange', '_system',
        '2024-02-22 14:28:06', '_system',
        '2024-02-22 14:28:06', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (172, '内容审核状态', 'CMSContentApproveStatus', '_system',
        '2024-02-22 14:30:06', '_system',
        '2024-02-22 14:30:06', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (173, '内容发布状态', 'CMSContentPublishStatus', '_system',
        '2024-02-22 14:32:06', '_system',
        '2024-02-22 14:32:06', NULL);



INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (247, 'zh-CN', 'DICT.CMSContentSearchRange', '内容搜索范围');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (248, 'en', 'DICT.CMSContentSearchRange', 'Search Range');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (249, 'zh-CN', 'DICT.CMSContentApproveStatus', '内容审核状态');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (250, 'en', 'DICT.CMSContentApproveStatus', 'Apporve Status');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (251, 'zh-CN', 'DICT.CMSContentPublishStatus', '内容发布状态');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (252, 'en', 'DICT.CMSContentPublishStatus', 'Publish Status');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (253, 'zh-CN', 'DICT.CMSContentSearchRange.1', '标题');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (254, 'en', 'DICT.CMSContentSearchRange.1', 'title');


INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (255, 'zh-CN', 'DICT.CMSContentSearchRange.2', '作者');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (256, 'en', 'DICT.CMSContentSearchRange.2', 'author');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (257, 'zh-CN', 'DICT.CMSContentSearchRange.3', '来源');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (258, 'en', 'DICT.CMSContentSearchRange.3', 'source');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (259, 'zh-CN', 'DICT.CMSContentSearchRange.4', '录入人');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (260, 'en', 'DICT.CMSContentSearchRange.4', 'enteredBy');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (261, 'zh-CN', 'DICT.CMSContentSearchRange.5', '审核人');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (262, 'en', 'DICT.CMSContentSearchRange.5', 'reviewedBy');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (269, 'zh-CN', 'DICT.CMSContentPublishStatus.0', '未发布');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (270, 'en', 'DICT.CMSContentPublishStatus.0', 'draft');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (271, 'zh-CN', 'DICT.CMSContentPublishStatus.30', '已发布');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (272, 'en', 'DICT.CMSContentPublishStatus.30', 'published');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (273, 'zh-CN', 'DICT.CMSContentPublishStatus.40', '已撤稿');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (274, 'en', 'DICT.CMSContentPublishStatus.40', 'offLine');

INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (275, 'zh-CN', 'DICT.CMSContentPublishStatus.60', '已修改');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (276, 'en', 'DICT.CMSContentPublishStatus.60', 'editing');


INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (362, 1, '标题', '1', 'CMSContentSearchRange', NULL, NULL, 'N',
        '_system',
        '2024-02-22 14:28:06', '_system', '2024-02-22 19:13:14', '');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (363, 2, '作者', '2', 'CMSContentSearchRange', NULL, NULL, 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (364, 3, '来源', '3', 'CMSContentSearchRange', NULL, NULL, 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (365, 4, '录入人', '4', 'CMSContentSearchRange', NULL, NULL, 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (366, 5, '审核人', '5', 'CMSContentSearchRange', NULL, NULL, 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);



INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (370, 1, '未发布', '0', 'CMSContentPublishStatus', NULL, NULL, 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);

INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (371, 2, '已发布', '30', 'CMSContentPublishStatus', NULL, 'success', 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);

INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (372, 3, '已撤稿', '40', 'CMSContentPublishStatus', NULL, 'danger', 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);

INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (373, 4, '已修改', '60', 'CMSContentPublishStatus', NULL, 'warning', 'N',
        '_system',
        '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15', NULL);

