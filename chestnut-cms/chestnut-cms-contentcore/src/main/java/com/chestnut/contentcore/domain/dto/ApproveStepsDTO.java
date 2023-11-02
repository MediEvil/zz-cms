package com.chestnut.contentcore.domain.dto;


import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsApproveSteps;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

@Getter
@Setter
public class ApproveStepsDTO extends BaseDTO {

    private Long id;

    private Integer objectType;

    private Long objectId;

    private Integer objectLevel;

    private Long approveId;

    private String objectName;


    public static ApproveStepsDTO newInstance(CmsApproveSteps cmsApproveSteps){
        ApproveStepsDTO approveStepsDTO = new ApproveStepsDTO();
        BeanUtils.copyProperties(cmsApproveSteps,approveStepsDTO);
        return approveStepsDTO;
    }
}
