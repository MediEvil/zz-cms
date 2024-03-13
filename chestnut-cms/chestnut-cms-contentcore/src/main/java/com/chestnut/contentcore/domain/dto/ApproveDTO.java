package com.chestnut.contentcore.domain.dto;


import com.chestnut.common.security.domain.BaseDTO;
import com.chestnut.contentcore.domain.CmsApprove;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

@Getter
@Setter
public class ApproveDTO extends BaseDTO {

    private Long id;

    private String approveName;

    private String status;

    private String remark;

    public static ApproveDTO newInstance(CmsApprove approve){
        ApproveDTO approveDTO = new ApproveDTO();
        BeanUtils.copyProperties(approve, approveDTO);
        return approveDTO;
    }

}
