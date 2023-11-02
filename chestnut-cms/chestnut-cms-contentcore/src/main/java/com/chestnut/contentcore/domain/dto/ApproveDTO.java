package com.chestnut.contentcore.domain.dto;


import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsApprove;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.List;

@Getter
@Setter
public class ApproveDTO extends BaseDTO {

    private Long id;

    private Integer approveLevel;

    private String approveName;

    private Integer type;

    private String createBy;

    private Integer status;

    private List<ApproveStepsDTO> approveStepsDTOList;

    public static ApproveDTO newInstance(CmsApprove approve){
        ApproveDTO approveDTO = new ApproveDTO();
        BeanUtils.copyProperties(approve, approveDTO);
        return approveDTO;
    }

}
