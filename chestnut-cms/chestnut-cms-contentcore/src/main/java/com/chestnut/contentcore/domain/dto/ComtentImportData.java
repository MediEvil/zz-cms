package com.chestnut.contentcore.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.chestnut.common.db.domain.BaseEntityWithLogicDelete;
import com.chestnut.system.config.converter.YesOrNoConverter;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Setter
@Getter
public class ComtentImportData {
    private static final long serialVersionUID = 1L;


    /**
     * 标题
     */
    @ColumnWidth(20)
    @ExcelProperty("内容标题(必填)")
    private String title;

    /**
     * 副标题
     */
    @ColumnWidth(20)
    @ExcelProperty("副标题")
    private String subTitle;

    /**
     * 短标题
     */
    @ColumnWidth(20)
    @ExcelProperty("短标题")
    private String shortTitle;

    /**
     * 标题样式
     */
    @ExcelIgnore
    private String titleStyle;
    /**
     * 正文内容
     */
    @ColumnWidth(20)
    @ExcelProperty("正文内容(必填)")
    private String content;

    /**
     * logo
     */
    @ExcelIgnore
    private String logo;

    /**
     * 来源
     */
    @ColumnWidth(20)
    @ExcelProperty("来源")
    private String source;

    /**
     * 来源URL
     */
    @ColumnWidth(20)
    @ExcelProperty("来源URL")
    private String sourceUrl;

    /**
     * 是否原创
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "是否原创(Y:是 N:否)",converter = YesOrNoConverter.class)
    private String original;

    /**
     * 作者
     */
    @ColumnWidth(20)
    @ExcelProperty("作者")
    private String author;

    /**
     * 编辑
     */
    @ColumnWidth(20)
    @ExcelProperty("编辑")
    private String editor;

    /**
     * 投稿会员Id
     */
    @ExcelIgnore
    private Long contributorId;

    /**
     * 摘要
     */
    @ColumnWidth(20)
    @ExcelProperty("摘要")
    private String summary;

    /**
     * 自定义静态化文件路径
     */
    @ExcelIgnore
    private String staticPath;

    /**
     * 内容状态
     */
    @ExcelIgnore
    private String status;

    /**
     * 内容属性
     */
    @ExcelIgnore
    private Integer attributes;

    /**
     * 是否链接内容
     */
    @ColumnWidth(20)
    @ExcelProperty("是否链接内容(Y:是 N:否)")
    private String linkFlag;

    /**
     * 链接
     */
    @ColumnWidth(20)
    @ExcelProperty("链接")
    private String redirectUrl;

    /**
     * 置顶标识
     */
    @ExcelIgnore
    private Long topFlag;

    /**
     * 置顶结束时间
     */
    @ExcelIgnore
    private LocalDateTime topDate;

    /**
     * 排序字段
     */
    @ExcelIgnore
    private Long sortFlag;

    /**
     * 引题
     */
    @ColumnWidth(20)
    @ExcelProperty("引题")
    private String quoteTitle;

    /**
     * 链接标题
     */
    @ColumnWidth(20)
    @ExcelProperty("链接标题")
    private String linkTitle;

    /**
     * 显示时间
     */
    @ColumnWidth(20)
    @ExcelProperty("显示时间")
    private LocalDateTime displayTime;

    /**
     * 是否是政府信息公开类型信息，Y-是、N-否
     */
    @ColumnWidth(20)
    @ExcelProperty("是否是政府信息公开类型信息(Y:是 N:否)")
    private String informationDisclosureFlag;

    /**
     * 显示时间类型，0-创建时间、1-审核时间、2-发布时间、3-自定义
     */
    @ExcelIgnore
    private Integer displayTimeType;



    /**
     * 复制类型
     */
    @ExcelIgnore
    private Integer copyType;

    /**
     * 复制源ID
     */
    @ExcelIgnore
    private Long copyId;

    /**
     * 发布时间
     */
    @ColumnWidth(20)
    @ExcelProperty("发布时间")
    private LocalDateTime publishDate;

    /**
     * 下线时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 设置字段策略为：忽略判断
    @ColumnWidth(20)
    @ExcelProperty("下线时间")
    private LocalDateTime offlineDate;

    /**
     * 上线时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED) // 设置字段策略为：忽略判断
    @ColumnWidth(20)
    @ExcelProperty("上线时间")
    private LocalDateTime onlineDate;

    /**
     * 点赞数
     */
    @ExcelIgnore
    private Long likeCount;

    /**
     * 评论数
     */
    @ExcelIgnore
    private Long commentCount;

    /**
     * 收藏数
     */
    @ExcelIgnore
    private Long favoriteCount;

    /**
     * 文章浏览数
     */
    @ExcelIgnore
    private Long viewCount;

    /**
     * 是否锁定
     */
    @ExcelIgnore
    private String isLock;

    /**
     * 锁定用户名
     */
    @ExcelIgnore
    private String lockUser;

    /**
     * 发布通道
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private String[] publishPipe;

    /**
     * 发布通道属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private Map<String, Map<String, Object>> publishPipeProps;

    /**
     * 扩展属性
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @ExcelIgnore
    private Map<String, Object> configProps;

}
