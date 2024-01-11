package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.domain.*;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.CopyContentCatalogDTO;
import com.chestnut.contentcore.domain.dto.CopyContentDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import com.chestnut.contentcore.enums.*;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.mapper.CmsContentApproveMapper;
import com.chestnut.contentcore.service.*;
import com.chestnut.system.security.StpAdminUtil;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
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
    private ICmsSynchronousService cmsSynchronousService;
    private final ICatalogService catalogService;
    private final ICatalogApproveService catalogApproveService;
    @Resource
    private IContentService contentService;

    @Resource
    private IPublishService publishService;

    @Resource
    private IApproveService approveService;

    @Resource
    private IContentApproveHistoryService contentApproveHistoryService;

    @Override
    public CmsContentApprove addContentApprove(Long contentId, Long approveId, String createBy) {
        CmsContentApprove cmsContentApprove = new CmsContentApprove();
        cmsContentApprove.setApproveId(approveId);
        cmsContentApprove.setContentId(contentId);
        cmsContentApprove.setStatus(ContentApproveStatus.WAITAPPROVED.getValue());
        cmsContentApprove.setApproveStep(0);
        cmsContentApprove.setCreateBy(createBy);
        cmsContentApprove.setCreateTime(LocalDateTime.now());
        cmsContentApprove.setVersion(1);
        save(cmsContentApprove);
        return cmsContentApprove;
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
            CmsContent content = contentService.getById(contentApprove.getContentId());
            if (ope == ApproveOpe.PASS.getValue()){
                //更新内容审核状态
                content.setApproveStatus(ContentApproveStatus.APPROVED.getValue());
                content.setUpdateBy(dto.getOperator().getUsername());
                content.setUpdateTime(LocalDateTime.now());
                content.setApproveTime(LocalDateTime.now());
                content.setApproveBy(dto.getOperator().getUsername());
                //判断内容显示时间类型，更新内容显示时间
                if (content.getDisplayTimeType().equals(ContentDisplayTimeType.APPROVETIME.getValue())){
                    content.setDisplayTime(LocalDateTime.now());
                }
                List<Long> contentIdList = new ArrayList<>();
                contentIdList.add(contentApprove.getContentId());
                //判断流程的类型
                if (approve.getType() == ApproveType.WAIT.getValue()) {
                    contentService.toPublish(contentIdList, dto.getOperator());
                } else {
                    publishService.publishContent(contentIdList, dto.getOperator());
                }

            }else {
                //更新内容审核状态
                content.setApproveStatus(ContentApproveStatus.REJECT.getValue());
                content.setUpdateBy(dto.getOperator().getUsername());
                content.setUpdateTime(LocalDateTime.now());
                content.setApproveTime(LocalDateTime.now());
                content.setApproveBy(dto.getOperator().getUsername());
            }
            contentService.updateById(content);


        }else {if (ope == ApproveOpe.PASS.getValue()){
            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,0,contentApprove.getVersion(),dto.getOperator().getUserId(), dto.getRemark(), LocalDateTime.now());
        }else {
            this.baseMapper.updateContentApprove(contentApprove.getId(),approveLevel,2,contentApprove.getVersion(),dto.getOperator().getUserId(), dto.getRemark(), LocalDateTime.now());
            //修改内容表状态字段
            CmsContent content = contentService.getById(contentApprove.getContentId());
            content.setApproveStatus(ContentApproveStatus.REJECT.getValue());
            content.setApproveTime(LocalDateTime.now());
            content.setUpdateBy(dto.getOperator().getUsername());
            content.setUpdateTime(LocalDateTime.now());
            content.setApproveBy(dto.getOperator().getUsername());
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
        //查看当前文章是否为已发布如果发布了就会走同步属性
        CmsContent content = contentService.getById(contentApprove.getContentId());
        if (content != null && content.getStatus().equals(ContentStatus.PUBLISHED)) {
            Long catalogId = content.getCatalogId();
            CmsCatalogApprove catalogApprove = catalogApproveService.getOne(new QueryWrapper<CmsCatalogApprove>().eq("catalog_id", catalogId));
            if (catalogApprove != null) {
                CmsCatalog catalog = this.catalogService.getById(catalogId);
                if (CatalogSyncType.DURING_REVIEW.getValue().equals(catalog.getSyncType())) {
                    ArrayList<Long> contIds = new ArrayList<>();
                    contIds.add(content.getContentId());
                    LoginUser loginUser = StpAdminUtil.getLoginUser();
                    handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds, loginUser); // 呈送
                    handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds, loginUser); // 接收
                }
            }
        }
    }

    public void handleSynchronous(Long catalogId, String synchronousType, List<Long> contIds, LoginUser loginUser) throws TemplateException, IOException {
        //查询有没有当前站点的同步属性记录
        List<CmsSynchronous> targetSynchronous = targetIds(catalogId, synchronousType);
        if (!targetSynchronous.isEmpty()) {
            CopyContentDTO copyContentDTO = new CopyContentDTO();
            ArrayList<CopyContentCatalogDTO> copyContentCatalogDTOS = new ArrayList<>();
            for (CmsSynchronous synchronous : targetSynchronous) {
                ArrayList<Long> catalogIds = new ArrayList<>();
                CopyContentCatalogDTO copyContentCatalogDTO = new CopyContentCatalogDTO();
                if (synchronousType.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())) {
                    catalogIds.add(synchronous.getTargetCatalogId());
                } else {
                    catalogIds.add(synchronous.getSourceCatalogId());
                }
                copyContentCatalogDTO.setCatalogIds(catalogIds);
                copyContentCatalogDTO.setCopyType(Integer.valueOf(synchronous.getSynchronousType()));
                copyContentCatalogDTOS.add(copyContentCatalogDTO);
            }
            copyContentDTO.setOperator(loginUser);
            copyContentDTO.setCatalogIdList(copyContentCatalogDTOS);
            copyContentDTO.setContentIds(contIds);
            ArrayList<Long> pulling = this.contentService.pulling(copyContentDTO);
            if (!pulling.isEmpty()) {
                this.publishService.publishContent(pulling, loginUser);
            }
        }

    }


    public List<CmsSynchronous> targetIds(Long catalogId, String type) {
        return cmsSynchronousService.lambdaQuery()
                .eq(CmsSynchronous::getEnabledFlag, Status.ENABLE.getValue())
                .eq(CmsSynchronous::getSynchronousMode, type)
                .eq(CmsSynchronous::getSynchronousType,String.valueOf(ContentCopyType.Linkd))
                .eq(type.equals(SynchronousModeType.FORWARD_OR_SEND.getValue()), CmsSynchronous::getSourceCatalogId, catalogId)
                .eq(type.equals(SynchronousModeType.OBTAIN.getValue()), CmsSynchronous::getTargetCatalogId, catalogId)
                .list();
    }

}
