package com.chestnut.contentcore.domain.vo;

import com.chestnut.contentcore.domain.CmsApproveNode;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.domain.SysUser;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ContentInfoVO {

    private Long contentApproveId;

    private Long catalogId;

    private Integer processStatus;

    private Integer approveLevel;

    private String remark;

    private String passOpe;

    private String sendBackOpe;

    private String terminateOpe;

    private String finalApproveFlag;

    private String editFlag;

    private List<CmsApproveNode> canReturnNodeList;

    private List<SysUser> nextNodeUser;

    private String nextNodeName;

    private SysUser lastNodeUser;

    private List<SysUser> userList;

    private List<SysRole> roleList;

}
