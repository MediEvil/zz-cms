CREATE TABLE cms_copy_auth (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_site_id BIGINT COMMENT '源站点ID',
    source_site_name varchar(150) COMMENT '源站点名字',
    source_catalog_id BIGINT COMMENT '源栏目ID',
    source_catalog_name varchar(150) COMMENT '源栏目名字',
    target_site_id BIGINT COMMENT '目标站点ID',
    target_site_name varchar(150) COMMENT '目标站点名字',
    share_and_accept_type char(1) COMMENT '共享和接受状态',
    enabled_flag char(1) COMMENT '启用和禁用',
    create_by VARCHAR(255) COMMENT '创建人',
    create_time TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(255) COMMENT '修改人',
    update_time TIMESTAMP COMMENT '修改时间',
    remark      varchar(255) COMMENT '备注'
) COMMENT '记录共享和接受站点';


CREATE TABLE cms_synchronous (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    source_site_id BIGINT COMMENT '源站点ID',
    source_site_name varchar(150) COMMENT '源站点名字',
    source_catalog_id BIGINT COMMENT '源栏目ID',
    source_catalog_name varchar(150) COMMENT '源栏目名字',
    target_site_id BIGINT COMMENT '目标站点ID',
    target_site_name varchar(150) COMMENT '源站点名字',
    target_catalog_id BIGINT COMMENT '目标栏目ID',
    target_catalog_name varchar(150) COMMENT '源栏目名字',
    synchronous_type char(1) COMMENT '同步状态(1=实体,2=引用,3=链接)',
    synchronous_mode char(1) COMMENT '同步方式(0=呈送,1=获取)',
    enabled_flag char(1) COMMENT '启用和禁用',
    create_by VARCHAR(255) COMMENT '创建人',
    create_time TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(255) COMMENT '修改人',
    update_time TIMESTAMP COMMENT '修改时间',
    remark      varchar(255) COMMENT '备注'
) COMMENT '用栏目同步关系表';

