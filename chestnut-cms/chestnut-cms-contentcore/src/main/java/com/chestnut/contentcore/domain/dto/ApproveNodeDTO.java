package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsApprove;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

@Getter
@Setter
public class ApproveNodeDTO extends BaseDTO {

    private Long id;

    private String nodeName;

    private Integer nodeLevel;

    private String passOpe;

    private String sendBackOpe;

    private String terminateOpe;

}
