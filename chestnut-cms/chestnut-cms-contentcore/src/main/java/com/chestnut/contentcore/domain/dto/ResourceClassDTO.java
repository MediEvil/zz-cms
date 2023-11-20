package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsResourceClassification;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ResourceClassDTO extends BaseDTO {

    List<CmsResourceClassification> classifications;

    List<CmsResource> resources;

    Long classId;

}
