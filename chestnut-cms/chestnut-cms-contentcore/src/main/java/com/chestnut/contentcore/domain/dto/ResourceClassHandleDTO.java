package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsSite;
import lombok.Builder;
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

    private Integer sort;

    //资源相关属性
    private Long resourceId;

    private MultipartFile file;

    private String name;

    private String remark;

    //操作对象
    // 0：分类 1：资源
    private Integer ope;

}
