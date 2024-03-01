package com.chestnut.contentcore.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chestnut.common.db.domain.BaseEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@TableName(value = CmsResourceClassification.TABLE_NAME, autoResultMap = true)
public class CmsResourceClassification extends BaseEntity {

    private static final long serialVersionUID=1L;

    public static final String TABLE_NAME = "cms_resource_classification";

    /**
     * 分类主键
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 所属站点ID
     */
    private Long siteId;

    /**
     * 分类名称
     */
    private String className;

    /**
     * 分类路径
     */
    private String classPath;

    /**
     * 分类排序
     */
    private Long sort;

    /**
     * 固定分类 1=个人类别  2=其他类别
     */
    private String resourceRegularType;
    /**
     * 分类说明
     */
    private String illustrate;

    private String resourceType;
    @TableField(exist = false)
    private String remark;

    @TableField(exist = false)
    private String isClass;
}
