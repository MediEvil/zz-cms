-- MySQL dump 10.13  Distrib 8.0.34, for Win64 (x86_64)
--
-- Host:     Database: ry_cms
-- ------------------------------------------------------
-- Server version	8.0.34

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cms_approve_steps`
--

DROP TABLE IF EXISTS `cms_approve_steps`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_approve_steps` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `approve_id` bigint NOT NULL COMMENT '关联流程表主键',
  `object_type` int NOT NULL COMMENT '类型（0：用户1：角色）',
  `object_id` bigint NOT NULL COMMENT '对象ID（用户ID或角色ID）',
  `object_level` int NOT NULL COMMENT '对象流程级别',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程具体步骤表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cms_content_approve_history`
--

DROP TABLE IF EXISTS `cms_content_approve_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_content_approve_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content_id` bigint NOT NULL COMMENT '内容ID',
  `content_approve_id` bigint NOT NULL COMMENT '内容审批ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `approve_level` int NOT NULL COMMENT '审批层级',
  `approve_operate` int NOT NULL COMMENT '用户审批操作（0：审批通过1：审批驳回）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  `remark` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=81 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批历史记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cms_catalog_approve`
--

DROP TABLE IF EXISTS `cms_catalog_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_catalog_approve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `catalog_id` bigint NOT NULL COMMENT '栏目ID',
  `approve_id` bigint NOT NULL COMMENT '流程ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='栏目审批流程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cms_content_approve`
--

DROP TABLE IF EXISTS `cms_content_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_content_approve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `content_id` bigint NOT NULL COMMENT '内容ID',
  `approve_id` bigint NOT NULL COMMENT '流程主键',
  `status` int NOT NULL COMMENT '审批状态（0：待审批1：审批通过2：审批驳回）',
  `remark` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '驳回原因',
  `version` int DEFAULT NULL COMMENT '乐观锁',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  `approve_step` int NOT NULL COMMENT '当前阶段',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批流程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cms_approve`
--

DROP TABLE IF EXISTS `cms_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_approve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流程主键',
  `approve_name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
  `approve_level` int NOT NULL COMMENT '流程级别',
  `status` int NOT NULL COMMENT '状态（0：启用1：冻结）',
  `type` int NOT NULL COMMENT '类型（0：审批后立即发布1：审批后待发布）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cms_site_approve`
--

DROP TABLE IF EXISTS `cms_site_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_site_approve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `site_id` bigint NOT NULL COMMENT '站点ID',
  `approve_id` bigint NOT NULL COMMENT '流程ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_by` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='站点审批流程表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2023-11-02 13:41:29


-- 站点表添加IP字段，逻辑删除字段
ALTER TABLE cms_site ADD site_ip varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '站点ip';
ALTER TABLE cms_site ADD is_delete int DEFAULT 0 NULL COMMENT '逻辑删除（0：未删除1：已删除）';

-- cms_publishpipe表中，添加源文件夹路径字段，目标文件夹路径路径
ALTER TABLE cms_publishpipe ADD source_dir varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '源文件夹路径';
ALTER TABLE cms_publishpipe ADD dest_dir varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '目标文件夹路径';

-- sys-menu增加菜单属性
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(475046387515461, '审批流程', 0, 1, 'approve', NULL, NULL, 'N', 'Y', 'M', 'Y', '0', 'approve', 'clipboard', 'admin', '2023-10-24 10:28:44', 'admin', '2023-10-25 10:15:39', '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(475046974562373, '流程定义', 475046387515461, 1, 'process/definition', 'process/definition/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:define:view', 'cascader', 'admin', '2023-10-24 10:31:07', 'admin', '2023-10-30 16:20:40', '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(475047251263557, '待办事项', 475046387515461, 2, 'process/task', 'process/task/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:waitFromApprove:view', 'excel', 'admin', '2023-10-24 10:32:15', 'admin', '2023-10-30 16:20:49', '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(475047435132997, '历史流程', 475046387515461, 3, 'process/waitForApprove', 'process/waitForApprove/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:approveHistory:view', 'monitor', 'admin', '2023-10-24 10:33:00', 'admin', '2023-10-30 16:21:14', '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(477256751050821, '新增流程', 475046974562373, 0, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'approve:define:add', '#', 'admin', '2023-10-30 16:22:43', '', NULL, '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(477256996794437, '冻结流程', 475046974562373, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'approve:define:freeze', '#', 'admin', '2023-10-30 16:23:43', '', NULL, '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(477257087565893, '删除流程', 475046974562373, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'approve:define:delete', '#', 'admin', '2023-10-30 16:24:06', '', NULL, '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(477257238093893, '修改流程', 475046974562373, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'approve:define:edit', '#', 'admin', '2023-10-30 16:24:42', '', NULL, '');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES(477257594908741, '审批', 475047251263557, 0, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'approve:waitFromApprove:doApprove', '#', 'admin', '2023-10-30 16:26:10', '', NULL, '');


