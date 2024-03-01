package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsSite;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class ResourceClassHandleDTO extends BaseDTO {

    //分类相关属性
    private Long id;

    private Long parentId;

    private CmsSite site;

    private String className;

    private Long sort;
    /**
     * 分类说明
     */
    private String illustrate;
    /**
     * 固定分类 1=个人类别  2=其他类别 3=一级栏目
     */
    private String resourceRegularType;


    //资源相关属性
    private Long resourceId;

    private MultipartFile file;

    private String name;

    private String remark;
    /**
     * 资源类型ID
     */
    private Long resourceClassificationId;
    //操作对象
    // 0：分类 1：资源
    private Integer ope;

}
