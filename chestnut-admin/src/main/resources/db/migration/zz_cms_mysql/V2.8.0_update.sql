INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value,
                           dict_type, css_class, list_class, is_default,
                           create_by, create_time, update_by, update_time,
                           remark)
VALUES (398, 1, '未发布', '20', 'CMSContentPublishStatus', NULL, 'info', 'N',
        '_system', '2024-02-22 19:13:15', '_system', '2024-02-22 19:13:15',
        NULL);

CREATE TABLE `sys_timed_task_record`
(
    `id`              bigint                             NOT NULL AUTO_INCREMENT COMMENT '定时任务主键',
    `content_id`      bigint                                                       DEFAULT NULL COMMENT '文章id',
    `content_title`   varchar(360) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '文章标题',
    `catalog_id`      bigint                                                       DEFAULT NULL COMMENT '栏目id',
    `catalog_name`    varchar(255) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '栏目名称',
    `site_id`         bigint                                                       DEFAULT NULL COMMENT '站点id',
    `site_name`       varchar(255) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '站点名称',
    `create_by`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `create_time`     datetime                                                     DEFAULT NULL COMMENT '创建时间',
    `generation_time` datetime                                                     DEFAULT NULL COMMENT '生成时间',
    `status`          char(1) COLLATE utf8mb4_general_ci NOT NULL                  DEFAULT '0' COMMENT '内容状态(0 进行中 1 失败 2 成功)',
    `deleted`         tinyint                                                      DEFAULT '0' COMMENT '逻辑删除',
    `type`            char(1) COLLATE utf8mb4_general_ci NOT NULL                  DEFAULT '0' COMMENT '储存类型(0 文章 1 栏目 2 站点)',
    `remark`          varchar(255) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '备注',
    `update_by`       varchar(100) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '更新者',
    `update_time`     datetime                                                     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1777865211092226050 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='发布记录表(记录进行中和失败)';