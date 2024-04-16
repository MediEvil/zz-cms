-- ----------------------------
-- 本文件为项目基础数据库结构，是本项目
-- 启动所需的最小需求。本文件内的数据库
-- 数据都是项目项目启动必须的，不可删除
-- todo: 目前只整理完原chestnutCMS，新加的功能需要修改后填充
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cc_comment
-- ----------------------------
DROP TABLE IF EXISTS `cc_comment`;
CREATE TABLE `cc_comment`(
    `comment_id`   bigint        NOT NULL COMMENT 'ID',
    `uid`          bigint        NOT NULL COMMENT '评论用户ID',
    `parent_id`    bigint        NOT NULL COMMENT '父级评论ID',
    `reply_uid`    bigint        NOT NULL COMMENT '回复用户ID',
    `reply_count`  int           NOT NULL COMMENT '回复数',
    `source_type`  varchar(20)   NOT NULL COMMENT '评论对象类型',
    `source_id`    varchar(64)   NOT NULL COMMENT '评论对象ID',
    `content`      varchar(2000) NOT NULL COMMENT '评论内容',
    `like_count`   int           NOT NULL COMMENT '评论点赞数',
    `audit_status` int           NOT NULL COMMENT '评论审核状态',
    `comment_time` datetime(0)   NOT NULL COMMENT '评论时间',
    `ip`           varchar(60)   NOT NULL COMMENT 'IP地址',
    `location`     varchar(100)  NULL DEFAULT NULL COMMENT '属地',
    `client_type`  varchar(20)   NULL DEFAULT NULL COMMENT '客户端类型',
    `user_agent`   varchar(255)  NULL DEFAULT NULL COMMENT 'User-Agent',
    `del_flag`     tinyint            DEFAULT 0,
    `deleted` tinyint DEFAULT 0,
    PRIMARY KEY (`comment_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_comment_like
-- ----------------------------
DROP TABLE IF EXISTS `cc_comment_like`;
CREATE TABLE `cc_comment_like`(
    `log_id`     bigint      NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `comment_id` bigint      NOT NULL COMMENT '评论ID',
    `uid`        bigint      NOT NULL COMMENT '点赞用户ID',
    `like_time`  datetime(0) NOT NULL COMMENT '点赞时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_error_prone_word
-- ----------------------------
DROP TABLE IF EXISTS `cc_error_prone_word`;
CREATE TABLE `cc_error_prone_word`(
    `word_id`      bigint       NOT NULL COMMENT '主键ID',
    `word`         varchar(255) NOT NULL COMMENT '词汇',
    `replace_word` varchar(255) NOT NULL COMMENT '替换词',
    `create_by`    varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`  datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`    varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`  datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`       varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_hot_word
-- ----------------------------
DROP TABLE IF EXISTS `cc_hot_word`;
CREATE TABLE `cc_hot_word`(
    `word_id`     bigint       NOT NULL COMMENT '主键ID',
    `group_id`    bigint       NOT NULL COMMENT '分组ID',
    `word`        varchar(255) NOT NULL COMMENT '词汇',
    `url`         varchar(255) NULL     DEFAULT NULL COMMENT '跳转链接',
    `url_target`  varchar(10)  NOT NULL COMMENT '跳转方式',
    `use_count`   int          NOT NULL DEFAULT 0 COMMENT '引用次数',
    `hit_count`   bigint       NOT NULL DEFAULT 0 COMMENT '点击次数',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL     DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL     DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_hot_word_group
-- ----------------------------
DROP TABLE IF EXISTS `cc_hot_word_group`;
CREATE TABLE `cc_hot_word_group`(
    `group_id`    bigint       NOT NULL,
    `name`        varchar(255) NOT NULL,
    `code`        varchar(50)  NOT NULL,
    `sort_flag`   bigint       NULL DEFAULT NULL,
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`group_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member
-- ----------------------------
DROP TABLE IF EXISTS `cc_member`;
CREATE TABLE `cc_member`(
    `member_id`       bigint       NOT NULL COMMENT ' ',
    `user_name`       varchar(30)  NOT NULL COMMENT '用户名',
    `password`        varchar(100) NULL DEFAULT NULL COMMENT '密码',
    `nick_name`       varchar(30)  NULL DEFAULT NULL COMMENT '昵称',
    `real_name`       varchar(30)  NULL DEFAULT NULL COMMENT '真实姓名',
    `avatar`          varchar(100) NULL DEFAULT NULL COMMENT '头像',
    `phone_number` varchar(20) NULL DEFAULT NULL COMMENT '手机号码',
    `email`           varchar(50)  NULL DEFAULT NULL COMMENT '邮箱',
    `birthday`        datetime(0)  NULL DEFAULT NULL COMMENT '出生日期',
    `status`          varchar(1)   NULL DEFAULT NULL COMMENT '状态',
    `source_type`     varchar(30)  NULL DEFAULT NULL COMMENT '来源类型',
    `source_id`       varchar(100) NULL DEFAULT NULL COMMENT '来源唯一标识',
    `last_login_ip`   varchar(128) NULL DEFAULT NULL COMMENT '最近登录IP',
    `last_login_time` datetime(0)  NULL DEFAULT NULL COMMENT '最近登录时间',
    `create_by`       varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`     datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`       varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`     datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`          varchar(500) NULL DEFAULT NULL COMMENT '备注',
    `slogan`          varchar(255),
    `description`     varchar(500),
    `cover`           varchar(100),
    PRIMARY KEY (`member_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member_favorites
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_favorites`;
CREATE TABLE `cc_member_favorites`(
    `log_id`      bigint       NOT NULL,
    `member_id`   bigint       NOT NULL COMMENT '会员ID',
    `data_type`   varchar(100) NOT NULL COMMENT '收藏数据类型',
    `data_id`     bigint       NOT NULL COMMENT '收藏数据ID',
    `create_time` datetime     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member_like
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_like`;
CREATE TABLE `cc_member_like`(
    `log_id`      bigint       NOT NULL,
    `member_id`   bigint       NOT NULL COMMENT '会员ID',
    `data_type`   varchar(100) NOT NULL COMMENT '点赞数据类型',
    `data_id`     bigint       NOT NULL COMMENT '点赞数据ID',
    `create_time` datetime     NOT NULL COMMENT '创建时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member_follow
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_follow`;
CREATE TABLE `cc_member_follow`(
    `log_id`           bigint NOT NULL,
    `member_id`        bigint NOT NULL COMMENT '会员ID',
    `follow_member_id` bigint NOT NULL COMMENT '关注的会员ID',
    PRIMARY KEY (`log_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member_stat_data
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_stat_data`;
CREATE TABLE `cc_member_stat_data`(
    `member_id`   bigint NOT NULL COMMENT '会员ID',
    `int_value1`  int    NOT NULL DEFAULT '0',
    `int_value2`  int    NOT NULL DEFAULT '0',
    `int_value3`  int    NOT NULL DEFAULT '0',
    `int_value4`  int    NOT NULL DEFAULT '0',
    `int_value5`  int    NOT NULL DEFAULT '0',
    `int_value6`  int    NOT NULL DEFAULT '0',
    `int_value7`  int    NOT NULL DEFAULT '0',
    `int_value8`  int    NOT NULL DEFAULT '0',
    `int_value9`  int    NOT NULL DEFAULT '0',
    `int_value10` int    NOT NULL DEFAULT '0',
    `int_value11` int    NOT NULL DEFAULT '0',
    `int_value12` int    NOT NULL DEFAULT '0',
    `int_value13` int    NOT NULL DEFAULT '0',
    `int_value14` int    NOT NULL DEFAULT '0',
    `int_value15` int    NOT NULL DEFAULT '0',
    `int_value16` int    NOT NULL DEFAULT '0',
    `int_value17` int    NOT NULL DEFAULT '0',
    `int_value18` int    NOT NULL DEFAULT '0',
    `int_value19` int    NOT NULL DEFAULT '0',
    `int_value20` int    NOT NULL DEFAULT '0',
    PRIMARY KEY (`member_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_member_exp_config
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_exp_config`;
CREATE TABLE `cc_member_exp_config`(
    `config_id`   bigint       NOT NULL,
    `op_type`     varchar(50)  NOT NULL COMMENT '操作项唯一标识',
    `level_type`  varchar(20)  NOT NULL COMMENT '等级类型',
    `exp`         int          NOT NULL COMMENT '经验值',
    `day_limit`   int          NOT NULL COMMENT '每日经验值生效次数上限',
    `total_limit` int          NOT NULL COMMENT '总经验值生效次数上限',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_member_exp_log
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_exp_log`;
CREATE TABLE `cc_member_exp_log`(
    `log_id`      bigint      NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `member_id`   bigint      NOT NULL COMMENT '会员ID',
    `op_type`     varchar(50) NOT NULL COMMENT '操作项唯一标识',
    `level_type`  varchar(30) NOT NULL COMMENT '等级类型',
    `change_exp`  int         NOT NULL COMMENT '变更经验值',
    `level`       int         NOT NULL COMMENT '变更后等级',
    `exp`         int         NOT NULL COMMENT '变更后经验值',
    `day_limit`   int         NOT NULL COMMENT '当前日上限',
    `total_limit` int         NOT NULL COMMENT '当前总上限',
    `log_time`    datetime(0) NULL DEFAULT NULL COMMENT '日志时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_member_level
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_level`;
CREATE TABLE `cc_member_level`(
    `data_id`    bigint      NOT NULL,
    `member_id`  bigint      NOT NULL COMMENT '会员ID',
    `level_type` varchar(30) NOT NULL COMMENT '等级类型',
    `level`      int         NOT NULL COMMENT '当前等级',
    `exp`        bigint      NOT NULL COMMENT '当前经验值',
    PRIMARY KEY (`data_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_member_level_config
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_level_config`;
CREATE TABLE `cc_member_level_config`(
    `config_id`     bigint       NOT NULL,
    `level_type`    varchar(30)  NOT NULL COMMENT '等级类型',
    `level`         int          NOT NULL COMMENT '等级',
    `name`          varchar(30)  NULL DEFAULT NULL COMMENT '等级名称',
    `icon`          varchar(100) NULL DEFAULT NULL COMMENT '等级图标',
    `next_need_exp` bigint       NOT NULL COMMENT '升级到下一等级需要的经验值',
    `create_by`     varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`   datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`     varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`   datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`        varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_member_signin_log
-- ----------------------------
DROP TABLE IF EXISTS `cc_member_signin_log`;
CREATE TABLE `cc_member_signin_log`(
    `log_id`      bigint      NOT NULL AUTO_INCREMENT COMMENT '日志主键ID',
    `member_id`   bigint      NOT NULL COMMENT '会员ID',
    `sign_in_key` int         NOT NULL COMMENT '签到日志唯一标识，格式：yyyyMMdd',
    `log_time`    datetime(0) NOT NULL COMMENT '签到时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_sensitive_word
-- ----------------------------
DROP TABLE IF EXISTS `cc_sensitive_word`;
CREATE TABLE `cc_sensitive_word`(
    `word_id`      bigint       NOT NULL COMMENT '主键ID',
    `type`         varchar(5)   NOT NULL COMMENT '类型：BLACK=敏感词，WHITE=白名单',
    `word`         varchar(255) NOT NULL COMMENT '词汇',
    `replace_word` varchar(255) NULL DEFAULT NULL COMMENT '替换词',
    `create_by`    varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`  datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`    varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`  datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`       varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_tag_word
-- ----------------------------
DROP TABLE IF EXISTS `cc_tag_word`;
CREATE TABLE `cc_tag_word`(
    `word_id`     bigint       NOT NULL COMMENT '主键ID',
    `group_id`    bigint       NOT NULL COMMENT '分组ID',
    `word`        varchar(255) NOT NULL COMMENT '词汇',
    `logo`        varchar(255) NULL     DEFAULT NULL COMMENT '跳转链接',
    `use_count`   int          NOT NULL DEFAULT 0 COMMENT '引用次数',
    `hit_count`   bigint       NOT NULL DEFAULT 0 COMMENT '点击次数',
    `sort_flag`   bigint       NOT NULL COMMENT '排序标识',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL     DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL     DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_tag_word_group
-- ----------------------------
DROP TABLE IF EXISTS `cc_tag_word_group`;
CREATE TABLE `cc_tag_word_group`(
    `group_id`    bigint       NOT NULL COMMENT '主键ID',
    `parent_id`   bigint       NOT NULL COMMENT '父级ID',
    `name`        varchar(255) NOT NULL COMMENT '名称',
    `code`        varchar(50)  NOT NULL COMMENT '唯一编码',
    `logo`        varchar(255) NULL DEFAULT NULL COMMENT '图片',
    `sort_flag`   bigint       NULL DEFAULT NULL COMMENT '排序标识',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`group_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_vote
-- ----------------------------
DROP TABLE IF EXISTS `cc_vote`;
CREATE TABLE `cc_vote`(
    `vote_id`     bigint       NOT NULL COMMENT 'ID',
    `code`        varchar(20)  NOT NULL COMMENT '编码，唯一标识',
    `title`       varchar(255) NOT NULL COMMENT '标题',
    `start_time`  datetime(0)  NOT NULL COMMENT '开始时间',
    `end_time`    datetime(0)  NOT NULL COMMENT '结束时间',
    `user_type`   varchar(20)  NOT NULL COMMENT '用户类型',
    `day_limit`   int          NOT NULL COMMENT '日上限',
    `total_limit` int          NOT NULL COMMENT '总上限',
    `status`      varchar(20)  NOT NULL COMMENT '状态',
    `view_type`   varchar(20)  NOT NULL COMMENT '结果查看方式',
    `total`       int          NOT NULL COMMENT '总参与人数',
    `source`      varchar(100) NULL DEFAULT NULL COMMENT '来源归属标识',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`vote_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_vote_item
-- ----------------------------
DROP TABLE IF EXISTS `cc_vote_item`;
CREATE TABLE `cc_vote_item`(
    `item_id`     bigint       NOT NULL COMMENT 'ID',
    `vote_id`     bigint       NOT NULL COMMENT '归属调查投票ID',
    `subject_id`  bigint       NOT NULL COMMENT '归属主题ID',
    `type`        varchar(20)  NOT NULL COMMENT '类型（文字、图片）',
    `content`     varchar(255) NULL DEFAULT NULL COMMENT '选项内容',
    `description` varchar(255) NULL DEFAULT NULL COMMENT '选项描述',
    `sort_flag`   int          NOT NULL COMMENT '排序标识',
    `total`       int          NOT NULL COMMENT '票数',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`item_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cc_vote_log
-- ----------------------------
DROP TABLE IF EXISTS `cc_vote_log`;
CREATE TABLE `cc_vote_log`
(
    `log_id`     bigint        NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `vote_id`    bigint        NOT NULL COMMENT '调查投票ID',
    `user_type`  varchar(20)   NOT NULL COMMENT '投票人类型',
    `user_id`    varchar(100)  NOT NULL COMMENT '投票人唯一标识',
    `result`     varchar(1000) NOT NULL COMMENT '投票结果（格式：<subjectId, itemId|inputText>）',
    `log_time`   datetime(0)   NOT NULL COMMENT '日志记录时间',
    `ip`         varchar(100)  NULL DEFAULT NULL COMMENT '来源IP',
    `user_agent` varchar(255)  NULL DEFAULT NULL COMMENT '来源UA',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cc_vote_subject
-- ----------------------------
DROP TABLE IF EXISTS `cc_vote_subject`;
CREATE TABLE `cc_vote_subject`(
    `subject_id`  bigint       NOT NULL COMMENT 'ID',
    `vote_id`     bigint       NOT NULL COMMENT '归属调查投票ID',
    `type`        varchar(20)  NOT NULL COMMENT '类型（单选、多选、输入）',
    `title`       varchar(255) NOT NULL COMMENT '标题',
    `sort_flag`   int          NOT NULL COMMENT '排序值',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`subject_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_ad_click_log
-- ----------------------------
DROP TABLE IF EXISTS `cms_ad_click_log`;
CREATE TABLE `cms_ad_click_log`(
    `log_id`      bigint AUTO_INCREMENT NOT NULL COMMENT 'ID',
    `site_id`     bigint                NOT NULL COMMENT '所属站点ID',
    `ad_id`       bigint                NOT NULL COMMENT '广告ID',
    `host`        varchar(255)          NULL DEFAULT NULL COMMENT '请求域',
    `ip`          varchar(255)          NULL DEFAULT NULL COMMENT 'IP地址',
    `address`     varchar(255)          NULL DEFAULT NULL COMMENT 'IP所属地区',
    `referer`     varchar(255)          NULL DEFAULT NULL COMMENT '来源地址',
    `browser`     varchar(255)          NULL DEFAULT NULL COMMENT '浏览器类型',
    `user_agent`  varchar(255)          NULL DEFAULT NULL COMMENT 'UserAgent',
    `os`          varchar(255)          NULL DEFAULT NULL COMMENT '操作系统',
    `device_type` varchar(255)          NULL DEFAULT NULL COMMENT '设备类型',
    `locale`      varchar(255)          NULL DEFAULT NULL COMMENT '语言',
    `evt_time`    datetime(0)           NULL DEFAULT NULL COMMENT '事件发生时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_ad_hour_stat
-- ----------------------------
DROP TABLE IF EXISTS `cms_ad_hour_stat`;
CREATE TABLE `cms_ad_hour_stat`(
    `stat_id`          bigint AUTO_INCREMENT NOT NULL,
    `site_id`          bigint                NULL DEFAULT NULL,
    `hour`             varchar(10)           NOT NULL,
    `advertisement_id` bigint                NOT NULL,
    `click`            bigint                NOT NULL,
    `view`             bigint                NOT NULL,
    PRIMARY KEY (`stat_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_ad_view_log
-- ----------------------------
DROP TABLE IF EXISTS `cms_ad_view_log`;
CREATE TABLE `cms_ad_view_log`(
    `log_id`      bigint       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `site_id`     bigint       NOT NULL COMMENT '所属站点ID',
    `ad_id`       bigint       NOT NULL COMMENT '广告ID',
    `host`        varchar(255) NULL DEFAULT NULL COMMENT '请求域',
    `ip`          varchar(255) NULL DEFAULT NULL COMMENT 'IP地址',
    `address`     varchar(255) NULL DEFAULT NULL COMMENT 'IP所属地区',
    `referer`     varchar(255) NULL DEFAULT NULL COMMENT '来源地址',
    `browser`     varchar(255) NULL DEFAULT NULL COMMENT '浏览器类型',
    `user_agent`  varchar(255) NULL DEFAULT NULL COMMENT 'UserAgent',
    `os`          varchar(255) NULL DEFAULT NULL COMMENT '操作系统',
    `device_type` varchar(255) NULL DEFAULT NULL COMMENT '设备类型',
    `locale`      varchar(255) NULL DEFAULT NULL COMMENT '语言',
    `evt_time`    datetime(0)  NULL DEFAULT NULL COMMENT '事件发生时间',
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_advertisement
-- ----------------------------
DROP TABLE IF EXISTS `cms_advertisement`;
CREATE TABLE `cms_advertisement`(
    `advertisement_id` bigint       NOT NULL COMMENT 'ID',
    `site_id`          bigint       NOT NULL COMMENT '所属站点ID',
    `ad_space_id`      bigint       NOT NULL COMMENT '所属广告位ID',
    `type`             varchar(20)  NOT NULL COMMENT '类型',
    `name`             varchar(255) NOT NULL COMMENT '名称',
    `weight`           int          NOT NULL COMMENT '权重',
    `keywords`         varchar(255) NULL DEFAULT NULL COMMENT '关键词',
    `state`            varchar(1)   NOT NULL COMMENT '状态（0=正常，1=停用）',
    `online_date`      datetime(0)  NOT NULL COMMENT '上线时间',
    `offline_date`     datetime(0)  NOT NULL COMMENT '下线时间',
    `redirect_url`     varchar(255) NULL DEFAULT NULL COMMENT '跳转地址',
    `resource_path`    varchar(255) NULL DEFAULT NULL COMMENT '素材地址',
    `create_by`        varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`      datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`        varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`      datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`           varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`advertisement_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_article_detail
-- ----------------------------
DROP TABLE IF EXISTS `cms_article_detail`;
CREATE TABLE `cms_article_detail`(
    `content_id`            bigint        NOT NULL COMMENT 'ID',
    `site_id`               bigint        NULL     DEFAULT NULL,
    `content_html`          longtext      NOT NULL COMMENT '文章正文（json格式）',
    `content_json`          longtext      NULL COMMENT '文章正文（html格式）',
    `page_titles`           varchar(1500) NULL     DEFAULT NULL COMMENT '分页标题',
    `download_remote_image` varchar(1)    NOT NULL DEFAULT '0' COMMENT '是否下载远程图片',
    `deleted`               tinyint       NOT NULL DEFAULT 0,
    PRIMARY KEY (`content_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_audio
-- ----------------------------
DROP TABLE IF EXISTS `cms_audio`;
CREATE TABLE `cms_audio`(
    `audio_id`      bigint       NOT NULL COMMENT 'ID',
    `content_id`    bigint       NOT NULL COMMENT '所属内容ID',
    `site_id`       bigint       NOT NULL COMMENT '所属站点ID',
    `title`         varchar(100) NOT NULL COMMENT '音频标题',
    `author`        varchar(50)  NULL DEFAULT NULL COMMENT '作者',
    `description`   varchar(255) NULL DEFAULT NULL COMMENT '简介',
    `type`          varchar(10)  NULL DEFAULT NULL,
    `path`          varchar(255) NOT NULL COMMENT '音频文件路径',
    `file_size`     bigint       NULL DEFAULT NULL,
    `format`        varchar(20)  NULL DEFAULT NULL,
    `duration`      bigint       NULL DEFAULT NULL,
    `decoder`       varchar(20)  NULL DEFAULT NULL COMMENT '编码方式',
    `channels`      int          NULL DEFAULT NULL,
    `bit_rate`      int          NULL DEFAULT NULL,
    `sampling_rate` int          NULL DEFAULT NULL,
    `sort_flag`     int          NOT NULL COMMENT '排序字段',
    `create_by`     varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`   datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`     varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`   datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`        varchar(255) NULL DEFAULT NULL COMMENT '备注',
    `deleted`       tinyint      NULL DEFAULT 0,
    PRIMARY KEY (`audio_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_block
-- ----------------------------
DROP TABLE IF EXISTS `cms_block`;
CREATE TABLE `cms_block`(
    `block_id`          bigint       NOT NULL COMMENT 'ID',
    `site_id`           bigint       NOT NULL COMMENT '所属站点ID',
    `catalog_id`        bigint       NOT NULL DEFAULT 0 COMMENT '所属栏目ID',
    `block_type`        varchar(20)  NOT NULL COMMENT '区块类型',
    `name`              varchar(255) NOT NULL COMMENT '区块名称',
    `code`              varchar(50)  NOT NULL COMMENT '区块编码，站内唯一标识',
    `state`             int          NOT NULL COMMENT '状态',
    `publish_pipe_code` varchar(50)  NOT NULL COMMENT '发布通道编码',
    `template`          varchar(255) NULL     DEFAULT NULL COMMENT '模板',
    `path`              varchar(255) NOT NULL COMMENT '发布目录',
    `create_by`         varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`       datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`         varchar(50)  NULL     DEFAULT NULL COMMENT '最后修改人',
    `update_time`       datetime(0)  NULL     DEFAULT NULL COMMENT '最后修改时间',
    `remark`            varchar(255) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`block_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_catalog
-- ----------------------------
DROP TABLE IF EXISTS `cms_catalog`;
-- ry_cms.cms_catalog definition

CREATE TABLE `cms_catalog`
(
    `catalog_id`                  bigint                                  NOT NULL COMMENT '主键ID',
    `site_id`                     bigint                                  NOT NULL COMMENT '站点ID',
    `parent_id`                   bigint                                                   DEFAULT NULL COMMENT '父级栏目ID',
    `name`                        varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '栏目名称',
    `logo`                        varchar(255) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '栏目引导图',
    `alias`                       varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '栏目别名',
    `description`                 varchar(255) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '栏目简介',
    `ancestors`                   varchar(500) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '栏目祖级IDs',
    `dept_code`                   varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '所属部门编码',
    `catalog_type`                varchar(50) COLLATE utf8mb4_general_ci  NOT NULL COMMENT '栏目类型',
    `path`                        varchar(50) COLLATE utf8mb4_general_ci  NOT NULL COMMENT '站点路径',
    `redirect_url`                varchar(255) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '标题栏目跳转地址',
    `static_flag`                 char(1) COLLATE utf8mb4_general_ci      NOT NULL         DEFAULT '1' COMMENT '是否生成静态页面',
    `visible_flag`                char(1) COLLATE utf8mb4_general_ci      NOT NULL         DEFAULT '1' COMMENT '栏目是否可见',
    `sort_flag`                   bigint                                  NOT NULL COMMENT '排序字段',
    `index_template`              varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '栏目首页模板',
    `index_file_name`             varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '栏目首页命名',
    `list_template`               varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '列表页模板',
    `list_name_rule`              varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '列表页命名规则',
    `detail_template`             varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '详情页模板',
    `detail_name_rule`            varchar(100) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '详情页命名规则',
    `tree_level`                  int                                     NOT NULL COMMENT '栏目层级',
    `child_count`                 int                                     NOT NULL COMMENT '子栏目数',
    `content_count`               int                                     NOT NULL COMMENT '内容数量',
    `status`                      char(1) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '状态',
    `hit_count`                   int                                                      DEFAULT NULL COMMENT '点击量',
    `seo_keywords`                varchar(400) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT 'SEO关键词',
    `seo_description`             varchar(1000) COLLATE utf8mb4_general_ci                 DEFAULT NULL COMMENT 'SEO描述',
    `seo_title`                   varchar(200) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT 'SEO标题',
    `publish_pipe_props`          mediumtext COLLATE utf8mb4_general_ci COMMENT '发布平台属性',
    `config_props`                varchar(2000) COLLATE utf8mb4_general_ci                 DEFAULT NULL COMMENT '扩展配置',
    `create_by`                   varchar(50) COLLATE utf8mb4_general_ci  NOT NULL COMMENT '创建人',
    `create_time`                 datetime                                NOT NULL COMMENT '创建时间',
    `update_by`                   varchar(50) COLLATE utf8mb4_general_ci                   DEFAULT NULL COMMENT '最后修改人',
    `update_time`                 datetime                                                 DEFAULT NULL COMMENT '最后修改时间',
    `remark`                      varchar(255) COLLATE utf8mb4_general_ci                  DEFAULT NULL COMMENT '备注',
    `publish_date`                datetime                                                 DEFAULT NULL COMMENT '发布时间',
    `enable_flag`                 char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '栏目是否启用，Y-启用、N-禁用',
    `publish_type`                tinyint                                                  DEFAULT NULL COMMENT '栏目下的信息发布类型，0-立即发布、1-定时发布、2-手工发布',
    `sync_type`                   tinyint                                                  DEFAULT NULL COMMENT '信息同步时,同步的方式,要审核的栏目才有此选项，0-录入时同步、1-审核时发布',
    `unapproved_item_audit_type`  tinyint                                                  DEFAULT NULL COMMENT '同步过来的未审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过',
    `approved_item_audit_type`    tinyint                                                  DEFAULT NULL COMMENT '同步过来的已审核信息是否需要进行再次审核，0-不需要、1-申请审核、2-直接通过',
    `information_disclosure_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '栏目是否开启信息公开，Y-开启、N-关闭',
    `index_code`                  tinyint                                                  DEFAULT NULL COMMENT '索引号规则，0-国标、1-其他',
    `approve_flag`                char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '信息审核开关（Y：打开N：关闭）',
    `approve_id`                  bigint                                                   DEFAULT NULL COMMENT '流程ID',
    `disclosure_group_class_id` bigint DEFAULT NULL COMMENT '信息公开组配分类id',
    `disclosure_group_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开组配分类名称',
    `disclosure_node_id` bigint DEFAULT NULL COMMENT '信息公开节点id',
    `disclosure_node_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开节点名称',
    `information_disclosure_five_public_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '栏目是否开启信息公开五公开分类，Y-开启、N-关闭',
    `information_disclosure_project_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '栏目是否开启信息公开项目公开分类，Y-开启、N-关闭',
    `information_disclosure_standard_code_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '栏目是否开启信息公开规范性文件登记号，Y-开启、N-关闭',
    `information_disclosure_validity_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'N' COMMENT '栏目是否开启信息公开有效性，Y-开启、N-关闭',
    `disclosure_group_jump_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '栏目是否开启默认组配跳转（Y：打开N：关闭）',
    PRIMARY KEY (`catalog_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;
-- ----------------------------
-- Table structure for cms_cfd_default
-- ----------------------------
DROP TABLE IF EXISTS `cms_cfd_default`;
CREATE TABLE `cms_cfd_default`  (
    `data_id` bigint NOT NULL COMMENT '数据主键ID',
    `model_id` bigint NOT NULL COMMENT '自定义表单ID（元数据模型ID）',
    `site_id` bigint NOT NULL COMMENT '所属站点ID',
    `client_ip` varchar(64) NOT NULL COMMENT 'IP',
    `uuid` varchar(128) NOT NULL COMMENT '用户唯一标识（浏览器指纹、会员ID）',
    `create_time` datetime(0) NOT NULL COMMENT '创建时间',
    `short_text1` varchar(50) NULL DEFAULT NULL,
    `short_text2` varchar(50) NULL DEFAULT NULL,
    `short_text3` varchar(50) NULL DEFAULT NULL,
    `short_text4` varchar(50) NULL DEFAULT NULL,
    `short_text5` varchar(50) NULL DEFAULT NULL,
    `short_text6` varchar(50) NULL DEFAULT NULL,
    `short_text7` varchar(50) NULL DEFAULT NULL,
    `short_text8` varchar(50) NULL DEFAULT NULL,
    `short_text9` varchar(50) NULL DEFAULT NULL,
    `short_text10` varchar(50) NULL DEFAULT NULL,
    `short_text11` varchar(50) NULL DEFAULT NULL,
    `short_text12` varchar(50) NULL DEFAULT NULL,
    `short_text13` varchar(50) NULL DEFAULT NULL,
    `short_text14` varchar(50) NULL DEFAULT NULL,
    `short_text15` varchar(50) NULL DEFAULT NULL,
    `short_text16` varchar(50) NULL DEFAULT NULL,
    `short_text17` varchar(50) NULL DEFAULT NULL,
    `short_text18` varchar(50) NULL DEFAULT NULL,
    `short_text19` varchar(50) NULL DEFAULT NULL,
    `short_text20` varchar(50) NULL DEFAULT NULL,
    `short_text21` varchar(50) NULL DEFAULT NULL,
    `short_text22` varchar(50) NULL DEFAULT NULL,
    `short_text23` varchar(50) NULL DEFAULT NULL,
    `short_text24` varchar(50) NULL DEFAULT NULL,
    `short_text25` varchar(50) NULL DEFAULT NULL,
    `medium_text1` varchar(200) NULL DEFAULT NULL,
    `medium_text2` varchar(200) NULL DEFAULT NULL,
    `medium_text3` varchar(200) NULL DEFAULT NULL,
    `medium_text4` varchar(200) NULL DEFAULT NULL,
    `medium_text5` varchar(200) NULL DEFAULT NULL,
    `medium_text6` varchar(200) NULL DEFAULT NULL,
    `medium_text7` varchar(200) NULL DEFAULT NULL,
    `medium_text8` varchar(200) NULL DEFAULT NULL,
    `medium_text9` varchar(200) NULL DEFAULT NULL,
    `medium_text10` varchar(200) NULL DEFAULT NULL,
    `medium_text11` varchar(200) NULL DEFAULT NULL,
    `medium_text12` varchar(200) NULL DEFAULT NULL,
    `medium_text13` varchar(200) NULL DEFAULT NULL,
    `medium_text14` varchar(200) NULL DEFAULT NULL,
    `medium_text15` varchar(200) NULL DEFAULT NULL,
    `medium_text16` varchar(200) NULL DEFAULT NULL,
    `medium_text17` varchar(200) NULL DEFAULT NULL,
    `medium_text18` varchar(200) NULL DEFAULT NULL,
    `medium_text19` varchar(200) NULL DEFAULT NULL,
    `medium_text20` varchar(200) NULL DEFAULT NULL,
    `medium_text21` varchar(200) NULL DEFAULT NULL,
    `medium_text22` varchar(200) NULL DEFAULT NULL,
    `medium_text23` varchar(200) NULL DEFAULT NULL,
    `medium_text24` varchar(200) NULL DEFAULT NULL,
    `medium_text25` varchar(200) NULL DEFAULT NULL,
    `large_text1` varchar(2000) NULL DEFAULT NULL,
    `large_text2` varchar(2000) NULL DEFAULT NULL,
    `large_text3` varchar(2000) NULL DEFAULT NULL,
    `large_text4` varchar(2000) NULL DEFAULT NULL,
    `clob_text1` mediumtext NULL,
    `long1` bigint NULL DEFAULT NULL,
    `long2` bigint NULL DEFAULT NULL,
    `long3` bigint NULL DEFAULT NULL,
    `long4` bigint NULL DEFAULT NULL,
    `long5` bigint NULL DEFAULT NULL,
    `long6` bigint NULL DEFAULT NULL,
    `long7` bigint NULL DEFAULT NULL,
    `long8` bigint NULL DEFAULT NULL,
    `long9` bigint NULL DEFAULT NULL,
    `long10` bigint NULL DEFAULT NULL,
    `double1` double(255, 0) NULL DEFAULT NULL,
    `double2` double(255, 0) NULL DEFAULT NULL,
    `double3` double(255, 0) NULL DEFAULT NULL,
    `double4` double(255, 0) NULL DEFAULT NULL,
    `double5` double(255, 0) NULL DEFAULT NULL,
    `double6` double(255, 0) NULL DEFAULT NULL,
    `double7` double(255, 0) NULL DEFAULT NULL,
    `double8` double(255, 0) NULL DEFAULT NULL,
    `double9` double(255, 0) NULL DEFAULT NULL,
    `double10` double(255, 0) NULL DEFAULT NULL,
    `datetime1` datetime(0) NULL DEFAULT NULL,
    `datetime2` datetime(0) NULL DEFAULT NULL,
    `datetime3` datetime(0) NULL DEFAULT NULL,
    `datetime4` datetime(0) NULL DEFAULT NULL,
    `datetime5` datetime(0) NULL DEFAULT NULL,
    `datetime6` datetime(0) NULL DEFAULT NULL,
    `datetime7` datetime(0) NULL DEFAULT NULL,
    `datetime8` datetime(0) NULL DEFAULT NULL,
    `datetime9` datetime(0) NULL DEFAULT NULL,
    `datetime10` datetime(0) NULL DEFAULT NULL,
    PRIMARY KEY (`data_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_content
-- ----------------------------
DROP TABLE IF EXISTS `cms_content`;
-- ry_cms.cms_content definition
CREATE TABLE `cms_content`
(
    `content_id`                  bigint                                  NOT NULL COMMENT '主键ID',
    `site_id`                     bigint                                  NOT NULL COMMENT '所属站点ID',
    `catalog_id`                  bigint                                  NOT NULL COMMENT '所属栏目ID',
    `catalog_ancestors`           varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '所属栏目祖级IDs',
    `top_catalog`                 bigint                                  NOT NULL COMMENT '所属顶级栏目ID',
    `dept_id`                     bigint                                                        DEFAULT NULL COMMENT '部门ID',
    `dept_code`                   varchar(100) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '部门编码',
    `content_type`                varchar(20) COLLATE utf8mb4_general_ci  NOT NULL COMMENT '内容类型',
    `title`                       varchar(360) COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
    `sub_title`                   varchar(180) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '副标题',
    `short_title`                 varchar(180) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '短标题',
    `title_style`                 varchar(100) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '标题样式',
    `logo`                        varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '引导图',
    `source`                      varchar(100) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '来源',
    `source_url`                  varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '来源URL',
    `original`                    char(1) COLLATE utf8mb4_general_ci      NOT NULL              DEFAULT '0' COMMENT '是否原创（Y=是，N=否）',
    `author`                      varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '作者',
    `editor`                      varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '编辑',
    `summary`                     varchar(500) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '摘要',
    `static_path`                 varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '自定义内容静态化文件路径',
    `status`                      char(3) COLLATE utf8mb4_general_ci      NOT NULL              DEFAULT '0' COMMENT '内容状态',
    `attributes`                  int                                                           DEFAULT '0' COMMENT '内容属性',
    `top_flag`                    bigint                                  NOT NULL              DEFAULT '0' COMMENT '置顶标识',
    `top_date`                    datetime                                                      DEFAULT NULL COMMENT '置顶时间',
    `sort_flag`                   bigint                                  NOT NULL COMMENT '排序字段',
    `keywords`                    varchar(200) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '关键词',
    `tags`                        varchar(200) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT 'TAGs',
    `copy_type`                   tinyint                                 NOT NULL              DEFAULT '0' COMMENT '复制类型',
    `copy_id`                     bigint                                                        DEFAULT '0' COMMENT '复制源ID',
    `publish_date`                datetime                                                      DEFAULT NULL COMMENT '发布时间',
    `offline_date`                datetime                                                      DEFAULT NULL COMMENT '下线时间',
    `publish_pipe`                varchar(100) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '发布通道',
    `publish_pipe_props`          varchar(500) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '发布通道属性，配置独立模板用',
    `link_flag`                   char(1) COLLATE utf8mb4_general_ci      NOT NULL              DEFAULT '0' COMMENT '是否链接内容（Y=是，N=否）',
    `redirect_url`                varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '跳转链接',
    `is_lock`                     char(1) COLLATE utf8mb4_general_ci      NOT NULL              DEFAULT '0' COMMENT '是否已锁定（Y=是，N=否）',
    `lock_user`                   varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '锁定用户名',
    `config_props`                varchar(2000) COLLATE utf8mb4_general_ci                      DEFAULT NULL COMMENT '扩展属性',
    `deleted`                     tinyint                                 NOT NULL              DEFAULT '0',
    `create_by`                   varchar(50) COLLATE utf8mb4_general_ci  NOT NULL COMMENT '创建人',
    `create_time`                 datetime                                NOT NULL COMMENT '创建时间',
    `update_by`                   varchar(50) COLLATE utf8mb4_general_ci                        DEFAULT NULL COMMENT '最后修改人',
    `update_time`                 datetime                                                      DEFAULT NULL COMMENT '最后修改时间',
    `remark`                      varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '备注',
    `like_count`                  bigint                                                        DEFAULT '0',
    `comment_count`               bigint                                                        DEFAULT '0',
    `favorite_count`              bigint                                                        DEFAULT '0',
    `view_count`                  bigint                                                        DEFAULT '0',
    `contributor_id`              bigint                                                        DEFAULT '0',
    `online_date`                 datetime                                                      DEFAULT NULL,
    `quote_title`                 varchar(180) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '引题',
    `link_title`                  varchar(180) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '链接标题',
    `display_time`                datetime                                                      DEFAULT NULL COMMENT '显示时间',
    `information_disclosure_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT NULL COMMENT '是否是政府信息公开类型信息，Y-是、N-否',
    `display_time_type`           tinyint                                                       DEFAULT NULL COMMENT '显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义',
    `public_index`                varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '公开索引号',
    `title_html`                  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '标题样式',
    `audio`                       varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '视频',
    `file`                        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '附件',
    `approve_time`                datetime                                                      DEFAULT NULL COMMENT '审核时间',
    `approve_status`              tinyint                                                       DEFAULT NULL COMMENT '信息审核状态（0：审核中1：审核通过2：审核驳回）',
    `approve_by`                  varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '审核人',
    `timed_tasks`                 char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      DEFAULT '0' COMMENT '定时上线开关',
    `disclosure_group_class_id` bigint DEFAULT NULL COMMENT '信息公开组配分类id',
    `disclosure_group_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开组配分类名称',
    `disclosure_node_id` bigint DEFAULT NULL COMMENT '信息公开节点id',
    `disclosure_node_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开节点名称',
    `disclosure_theme_class_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开主题分类id集',
    `disclosure_theme_class_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开主题分类名称集',
    `disclosure_server_object_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开服务对象分类value集',
    `disclosure_server_object_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开服务对象名称集',
    `disclosure_genre_class_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开体裁分类value集',
    `disclosure_genre_class_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开体裁分类名称集',
    `disclosure_publish_agency_id` bigint DEFAULT NULL COMMENT '信息公开发布机构id',
    `disclosure_publish_agency_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开发布机构名称',
    `disclosure_five_public_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开五公开分类value集',
    `disclosure_five_public_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开五公开分类名称集',
    `disclosure_project_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开项目公开分类value集',
    `disclosure_project_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开项目公开分类名称集',
    `disclosure_validity_value` int DEFAULT NULL COMMENT '信息公开有效性value集',
    `disclosure_validity_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开有效性名称',
    `disclosure_way_value` int DEFAULT NULL COMMENT '信息公开公开方式value',
    `disclosure_way_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开公开方式名称',
    `disclosure_approve_system_value` int DEFAULT NULL COMMENT '信息公开审核程序value',
    `disclosure_approve_system_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开审核程序名称',
    `disclosure_file_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开文件编号',
    `disclosure_standard_file_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '信息公开规范性文件登记号',
    `written_date` datetime DEFAULT NULL COMMENT '成文日期',
    `abolish_date` datetime DEFAULT NULL COMMENT '废止日期',
    `disclosure_html` longblob COMMENT '信息公开专用html',
    `editor_id` bigint DEFAULT NULL COMMENT '编辑id',
    PRIMARY KEY (`content_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for cms_custom_form
-- ----------------------------
DROP TABLE IF EXISTS `cms_custom_form`;
CREATE TABLE `cms_custom_form`(
    `form_id`      bigint       NOT NULL COMMENT 'ID',
    `site_id`      bigint       NOT NULL COMMENT '站点ID ',
    `model_id`     bigint       NOT NULL COMMENT '关联元数据模型ID',
    `name`         varchar(100) NOT NULL COMMENT '表单名称',
    `code`         varchar(50)  NOT NULL COMMENT '同站点唯一编码',
    `status`       int          NOT NULL COMMENT '状态',
    `templates`    varchar(100) NULL DEFAULT NULL COMMENT '模板',
    `need_captcha` varchar(1)   NOT NULL COMMENT '是否启用验证码',
    `need_login`   varchar(1)   NOT NULL COMMENT '是否需要会员登录',
    `rule_limit`   varchar(1)   NOT NULL COMMENT '唯一性规则限制（IP/浏览器指纹）',
    `create_by`    varchar(64)  NOT NULL COMMENT '创建者',
    `create_time`  datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`    varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) NULL DEFAULT '' COMMENT '备注',
    PRIMARY KEY (`form_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_exd_default
-- ----------------------------
DROP TABLE IF EXISTS `cms_exd_default`;
CREATE TABLE `cms_exd_default`  (
    `data_id` bigint NOT NULL COMMENT '关联数据ID',
    `data_type` varchar(20) NOT NULL COMMENT '关联数据类型',
    `model_id` bigint NOT NULL COMMENT '元数据模型ID',
    `short_text1` varchar(50) NULL DEFAULT NULL,
    `short_text2` varchar(50) NULL DEFAULT NULL,
    `short_text3` varchar(50) NULL DEFAULT NULL,
    `short_text4` varchar(50) NULL DEFAULT NULL,
    `short_text5` varchar(50) NULL DEFAULT NULL,
    `short_text6` varchar(50) NULL DEFAULT NULL,
    `short_text7` varchar(50) NULL DEFAULT NULL,
    `short_text8` varchar(50) NULL DEFAULT NULL,
    `short_text9` varchar(50) NULL DEFAULT NULL,
    `short_text10` varchar(50) NULL DEFAULT NULL,
    `short_text11` varchar(50) NULL DEFAULT NULL,
    `short_text12` varchar(50) NULL DEFAULT NULL,
    `short_text13` varchar(50) NULL DEFAULT NULL,
    `short_text14` varchar(50) NULL DEFAULT NULL,
    `short_text15` varchar(50) NULL DEFAULT NULL,
    `short_text16` varchar(50) NULL DEFAULT NULL,
    `short_text17` varchar(50) NULL DEFAULT NULL,
    `short_text18` varchar(50) NULL DEFAULT NULL,
    `short_text19` varchar(50) NULL DEFAULT NULL,
    `short_text20` varchar(50) NULL DEFAULT NULL,
    `short_text21` varchar(50) NULL DEFAULT NULL,
    `short_text22` varchar(50) NULL DEFAULT NULL,
    `short_text23` varchar(50) NULL DEFAULT NULL,
    `short_text24` varchar(50) NULL DEFAULT NULL,
    `short_text25` varchar(50) NULL DEFAULT NULL,
    `medium_text1` varchar(200) NULL DEFAULT NULL,
    `medium_text2` varchar(200) NULL DEFAULT NULL,
    `medium_text3` varchar(200) NULL DEFAULT NULL,
    `medium_text4` varchar(200) NULL DEFAULT NULL,
    `medium_text5` varchar(200) NULL DEFAULT NULL,
    `medium_text6` varchar(200) NULL DEFAULT NULL,
    `medium_text7` varchar(200) NULL DEFAULT NULL,
    `medium_text8` varchar(200) NULL DEFAULT NULL,
    `medium_text9` varchar(200) NULL DEFAULT NULL,
    `medium_text10` varchar(200) NULL DEFAULT NULL,
    `medium_text11` varchar(200) NULL DEFAULT NULL,
    `medium_text12` varchar(200) NULL DEFAULT NULL,
    `medium_text13` varchar(200) NULL DEFAULT NULL,
    `medium_text14` varchar(200) NULL DEFAULT NULL,
    `medium_text15` varchar(200) NULL DEFAULT NULL,
    `medium_text16` varchar(200) NULL DEFAULT NULL,
    `medium_text17` varchar(200) NULL DEFAULT NULL,
    `medium_text18` varchar(200) NULL DEFAULT NULL,
    `medium_text19` varchar(200) NULL DEFAULT NULL,
    `medium_text20` varchar(200) NULL DEFAULT NULL,
    `medium_text21` varchar(200) NULL DEFAULT NULL,
    `medium_text22` varchar(200) NULL DEFAULT NULL,
    `medium_text23` varchar(200) NULL DEFAULT NULL,
    `medium_text24` varchar(200) NULL DEFAULT NULL,
    `medium_text25` varchar(200) NULL DEFAULT NULL,
    `large_text1` varchar(2000) NULL DEFAULT NULL,
    `large_text2` varchar(2000) NULL DEFAULT NULL,
    `large_text3` varchar(2000) NULL DEFAULT NULL,
    `large_text4` varchar(2000) NULL DEFAULT NULL,
    `clob_text1` mediumtext NULL,
    `long1` bigint NULL DEFAULT NULL,
    `long2` bigint NULL DEFAULT NULL,
    `long3` bigint NULL DEFAULT NULL,
    `long4` bigint NULL DEFAULT NULL,
    `long5` bigint NULL DEFAULT NULL,
    `long6` bigint NULL DEFAULT NULL,
    `long7` bigint NULL DEFAULT NULL,
    `long8` bigint NULL DEFAULT NULL,
    `long9` bigint NULL DEFAULT NULL,
    `long10` bigint NULL DEFAULT NULL,
    `double1` double(255, 0) NULL DEFAULT NULL,
    `double2` double(255, 0) NULL DEFAULT NULL,
    `double3` double(255, 0) NULL DEFAULT NULL,
    `double4` double(255, 0) NULL DEFAULT NULL,
    `double5` double(255, 0) NULL DEFAULT NULL,
    `double6` double(255, 0) NULL DEFAULT NULL,
    `double7` double(255, 0) NULL DEFAULT NULL,
    `double8` double(255, 0) NULL DEFAULT NULL,
    `double9` double(255, 0) NULL DEFAULT NULL,
    `double10` double(255, 0) NULL DEFAULT NULL,
    `datetime1` datetime(0) NULL DEFAULT NULL,
    `datetime2` datetime(0) NULL DEFAULT NULL,
    `datetime3` datetime(0) NULL DEFAULT NULL,
    `datetime4` datetime(0) NULL DEFAULT NULL,
    `datetime5` datetime(0) NULL DEFAULT NULL,
    `datetime6` datetime(0) NULL DEFAULT NULL,
    `datetime7` datetime(0) NULL DEFAULT NULL,
    `datetime8` datetime(0) NULL DEFAULT NULL,
    `datetime9` datetime(0) NULL DEFAULT NULL,
    `datetime10` datetime(0) NULL DEFAULT NULL,
    PRIMARY KEY (`data_id`, `data_type`, `model_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_image
-- ----------------------------
DROP TABLE IF EXISTS `cms_image`;
CREATE TABLE `cms_image`  (
    `image_id` bigint NOT NULL COMMENT '主键ID',
    `site_id` bigint NULL DEFAULT NULL,
    `content_id` bigint NOT NULL COMMENT '所属内容ID',
    `title` varchar(255) NOT NULL COMMENT '图片标题',
    `description` varchar(255) NULL DEFAULT NULL COMMENT '图片摘要',
    `file_name` varchar(255) NOT NULL COMMENT '图片原文件名',
    `path` varchar(255) NOT NULL COMMENT '图片路径',
    `image_type` varchar(20) NOT NULL COMMENT '图片类型',
    `file_size` bigint NOT NULL COMMENT '图片文件大小',
    `width` int NOT NULL DEFAULT 0 COMMENT '图片宽度',
    `height` int NOT NULL DEFAULT 0 COMMENT '图片高度',
    `redirect_url` varchar(255) NULL DEFAULT NULL COMMENT '跳转链接',
    `hit_count` varchar(255) NULL DEFAULT NULL COMMENT '点击量',
    `sort_flag` bigint NOT NULL COMMENT '排序字段',
    `deleted` tinyint NOT NULL DEFAULT 0,
    `create_by` varchar(64) NOT NULL COMMENT '创建人',
    `create_time` datetime(0) NOT NULL COMMENT '创建时间',
    `update_by` varchar(64) NULL DEFAULT NULL COMMENT '最近修改人',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '最近修改时间',
    `remark` varchar(400) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`image_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_link
-- ----------------------------
DROP TABLE IF EXISTS `cms_link`;
CREATE TABLE `cms_link`  (
    `link_id` bigint NOT NULL COMMENT '主键ID',
    `site_id` bigint NOT NULL COMMENT '站点ID',
    `group_id` bigint NOT NULL COMMENT '所属分组ID',
    `name` varchar(255) NOT NULL COMMENT '友链名称',
    `url` varchar(255) NOT NULL COMMENT '友链地址',
    `logo` varchar(255) NULL DEFAULT NULL COMMENT '引导图',
    `sort_flag` bigint NOT NULL COMMENT '排序字段',
    `create_by` varchar(50) NOT NULL COMMENT '创建人',
    `create_time` datetime(0) NOT NULL COMMENT '创建时间',
    `update_by` varchar(50) NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark` varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`link_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_link_group
-- ----------------------------
DROP TABLE IF EXISTS `cms_link_group`;
CREATE TABLE `cms_link_group`  (
    `link_group_id` bigint NOT NULL COMMENT '主键ID',
    `site_id` bigint NOT NULL COMMENT '所属站点ID',
    `name` varchar(255) NOT NULL COMMENT '分组名称',
    `code` varchar(50) NOT NULL COMMENT '分组编码',
    `sort_flag` bigint NOT NULL COMMENT '排序标识',
    `create_by` varchar(50) NOT NULL COMMENT '创建人',
    `create_time` datetime(0) NOT NULL COMMENT '创建时间',
    `update_by` varchar(50) NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark` varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`link_group_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_page_widget
-- ----------------------------
DROP TABLE IF EXISTS `cms_page_widget`;
CREATE TABLE `cms_page_widget`(
    `page_widget_id`    bigint       NOT NULL COMMENT 'ID',
    `site_id`           bigint       NOT NULL COMMENT '所属站点ID',
    `catalog_id`        bigint       NOT NULL DEFAULT 0 COMMENT '所属栏目ID',
    `catalog_ancestors` varchar(100) NULL     DEFAULT NULL,
    `type`              varchar(20)  NOT NULL COMMENT '类型ID',
    `name`              varchar(255) NOT NULL COMMENT '名称',
    `code`              varchar(50)  NOT NULL COMMENT '编码，站内唯一标识',
    `state`             int          NOT NULL COMMENT '状态',
    `publish_pipe_code` varchar(50)  NOT NULL COMMENT '发布通道编码',
    `template`          varchar(255) NULL     DEFAULT NULL COMMENT '模板',
    `path`              varchar(255) NOT NULL COMMENT '发布目录',
    `content`           mediumtext   NULL COMMENT '页面部件内容',
    `create_by`         varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`       datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`         varchar(50)  NULL     DEFAULT NULL COMMENT '最后修改人',
    `update_time`       datetime(0)  NULL     DEFAULT NULL COMMENT '最后修改时间',
    `remark`            varchar(255) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`page_widget_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_publishpipe
-- ----------------------------
DROP TABLE IF EXISTS `cms_publishpipe`;
CREATE TABLE `cms_publishpipe`(
    `publishpipe_id` bigint       NOT NULL COMMENT '主键ID',
    `site_id`        bigint       NOT NULL COMMENT '站点ID',
    `name`           varchar(100) NOT NULL COMMENT '发布点名称',
    `code`           varchar(20)  NOT NULL COMMENT '发布点编码（同站点唯一标识）',
    `state`          char(1)      NOT NULL COMMENT '发布通道状态（0 = 禁用，1 = 启用）',
    `sort`           bigint       NOT NULL COMMENT '排序',
    `create_by`      varchar(64)  NOT NULL COMMENT '创建人',
    `create_time`    datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`      varchar(64)  NULL DEFAULT NULL COMMENT '最近修改人',
    `update_time`    datetime(0)  NULL DEFAULT NULL COMMENT '最近修改时间',
    `remark`         varchar(400) NULL DEFAULT NULL COMMENT '备注',
    `source_dir` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '源文件夹路径',
    `dest_dir`   varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '目标文件夹路径',
    PRIMARY KEY (`publishpipe_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_resource
-- ----------------------------
DROP TABLE IF EXISTS `cms_resource`;
CREATE TABLE `cms_resource`(
    `resource_id`   bigint       NOT NULL COMMENT 'id',
    `site_id`       bigint       NOT NULL COMMENT '站点id',
    `resource_type` varchar(20)  NOT NULL COMMENT '资源类型',
    `storage_type`  varchar(20)  NOT NULL COMMENT '存储类型（本地=local，阿里SSO=sso）',
    `name`          varchar(255) NOT NULL COMMENT '资源名称',
    `path`          varchar(255) NOT NULL COMMENT '文件保存相对路径',
    `file_name`     varchar(100) NOT NULL COMMENT '文件名称',
    `suffix`        varchar(20)  NOT NULL COMMENT '后缀名，不带.',
    `width`         int          NULL DEFAULT NULL COMMENT '宽',
    `height`        int          NULL DEFAULT NULL COMMENT '高',
    `file_size`     bigint       NOT NULL COMMENT '文件大小',
    `source_url`    varchar(255) NULL DEFAULT NULL COMMENT '来源地址',
    `status`        int          NOT NULL COMMENT '状态',
    `usage_info`    varchar(255) NULL DEFAULT NULL COMMENT '引用关系',
    `resource_classification_id` bigint COMMENT '文件所属类别',
    `download`                   bigint  DEFAULT 0 COMMENT '资源的下载量',
    `deleted`                    tinyint DEFAULT 0 COMMENT '逻辑删除',
    `create_by`     varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`   datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`     varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`   datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `class_path` varchar(255) DEFAULT '/' NOT NULL COMMENT '分类路径',
    `remark`        varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`resource_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_site
-- ----------------------------
DROP TABLE IF EXISTS `cms_site`;
CREATE TABLE `cms_site`(
    `site_id`            bigint       NOT NULL COMMENT '站点ID',
    `parent_id`          bigint       NOT NULL DEFAULT 0 COMMENT '父级站点ID',
    `name`               varchar(150) NOT NULL COMMENT '站点名称',
    `description`        varchar(500) NULL     DEFAULT NULL COMMENT '简介',
    `logo`               varchar(255) NULL     DEFAULT NULL COMMENT '站点LOGO',
    `path`               varchar(100) NOT NULL COMMENT '站点目录',
    `resource_url`       varchar(100) NULL     DEFAULT NULL COMMENT '站点资源访问地址',
    `catalog_max_code`   int          NULL     DEFAULT 0 COMMENT '顶级栏目编码最大值',
    `dept_code`          varchar(100) NULL     DEFAULT NULL COMMENT '所属机构编码',
    `index_template`     varchar(100) NULL     DEFAULT NULL COMMENT '首页模板',
    `static_suffix`      varchar(10)  NULL     DEFAULT NULL COMMENT '静态文件类型',
    `sort_flag`          bigint       NOT NULL COMMENT '排序标识',
    `publish_pipe_props` text         NULL COMMENT '发布通道属性',
    `config_props`       mediumtext   NULL COMMENT '站点扩展属性',
    `seo_keywords`       varchar(255) NULL     DEFAULT NULL COMMENT 'SEO关键词',
    `seo_description`    varchar(255) NULL     DEFAULT NULL COMMENT 'SEO描述',
    `seo_title`          varchar(255) NULL     DEFAULT NULL COMMENT 'SEO标题',
    `create_by`          varchar(64)  NOT NULL COMMENT '创建人',
    `create_time`        datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`          varchar(64)  NULL     DEFAULT NULL COMMENT '最近修改人',
    `update_time`        datetime(0)  NULL     DEFAULT NULL COMMENT '最近修改时间',
    `remark`             varchar(400) NULL     DEFAULT NULL COMMENT '备注',
    `site_ip`             varchar(255) NULL COMMENT '站点ip',
    `is_delete`           int DEFAULT 0 NULL COMMENT '逻辑删除（0:未删除1:已删除）',
    `identification_code` varchar(255) NULL COMMENT '站点识别码',
    PRIMARY KEY (`site_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_site_property
-- ----------------------------
DROP TABLE IF EXISTS `cms_site_property`;
CREATE TABLE `cms_site_property`(
    `property_id` bigint       NOT NULL COMMENT '属性ID',
    `site_id`     bigint       NOT NULL COMMENT '站点ID',
    `prop_name`   varchar(100) NOT NULL COMMENT '属性名称',
    `prop_code`   varchar(50)  NOT NULL COMMENT '属性编码',
    `prop_value`  varchar(255) NULL DEFAULT NULL COMMENT '属性值',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`property_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cms_template
-- ----------------------------
DROP TABLE IF EXISTS `cms_template`;
CREATE TABLE `cms_template`(
    `template_id`       bigint       NOT NULL COMMENT '主键ID',
    `site_id`           bigint       NOT NULL COMMENT '站点ID',
    `publish_pipe_code` varchar(20)  NOT NULL COMMENT '发布通道编码',
    `path`              varchar(200) NOT NULL COMMENT '模板路径',
    `content`           longblob     NOT NULL COMMENT '模板内容',
    `filesize`          int          NOT NULL COMMENT '模板文件大小',
    `modify_time`       bigint       NOT NULL COMMENT '模板文件更新时间戳',
    `create_by`         varchar(64)  NOT NULL COMMENT '创建人',
    `create_time`       datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`         varchar(64)  NULL DEFAULT NULL COMMENT '最近修改人',
    `update_time`       datetime(0)  NULL DEFAULT NULL COMMENT '最近修改时间',
    `remark`            varchar(400) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`template_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '模板表' ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_video
-- ----------------------------
DROP TABLE IF EXISTS `cms_video`;
CREATE TABLE `cms_video`(
    `video_id`    bigint       NOT NULL,
    `content_id`  bigint       NOT NULL COMMENT '所属内容ID',
    `site_id`     bigint       NOT NULL COMMENT '所属站点ID',
    `title`       varchar(100) NOT NULL COMMENT '视频标题',
    `description` varchar(255) NULL     DEFAULT NULL COMMENT '简介',
    `type`        varchar(10)  NULL     DEFAULT NULL,
    `path`        varchar(255) NOT NULL COMMENT '视频文件路径',
    `file_size`   bigint       NULL     DEFAULT NULL,
    `format`      varchar(20)  NULL     DEFAULT NULL,
    `duration`    bigint       NULL     DEFAULT NULL,
    `decoder`     varchar(50)  NULL     DEFAULT NULL COMMENT '视频编码方式',
    `width`       int          NULL     DEFAULT NULL,
    `height`      int          NULL     DEFAULT NULL,
    `bit_rate`    int          NULL     DEFAULT NULL,
    `frame_rate`  int          NULL     DEFAULT NULL,
    `sort_flag`   int          NOT NULL COMMENT '排序字段',
    `deleted`     tinyint      NOT NULL DEFAULT 0,
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL     DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL     DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL     DEFAULT NULL COMMENT '备注',
    `cover`       varchar(255),
    PRIMARY KEY (`video_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_catalog_content_stat
-- ----------------------------
DROP TABLE IF EXISTS `cms_catalog_content_stat`;
CREATE TABLE `cms_catalog_content_stat`(
    `catalog_id`       bigint NOT NULL COMMENT '栏目ID',
    `site_id`          bigint NOT NULL COMMENT '站点ID',
    `draft_total`      int    NOT NULL DEFAULT '0' COMMENT '初稿内容数',
    `to_publish_total` int    NOT NULL DEFAULT '0' COMMENT '待发布内容数',
    `published_total`  int    NOT NULL DEFAULT '0' COMMENT '已发布内容数',
    `offline_total`    int    NOT NULL DEFAULT '0' COMMENT '已下线内容数',
    `editing_total`    int    NOT NULL DEFAULT '0' COMMENT '重新编辑内容数',
    PRIMARY KEY (`catalog_id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for cms_user_content_stat
-- ----------------------------
DROP TABLE IF EXISTS `cms_user_content_stat`;
CREATE TABLE `cms_user_content_stat`(
    `id`               varchar(100) NOT NULL COMMENT 'ID',
    `site_id`          bigint       NOT NULL COMMENT '站点ID',
    `user_id`          bigint       NOT NULL COMMENT '用户ID',
    `user_name`        varchar(100) NOT NULL COMMENT '用户名',
    `draft_total`      int          NOT NULL DEFAULT '0' COMMENT '初稿内容数',
    `to_publish_total` int          NOT NULL DEFAULT '0' COMMENT '待发布内容数',
    `published_total`  int          NOT NULL DEFAULT '0' COMMENT '已发布内容数',
    `offline_total`    int          NOT NULL DEFAULT '0' COMMENT '已下线内容数',
    `editing_total`    int          NOT NULL DEFAULT '0' COMMENT '重新编辑内容数',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS `gen_table`;
CREATE TABLE `gen_table`(
    `table_id`          bigint        NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_name`        varchar(200)  NULL DEFAULT '' COMMENT '表名称',
    `table_comment`     varchar(500)  NULL DEFAULT '' COMMENT '表描述',
    `sub_table_name`    varchar(64)   NULL DEFAULT NULL COMMENT '关联子表的表名',
    `sub_table_fk_name` varchar(64)   NULL DEFAULT NULL COMMENT '子表关联的外键名',
    `class_name`        varchar(100)  NULL DEFAULT '' COMMENT '实体类名称',
    `tpl_category`      varchar(200)  NULL DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
    `package_name`      varchar(100)  NULL DEFAULT NULL COMMENT '生成包路径',
    `module_name`       varchar(30)   NULL DEFAULT NULL COMMENT '生成模块名',
    `business_name`     varchar(30)   NULL DEFAULT NULL COMMENT '生成业务名',
    `function_name`     varchar(50)   NULL DEFAULT NULL COMMENT '生成功能名',
    `function_author`   varchar(50)   NULL DEFAULT NULL COMMENT '生成功能作者',
    `gen_type`          char(1)       NULL DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
    `gen_path`          varchar(200)  NULL DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
    `options`           varchar(1000) NULL DEFAULT NULL COMMENT '其它生成选项',
    `create_by`         varchar(64)   NULL DEFAULT '' COMMENT '创建者',
    `create_time`       datetime(0)   NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`         varchar(64)   NULL DEFAULT '' COMMENT '更新者',
    `update_time`       datetime(0)   NULL DEFAULT NULL COMMENT '更新时间',
    `remark`            varchar(500)  NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`table_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS `gen_table_column`;
CREATE TABLE `gen_table_column`(
    `column_id`      bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `table_id`       varchar(64)  NULL DEFAULT NULL COMMENT '归属表编号',
    `column_name`    varchar(200) NULL DEFAULT NULL COMMENT '列名称',
    `column_comment` varchar(500) NULL DEFAULT NULL COMMENT '列描述',
    `column_type`    varchar(100) NULL DEFAULT NULL COMMENT '列类型',
    `java_type`      varchar(500) NULL DEFAULT NULL COMMENT 'JAVA类型',
    `java_field`     varchar(200) NULL DEFAULT NULL COMMENT 'JAVA字段名',
    `is_pk`          char(1)      NULL DEFAULT NULL COMMENT '是否主键（1是）',
    `is_increment`   char(1)      NULL DEFAULT NULL COMMENT '是否自增（1是）',
    `is_required`    char(1)      NULL DEFAULT NULL COMMENT '是否必填（1是）',
    `is_insert`      char(1)      NULL DEFAULT NULL COMMENT '是否为插入字段（1是）',
    `is_edit`        char(1)      NULL DEFAULT NULL COMMENT '是否编辑字段（1是）',
    `is_list`        char(1)      NULL DEFAULT NULL COMMENT '是否列表字段（1是）',
    `is_query`       char(1)      NULL DEFAULT NULL COMMENT '是否查询字段（1是）',
    `query_type`     varchar(200) NULL DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
    `html_type`      varchar(200) NULL DEFAULT NULL COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
    `dict_type`      varchar(200) NULL DEFAULT '' COMMENT '字典类型',
    `sort`           int          NULL DEFAULT NULL COMMENT '排序',
    `create_by`      varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`         varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`column_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '代码生成业务表字段' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for search_dict_word
-- ----------------------------
DROP TABLE IF EXISTS `search_dict_word`;
CREATE TABLE `search_dict_word`(
    `word_id`     bigint       NOT NULL,
    `word_type`   varchar(10)  NOT NULL COMMENT '类型（WORD,STOP）',
    `word`        varchar(100) NOT NULL,
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for search_log
-- ----------------------------
DROP TABLE IF EXISTS `search_log`;
CREATE TABLE `search_log`(
    `log_id`      bigint AUTO_INCREMENT NOT NULL,
    `word`        varchar(255)          NOT NULL,
    `user_agent`  varchar(255)          NULL DEFAULT NULL,
    `ip`          varchar(50)           NULL DEFAULT NULL,
    `referer`     varchar(500)          NULL DEFAULT NULL,
    `client_type` varchar(50)           NULL DEFAULT NULL,
    `source`      varchar(50)           NULL DEFAULT NULL,
    `log_time`    datetime(0)           NOT NULL,
    `location`    varchar(255),
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for search_word
-- ----------------------------
DROP TABLE IF EXISTS `search_word`;
CREATE TABLE `search_word`(
    `word_id`      bigint       NOT NULL,
    `word`         varchar(255) NOT NULL,
    `search_total` bigint       NOT NULL,
    `create_by`    varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`  datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`    varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`  datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`       varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`word_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`(
    `config_id`    bigint       NOT NULL COMMENT '参数主键',
    `config_name`  varchar(100) NULL DEFAULT '' COMMENT '参数名称',
    `config_key`   varchar(100) NULL DEFAULT '' COMMENT '参数键名',
    `config_value` varchar(500) NULL DEFAULT '' COMMENT '参数键值',
    `config_type`  char(1)      NULL DEFAULT 'N' COMMENT '系统内置（Y是 N否）',
    `create_by`    varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`  datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`    varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`  datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`       varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '参数配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 'admin', '2022-11-24 11:06:24', '', NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (3, 'Theme', 'sys.index.sideTheme', 'theme-dark', 'Y', 'admin', '2022-11-24 11:06:24', 'admin', '2023-04-19 09:21:23', '深色主题theme-dark，浅色主题theme-light');
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (168, '后台账号验证码开关', 'SysCaptchaEnable', 'true', 'N', '_system', '2023-02-18 22:56:49', '_system', '2023-02-18 22:56:49', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (169, '后台账号注册开关', 'SysRegistEnable', 'false', 'N', '_system', '2023-02-18 22:56:49', '_system', '2023-02-18 22:56:49', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (170, '上传文件大小', 'SysUploadSizeLimit', '5242880', 'N', '_system', '2023-02-18 22:56:49', '_system', '2023-02-18 22:56:49', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (171, '上传文件类型', 'SysUploadTypeLimit', 'jpg,jpeg,gif,png,xls,xlsx,doc,docx,ppt,pptx,pdf,html,txt,zip', 'N', '_system', '2023-02-18 22:56:49', '_system', '2023-02-18 22:56:49', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (180, '后台访问地址', 'CMSBackendContext', 'http://localhost/dev-api/', 'N', '_system', '2023-02-25 15:09:44', 'admin', '2023-03-23 22:38:39', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (181, '是否开启CMS功能', 'CMSModuleEnable', 'true', 'N', '_system', '2023-02-25 15:09:44', '_system', '2023-02-25 15:09:44', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (182, '模板后缀名', 'CMSTemplateSuffix', '.template.html', 'N', '_system', '2023-02-25 15:09:44', '_system', '2023-02-25 15:09:44', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (184, '是否加密显示会员手机号和Email', 'EncryptMemberPhoneAndEmail', 'true', 'N', '__system', '2023-03-21 10:50:31', '__system', '2023-03-21 10:50:31', NULL);
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (185, 'CMS文件上传类型限制', 'AllowUploadFileType', '', 'N', '__system', '2023-04-19 09:51:13', '__system', '2023-04-19 09:51:13', '默认支持：bmp,gif,jpg,jpeg,png,webp,psd,ai,tif,tiff,doc,docx,xls,xlsx,ppt,pptx,pdf,fla,swf,js,css,shtml,html,htm,txt,ttf,eot,mp4,avi,rmvb,mpg,flv,mpeg,rm,mov,wmv,wmp,mp3,wma,wav,ogg,rar,zip,gz,bz2,z,iso,cab,jar');
INSERT INTO `sys_config` (config_id, config_name, config_key, config_value, config_type, create_by, create_time, update_by, update_time, remark) VALUES (186, 'CONFIG.SiteApiUrl', 'SiteApiUrl', 'http://localhost:8080/', 'N', '__system', '2023-06-11 17:22:59', '__system', '2023-06-11 17:22:59', NULL);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`(
    `dept_id`     bigint       NOT NULL COMMENT '部门id',
    `parent_id`   bigint       NULL DEFAULT 0 COMMENT '父部门id',
    `ancestors`   varchar(50)  NULL DEFAULT '' COMMENT '祖级列表',
    `dept_name`   varchar(30)  NULL DEFAULT '' COMMENT '部门名称',
    `order_num`   int          NULL DEFAULT 0 COMMENT '显示顺序',
    `leader`      varchar(20)  NULL DEFAULT NULL COMMENT '负责人',
    `phone`       varchar(11)  NULL DEFAULT NULL COMMENT '联系电话',
    `email`       varchar(50)  NULL DEFAULT NULL COMMENT '邮箱',
    `status`      varchar(10)  NULL DEFAULT NULL COMMENT '状态',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '部门表' ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`(
    `dict_code`   bigint       NOT NULL COMMENT '字典编码',
    `dict_sort`   int          NOT NULL DEFAULT 0 COMMENT '字典排序',
    `dict_label`  varchar(100) NOT NULL DEFAULT '' COMMENT '字典标签',
    `dict_value`  varchar(100) NOT NULL DEFAULT '' COMMENT '字典键值',
    `dict_type`   varchar(100) NOT NULL DEFAULT '' COMMENT '字典类型',
    `css_class`   varchar(100) NULL     DEFAULT NULL COMMENT '样式属性（其他样式扩展）',
    `list_class`  varchar(100) NULL     DEFAULT NULL COMMENT '表格回显样式',
    `is_default`  char(1)      NULL     DEFAULT 'N' COMMENT '是否默认（Y是 N否）',
    `create_by`   varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL     DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL     DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_data
-- ----------------------------
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (195, 1, '成功', '0', 'SuccessOrFail', NULL, NULL, 'N', '_system',
        '2023-02-16 19:13:14', '_system', '2023-02-16 19:13:14', '');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (196, 2, '失败', '1', 'SuccessOrFail', NULL, NULL, 'N', '_system', '2023-02-16 19:13:15', '_system', '2023-02-16 19:13:15', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (197, 1, '是', 'Y', 'YesOrNo', NULL, 'success', 'N', '_system', '2023-02-16 19:13:15', '_system', '2023-02-17 15:17:01', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (198, 2, '否', 'N', 'YesOrNo', NULL, 'warning', 'N', '_system', '2023-02-16 19:13:15', '_system', '2023-02-17 15:17:09', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (207, 1, '男', '0', 'Gender', NULL, NULL, 'N', '_system', '2023-02-17 14:28:06', '_system', '2023-02-17 14:28:06', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (208, 2, '女', '1', 'Gender', NULL, NULL, 'N', '_system', '2023-02-17 14:28:06', '_system', '2023-02-17 14:28:06', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (209, 3, '位置', '2', 'Gender', NULL, NULL, 'N', '_system', '2023-02-17 14:28:06', '_system', '2023-02-17 14:28:06', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (210, 1, '简体中文', 'zh-CN', 'I18nDictType', NULL, NULL, 'N', '_system', '2023-02-17 14:28:07', '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (211, 2, '英文', 'en', 'I18nDictType', NULL, NULL, 'N', '_system', '2023-02-17 14:28:07', '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (212, 1, '登录', '0', 'LoginLogType', NULL, NULL, 'N', '_system', '2023-02-17 14:28:07', '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (213, 2, '登出', '1', 'LoginLogType', NULL, NULL, 'N', '_system', '2023-02-17 14:28:07', '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (214, 3, '注册', '2', 'LoginLogType', NULL, NULL, 'N', '_system', '2023-02-17 14:28:07', '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (216, 1, '正常', '0', 'NoticeStatus', NULL, NULL, 'N', '_system', '2023-02-17 15:11:42', '_system', '2023-02-17 15:11:42', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (217, 2, '关闭', '1', 'NoticeStatus', NULL, NULL, 'N', '_system', '2023-02-17 15:11:42', '_system', '2023-02-17 15:11:42', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (218, 1, '通知', '1', 'NoticeType', NULL, NULL, 'N', '_system', '2023-02-17 15:11:42', '_system', '2023-02-17 15:11:42', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (223, 1, '正常', '0', 'SysUserStatus', NULL, 'success', 'N', '_system', '2023-02-17 15:22:43', '_system', '2023-02-17 15:23:13', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (224, 2, '封禁', '1', 'SysUserStatus', NULL, 'danger', 'N', '_system', '2023-02-17 15:22:43', '_system', '2023-02-17 15:23:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (225, 3, '锁定', '2', 'SysUserStatus', NULL, 'warning', 'N', '_system', '2023-02-17 15:22:43', '_system', '2023-02-17 15:23:23', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (240, 1, '不处理', 'NONE', 'SecurityPasswordRetryStrategy', NULL, NULL, 'N', '_system', '2023-02-17 16:21:52', '_system', '2023-02-17 16:21:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (241, 2, '封禁账号', 'DISABLE', 'SecurityPasswordRetryStrategy', NULL, NULL, 'N', '_system', '2023-02-17 16:21:52', '_system', '2023-02-17 16:21:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (242, 3, '锁定账号，拒绝登录一段时间', 'LOCK', 'SecurityPasswordRetryStrategy', NULL, NULL, 'N', '_system', '2023-02-17 16:21:52', '_system', '2023-02-17 16:21:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (243, 1, '不校验', 'NONE', 'SecurityPasswordRule', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', '');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (244, 2, '必须包含字母、数字', 'LETTER_NUMBER', 'SecurityPasswordRule',
        NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system',
        '2023-02-17 16:21:53',
        '^(?=.*\\d+)(?=.*[A-Za-z]+)[A-Za-z\\d!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-]+$');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (245, 3, '必须包含大小写字母、数字', 'UPPER_LOW_LETTER_NUMBER',
        'SecurityPasswordRule', NULL, NULL, 'N', '_system',
        '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53',
        '^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-]+$');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (246, 4, '必须包含字母、数字、特殊字符', 'LETTER_NUMBER_SPECIAL',
        'SecurityPasswordRule', NULL, NULL, 'N', '_system',
        '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53',
        '^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-])[A-Za-z\\d!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-]+$');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value,
                             dict_type, css_class, list_class, is_default,
                             create_by, create_time, update_by, update_time,
                             remark)
VALUES (247, 5, '必须包含大小写字母、数字、特殊字符',
        'UPPER_LOW_LETTER_NUMBER_SPECIAL', 'SecurityPasswordRule', NULL, NULL,
        'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53',
        '^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-])[A-Za-z\\d!@#$%^&*?()\\[\\]{}<>:;,.\\"~·+=_-]+$');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (248, 1, '用户名', 'ACCOUNT', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (249, 2, '手机号', 'PHONE_NUMBER', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (250, 3, 'Email', 'EMAIL', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (251, 4, '昵称全拼', 'NICK_NAME', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (252, 5, '真实姓名全拼', 'REAL_NAME', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (253, 6, '生日（yyyyMMdd）', 'BIRTHDAY', 'SecurityPasswordSensitive', NULL, NULL, 'N', '_system', '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (294, 1, '图片', 'image', 'CMSContentAttribute', NULL, NULL, 'N', '_system', '2023-02-19 00:20:24', '_system', '2023-02-19 00:20:24', '1');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (295, 2, '视频', 'video', 'CMSContentAttribute', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', '2');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (296, 3, '附件', 'attach', 'CMSContentAttribute', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', '4');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (297, 4, '热点', 'hot', 'CMSContentAttribute', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', '8');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (298, 5, '推荐', 'recommend', 'CMSContentAttribute', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', '16');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (299, 1, '初稿', '0', 'CMSContentStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (300, 2, '待发布', '20', 'CMSContentStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (301, 3, '已发布', '30', 'CMSContentStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (302, 4, '已下线', '40', 'CMSContentStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (303, 5, '重新编辑', '60', 'CMSContentStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (304, 1, '初稿', '0', 'CMSPageWidgetStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (305, 2, '已发布', '30', 'CMSPageWidgetStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (306, 3, '已下线', '40', 'CMSPageWidgetStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (307, 4, '重新编辑', '60', 'CMSPageWidgetStatus', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (308, 1, 'shtml', 'shtml', 'CMSStaticSuffix', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (309, 2, 'html', 'html', 'CMSStaticSuffix', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (310, 3, 'xml', 'xml', 'CMSStaticSuffix', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (311, 4, 'json', 'json', 'CMSStaticSuffix', NULL, NULL, 'N', '_system', '2023-02-19 00:20:25', '_system', '2023-02-19 00:20:25', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (312, 1, '单行输入框', 'input', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (313, 2, '多行输入框', 'textarea', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (314, 3, '单选框', 'radio', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (315, 4, '多选框', 'checkbox', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (316, 5, '下拉框', 'select', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (317, 6, '日期选择框', 'date', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (318, 7, '时间选择框', 'datetime', 'MetaControlType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (319, 1, 'VARCHAR(50)', 'short_text', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', '25');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (320, 2, 'VARCHAR(200)', 'medium_text', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', '25');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (321, 3, 'VARCHAR(2000)', 'large_text', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', '4');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (322, 4, 'MEDIUMTEXT', 'clob_text', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-04-16 18:27:24', '1');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (323, 5, 'LONG', 'long', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-04-16 18:27:31', '10');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (324, 6, 'DOUBLE', 'double', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-04-16 18:27:38', '10');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (325, 7, 'DATETIME', 'datetime', 'MetaFieldType', NULL, NULL, 'N', '_system', '2023-02-24 18:59:20', '_system', '2023-04-16 18:27:44', '10');
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (326, 1, '启用', '0', 'EnableOrDisable', NULL, 'success', 'N', '_system', '2023-02-25 11:16:34', '_system', '2023-05-07 15:57:02', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (327, 2, '禁用', '1', 'EnableOrDisable', NULL, 'warning', 'N', '_system', '2023-02-25 11:16:34', '_system', '2023-05-07 15:57:10', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (328, 1, '扩展词', 'WORD', 'SearchDictWordType', NULL, 'success', 'N', '__system', '2023-03-14 16:19:13', '__system', '2023-03-14 16:29:29', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (329, 2, '停止词', 'STOP', 'SearchDictWordType', NULL, 'warning', 'N', '__system', '2023-03-14 16:19:13', '__system', '2023-03-14 16:29:39', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (332, 1, 'DICT.MemberStatus.0', '0', 'MemberStatus', NULL, 'success', 'N', '__system', '2023-03-21 16:17:30', '__system', '2023-03-21 16:24:15', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (333, 2, 'DICT.MemberStatus.1', '1', 'MemberStatus', NULL, 'danger', 'N', '__system', '2023-03-21 16:17:30', '__system', '2023-03-21 16:24:20', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (334, 3, 'DICT.MemberStatus.2', '2', 'MemberStatus', NULL, 'warning', 'N', '__system', '2023-03-21 16:17:30', '__system', '2023-03-21 16:24:24', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (335, 1, '待审核', '0', 'CommentAuditStatus', NULL, 'primary', 'N', '__system', '2023-03-25 21:49:27', '__system', '2023-03-25 23:22:02', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (336, 2, '审核通过', '1', 'CommentAuditStatus', NULL, 'success', 'N', '__system', '2023-03-25 21:49:27', '__system', '2023-03-25 23:22:06', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (337, 3, '审核未通过', '2', 'CommentAuditStatus', NULL, 'warning', 'N', '__system', '2023-03-25 21:49:27', '__system', '2023-03-25 23:22:10', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (341, 1, '正常', '0', 'VoteStatus', NULL, NULL, 'N', '__system', '2023-03-27 17:01:35', '__system', '2023-03-27 17:01:35', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (342, 2, '停用', '1', 'VoteStatus', NULL, NULL, 'N', '__system', '2023-03-27 17:01:35', '__system', '2023-03-27 17:01:35', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (343, 3, '关闭', '2', 'VoteStatus', NULL, NULL, 'N', '__system', '2023-03-27 17:01:35', '__system', '2023-03-27 17:01:35', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (347, 1, '不可查看', '0', 'VoteViewType', NULL, NULL, 'N', '__system', '2023-03-27 18:05:52', '__system', '2023-03-27 18:05:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (348, 2, '投票后可看', '1', 'VoteViewType', NULL, NULL, 'N', '__system', '2023-03-27 18:05:52', '__system', '2023-03-27 18:05:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (349, 3, '不限制', '2', 'VoteViewType', NULL, NULL, 'N', '__system', '2023-03-27 18:05:52', '__system', '2023-03-27 18:05:52', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (350, 1, '单选', 'radio', 'VoteSubjectType', NULL, NULL, 'N', '__system', '2023-03-27 18:29:11', '__system', '2023-03-27 18:29:11', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (351, 2, '多选', 'checkbox', 'VoteSubjectType', NULL, NULL, 'N', '__system', '2023-03-27 18:29:11', '__system', '2023-03-27 18:29:11', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (352, 3, '输入', 'input', 'VoteSubjectType', NULL, NULL, 'N', '__system', '2023-03-27 18:29:11', '__system', '2023-03-27 18:29:11', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (353, 1, '草稿', '0', 'CustomFormStatus', NULL, NULL, 'N', '__system', '2023-06-11 10:26:02', '__system', '2023-06-11 10:26:02', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (354, 2, '已发布', '10', 'CustomFormStatus', NULL, 'success', 'N', '__system', '2023-06-11 10:26:02', '__system', '2023-06-11 10:35:54', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (355, 3, '已下线', '20', 'CustomFormStatus', NULL, 'warning', 'N', '__system', '2023-06-11 10:26:02', '__system', '2023-06-11 10:35:58', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (356, 1, '站点', 'site', 'ExtendModelDataType', NULL, NULL, 'N', '__system', '2023-06-15 11:52:51', '__system', '2023-06-15 11:52:51', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (357, 2, '栏目', 'catalog', 'ExtendModelDataType', NULL, NULL, 'N', '__system', '2023-06-15 11:52:51', '__system', '2023-06-15 11:52:51', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (358, 3, '内容', 'content', 'ExtendModelDataType', NULL, NULL, 'N', '__system', '2023-06-15 11:52:51', '__system', '2023-06-15 11:52:51', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (359, 1, 'DICT.CustomFormRule.0', '0', 'CustomFormRule', NULL, NULL, 'N', '__system', '2023-06-15 20:47:34', '__system', '2023-06-15 20:47:34', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (360, 2, 'DICT.CustomFormRule.1', '1', 'CustomFormRule', NULL, NULL, 'N', '__system', '2023-06-15 20:47:35', '__system', '2023-06-15 20:47:35', NULL);
INSERT INTO `sys_dict_data` (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark) VALUES (361, 3, 'DICT.CustomFormRule.2', '2', 'CustomFormRule', NULL, NULL, 'N', '__system', '2023-06-15 20:47:35', '__system', '2023-06-15 20:47:35', NULL);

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
-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`(
    `dict_id`     bigint       NOT NULL COMMENT '字典主键',
    `dict_name`   varchar(100) NOT NULL DEFAULT '' COMMENT '字典名称',
    `dict_type`   varchar(100) NOT NULL DEFAULT '' COMMENT '字典类型',
    `create_by`   varchar(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL     DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`dict_id`) USING BTREE,
    UNIQUE INDEX `dict_type` (`dict_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '字典类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES (126, '是/否', 'YesOrNo', '_system', '2023-02-16 18:48:43', '_system', '2023-02-16 18:48:43', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (128, '成功/失败', 'SuccessOrFail', '_system', '2023-02-16 18:50:04',
        '_system', '2023-02-16 18:50:04', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (133, '性别', 'Gender', '_system', '2023-02-17 14:28:06', '_system',
        '2023-02-17 14:28:06', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (134, '国际化语言标签', 'I18nDictType', '_system', '2023-02-17 14:28:06',
        '_system', '2023-02-17 14:28:06', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (135, '登录日志类型', 'LoginLogType', '_system', '2023-02-17 14:28:07',
        '_system', '2023-02-17 14:28:07', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (137, '通知状态', 'NoticeStatus', '_system', '2023-02-17 15:11:42',
        '_system', '2023-02-17 15:11:42', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (138, '通知类型', 'NoticeType', '_system', '2023-02-17 15:11:42',
        '_system', '2023-02-17 15:11:42', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (141, '后台用户状态', 'SysUserStatus', '_system', '2023-02-17 15:22:43',
        '_system', '2023-02-17 15:22:43', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (145, '密码重试策略', 'SecurityPasswordRetryStrategy', '_system',
        '2023-02-17 16:21:52', '_system', '2023-02-17 16:21:52', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (146, '密码校验规则', 'SecurityPasswordRule', '_system',
        '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (147, '密码敏感信息', 'SecurityPasswordSensitive', '_system',
        '2023-02-17 16:21:53', '_system', '2023-02-17 16:21:53', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (152, '内容属性', 'CMSContentAttribute', '_system',
        '2023-02-19 00:11:56', '_system', '2023-02-19 00:11:56', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (153, '内容状态', 'CMSContentStatus', '_system', '2023-02-19 00:11:56',
        '_system', '2023-02-19 00:11:56', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (155, '静态文件类型', 'CMSStaticSuffix', '_system',
        '2023-02-19 00:11:56', '_system', '2023-02-19 00:11:56', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (156, '内容状态', 'CMSPageWidgetStatus', '_system',
        '2023-02-19 00:13:25', '_system', '2023-02-19 00:13:25', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (157, '元数据控件类型', 'MetaControlType', '_system',
        '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (158, '元数据字段类型', 'MetaFieldType', '_system',
        '2023-02-24 18:59:20', '_system', '2023-02-24 18:59:20', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (159, '启用/禁用', 'EnableOrDisable', '_system', '2023-02-25 11:16:34',
        '_system', '2023-02-25 11:16:34', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (160, '自定义词库类型', 'SearchDictWordType', '__system',
        '2023-03-14 16:19:13', '__system', '2023-03-14 16:19:13', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (162, '会员用户状态', 'MemberStatus', '__system', '2023-03-21 16:17:30',
        '__system', '2023-03-21 16:24:07', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (163, '评论状态', 'CommentAuditStatus', '__system',
        '2023-03-25 21:49:27', '__system', '2023-03-25 21:49:27', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (165, '调查投票状态', 'VoteStatus', '__system', '2023-03-27 17:01:35',
        '__system', '2023-03-27 17:01:35', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (166, '调查投票主题类型', 'VoteSubjectType', '__system',
        '2023-03-27 17:01:35', '__system', '2023-03-27 17:01:35', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (167, '调查投票状态', 'VoteViewType', '__system', '2023-03-27 18:05:52',
        '__system', '2023-03-27 18:05:52', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (168, '自定义表单状态', 'CustomFormStatus', '__system',
        '2023-06-11 10:26:02', '__system', '2023-06-11 10:26:02', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (169, '扩展模型数据类型', 'ExtendModelDataType', '__system',
        '2023-06-15 11:52:51', '__system', '2023-06-15 11:52:51', NULL);
INSERT INTO `sys_dict_type` (dict_id, dict_name, dict_type, create_by,
                             create_time, update_by, update_time, remark)
VALUES (170, 'DICT.CustomFormRule', 'CustomFormRule', '__system',
        '2023-06-15 20:47:34', '__system', '2023-06-15 20:47:34', NULL);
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
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(183, '体裁分类', 'genreClass', 'admin', '2024-04-02 13:29:19', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(184, '五公开分类', 'fiveInfoClass', 'admin', '2024-04-02 13:33:00', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(185, '项目公开分类', 'projectPublicClass', 'admin', '2024-04-02 13:33:51', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(186, '有效性', 'Validity', 'admin', '2024-04-02 13:34:41', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(187, '公开方式', 'disclosureWay', 'admin', '2024-04-02 13:35:36', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(188, '审核程序', 'approveSystem', 'admin', '2024-04-02 13:36:06', '', NULL, NULL);
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark) VALUES(189, '服务对象分类', 'serverObjectClass', 'admin', '2024-04-02 14:19:46', '', NULL, NULL);

-- ----------------------------
-- Table structure for sys_i18n_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_i18n_dict`;
CREATE TABLE `sys_i18n_dict`(
    `dict_id`    bigint       NOT NULL,
    `lang_tag`   varchar(10)  NOT NULL COMMENT '语言ID',
    `lang_key`   varchar(100) NOT NULL COMMENT '国际化字符键',
    `lang_value` varchar(255) NOT NULL COMMENT '国际化字符值',
    PRIMARY KEY (`dict_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_i18n_dict
-- ----------------------------
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (18, 'en', 'MENU.NAME.2000', 'HMI Management');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (19, 'en', 'MENU.NAME.2001', 'Advertisement');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (20, 'en', 'MENU.NAME.2002', 'CDKey');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (91, 'en', 'MENU.NAME.2022', 'Content');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (92, 'en', 'MENU.NAME.2023', 'Contents');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (93, 'en', 'MENU.NAME.2024', 'Resources');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (94, 'en', 'MENU.NAME.1', 'System');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (95, 'en', 'MENU.NAME.100', 'User');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (96, 'en', 'MENU.NAME.101', 'Role');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (97, 'en', 'MENU.NAME.102', 'Menu');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (98, 'en', 'MENU.NAME.103', 'Department');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (99, 'en', 'MENU.NAME.104', 'Post');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (100, 'en', 'MENU.NAME.105', 'Dictionary');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (101, 'en', 'MENU.NAME.106', 'Config');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (102, 'en', 'MENU.NAME.107', 'Notice');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (103, 'en', 'MENU.NAME.108', 'Logs');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (104, 'en', 'MENU.NAME.500', 'Operation Log');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (105, 'en', 'MENU.NAME.501', 'Login Log');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (106, 'en', 'MENU.NAME.2009', 'IP Rule');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (107, 'en', 'MENU.NAME.2014', 'I18n');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (108, 'en', 'MENU.NAME.2040', 'Security');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (109, 'en', 'MENU.NAME.2', 'Monitor');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (110, 'en', 'MENU.NAME.109', 'Online User');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (111, 'en', 'MENU.NAME.110', 'Cron Job');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (112, 'en', 'MENU.NAME.111', 'Database');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (113, 'en', 'MENU.NAME.112', 'Server');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (114, 'en', 'MENU.NAME.113', 'Redis');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (115, 'en', 'MENU.NAME.114', 'Cache List');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (116, 'en', 'MENU.NAME.3', 'Tools');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (117, 'en', 'MENU.NAME.115', 'Form Generator');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (118, 'en', 'MENU.NAME.116', 'Code Generator');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (119, 'en', 'MENU.NAME.2031', 'Icons');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (120, 'en', 'MENU.NAME.2021', 'Statistics');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (121, 'en', 'MENU.NAME.2035', 'Interactive');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (122, 'en', 'MENU.NAME.2036', 'Friend Link');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (123, 'en', 'MENU.NAME.2038', 'Advertise');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (124, 'en', 'MENU.NAME.2025', 'CMS');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (125, 'en', 'MENU.NAME.2026', 'Site');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (126, 'en', 'MENU.NAME.2027', 'Catalog');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (127, 'en', 'MENU.NAME.2028', 'Content');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (128, 'en', 'MENU.NAME.2029', 'Publish Pipe');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (129, 'en', 'MENU.NAME.2030', 'Template');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (130, 'en', 'MENU.NAME.2033', 'Files');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (131, 'en', 'MENU.NAME.2034', 'Directive');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (132, 'en', 'MENU.NAME.2037', 'Ext Model');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (133, 'en', 'MENU.NAME.2039', 'Words');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (134, 'en', 'MENU.NAME.2041', 'Async Task');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (155, 'zh-CN', 'MENU.NAME.2043', '系统日志');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (156, 'en', 'MENU.NAME.2043', 'System Logs');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (157, 'zh-CN', 'MENU.NAME.2051', '内容索引');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (158, 'en', 'MENU.NAME.2051', 'ContentIndex');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (159, 'zh-CN', 'MENU.NAME.2050', '用户登录日志');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (160, 'en', 'MENU.NAME.2050', 'User Login');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (161, 'zh-CN', 'MENU.NAME.2049', '用户操作日志');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (162, 'en', 'MENU.NAME.2049', 'User Operation');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (163, 'zh-CN', 'MENU.NAME.2034', '模板指令');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (164, 'zh-CN', 'MENU.NAME.2059', '任务调度');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (165, 'en', 'MENU.NAME.2059', 'XXL-JOB');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (166, 'zh-CN', 'MENU.NAME.2060', '会员管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (167, 'en', 'MENU.NAME.2060', 'Member');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (168, 'zh-CN', 'MENU.NAME.2080', '统计分析');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (169, 'en', 'MENU.NAME.2080', 'Statistics');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (170, 'zh-CN', 'MENU.NAME.2052', '索引词库');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (171, 'en', 'MENU.NAME.2052', 'Index Dict');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (172, 'zh-CN', 'MENU.NAME.2053', '搜索日志');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (173, 'en', 'MENU.NAME.2053', 'Search Log');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (174, 'zh-CN', 'MENU.NAME.2065', '评论管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (175, 'en', 'MENU.NAME.2065', 'Comment');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (176, 'zh-CN', 'MENU.NAME.2066', '调查问卷');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (177, 'en', 'MENU.NAME.2066', 'Vote');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (178, 'zh-CN', 'MENU.NAME.2063', '会员列表');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (179, 'en', 'MENU.NAME.2063', 'Member List');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (180, 'zh-CN', 'MENU.NAME.2062', '等级配置');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (181, 'en', 'MENU.NAME.2062', 'Level Config');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (182, 'zh-CN', 'MENU.NAME.2061', '经验配置');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (183, 'en', 'MENU.NAME.2061', 'Exp Config');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (184, 'zh-CN', 'MENU.NAME.2064', 'GroovyScript');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (185, 'en', 'MENU.NAME.2064', 'GroovyScript');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (186, 'zh-CN', 'MENU.NAME.2025', '内容管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (187, 'zh-CN', 'MENU.NAME.2035', '互动运营');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (188, 'zh-CN', 'MENU.NAME.1', '系统管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (189, 'zh-CN', 'MENU.NAME.2', '系统监控');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (190, 'zh-CN', 'MENU.NAME.3', '系统工具');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (191, 'zh-CN', 'MENU.NAME.2048', '日志菜单');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (192, 'en', 'MENU.NAME.2048', 'Logs');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (193, 'zh-CN', 'MENU.NAME.2026', '站点管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (194, 'zh-CN', 'MENU.NAME.2027', '栏目管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (195, 'zh-CN', 'MENU.NAME.2028', '内容管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (196, 'zh-CN', 'MENU.NAME.2024', '资源管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (197, 'zh-CN', 'MENU.NAME.2029', '发布通道');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (198, 'zh-CN', 'MENU.NAME.2030', '模板管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (199, 'zh-CN', 'MENU.NAME.2033', '文件管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (200, 'zh-CN', 'MENU.NAME.2037', '扩展模型');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (201, 'zh-CN', 'MENU.NAME.2039', '词汇管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (202, 'zh-CN', 'MENU.NAME.2036', '友链管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (203, 'zh-CN', 'MENU.NAME.2038', '广告管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (204, 'zh-CN', 'MENU.NAME.2067', '调查投票主题页');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (205, 'en', 'MENU.NAME.2067', 'Vote Subject');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (206, 'zh-CN', 'MENU.NAME.100', '用户管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (207, 'zh-CN', 'MENU.NAME.101', '角色管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (208, 'zh-CN', 'MENU.NAME.102', '菜单管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (209, 'zh-CN', 'MENU.NAME.103', '部门管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (210, 'zh-CN', 'MENU.NAME.104', '岗位管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (211, 'zh-CN', 'MENU.NAME.105', '字典管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (212, 'zh-CN', 'MENU.NAME.106', '参数设置');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (213, 'zh-CN', 'MENU.NAME.107', '通知公告');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (214, 'zh-CN', 'MENU.NAME.2014', '国际化管理');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (215, 'zh-CN', 'MENU.NAME.2040', '安全配置');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (216, 'zh-CN', 'MENU.NAME.109', '在线用户');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (217, 'zh-CN', 'MENU.NAME.111', '数据监控');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (218, 'zh-CN', 'MENU.NAME.112', '服务监控');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (219, 'zh-CN', 'MENU.NAME.113', '缓存监控');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (220, 'zh-CN', 'MENU.NAME.114', '缓存列表');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (221, 'zh-CN', 'MENU.NAME.2041', '异步任务');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (222, 'zh-CN', 'MENU.NAME.115', '表单构建');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (223, 'zh-CN', 'MENU.NAME.116', '代码生成');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (224, 'zh-CN', 'MENU.NAME.2031', 'ICONS预览');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (225, 'zh-CN', 'DICT.MetaFieldType.short_text', 'VARCHAR(50)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (226, 'en', 'DICT.MetaFieldType.short_text', 'VARCHAR(50)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (227, 'zh-CN', 'DICT.MetaFieldType.medium_text', 'VARCHAR(200)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (228, 'en', 'DICT.MetaFieldType.medium_text', 'VARCHAR(200)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (229, 'zh-CN', 'DICT.MetaFieldType.large_text', 'VARCHAR(2000)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (230, 'en', 'DICT.MetaFieldType.large_text', 'VARCHAR(2000)');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (231, 'zh-CN', 'DICT.MetaFieldType.clob_text', 'MEDIUMTEXT');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (232, 'en', 'DICT.MetaFieldType.clob_text', 'MEDIUMTEXT');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (233, 'zh-CN', 'DICT.MetaFieldType.long', 'LONG');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (234, 'en', 'DICT.MetaFieldType.long', 'LONG');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (235, 'zh-CN', 'DICT.MetaFieldType.double', 'DOUBLE');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (236, 'en', 'DICT.MetaFieldType.double', 'DOUBLE');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (237, 'zh-CN', 'DICT.MetaFieldType.datetime', 'DATETIME');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (238, 'en', 'DICT.MetaFieldType.datetime', 'DATETIME');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (239, 'zh-CN', 'MENU.NAME.2081', '定时任务');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (240, 'en', 'MENU.NAME.2081', 'Scheduled Task');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (245, 'zh-CN', 'MENU.NAME.430649774219333', '自定义表单');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value) VALUES (246, 'en', 'MENU.NAME.430649774219333', 'Custom Form');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (247, 'zh-CN', 'DICT.CMSContentSearchRange', '内容搜索范围');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (248, 'en', 'DICT.CMSContentSearchRange', 'Search Range');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (249, 'zh-CN', 'DICT.CMSContentApporveStatus', '内容审核状态');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (250, 'en', 'DICT.CMSContentApporveStatus', 'Apporve Status');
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
VALUES (263, 'zh-CN', 'DICT.CMSContentApporveStatus.0', '审核中');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (264, 'en', 'DICT.CMSContentApporveStatus.0', 'inReview');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (265, 'zh-CN', 'DICT.CMSContentApporveStatus.1', '审核通过');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (266, 'en', 'DICT.CMSContentApporveStatus.1', 'approved');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (267, 'zh-CN', 'DICT.CMSContentApporveStatus.2', '审核驳回');
INSERT INTO `sys_i18n_dict` (dict_id, lang_tag, lang_key, lang_value)
VALUES (268, 'en', 'DICT.CMSContentApporveStatus.2', 'reviewRejection');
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
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (277, 'zh-CN', 'MENU.NAME.4', '信息');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (278, 'en', 'MENU.NAME.4', 'Information');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (279, 'zh-CN', 'MENU.NAME.401', '信息管理');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (280, 'en', 'MENU.NAME.401', 'Information Management');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (281, 'zh-CN', 'MENU.NAME.402', '待办事项');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (282, 'en', 'MENU.NAME.402', 'Todo List');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (283, 'zh-CN', 'MENU.NAME.403', '文档管理');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (284, 'en', 'MENU.NAME.403', 'Document Management');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (285, 'zh-CN', 'MENU.NAME.4001', '我的信息');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (286, 'en', 'MENU.NAME.4001', 'My Infomation');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (287, 'zh-CN', 'MENU.NAME.4002', '我的申请');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (288, 'en', 'MENU.NAME.4002', 'My Application');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (289, 'zh-CN', 'MENU.NAME.4003', '待办事宜');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (290, 'en', 'MENU.NAME.4003', 'Todo List');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (291, 'zh-CN', 'MENU.NAME.4004', '已办事宜');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (292, 'en', 'MENU.NAME.4004', 'Completed List');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (293, 'zh-CN', 'MENU.NAME.4005', '管理事宜');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (294, 'en', 'MENU.NAME.4005', 'Application List');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (295, 'zh-CN', 'MENU.NAME.4006', '退回事宜');
INSERT INTO sys_i18n_dict (dict_id, lang_tag, lang_key, lang_value)
VALUES (296, 'en', 'MENU.NAME.4006', 'Return List');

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

-- ----------------------------
-- Table structure for sys_logininfor
-- ----------------------------
DROP TABLE IF EXISTS `sys_logininfor`;
CREATE TABLE `sys_logininfor`(
    `info_id`        bigint        NOT NULL AUTO_INCREMENT COMMENT '访问ID',
    `user_type`      varchar(255)  NULL DEFAULT NULL COMMENT '用户类型',
    `user_id`        varchar(255)  NULL DEFAULT NULL COMMENT '用户ID',
    `user_name`      varchar(50)   NULL DEFAULT '' COMMENT '用户账号',
    `ipaddr`         varchar(128)  NULL DEFAULT '' COMMENT '登录IP地址',
    `login_location` varchar(255)  NULL DEFAULT '' COMMENT '登录地点',
    `browser`        varchar(50)   NULL DEFAULT '' COMMENT '浏览器类型',
    `os`             varchar(50)   NULL DEFAULT '' COMMENT '操作系统',
    `status`         char(1)       NULL DEFAULT '0' COMMENT '登录状态（0成功 1失败）',
    `msg`            varchar(2000) NULL DEFAULT '' COMMENT '提示消息',
    `login_time`     datetime(0)   NULL DEFAULT NULL COMMENT '访问时间',
    `log_type`       varchar(20)   NULL DEFAULT NULL COMMENT '日志类型（Login/Logou/Register）',
    PRIMARY KEY (`info_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统访问记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`(
    `menu_id`     bigint       NOT NULL COMMENT '菜单ID',
    `menu_name`   varchar(50)  NOT NULL COMMENT '菜单名称',
    `parent_id`   bigint       NULL DEFAULT 0 COMMENT '父菜单ID',
    `order_num`   int          NULL DEFAULT 0 COMMENT '显示顺序',
    `path`        varchar(200) NULL DEFAULT '' COMMENT '路由地址',
    `component`   varchar(255) NULL DEFAULT NULL COMMENT '组件路径',
    `query`       varchar(255) NULL DEFAULT NULL COMMENT '路由参数',
    `is_frame`    char(1)      NULL DEFAULT '1' COMMENT '是否为外链（Y是 N否）',
    `is_cache`    char(1)      NULL DEFAULT '0' COMMENT '是否缓存（Y缓存 N不缓存）',
    `menu_type`   char(1)      NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    `visible`     char(1)      NULL DEFAULT '0' COMMENT '菜单状态（Y显示 N隐藏）',
    `status`      char(1)      NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
    `perms`       varchar(100) NULL DEFAULT NULL COMMENT '权限标识',
    `icon`        varchar(100) NULL DEFAULT '#' COMMENT '菜单图标',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT '' COMMENT '备注',
    `child_type` char(1) DEFAULT 'M' NULL COMMENT '子级别标识（M:菜单C:栏目R:分类',
    PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1, '系统管理', 0, 40, 'system', NULL, '', 'N', 'Y', 'M', 'Y', '0', 'system:view', 'system', 'admin', '2022-11-24 11:06:22', 'admin', '2023-11-21 15:19:38', '系统管理目录', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2, '系统监控', 0, 50, 'monitor', NULL, '', 'N', 'Y', 'M', 'N', '0', 'monitor:view', 'monitor', 'admin', '2022-11-24 11:06:22', 'admin', '2023-11-21 15:19:35', '系统监控目录', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(3, '系统工具', 0, 60, 'tool', NULL, '', 'N', 'Y', 'M', 'N', '0', 'tool:view', 'tool', 'admin', '2022-11-24 11:06:22', 'admin', '2023-11-21 15:19:42', '系统工具目录', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(100, '用户管理', 1, 1, 'user', 'system/user/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:user:view', 'user', 'admin', '2022-11-24 11:06:22', 'admin', '2023-11-23 16:29:32', '用户管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(101, '角色管理', 1, 2, 'role', 'system/role/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:role:view', 'peoples', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:17', '角色管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:menu:view', 'tree-table', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:21', '菜单管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:dept:view', 'tree', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:25', '部门管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(104, '岗位管理', 1, 5, 'post', 'system/post/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:post:view', 'post', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:30', '岗位管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(105, '字典管理', 1, 6, 'dict', 'system/dict/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:dict:view', 'dict', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:35', '字典管理菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(106, '参数设置', 1, 7, 'config', 'system/config/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:config:view', 'edit', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:41', '参数设置菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(107, '通知公告', 1, 8, 'notice', 'system/notice/index', '', 'N', 'Y', 'C', 'Y', '0', 'system:notice:view', 'message', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:51:46', '通知公告菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', 'N', 'Y', 'C', 'Y', '0', 'monitor:online:view', 'online', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:52:23', '在线用户菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(111, '数据监控', 2, 4, 'druid', 'monitor/druid/index', '', 'N', 'Y', 'C', 'N', '0', 'monitor:druid:view', 'druid', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-17 15:18:09', '数据监控菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(112, '服务监控', 2, 5, 'server', 'monitor/server/index', '', 'N', 'Y', 'C', 'Y', '0', 'monitor:server:view', 'server', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:52:34', '服务监控菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(113, '缓存监控', 2, 6, 'cache', 'monitor/cache/index', '', 'N', 'Y', 'C', 'Y', '0', 'monitor:cache:view', 'redis', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:52:38', '缓存监控菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(114, '缓存列表', 2, 7, 'cacheList', 'monitor/cache/list', '', 'N', 'Y', 'C', 'Y', '0', 'monitor:cache:view', 'redis-list', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:52:42', '缓存列表菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(115, '表单构建', 3, 1, 'build', 'tool/build/index', '', 'N', 'Y', 'C', 'N', '0', 'tool:build:view', 'build', 'admin', '2022-11-24 11:06:22', 'test', '2023-04-14 11:18:07', '表单构建菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(116, '代码生成', 3, 2, 'gen', 'tool/gen/index', '', 'N', 'Y', 'C', 'Y', '0', 'tool:gen:view', 'code', 'admin', '2022-11-24 11:06:22', 'admin', '2023-04-13 18:55:28', '代码生成菜单', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1001, '用户新增', 100, 2, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1002, '用户修改', 100, 3, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1003, '用户删除', 100, 4, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1004, '用户导出', 100, 5, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:export', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1005, '用户导入', 100, 6, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:import', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1006, '重置密码', 100, 7, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:user:resetPwd', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1008, '角色新增', 101, 2, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:role:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1009, '角色修改', 101, 3, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:role:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1010, '角色删除', 101, 4, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:role:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1011, '角色导出', 101, 5, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:role:export', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1013, '菜单新增', 102, 2, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:menu:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1014, '菜单修改', 102, 3, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:menu:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1015, '菜单删除', 102, 4, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:menu:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1017, '部门新增', 103, 2, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dept:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1018, '部门修改', 103, 3, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dept:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1019, '部门删除', 103, 4, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dept:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1021, '岗位新增', 104, 2, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:post:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1022, '岗位修改', 104, 3, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:post:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1023, '岗位删除', 104, 4, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:post:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1024, '岗位导出', 104, 5, '', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:post:export', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1026, '字典新增', 105, 2, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dict:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1027, '字典修改', 105, 3, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dict:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1028, '字典删除', 105, 4, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dict:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1029, '字典导出', 105, 5, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:dict:export', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1031, '参数新增', 106, 2, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:config:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1032, '参数修改', 106, 3, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:config:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1033, '参数删除', 106, 4, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:config:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1034, '参数导出', 106, 5, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:config:export', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1036, '公告新增', 107, 2, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:notice:add', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1037, '公告修改', 107, 3, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:notice:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1038, '公告删除', 107, 4, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'system:notice:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1046, '在线查询', 109, 1, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'monitor:online:query', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1047, '批量强退', 109, 2, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'monitor:online:batchLogout', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1048, '单条强退', 109, 3, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'monitor:online:forceLogout', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1056, '生成修改', 116, 2, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'tool:gen:edit', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1057, '生成删除', 116, 3, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'tool:gen:remove', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1058, '导入代码', 116, 4, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'tool:gen:import', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1059, '预览代码', 116, 5, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'tool:gen:preview', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(1060, '生成代码', 116, 6, '#', '', '', 'N', 'Y', 'F', 'Y', '0', 'tool:gen:code', '#', 'admin', '2022-11-24 11:06:22', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2014, '国际化管理', 1, 11, 'i18n/dict', 'system/i18n/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'system:i18ndict:view', 'language', 'admin', '2023-01-10 16:13:48', 'admin', '2023-04-13 18:51:52', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2017, '国际化新增', 2014, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'system:i18ndict:add', '#', 'admin', '2023-01-10 16:15:51', 'admin', '2023-01-10 16:17:10', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2018, '国际化修改', 2014, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'system:i18ndict:edit', '#', 'admin', '2023-01-10 16:16:06', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2019, '国际化删除', 2014, 4, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'system:i18ndict:remove', '#', 'admin', '2023-01-10 16:16:27', 'admin', '2023-01-10 16:16:41', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2020, '国际化导出', 2014, 5, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'system:i18ndict:export', '#', 'admin', '2023-01-10 16:17:00', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2025, '内容管理', 0, 35, 'configs', NULL, NULL, 'N', 'Y', 'M', 'Y', '0', 'cms:view', 'documentation', 'admin', '2023-01-17 16:31:18', 'admin', '2023-11-22 15:51:16', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2026, '站点管理', 2025, 1, 'site', 'cms/contentcore/site', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:site:view', 'cascader', 'admin', '2023-01-17 16:31:45', 'admin', '2023-04-13 18:37:57', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2027, '栏目管理', 2025, 2, 'catalog', 'cms/contentcore/catalog', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:catalog:view', 'tree-table', 'admin', '2023-01-17 16:32:16', 'admin', '2023-04-13 18:38:03', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2028, '内容管理', 2025, 3, 'content', 'cms/contentcore/content', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:content:view', 'list', 'admin', '2023-01-17 16:32:52', 'admin', '2023-04-13 18:38:09', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2029, '发布通道', 2025, 5, 'publishpipe', 'cms/contentcore/publishPipe', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:publishpipe:view', 'component', 'admin', '2023-01-17 16:33:26', 'admin', '2023-04-13 18:38:15', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2030, '模板管理', 2025, 6, 'template', 'cms/contentcore/template', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:template:view', 'code', 'admin', '2023-01-17 16:33:58', 'admin', '2023-04-13 18:38:23', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2031, 'ICONS预览', 3, 3, 'icons', 'components/icons/index', NULL, 'N', 'Y', 'C', 'Y', '0', NULL, 'icon', 'admin', '2023-01-17 16:38:48', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2034, '模板指令', 2025, 8, 'staticize', 'cms/staticize/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:staticize:view', 'code', 'admin', '2023-01-17 16:43:09', 'admin', '2023-04-13 18:38:41', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2035, '互动运营', 0, 36, 'operations', NULL, NULL, 'N', 'Y', 'M', 'N', '0', 'operations:view', 'example', 'admin', '2023-01-17 16:47:20', 'admin', '2023-11-21 15:19:09', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2036, '友链管理', 2035, 1, 'link', 'cms/link/linkGroup', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:friendlink:view', 'link', 'admin', '2023-01-17 16:47:51', 'admin', '2023-04-13 18:41:43', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2037, '扩展模型', 2025, 9, 'exmodel', 'cms/exmodel/model', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:exmodel:view', 'form', 'admin', '2023-01-17 16:48:38', 'admin', '2023-04-13 18:38:48', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2038, '广告管理', 2035, 2, 'advertisement', 'cms/ad/adSpace', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:advertisement:view', 'button', 'admin', '2023-01-17 16:49:16', 'admin', '2023-04-13 18:43:04', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2039, '词汇管理', 2025, 10, 'word', 'word/word', NULL, 'N', 'Y', 'C', 'Y', '0', 'word:view', 'input', 'admin', '2023-01-17 16:50:46', 'admin', '2023-04-13 18:58:55', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2040, '安全配置', 1, 12, 'security/config', 'system/security/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'system:security:view', 'shield-user-line', 'admin', '2023-01-17 16:52:57', 'admin', '2023-04-13 18:51:58', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2041, '异步任务', 2, 3, 'async', 'monitor/async/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'monitor:async:view', 'list', 'admin', '2023-02-02 11:29:24', 'admin', '2023-04-13 18:52:19', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2043, '系统日志', 2, 8, 'logs', 'monitor/logs/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'monitor:logs:view', 'list', 'admin', '2023-02-25 11:13:02', 'admin', '2023-04-13 18:52:48', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2048, '日志菜单', 0, 999, 'logMenus', NULL, NULL, 'N', 'Y', 'M', 'N', '0', NULL, 'list', 'admin', '2023-02-25 13:12:01', 'admin', '2023-11-21 14:01:16', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2049, '用户操作日志', 2048, 3, '/monitor/logs/operation', 'monitor/logs/operation', NULL, 'N', 'Y', 'C', 'N', '0', '', 'button', 'admin', '2023-02-25 13:13:55', 'admin', '2023-04-13 18:57:15', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2050, '用户登录日志', 2048, 2, '/monitor/logs/logininfo', 'monitor/logs/logininfo', NULL, 'N', 'Y', 'C', 'N', '0', '', 'logininfor', 'admin', '2023-02-25 13:16:16', 'admin', '2023-04-13 18:57:10', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2051, '内容索引', 2025, 11, 'search/index', 'cms/search/indexList', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:contentindex:view', 'documentation', 'admin', '2023-03-13 17:32:02', 'admin', '2023-04-13 18:39:07', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2052, '索引词库', 2025, 12, 'dictWord', 'search/dictWord', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:search:dict', 'input', 'admin', '2023-03-14 16:26:55', 'admin', '2023-03-28 18:46:23', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2053, '搜索日志', 2025, 13, 'searchLog', 'search/searchLog', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:search:log', 'log', 'admin', '2023-03-14 16:28:53', 'admin', '2023-03-28 18:46:31', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2059, '任务调度', 2, 2, 'http://localhost:18080/xxl-job-admin/', NULL, NULL, 'Y', 'Y', 'C', 'Y', '0', NULL, 'job', 'admin', '2023-03-16 09:45:40', 'admin', '2023-03-16 15:12:42', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2060, '会员管理', 0, 37, 'member', NULL, NULL, 'N', 'Y', 'M', 'N', '0', 'member', 'peoples', 'admin', '2023-03-20 17:35:56', 'admin', '2023-11-21 15:19:11', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2061, '经验配置', 2060, 3, 'expConfig', 'member/expConfig', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:exp:view', 'button', 'admin', '2023-03-20 17:38:23', 'admin', '2023-04-13 18:47:38', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2062, '等级配置', 2060, 2, 'levelConfig', 'member/levelConfig', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:level:view', 'guide', 'admin', '2023-03-20 17:44:07', 'admin', '2023-04-13 18:47:32', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2063, '会员列表', 2060, 1, 'list', 'member/memberList', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:list:view', 'peoples', 'admin', '2023-03-20 19:00:00', 'admin', '2023-04-13 18:46:43', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2064, 'GroovyScript', 3, 0, 'groovy', 'system/groovy/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'tool:groovy:exec', 'bug', 'admin', '2023-03-24 18:42:07', 'admin', '2023-04-15 14:54:41', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2065, '评论管理', 2035, 3, 'comment', 'comment/commentList', NULL, 'N', 'Y', 'C', 'Y', '0', 'comment:view', 'chat', 'admin', '2023-03-25 22:43:55', 'admin', '2023-04-13 18:45:14', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2066, '调查投票', 2035, 4, 'vote', 'vote/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'vote:view', 'radio', 'admin', '2023-03-27 16:42:30', 'admin', '2023-04-13 18:45:35', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2067, '调查投票主题页', 2035, 99, 'vote/subjects', 'vote/subjectList', NULL, 'N', 'Y', 'C', 'N', '0', '', 'build', 'admin', '2023-03-27 16:43:48', 'admin', '2023-04-13 18:57:51', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2069, '审核', 2065, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'comment:audit', '#', 'admin', '2023-03-28 18:42:56', 'admin', '2023-04-13 18:45:23', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2070, '删除', 2065, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'comment:delete', '#', 'admin', '2023-03-28 18:43:12', 'admin', '2023-04-13 18:45:27', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2071, '新增', 2066, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:add', '#', 'admin', '2023-03-28 18:43:35', 'admin', '2023-04-13 18:45:40', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2072, '编辑', 2066, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:edit', '#', 'admin', '2023-03-28 18:43:55', 'admin', '2023-04-13 18:45:44', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2073, '删除', 2066, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:delete', '#', 'admin', '2023-03-28 18:44:07', 'admin', '2023-04-13 18:45:48', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2074, '新增', 2036, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:add', '#', 'admin', '2023-03-28 18:44:33', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2075, '编辑', 2036, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:edit', '#', 'admin', '2023-03-28 18:44:45', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2076, '删除', 2036, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:delete', '#', 'admin', '2023-03-28 18:44:55', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2080, '统计分析', 0, 38, 'statistics', 'stat/index', NULL, 'N', 'Y', 'C', 'N', '0', 'stat:view', 'chart', 'admin', '2023-04-04 09:36:09', 'admin', '2023-11-21 15:19:24', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2081, '定时任务', 2, 2, 'task', 'monitor/task/index', NULL, 'N', 'Y', 'C', 'Y', '0', NULL, 'job', 'admin', '2023-05-06 19:11:08', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(430649774219333, '自定义表单', 2035, 5, 'customform', 'cms/customform/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:custom:view', 'form', 'admin', '2023-06-20 23:38:27', '', NULL, '', 'M');
-- new menus
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path,
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2048, '日志菜单', 0, 999, 'logMenus', NULL, NULL, 'N', 'Y', 'M', 'N', '0', NULL, 'list', 'admin', '2023-02-25 13:12:01', 'admin', '2023-11-21 14:01:16', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2049, '用户操作日志', 2048, 3, '/monitor/logs/operation', 'monitor/logs/operation', NULL, 'N', 'Y', 'C', 'N', '0', '', 'button', 'admin', '2023-02-25 13:13:55', 'admin', '2023-04-13 18:57:15', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2050, '用户登录日志', 2048, 2, '/monitor/logs/logininfo', 'monitor/logs/logininfo', NULL, 'N', 'Y', 'C', 'N', '0', '', 'logininfor', 'admin', '2023-02-25 13:16:16', 'admin', '2023-04-13 18:57:10', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2051, '内容索引', 2025, 11, 'search/index', 'cms/search/indexList', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:contentindex:view', 'documentation', 'admin', '2023-03-13 17:32:02', 'admin', '2023-04-13 18:39:07', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2052, '索引词库', 2025, 12, 'dictWord', 'search/dictWord', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:search:dict', 'input', 'admin', '2023-03-14 16:26:55', 'admin', '2023-03-28 18:46:23', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2053, '搜索日志', 2025, 13, 'searchLog', 'search/searchLog', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:search:log', 'log', 'admin', '2023-03-14 16:28:53', 'admin', '2023-03-28 18:46:31', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2059, '任务调度', 2, 2, 'http://localhost:18080/xxl-job-admin/', NULL, NULL, 'Y', 'Y', 'C', 'Y', '0', NULL, 'job', 'admin', '2023-03-16 09:45:40', 'admin', '2023-03-16 15:12:42', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2060, '会员管理', 0, 37, 'member', NULL, NULL, 'N', 'Y', 'M', 'N', '0', 'member', 'peoples', 'admin', '2023-03-20 17:35:56', 'admin', '2023-11-21 15:19:11', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2061, '经验配置', 2060, 3, 'expConfig', 'member/expConfig', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:exp:view', 'button', 'admin', '2023-03-20 17:38:23', 'admin', '2023-04-13 18:47:38', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2062, '等级配置', 2060, 2, 'levelConfig', 'member/levelConfig', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:level:view', 'guide', 'admin', '2023-03-20 17:44:07', 'admin', '2023-04-13 18:47:32', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2063, '会员列表', 2060, 1, 'list', 'member/memberList', NULL, 'N', 'Y', 'C', 'Y', '0', 'member:list:view', 'peoples', 'admin', '2023-03-20 19:00:00', 'admin', '2023-04-13 18:46:43', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2064, 'GroovyScript', 3, 0, 'groovy', 'system/groovy/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'tool:groovy:exec', 'bug', 'admin', '2023-03-24 18:42:07', 'admin', '2023-04-15 14:54:41', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2065, '评论管理', 2035, 3, 'comment', 'comment/commentList', NULL, 'N', 'Y', 'C', 'Y', '0', 'comment:view', 'chat', 'admin', '2023-03-25 22:43:55', 'admin', '2023-04-13 18:45:14', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2066, '调查投票', 2035, 4, 'vote', 'vote/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'vote:view', 'radio', 'admin', '2023-03-27 16:42:30', 'admin', '2023-04-13 18:45:35', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2067, '调查投票主题页', 2035, 99, 'vote/subjects', 'vote/subjectList', NULL, 'N', 'Y', 'C', 'N', '0', '', 'build', 'admin', '2023-03-27 16:43:48', 'admin', '2023-04-13 18:57:51', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2069, '审核', 2065, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'comment:audit', '#', 'admin', '2023-03-28 18:42:56', 'admin', '2023-04-13 18:45:23', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2070, '删除', 2065, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'comment:delete', '#', 'admin', '2023-03-28 18:43:12', 'admin', '2023-04-13 18:45:27', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2071, '新增', 2066, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:add', '#', 'admin', '2023-03-28 18:43:35', 'admin', '2023-04-13 18:45:40', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2072, '编辑', 2066, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:edit', '#', 'admin', '2023-03-28 18:43:55', 'admin', '2023-04-13 18:45:44', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2073, '删除', 2066, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'vote:delete', '#', 'admin', '2023-03-28 18:44:07', 'admin', '2023-04-13 18:45:48', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2074, '新增', 2036, 1, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:add', '#', 'admin', '2023-03-28 18:44:33', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2075, '编辑', 2036, 2, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:edit', '#', 'admin', '2023-03-28 18:44:45', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2076, '删除', 2036, 3, '', NULL, NULL, 'N', 'Y', 'F', 'Y', '0', 'cms:friendlink:delete', '#', 'admin', '2023-03-28 18:44:55', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2080, '统计分析', 0, 38, 'statistics', 'stat/index', NULL, 'N', 'Y', 'C', 'N', '0', 'stat:view', 'chart', 'admin', '2023-04-04 09:36:09', 'admin', '2023-11-21 15:19:24', '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(2081, '定时任务', 2, 2, 'task', 'monitor/task/index', NULL, 'N', 'Y', 'C', 'Y', '0', NULL, 'job', 'admin', '2023-05-06 19:11:08', '', NULL, '', 'M');
INSERT INTO sys_menu
(menu_id, menu_name, parent_id, order_num, `path`, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type)
VALUES(430649774219333, '自定义表单', 2035, 5, 'customform', 'cms/customform/index', NULL, 'N', 'Y', 'C', 'Y', '0', 'cms:custom:view', 'form', 'admin', '2023-06-20 23:38:27', '', NULL, '', 'M');
-- new menus
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path,
                        component, query, is_frame, is_cache, menu_type,
                        visible, status, perms, icon, create_by, create_time,
                        update_by, update_time, remark, child_type)
VALUES (117, '流程定义', 1, 0, 'approve', 'system/approve/index', NULL, 'N',
        'Y', 'C', 'Y', '0', NULL, '#', 'admin', '2024-02-21 10:56:05', '', NULL,
        '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4, '信息', 0, 0, 'information', NULL, NULL, 'N', 'Y', 'M', 'Y', '0','information', '#', 'admin', '2023-11-21 15:02:13', 'admin', '2024-01-14 14:16:34', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (401, '信息管理', 4, 1, 'management', 'cms/contentcore/content', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:management:view', '#', 'admin', '2023-11-21 15:04:10', 'admin', '2024-01-14 14:35:27', '', 'C');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (402, '待办事项', 4, 2, 'todo', '', NULL, 'N', 'Y', 'M', 'Y', '0', '', '#', 'admin', '2023-11-21 15:05:59', 'admin', '2024-02-26 16:33:15', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (403, '文档管理', 4, 3, 'file', 'cms/contentcore/resourceClass', NULL, 'N', 'Y', 'C', 'Y', '0', 'information:file:view', '#', 'admin', '2023-11-21 15:06:51', 'admin', '2024-01-14 16:00:14', '', 'R');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4001, '我的信息', 402, 1, 'myInfo', 'cms/toDoList/myInfo/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:myContent:view', '#', 'admin', '2024-02-26 16:10:29', 'admin', '2024-02-26 19:04:58', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4002, '我的申请', 402, 2, 'myApply', 'cms/toDoList/myApply/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:myApplication:view', '#', 'admin', '2024-02-26 16:12:24', 'admin', '2024-02-26 19:05:03', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4003, '待办事宜', 402, 3, 'pending', 'cms/toDoList/pending/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:waitFromApprove:view', '#', 'admin', '2024-02-26 16:13:37', 'admin', '2024-02-26 19:05:10', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4004, '已办事宜', 402, 4, 'done', 'cms/toDoList/done/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:finish:view', '#', 'admin', '2024-02-26 16:14:31', 'admin', '2024-02-26 19:05:15', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4005, '管理事宜', 402, 5, 'manage', 'cms/toDoList/manage/list', NULL, 'N', 'Y', 'C', 'Y', '0', 'approve:management:view', '#', 'admin', '2024-03-07 15:18:32', 'admin', '2024-03-07 16:20:49', '', 'M');
INSERT INTO `sys_menu` (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark, child_type) VALUES (4006, '退回事宜', 402, 6, 'sendBack', 'cms/toDoList/sendBack/list', NULL, 'N', 'Y', 'C', 'Y', '0',  'approve:return:view', '#', 'admin', '2024-02-26 19:00:46', 'admin',  '2024-02-26 19:07:43', '', 'M');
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
-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice`(
    `notice_id`      bigint       NOT NULL COMMENT '公告ID',
    `notice_title`   varchar(50)  NOT NULL COMMENT '公告标题',
    `notice_type`    char(1)      NOT NULL COMMENT '公告类型（1通知 2公告）',
    `notice_content` longblob     NULL COMMENT '公告内容',
    `status`         char(1)      NULL DEFAULT '0' COMMENT '公告状态（0正常 1关闭）',
    `create_by`      varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`    datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`      varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`    datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`         varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`notice_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通知公告表' ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`(
    `oper_id`         bigint        NOT NULL AUTO_INCREMENT COMMENT '日志主键',
    `title`           varchar(50)   NULL DEFAULT '' COMMENT '模块标题',
    `business_type`   varchar(50)   NULL DEFAULT '0' COMMENT '业务类型',
    `method`          varchar(200)  NULL DEFAULT '' COMMENT '方法名称',
    `request_method`  varchar(10)   NULL DEFAULT '' COMMENT '请求方式',
    `operator_type`   varchar(20)   NULL DEFAULT '0' COMMENT '操作人类型',
    `oper_uid`        bigint        NULL DEFAULT NULL COMMENT '操作人员ID',
    `oper_name`       varchar(50)   NULL DEFAULT '' COMMENT '操作人员',
    `dept_name`       varchar(50)   NULL DEFAULT '' COMMENT '部门名称',
    `oper_url`        varchar(255)  NULL DEFAULT '' COMMENT '请求URL',
    `oper_ip`         varchar(128)  NULL DEFAULT '' COMMENT '主机地址',
    `oper_location`   varchar(255)  NULL DEFAULT '' COMMENT '操作地点',
    `request_args`    varchar(2000) NULL DEFAULT '' COMMENT '请求参数',
    `response_result` varchar(2000) NULL DEFAULT '' COMMENT '响应结果',
    `response_code`   int           NULL DEFAULT 0 COMMENT '响应状态',
    `oper_time`       datetime(0)   NULL DEFAULT NULL COMMENT '操作时间',
    `cost`            bigint        NULL DEFAULT NULL COMMENT '操作耗时',
    `user_agent`      varchar(255)  NULL DEFAULT NULL COMMENT '请求头User-Agent信息',
    `content_id` BIGINT COMMENT '内容ID',
    `content`    LONGTEXT COMMENT '文章正文',
    PRIMARY KEY (`oper_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`(
    `perm_id`     bigint       NOT NULL COMMENT 'id',
    `owner_type`  varchar(20)  NOT NULL COMMENT '所属对象类型',
    `owner`       varchar(100) NOT NULL COMMENT '所属对象唯一标识',
    `permissions` mediumtext   NULL COMMENT '功能授权信息',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`perm_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` (perm_id, owner_type, owner, permissions, create_by, create_time, update_by, update_time, remark) VALUES (11, 'Role', '2', '{\"Site\":\"{\\\"1630092239507464193\\\":[15]}\",\"Catalog\":\"{\\\"390570870935621\\\":[1007],\\\"390571116064837\\\":[1007],\\\"390567566614597\\\":[1007],\\\"390571037143109\\\":[1007],\\\"390571341672517\\\":[1007],\\\"390570590720069\\\":[1007],\\\"390571784261701\\\":[1007],\\\"390570663739461\\\":[1007],\\\"390567488348229\\\":[1007],\\\"405484342009925\\\":[127],\\\"390571977228357\\\":[1007],\\\"390571266605125\\\":[1007],\\\"390570940239941\\\":[1007],\\\"390571186876485\\\":[1007],\\\"390571481559109\\\":[1007],\\\"390570748936261\\\":[1007],\\\"390571673047109\\\":[1007],\\\"390572061470789\\\":[1007],\\\"390571397627973\\\":[1007],\\\"390571849691205\\\":[1007],\\\"390570814517317\\\":[1007]}\",\"Menu\":\"[\\\"system:user:resetPwd\\\",\\\"system:post:view\\\",\\\"tool:gen:edit\\\",\\\"monitor:druid:view\\\",\\\"system:dict:edit\\\",\\\"monitor:logs:view\\\",\\\"cms:friendlink:edit\\\",\\\"word:view\\\",\\\"cms:contentindex:view\\\",\\\"system:user:export\\\",\\\"system:role:remove\\\",\\\"system:menu:view\\\",\\\"monitor:online:view\\\",\\\"system:i18ndict:export\\\",\\\"cms:content:view\\\",\\\"cms:friendlink:add\\\",\\\"vote:add\\\",\\\"monitor:online:query\\\",\\\"system:notice:edit\\\",\\\"tool:gen:import\\\",\\\"cms:exmodel:view\\\",\\\"system:config:edit\\\",\\\"cms:advertisement:view\\\",\\\"cms:catalog:view\\\",\\\"system:config:view\\\",\\\"system:i18ndict:view\\\",\\\"tool:build:view\\\",\\\"system:menu:add\\\",\\\"system:dict:remove\\\",\\\"system:user:edit\\\",\\\"system:post:export\\\",\\\"system:role:edit\\\",\\\"stat:view\\\",\\\"member\\\",\\\"system:role:add\\\",\\\"system:menu:remove\\\",\\\"system:dict:add\\\",\\\"operations:view\\\",\\\"system:i18ndict:edit\\\",\\\"system:dept:edit\\\",\\\"system:post:add\\\",\\\"system:view\\\",\\\"system:security:view\\\",\\\"tool:view\\\",\\\"system:role:export\\\",\\\"cms:friendlink:view\\\",\\\"system:config:add\\\",\\\"cms:publishpipe:view\\\",\\\"vote:view\\\",\\\"comment:view\\\",\\\"cms:search:log\\\",\\\"system:dept:remove\\\",\\\"system:dict:view\\\",\\\"system:user:add\\\",\\\"vote:delete\\\",\\\"system:notice:remove\\\",\\\"system:i18ndict:remove\\\",\\\"member:level:view\\\",\\\"cms:staticize:view\\\",\\\"vote:edit\\\",\\\"monitor:online:forceLogout\\\",\\\"system:notice:view\\\",\\\"tool:gen:view\\\",\\\"system:post:edit\\\",\\\"member:exp:view\\\",\\\"comment:delete\\\",\\\"cms:search:dict\\\",\\\"system:dict:export\\\",\\\"system:post:remove\\\",\\\"cms:file:view\\\",\\\"system:user:remove\\\",\\\"system:user:import\\\",\\\"system:role:view\\\",\\\"system:config:export\\\",\\\"monitor:online:batchLogout\\\",\\\"monitor:server:view\\\",\\\"system:dept:view\\\",\\\"sys:groovy:exec\\\",\\\"cms:resource:view\\\",\\\"cms:site:view\\\",\\\"monitor:cache:view\\\",\\\"tool:gen:preview\\\",\\\"system:user:view\\\",\\\"system:i18ndict:add\\\",\\\"system:notice:add\\\",\\\"cms:template:view\\\",\\\"comment:audit\\\",\\\"monitor:async:view\\\",\\\"cms:friendlink:delete\\\",\\\"tool:gen:code\\\",\\\"cms:view\\\",\\\"member:list:view\\\",\\\"tool:gen:remove\\\",\\\"monitor:view\\\",\\\"system:menu:edit\\\",\\\"system:dept:add\\\",\\\"system:config:remove\\\"]\"}', '__system', '2023-04-11 09:30:43', 'test', '2023-04-13 23:48:26', NULL);
INSERT INTO `sys_permission` (perm_id, owner_type, owner, permissions, create_by, create_time, update_by, update_time, remark) VALUES (12, 'User', '2', '{\"Site\":\"{\\\"1630092239507464193\\\":[15],\\\"411683596922949\\\":[9]}\",\"Catalog\":\"{\\\"390567488348229\\\":[11],\\\"390567566614597\\\":[5],\\\"405683693432901\\\":[127],\\\"390570590720069\\\":[17],\\\"390570663739461\\\":[33],\\\"390570748936261\\\":[73]}\",\"Menu\":\"[\\\"cms:catalog:view\\\",\\\"cms:file:view\\\",\\\"cms:search:log\\\",\\\"cms:content:view\\\",\\\"cms:template:view\\\",\\\"cms:publishpipe:view\\\",\\\"word:view\\\",\\\"cms:contentindex:view\\\",\\\"cms:view\\\",\\\"cms:resource:view\\\",\\\"cms:search:dict\\\",\\\"cms:exmodel:view\\\",\\\"cms:site:view\\\",\\\"cms:staticize:view\\\"]\"}', '__system', '2023-04-11 09:42:11', 'admin', '2023-05-30 17:50:14', NULL);
INSERT INTO `sys_permission` (perm_id, owner_type, owner, permissions, create_by, create_time, update_by, update_time, remark) VALUES (13, 'Role', '3', '{}', '__system', '2023-04-11 09:42:11', '__system', '2023-04-11 09:42:11', NULL);
INSERT INTO `sys_permission` (perm_id, owner_type, owner, permissions, create_by, create_time, update_by, update_time, remark) VALUES (14, 'User', '1', '{\"Catalog\":\"{\\\"405875797549125\\\":[127],\\\"405885238427717\\\":[127],\\\"405885268967493\\\":[127],\\\"405875843448901\\\":[127]}\",\"Site\":\"{\\\"405885712339013\\\":[15],\\\"405885161701445\\\":[15],\\\"426205025054789\\\":[15],\\\"426206449627205\\\":[15],\\\"405886026604613\\\":[15],\\\"411683596922949\\\":[15]}\"}', 'admin', '2023-04-11 23:32:53', 'admin', '2023-04-11 23:32:53', NULL);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_post`;
CREATE TABLE `sys_post`(
    `post_id`     bigint       NOT NULL COMMENT '岗位ID',
    `post_code`   varchar(64)  NOT NULL COMMENT '岗位编码',
    `post_name`   varchar(50)  NOT NULL COMMENT '岗位名称',
    `post_sort`   int          NOT NULL COMMENT '显示顺序',
    `status`      char(1)      NOT NULL COMMENT '状态（0正常 1停用）',
    `create_by`   varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`   varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`      varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '岗位信息表' ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
    `role_id` bigint NOT NULL COMMENT '角色ID',
    `role_name` varchar(30) NOT NULL COMMENT '角色名称',
    `role_key` varchar(100) NOT NULL COMMENT '角色权限字符串',
    `role_sort` int NOT NULL COMMENT '显示顺序',
    `status` char(1) NOT NULL COMMENT '角色状态（0正常 1停用）',
    `create_by` varchar(64) NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) NULL DEFAULT NULL COMMENT '备注',
    `site_id` bigint NULL COMMENT '站点ID',
    PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- todo: rewrite too
-- ----------------------------
INSERT INTO `sys_role` (role_id, role_name, role_key, role_sort, status, create_by, create_time, update_by, update_time, remark) VALUES (1, '超级管理员', 'admin', 1, '0', 'admin', '2022-11-24 11:06:22', '', '2023-02-15 12:25:10', '超级管理员');
INSERT INTO `sys_role` (role_id, role_name, role_key, role_sort, status, create_by, create_time, update_by, update_time, remark) VALUES (2, '普通角色', 'common', 2, '0', 'admin', '2022-11-24 11:06:22', 'admin', '2023-01-31 14:24:23', '普通角色');
INSERT INTO `sys_role` (role_id, role_name, role_key, role_sort, status, create_by, create_time, update_by, update_time, remark) VALUES (3, '测试员', 'test', 3, '0', 'admin', '2023-02-02 18:04:48', '', '2023-02-07 09:44:54', NULL);

-- ----------------------------
-- Table structure for sys_scheduled_task
-- ----------------------------
DROP TABLE IF EXISTS `sys_scheduled_task`;
CREATE TABLE `sys_scheduled_task`  (
    `task_id` bigint NOT NULL,
    `task_type` varchar(50) NOT NULL,
    `status` varchar(1) NOT NULL,
    `task_trigger` varchar(10) NOT NULL,
    `trigger_args` varchar(255) NOT NULL,
    `create_by` varchar(64) NULL DEFAULT '' COMMENT '创建者',
    `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
    `update_by` varchar(64) NULL DEFAULT '' COMMENT '更新者',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
    `remark` varchar(500) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`task_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_scheduled_task_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_scheduled_task_log`;
CREATE TABLE `sys_scheduled_task_log`(
    `log_id`         bigint AUTO_INCREMENT NOT NULL,
    `task_id`        bigint                NOT NULL,
    `task_type`      varchar(50)           NOT NULL,
    `ready_time`     datetime(0)           NOT NULL,
    `start_time`     datetime(0)           NOT NULL,
    `end_time`       datetime(0)           NOT NULL,
    `interrupt_time` datetime(0)           NULL DEFAULT NULL,
    `percent`        int                   NULL DEFAULT NULL,
    `result`         varchar(1)            NOT NULL,
    `message`        varchar(2000)         NULL DEFAULT NULL,
    `log_time`       datetime(0)           NOT NULL,
    PRIMARY KEY (`log_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for sys_security_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_security_config`;
CREATE TABLE `sys_security_config`(
    `config_id`                    bigint       NOT NULL COMMENT '主键ID',
    `status`                       char(1)      NOT NULL COMMENT '是否启用，只有第一个启用状态的配置有效',
    `password_len_min`             int          NOT NULL COMMENT '密码最小长度',
    `password_len_max`             int          NOT NULL COMMENT '密码最大长度',
    `password_rule`                varchar(50)  NOT NULL COMMENT '密码校验规则',
    `password_sensitive`           varchar(255) NULL     DEFAULT NULL COMMENT '密码不可包含的敏感信息',
    `weak_passwords`               varchar(500) NULL     DEFAULT NULL COMMENT '弱密码集合',
    `force_modify_pwd_after_add`   char(1)      NOT NULL COMMENT '后台添加的用户首次登陆是否需要强制修改密码',
    `force_modify_pwd_after_reset` char(1)      NOT NULL COMMENT '后台重置密码后首次登陆是否需要强制修改密码',
    `password_expire_seconds`      int          NOT NULL COMMENT '密码有效期（单位：秒）',
    `password_retry_limit`         int          NOT NULL COMMENT '密码错误次数阈值',
    `password_retry_strategy`      varchar(20)  NOT NULL COMMENT '密码错误次数阈值触发后的处理策略',
    `password_retry_lock_seconds`  int          NOT NULL COMMENT '密码错误阈值触发锁定账号时长，单位：秒',
    `create_by`                    varchar(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time`                  datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`                    varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`                  datetime(0)  NULL     DEFAULT NULL COMMENT '更新时间',
    `remark`                       varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_security_config
-- ----------------------------
INSERT INTO `sys_security_config` (config_id, status, password_len_min, password_len_max, password_rule, password_sensitive, weak_passwords, force_modify_pwd_after_add, force_modify_pwd_after_reset, password_expire_seconds, password_retry_limit, password_retry_strategy, password_retry_lock_seconds, create_by, create_time, update_by, update_time, remark) VALUES (1, '1', 6, 16, 'NONE', '[]', NULL, 'N', 'N', 0, 0, 'NONE', 0, 'admin', '2023-02-03 19:22:17', 'admin', '2023-02-03 19:22:17', NULL);
INSERT INTO `sys_security_config` (config_id, status, password_len_min, password_len_max, password_rule, password_sensitive, weak_passwords, force_modify_pwd_after_add, force_modify_pwd_after_reset, password_expire_seconds, password_retry_limit, password_retry_strategy, password_retry_lock_seconds, create_by, create_time, update_by, update_time, remark) VALUES (2, '0', 6, 24, 'LETTER_NUMBER', '[\"ACCOUNT\",\"PHONE_NUMBER\"]', '123456a\n111111\nqweqwe', 'N', 'N', 0, 5, 'LOCK', 3600, 'admin', '2023-02-03 23:14:08', 'admin', '2023-04-20 00:02:12', NULL);

-- ----------------------------
-- Table structure for sys_storage_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_storage_config`;
CREATE TABLE `sys_storage_config`
(
    `config_id`     bigint       NOT NULL COMMENT '主键ID',
    `status`        char(1)      NOT NULL COMMENT '是否启用，只有第一个启用状态的配置有效',
    `storage_type`  varchar(20)  NOT NULL COMMENT '存储方式',
    `access_key`    varchar(100) NULL     DEFAULT NULL,
    `access_secret` varchar(100) NULL     DEFAULT NULL,
    `endpoint`      varchar(20)  NULL     DEFAULT NULL,
    `bucket`        varchar(500) NULL     DEFAULT NULL,
    `pipeline`      char(1)      NULL     DEFAULT NULL,
    `domain`        char(1)      NULL     DEFAULT NULL,
    `create_by`     varchar(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time`   datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`     varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`   datetime(0)  NULL     DEFAULT NULL COMMENT '更新时间',
    `remark`        varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`config_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`(
    `user_id`               bigint       NOT NULL COMMENT '用户ID',
    `dept_id`               bigint       NULL DEFAULT NULL COMMENT '部门ID',
    `user_name`             varchar(30)  NOT NULL COMMENT '用户账号',
    `nick_name`             varchar(30)  NOT NULL COMMENT '用户昵称',
    `real_name`             varchar(50)  NULL DEFAULT NULL COMMENT '真实姓名',
    `user_type`             varchar(2)   NULL DEFAULT '00' COMMENT '用户类型（00系统用户）',
    `email`                 varchar(50)  NULL DEFAULT '' COMMENT '用户邮箱',
    `phone_number`           varchar(11)  NULL DEFAULT '' COMMENT '手机号码',
    `sex`                   char(1)      NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
    `birthday`              datetime(0)  NULL DEFAULT NULL COMMENT '出生日期',
    `avatar`                varchar(100) NULL DEFAULT '' COMMENT '头像地址',
    `password`              varchar(100) NULL DEFAULT '' COMMENT '密码',
    `status`                char(1)      NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
    `login_ip`              varchar(128) NULL DEFAULT '' COMMENT '最后登录IP',
    `login_date`            datetime(0)  NULL DEFAULT NULL COMMENT '最后登录时间',
    `password_modify_time`  datetime(0)  NULL DEFAULT NULL COMMENT '最后修改密码时间',
    `lock_end_time`         datetime(0)  NULL DEFAULT NULL COMMENT '拒绝登录时间',
    `force_modify_password` char(1)      NULL DEFAULT NULL COMMENT '是否需要强制修改密码',
    `preferences`           varchar(500) NULL DEFAULT NULL COMMENT '用户偏好设置',
    `create_by`             varchar(64)  NULL DEFAULT '' COMMENT '创建者',
    `create_time`           datetime(0)  NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`             varchar(64)  NULL DEFAULT '' COMMENT '更新者',
    `update_time`           datetime(0)  NULL DEFAULT NULL COMMENT '更新时间',
    `remark`                varchar(500) NULL DEFAULT NULL COMMENT '备注',
    `landline_number`           varchar(20) NULL COMMENT '固定电话号码',
    `fax`                       varchar(100) NULL COMMENT '传真',
    `qq_number`                 varchar(100) NULL COMMENT 'QQ号',
    `id_card`                   varchar(100) NULL COMMENT '身份证',
    `copy_text_auto_clear_flag` char(1) DEFAULT 'N' NULL COMMENT '默认复制文本自动清除格式开关(Y：开，N：关)',
    `first_image_flag`          char(1) DEFAULT 'N' NULL COMMENT '默认设置首张图片开关（Y：开，N：关）',
    `image_wrap_flag`           char(1) DEFAULT 'N' NULL COMMENT '默认图片插入换行开关（Y：开，N：关）',
    `source_auto_fill_flag`     char(1) DEFAULT 'N' NULL COMMENT '默认信息来源自动填充(Y：开，N：关)',

    PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` (user_id, dept_id, user_name, nick_name, real_name, user_type, email, phone_number, sex, birthday, avatar, password, status, login_ip, login_date, password_modify_time, lock_end_time, force_modify_password, preferences, create_by, create_time, update_by, update_time, remark) VALUES (1, 100, 'admin', '超级管理员', NULL, '00', 'admin@163.com', '18888888888', '0', NULL, '/avatar/2023/02/18/1.png', '$2a$10$0TSw1jijm.ALdRoqNENKkekEruukvY.YsENl1o6ISFlydfFzViIxi', '0', '127.0.0.1', '2023-05-31 17:36:26', NULL, NULL, NULL, '{\"IncludeChildContent\":\"N\",\"StatIndex\":\"BdSiteTimeTrend\",\"Shortcut\":[\"2028\",\"2027\",\"2026\",\"2030\",\"2034\",\"2038\",\"109\",\"2041\"],\"ShowContentSubTitle\":\"N\",\"OpenContentEditorW\":\"N\"}', 'admin', '2022-11-24 11:06:22', 'admin', '2023-02-21 17:41:23', '管理员');

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_post`;
CREATE TABLE `sys_user_post`(
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `post_id` bigint NOT NULL COMMENT '岗位ID',
    PRIMARY KEY (`user_id`, `post_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户与岗位关联表' ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for sys_user_preference
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_preference`;
CREATE TABLE `sys_user_preference`(
    `user_id`      bigint     NOT NULL COMMENT '用户ID',
    `config_props` mediumtext NOT NULL COMMENT '偏好配置详情',
    PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_preference
-- ----------------------------
INSERT INTO `sys_user_preference` VALUES (1, '{\"Shortcut\":[\"114\",\"2027\",\"2028\",\"2026\",\"2030\",\"105\",\"106\",\"2041\"]}');

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`(
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `role_id` bigint NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户和角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- todo: rewrite too
-- ----------------------------
INSERT INTO `sys_user_role` (user_id, role_id) VALUES (1, 1);
INSERT INTO `sys_user_role` (user_id, role_id) VALUES (2, 3);

-- ----------------------------
-- Table structure for x_model
-- ----------------------------
DROP TABLE IF EXISTS `x_model`;
CREATE TABLE `x_model`(
    `model_id`    bigint       NOT NULL COMMENT '模型ID',
    `owner_type`  varchar(20)  NOT NULL COMMENT '模型分类',
    `owner_id`    varchar(20)  NULL DEFAULT NULL COMMENT '模型分类关联ID',
    `name`        varchar(100) NOT NULL COMMENT '模型名称',
    `code`        varchar(50)  NOT NULL COMMENT '唯一标识编码',
    `table_name`  varchar(100) NOT NULL COMMENT '模型数据保存表名',
    `create_by`   varchar(50)  NOT NULL COMMENT '创建人',
    `create_time` datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`   varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time` datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`      varchar(255) NULL DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`model_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- ----------------------------
-- Table structure for x_model_field
-- ----------------------------
DROP TABLE IF EXISTS `x_model_field`;
CREATE TABLE `x_model_field`(
    `field_id`       bigint       NOT NULL COMMENT '模型字段ID',
    `model_id`       bigint       NOT NULL COMMENT '所属模型ID',
    `name`           varchar(50)  NOT NULL COMMENT '字段名称',
    `code`           varchar(50)  NOT NULL COMMENT '字段唯一标识编码',
    `control_type`   varchar(20)  NOT NULL COMMENT '控件类型',
    `field_name`     varchar(50)  NOT NULL COMMENT '对应数据库表字段名',
    `field_type`     varchar(20)  NULL DEFAULT NULL COMMENT '对应数据库表字段类型',
    `mandatory_flag` varchar(1)   NOT NULL COMMENT '是否必填（Y=是，N=否）',
    `options`        varchar(500) NULL DEFAULT NULL COMMENT '可选项配置',
    `default_value`  varchar(100) NULL DEFAULT NULL COMMENT '默认值',
    `create_by`      varchar(50)  NOT NULL COMMENT '创建人',
    `create_time`    datetime(0)  NOT NULL COMMENT '创建时间',
    `update_by`      varchar(50)  NULL DEFAULT NULL COMMENT '最后修改人',
    `update_time`    datetime(0)  NULL DEFAULT NULL COMMENT '最后修改时间',
    `remark`         varchar(255) NULL DEFAULT NULL COMMENT '备注',
    sort_flag        bigint            DEFAULT '0' COMMENT '排序字段',
    PRIMARY KEY (`field_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;
-- ----------------------------
-- Table structure for x_model_field
-- ----------------------------
DROP TABLE IF EXISTS `cms_copy_auth`;
CREATE TABLE `cms_copy_auth`
(
    `id`                    BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `source_site_id`        BIGINT COMMENT '源站点ID',
    `source_site_name`      varchar(150) COMMENT '源站点名字',
    `source_catalog_id`     BIGINT COMMENT '源栏目ID',
    `source_catalog_name`   varchar(150) COMMENT '源栏目名字',
    `target_site_id`        BIGINT COMMENT '目标站点ID',
    `target_site_name`      varchar(150) COMMENT '目标站点名字',
    `share_and_accept_type` char(1) COMMENT '共享和接受状态',
    `enabled_flag`          char(1) COMMENT '启用和禁用',
    `create_by`             VARCHAR(255) COMMENT '创建人',
    `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
    `update_by`             VARCHAR(255) COMMENT '修改人',
    `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
    `remark`                varchar(255) COMMENT '备注'
) COMMENT '记录共享和接受站点';
-- ----------------------------
-- Table structure for x_model_field
-- ----------------------------
DROP TABLE IF EXISTS `cms_synchronous`;
CREATE TABLE `cms_synchronous`
(
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_site_id      BIGINT COMMENT '源站点ID',
    source_site_name    varchar(150) COMMENT '源站点名字',
    source_catalog_id   BIGINT COMMENT '源栏目ID',
    source_catalog_name varchar(150) COMMENT '源栏目名字',
    target_site_id      BIGINT COMMENT '目标站点ID',
    target_site_name    varchar(150) COMMENT '源站点名字',
    target_catalog_id   BIGINT COMMENT '目标栏目ID',
    target_catalog_name varchar(150) COMMENT '源栏目名字',
    synchronous_type    char(1) COMMENT '同步状态(1=实体,2=引用,3=链接)',
    synchronous_mode    char(1) COMMENT '同步方式(0=呈送,1=获取)',
    enabled_flag        char(1) COMMENT '启用和禁用',
    create_by           VARCHAR(255) COMMENT '创建人',
    create_time datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
    update_by           VARCHAR(255) COMMENT '修改人',
    update_time datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
    remark              varchar(255) COMMENT '备注'
) COMMENT '用栏目同步关系表';
-- ----------------------------
-- Table structure for x_model_field
-- ----------------------------
DROP TABLE IF EXISTS `cms_file_download_record`;
CREATE TABLE `cms_file_download_record`
(
    `id`        bigint      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `file_name` varchar(64) NOT NULL COMMENT '文件名称',
    `resource_id` bigint NOT NULL COMMENT '文件id',
    `ip`        varchar(60) NOT NULL COMMENT 'IP地址',
    `create_time` timestamp NULL DEFAULT NULL COMMENT '创建时间',
    `remark`    varchar(255) DEFAULT NULL COMMENT '备注',
    `create_by` varchar(100) DEFAULT NULL COMMENT '创建人',
    `update_by` varchar(100) DEFAULT NULL COMMENT '修改人',
    `update_time` timestamp NULL DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`)
) COMMENT='文件下载记录表';
-- ----------------------------
-- Table structure for x_model_field
-- ----------------------------
DROP TABLE IF EXISTS `cms_resource_classification`;
CREATE TABLE `cms_resource_classification`
(
    `id`                    bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`             bigint NOT NULL COMMENT '父级Id',
    `site_id`               bigint NOT NULL COMMENT '所属站点ID',
    `class_name`            varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类名称',
    `class_path`            varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类路径',
    `sort`                  BIGINT NOT NULL COMMENT '分类排序',
    `resource_regular_type` CHAR(1)                                 DEFAULT '0' COMMENT '固定分类 1=个人类别  2=其他类别 3=一级栏目',
    `resource_type`         VARCHAR(100) COMMENT '文件类型',
    `illustrate`            VARCHAR(100) COMMENT '说明',
    `create_time`           datetime                                DEFAULT NULL COMMENT '创建时间',
    `create_by`             varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time`           datetime                                DEFAULT NULL COMMENT '更新时间',
    `update_by`             varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=482489186385990 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资源分类表';

DROP TABLE IF EXISTS `cms_content_approve_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_content_approve_history`
(
    `id`               bigint NOT NULL COMMENT '主键',
    `content_id`       bigint NOT NULL COMMENT '内容ID',
    `content_approve_id` bigint NOT NULL COMMENT '内容审批ID',
    `can_approve_user` varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '允许审核用户ID集（逗号分隔）',
    `user_id`          bigint                                                        DEFAULT NULL COMMENT '用户ID',
    `approve_level`    int    NOT NULL COMMENT '审批层级',
    `approve_operate`  int                                                           DEFAULT NULL COMMENT '用户审批操作（0：申请1：退回2：通过3：终止4：重新申请5：待处理）',
    `create_time`      datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `create_by`        varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '创建人',
    `update_time`      datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `update_by`        varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '更新人',
    `remark`           varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批历史记录表';
/*!40101 SET character_set_client = @saved_cs_client */;


DROP TABLE IF EXISTS `cms_content_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_content_approve`
(
    `id`              bigint  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `content_id`      bigint  NOT NULL COMMENT '内容ID',
    `approve_id`      bigint  NOT NULL COMMENT '流程主键',
    `process_status`  int     NOT NULL COMMENT '处理状态（0：正在处理1：已退回2：申请退回3：处理完毕）',
    `process_result`  int                                                           DEFAULT NULL COMMENT '处理结果（0：同意1：不同意）',
    `remark`          varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '驳回原因',
    `version`         int                                                           DEFAULT NULL COMMENT '乐观锁',
    `create_time`     datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `create_by`       varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '创建人',
    `update_time`     datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `update_by`       varchar(255) COLLATE utf8mb4_general_ci                       DEFAULT NULL COMMENT '更新人',
    `last_history_id` bigint                                                        DEFAULT NULL COMMENT '当前审批详情ID',
    `deleted`         tinyint NOT NULL                                              DEFAULT '0',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容审批流程表';
/*!40101 SET character_set_client = @saved_cs_client */;

DROP TABLE IF EXISTS `cms_approve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_approve`
(
    `id`           bigint                                  NOT NULL COMMENT '流程主键',
    `approve_name` varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程名称',
    `status`       varchar(100) COLLATE utf8mb4_general_ci NOT NULL COMMENT '状态（0：启用1：冻结）',
    `create_time`  datetime                                DEFAULT NULL COMMENT '创建时间',
    `create_by`    varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time`  datetime                                DEFAULT NULL COMMENT '更新时间',
    `update_by`    varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    `remark`       varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '流程备注',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程信息表';
/*!40101 SET character_set_client = @saved_cs_client */;


DROP TABLE IF EXISTS `cms_approve_node`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_approve_node`
(
    `id`            bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `approve_id`    bigint                                                        NOT NULL COMMENT '关联流程表主键',
    `node_name`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '节点名称',
    `node_level`    int                                                           NOT NULL COMMENT '对象流程级别',
    `node_type`     int                                                           NOT NULL COMMENT '节点类型（0：开始节点1：审核节点2：结束节点）',
    `pass_ope`      char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NOT NULL DEFAULT 'Y' COMMENT '节点通过操作（Y：允许N：不允许）',
    `send_back_ope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NOT NULL DEFAULT 'N' COMMENT '节点退回操作（Y：允许N：不允许）',
    `terminate_ope` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci      NOT NULL DEFAULT 'N' COMMENT '节点终止操作（Y：允许N：不允许）',
    `create_time`   datetime                                                               DEFAULT NULL COMMENT '创建时间',
    `create_by`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '创建人',
    `update_time`   datetime                                                               DEFAULT NULL COMMENT '更新时间',
    `update_by`     varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci          DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=526705621196872 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程具体步骤表';
/*!40101 SET character_set_client = @saved_cs_client */;

DROP TABLE IF EXISTS `cms_approve_node_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cms_approve_node_detail`
(
    `id`             bigint                             NOT NULL AUTO_INCREMENT COMMENT '主键',
    `node_id`        bigint                             NOT NULL COMMENT '节点ID',
    `catalog_id`     bigint                             NOT NULL COMMENT '栏目ID',
    `object_type`    int                                NOT NULL COMMENT '节点关联对象类型（0：用户1：角色）',
    `object_id`      bigint                             NOT NULL COMMENT '节点关联对象ID',
    `edit_flag`      char(1) COLLATE utf8mb4_general_ci NOT NULL                   DEFAULT 'N' COMMENT '允许修改（Y：允许N：不允许）',
    `same_dept_flag` char(1) COLLATE utf8mb4_general_ci NOT NULL                   DEFAULT 'N' COMMENT '同机构（Y：允许N：不允许）',
    `create_time`    datetime                                                      DEFAULT NULL COMMENT '创建时间',
    `create_by`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
    `update_time`    datetime                                                      DEFAULT NULL COMMENT '更新时间',
    `update_by`      varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核节点关联站点或者栏目详情表';
/*!40101 SET character_set_client = @saved_cs_client */;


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