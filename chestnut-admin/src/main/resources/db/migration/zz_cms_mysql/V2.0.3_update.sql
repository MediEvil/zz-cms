ALTER TABLE cms_content ADD approve_status tinyint NULL COMMENT '信息审核状态（0：审核中1：审核通过2：审核驳回）';
ALTER TABLE cms_content ADD approve_by varchar(255) NULL COMMENT '审核人';
