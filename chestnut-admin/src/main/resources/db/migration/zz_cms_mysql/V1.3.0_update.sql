-- 公开索引号
alter table cms_content add public_index varchar(255) null comment '公开索引号';

-- 资源分类相关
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
