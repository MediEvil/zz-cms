package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import com.chestnut.contentcore.enums.ApproveOpe;
import com.chestnut.contentcore.enums.ApproveType;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.mapper.CmsContentApproveMapper;
import com.chestnut.contentcore.service.*;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContentApproveServiceImpl extends ServiceImpl<CmsContentApproveMapper, CmsContentApprove> implements IContentApproveService {

    @Resource
    private IContentService contentService;

    @Resource
    private IPublishService publishService;

    @Resource
    private IApproveService approveService;

    @Resource
    private IContentApproveHistoryService contentApproveHistoryService;

    @Override
    public boolean addContentApprove(Long contentId, Long approveId, String createBy) {
        CmsContentApprove cmsContentApprove = new CmsContentApprove();
        cmsContentApprove.setApproveId(approveId);
        cmsContentApprove.setContentId(contentId);
        cmsContentApprove.setStatus(ContentApproveStatus.WAITAPPROVED.getValue());
        cmsContentApprove.setApproveStep(0);
        cmsContentApprove.setCreateBy(createBy);
        cmsContentApprove.setCreateTime(LocalDateTime.now());
        cmsContentApprove.setVersion(1);
        return save(cmsContentApprove);
    }

    @Override
    public Page<ContentApproveDTO> getContentApproveHistoryList(Page page, String contentName, String username) {
        return this.baseMapper.getContentApproveList(page,contentName,username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doApprove(WaitForApproveDTO dto) throws TemplateException, IOException {
        CmsContentApprove contentApprove = getById(dto.getContentApproveId());
        //获取内容绑定的流程信息
        CmsApprove approve = approveService.getById(contentApprove.getApproveId());
        Integer approveLevel = dto.getApproveLevel();
        Integer ope = dto.getOpe();
        //判断是否为最终审
        if (approveLevel == approve.getApproveLevel()){
            //更新内容审批流程表
            this.baseMapper.updateContentApprove(contentApprove.getId(), approveLevel,ope, contentApprove.getVersion(), dto.getOperator().getUserId(),dto.getRemark(), LocalDateTime.now());
            //更新内容表
            if (ope == ApproveOpe.PASS.getValue()){
                List<Long> contentIdList = new ArrayList<>();
                contentIdList.add(contentApprove.getContentId());
                //判断流程的类型
                if(approve.getType() == ApproveType.WAIT.getValue()){
                    contentService.toPublish(contentIdList,dto.getOperator());
                }else {
                    publishService.publishContent(contentIdList,dto.getOperator());
                }
            }else {
                //修改内容表状态字段
                CmsContent content = contentService.getById(contentApprove.getContentId());
                content.setStatus("90");
                content.setUpdateBy(dto.getOperator().getUsername());
                content.setUpdateTime(LocalDateTime.now());
                contentService.updateById(content);
            }
        }else {if (ope == ApproveOpe.PASS.getValue()){
            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,0,contentApprove.getVersion(),dto.getOperator().getUserId(), null, LocalDateTime.now());
        }else {
            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,2,contentApprove.getVersion(),dto.getOperator().getUserId(), dto.getRemark(), LocalDateTime.now());
            //修改内容表状态字段
            CmsContent content = contentService.getById(contentApprove.getContentId());
            content.setStatus("90");
            content.setUpdateBy(dto.getOperator().getUsername());
            content.setUpdateTime(LocalDateTime.now());
            contentService.updateById(content);
        }
        }
        //新增内容审批历史记录
        CmsContentApproveHistory history = new CmsContentApproveHistory();
        history.setContentId(contentApprove.getContentId());
        history.setContentApproveId(contentApprove.getId());
        history.setUserId(dto.getOperator().getUserId());
        history.setApproveOperate(ope);
        history.setApproveLevel(approveLevel);
        history.setCreateBy(dto.getOperator().getUsername());
        history.setCreateTime(LocalDateTime.now());
        if (ope == 2){
            history.setRemark(dto.getRemark());
        }
        contentApproveHistoryService.save(history);
    }


}
