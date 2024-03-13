package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.BatchApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.vo.ApproveTrackDetailVO;
import com.chestnut.contentcore.domain.vo.ApproveTrackVO;
import com.chestnut.contentcore.domain.vo.ContentInfoVO;
import com.chestnut.system.domain.SysUser;
import freemarker.template.TemplateException;

import java.io.IOException;
import java.util.List;


public interface IContentApproveService extends IService<CmsContentApprove> {

    CmsContentApprove addContentApprove(Long contentId,Long approveId,String createBy);

    void applyReturn(List<ContentApproveDTO> dtos, LoginUser user);

    ApproveTrackVO getApproveTrack(Long contentAppproveId);

    ContentInfoVO getContentApproveInfo(Long contentApproveId);

    ContentInfoVO getUserAndRoleByNode(Long approveId, Integer approveLevel, Long catalogId);

    void doApprove(ContentApproveDTO waitForApproveVO) throws TemplateException, IOException;

    void batchApprove(BatchApproveDTO dto);

    List<SysUser> getNodeUser(Long contentApproveId, Integer nodeLevel);

    void doApproveNew(ContentApproveDTO dto);
}
