package com.chestnut.contentcore.service.impl;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.SortUtils;
import com.chestnut.common.utils.SpringUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.IInternalDataType;
import com.chestnut.contentcore.core.impl.CatalogType_Common;
import com.chestnut.contentcore.core.impl.InternalDataType_Content;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.CmsPublishPipe;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.CmsSynchronous;
import com.chestnut.contentcore.domain.dto.ContentApproveDTO;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.domain.dto.ContentDeleteDTO;
import com.chestnut.contentcore.domain.dto.CopyContentCatalogDTO;
import com.chestnut.contentcore.domain.dto.CopyContentDTO;
import com.chestnut.contentcore.domain.dto.MoveContentDTO;
import com.chestnut.contentcore.domain.dto.SetTopContentDTO;
import com.chestnut.contentcore.domain.dto.SortContentDTO;
import com.chestnut.contentcore.enums.ApproveNodeOpe;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.CatalogSyncType;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentDeleteOpe;
import com.chestnut.contentcore.enums.ContentTimedTasks;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SynchronousModeType;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.listener.event.AfterContentDeleteEvent;
import com.chestnut.contentcore.listener.event.AfterContentOfflineEvent;
import com.chestnut.contentcore.listener.event.AfterContentSaveEvent;
import com.chestnut.contentcore.listener.event.AfterContentToPublishEvent;
import com.chestnut.contentcore.listener.event.BeforeContentSaveEvent;
import com.chestnut.contentcore.mapper.CmsContentMapper;
import com.chestnut.contentcore.perms.CatalogPermissionType.CatalogPrivItem;
import com.chestnut.contentcore.properties.RepeatTitleCheckProperty;
import com.chestnut.contentcore.service.ICatalogApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsSynchronousService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.IPublishPipeService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.contentcore.service.ISiteApproveService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.ContentTaskManager;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.domain.SysTimedTaskRecord;
import com.chestnut.system.fixed.config.BackendContext;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.permission.PermissionUtils;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysTimedTaskRecordService;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentServiceImpl extends ServiceImpl<CmsContentMapper, CmsContent> implements IContentService {

    private static final Logger logger = LoggerFactory.getLogger(ContentServiceImpl.class);

    private final ISysTimedTaskRecordService timedTaskRecordService;
    private final ContentTaskManager contentTaskManager;
    @Lazy
    @Resource
    private IPublishService publishService;

    private final ICmsSynchronousService cmsSynchronousService;

    private final ApplicationContext applicationContext;

    private final CmsContentMapper contentMapper;

    private final ISiteService siteService;

    private final ICatalogService catalogService;

    private final IPublishPipeService publishPipeService;

    private final AsyncTaskManager asyncTaskManager;

    private final ICatalogApproveService catalogApproveService;

    private final ISiteApproveService siteApproveService;

    @Lazy
    @Resource
    private IContentApproveService contentApproveService;

    @Resource
    private IContentApproveHistoryService contentApproveHistoryService;

    @Override
    public CmsContentMapper getContentMapper() {
        return contentMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContents(ContentDeleteDTO dto) {
        //删除子体则直接删除
        for (Long contentId : dto.getContentIds()) {
            CmsContent xContent = this.getById(contentId);
            Assert.notNull(xContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
            PermissionUtils.checkPermission(CatalogPrivItem.DeleteContent.getPermissionKey(xContent.getCatalogId()), dto.getOperator());

            IContentType contentType = ContentCoreUtils.getContentType(xContent.getContentType());
            IContent<?> content = contentType.loadContent(xContent);
            //先查出来被引用和被链接的
            List<CmsContent> list = this.lambdaQuery()
                    .eq(CmsContent::getCopyId, contentId)
                    .in(CmsContent::getCopyType, ContentCopyType.Quote, ContentCopyType.Linkd)
                    .list();
            //过滤出链接的内容
            List<Long> listLinkd = list.stream().filter(c -> c.getCopyType().equals(ContentCopyType.Linkd)).map(CmsContent::getContentId).toList();
            //过滤出引用的内容
            List<CmsContent> listQuote = list.stream().filter(c -> c.getCopyType().equals(ContentCopyType.Quote)).toList();
            this.deleteContentsByIds(listLinkd);
            //删除链接的审批流程
            listLinkd.forEach(this::delContentApproveRecord);
            //删除该文章相关审核信息
            this.delContentApproveRecord(contentId);
            //判断要删除的信息是否是实体或被呈送的信息
            //被呈送的信息无论进行什么删除操作，都是直接物理删除
            if (!xContent.getCopyType().equals(ContentCopyType.Quote)) {
                //根据传入的ope参数，去判断进行逻辑删除，还是物理删除
                if (dto.getOpe().equals(ContentDeleteOpe.LOGICAL.getValue())) {
                    //逻辑删除
                    content.setOperator(dto.getOperator());
                    content.delete();
                    //删除引用的审批流程
                    //查看有没有被引用或者链接
                    if (!listQuote.isEmpty()) {
                        //过滤出引用的内容
                        for (CmsContent cmsContent : listQuote) {
                            //统一删除引用
                            IContent<?> iContent = contentType.loadContent(cmsContent);
                            iContent.setOperator(dto.getOperator());
                            iContent.delete();
                            //删除字体的审批流程
                            this.delContentApproveRecord(cmsContent.getContentId());
                        }
                    }
                }
                else {
                    //物理删除
                    contentType.deleteBackups(contentId);
                    this.contentMapper.deleteByIdIgnoreLogicDel(contentId);
                    if (!listQuote.isEmpty()) {
                        for (CmsContent cmsContent : listQuote) {
                            //统一删除引用
                            contentType.deleteBackups(cmsContent.getContentId());
                            this.contentMapper.deleteByIdIgnoreLogicDel(cmsContent.getContentId());
                            this.delContentApproveRecord(cmsContent.getContentId());
                        }
                    }
                }
            }
            else {
                this.contentMapper.deleteByIdIgnoreLogicDel(contentId);
            }
            //取消定时任务
            contentTaskManager.cancelTask(contentId);
            List<Long> collect = timedTaskRecordService.lambdaQuery()
                    .eq(SysTimedTaskRecord::getContentId, contentId)
                    .list()
                    .stream()
                    .map(SysTimedTaskRecord::getId)
                    .collect(Collectors.toList());
            if (!collect.isEmpty()) {
                //删除定时任务信息
                timedTaskRecordService.deleteByIds(collect);
            }

            applicationContext.publishEvent(new AfterContentDeleteEvent(this, content));
        }
    }

    public void delContentApproveRecord(Long contentId){
        LambdaQueryWrapper<CmsContentApprove> cc = new LambdaQueryWrapper<>();
        cc.eq(CmsContentApprove::getContentId, contentId);
        List<CmsContentApprove> approveList = contentApproveService.list(cc);
        contentApproveService.remove(cc);
        approveList.forEach(contentApprove -> {
            LambdaQueryWrapper<CmsContentApproveHistory> ch = new LambdaQueryWrapper<>();
            ch.eq(CmsContentApproveHistory::getContentApproveId, contentApprove.getId());
            contentApproveHistoryService.remove(ch);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteReference(LoginUser operator) {

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverContents(List<Long> backupIds, LoginUser operator) {
        //还原本体
        List<CmsContent> backupContents = this.contentMapper.selectByIdsWithLogicDel(backupIds);
        recover(backupContents,operator);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverAllContents(Long catalogId, Long siteId, LoginUser operator) {
        List<CmsContent> backupContents = this.baseMapper.selectWithLogicDel(siteId, catalogId);
        recover(backupContents,operator);
    }

    private void recover(List<CmsContent> backupContents,LoginUser user) {
        List<CmsContent> contents = backupContents.stream().filter(cmsContent -> !cmsContent.getCopyType().equals(ContentCopyType.Quote)).toList();
        List<Long> contentIdList = new ArrayList<>();
        if (!contents.isEmpty()) {
            for (CmsContent backupContent : contents) {
                IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
                contentType.recover(backupContent.getContentId());

                this.contentMapper.recoverById(backupContent.getContentId());
                //若当前信息不需要审核，则直接发布
                if(Objects.isNull(backupContent.getApproveStatus())){
                    contentIdList.add(backupContent.getContentId());
                }
                //如果被呈送，也还原呈送的信息
                List<CmsContent> list = this.baseMapper.getQuoteContent(backupContent.getContentId());
                if (!list.isEmpty()) {
                    list.forEach(cmsContent -> {
                        this.contentMapper.recoverById(cmsContent.getContentId());
                        if(Objects.isNull(cmsContent.getApproveStatus())){
                            contentIdList.add(cmsContent.getContentId());
                        }
                    });
                }
            }
            if (!contentIdList.isEmpty()){
                try {
                    publishService.publishContent(contentIdList, user);
                } catch (Exception e) {
                    log.error("信息发布失败", e);
                }
            }
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecycleContents(List<Long> backupIds) {
        List<CmsContent> backupContents = this.contentMapper.selectByIdsWithLogicDel(backupIds);
        deleteContent(backupContents);
        this.contentMapper.deleteByIdsIgnoreLogicDel(backupIds);
    }

    @Override
    public void deleteAllRecycleContents(Long catalogId, Long siteId) {
        List<CmsContent> backupContents = this.baseMapper.selectWithLogicDel(siteId, catalogId);
        deleteContent(backupContents);
        List<Long> backupIds = backupContents.stream().map(CmsContent::getContentId).toList();
        this.contentMapper.deleteByIdsIgnoreLogicDel(backupIds);
    }

    private void deleteContent(List<CmsContent> backupContents) {
        for (CmsContent backupContent : backupContents) {
            IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
            contentType.deleteBackups(backupContent.getContentId());
            //如果被呈送，也删除呈送的信息
            List<CmsContent> list = this.baseMapper.getQuoteContent(backupContent.getContentId());
            if (!list.isEmpty()) {
                list.forEach(cmsContent -> {
                    this.baseMapper.deleteByIdIgnoreLogicDel(cmsContent.getContentId());
                });
            }
        }
    }

    @Override
    public boolean deleteContentsByCatalog(CmsCatalog catalog, LoginUser operator) {
        int pageSize = 100;
        long total = this.lambdaQuery().likeRight(CmsContent::getCatalogAncestors, catalog.getAncestors()).count();

        for (int i = 0; i * pageSize < total; i++) {
            AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize / total),
                    "正在栏目删除内容：" + (i * pageSize) + " / " + total);
            this.lambdaQuery().likeRight(CmsContent::getCatalogAncestors, catalog.getAncestors())
                    .page(new Page<>(i, pageSize, false)).getRecords().forEach(content -> {
                        IContentType contentType = ContentCoreUtils.getContentType(content.getContentType());
                        IContent<?> icontent = contentType.loadContent(content);
                        icontent.setOperator(operator);
                        icontent.delete();
                    });
        }
        return false;
    }

    @Override
    public String getContentLink(CmsContent content, int pageIndex, String publishPipeCode, boolean isPreview) {
        if (content.isLinkContent()) {
            return InternalUrlUtils.getActualUrl(content.getRedirectUrl(), publishPipeCode, isPreview);
        }
        if (isPreview) {
            String previewPath = IInternalDataType.getPreviewPath(InternalDataType_Content.ID, content.getContentId(),
                    publishPipeCode, pageIndex);
            return BackendContext.getValue() + previewPath;
        }
        CmsSite site = this.siteService.getSite(content.getSiteId());
        CmsCatalog catalog = this.catalogService.getCatalog(content.getCatalogId());
        if (catalog.isStaticize()) {
            String contentPath = content.getStaticPath();
            if (StringUtils.isEmpty(contentPath)) {
                contentPath = catalog.getPath() + content.getContentId() + "." + site.getStaticSuffix(publishPipeCode);
            }
            return site.getUrl(publishPipeCode) + contentPath;
        } else {
            String viewPath = IInternalDataType.getViewPath(InternalDataType_Content.ID, content.getContentId(),
                    publishPipeCode, pageIndex);
            return site.getUrl(publishPipeCode) + viewPath;
        }
    }

    @Override
    public void lock(Long contentId, String operator) {
        CmsContent content = this.getById(contentId);
        Assert.notNull(content, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
        boolean checkLock = content.isLock() && StringUtils.isNotEmpty(content.getLockUser())
                && !StringUtils.equals(content.getLockUser(), operator);
        Assert.isFalse(checkLock, () -> ContentCoreErrorCode.CONTENT_LOCKED.exception(content.getLockUser()));

        content.setIsLock(YesOrNo.YES);
        content.setLockUser(operator);
        content.updateBy(operator);
        this.updateById(content);
    }

    @Override
    public void unLock(Long contentId, String operator) {
        CmsContent content = this.getById(contentId);
        Assert.notNull(content, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
        if (!content.isLock()) {
            return;
        }
        boolean checkOp = StringUtils.isNotEmpty(content.getLockUser())
                && !StringUtils.equals(content.getLockUser(), operator);
        Assert.isFalse(checkOp, () -> ContentCoreErrorCode.CONTENT_LOCKED.exception(content.getLockUser()));
        content.setIsLock(YesOrNo.NO);
        content.setLockUser(StringUtils.EMPTY);
        content.updateBy(operator);
        this.updateById(content);
    }

    @Override
    public void deleteContentsByIds(List<Long> backIds) {
        if (!backIds.isEmpty()) {
            this.contentMapper.deleteContentsByIds(backIds);
        }

    }

    /**
     * @param contentId 内容ID
     * @param catalogId 当前栏目Id
     * @param loginUser 当前登录对象
     */
    @Override
    public void synchronousAddition(Long contentId, Long catalogId, LoginUser loginUser) {
        ArrayList<Long> contIds = new ArrayList<>();
        contIds.add(contentId);
        // 查找当前栏目是否绑定审核流程
//        CmsCatalogApprove one = catalogApproveService.lambdaQuery().eq(CmsCatalogApprove::getCatalogId, catalogId).one();
        CmsCatalog catalogById = this.catalogService.getById(catalogId);
        try {
            if (catalogById.getApproveFlag().equals(YesOrNo.YES) && catalogById.getApproveId() != null) {
                // 有审核流程
                if (catalogById.getSyncType().equals(CatalogSyncType.WHEN_ADD.getValue())) {
                    // 并且录入后 同步先同步呈送的再同步接收的 新增排除链接
                    handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds, loginUser, CatalogSyncType.WHEN_ADD.getValue());
                    handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds, loginUser, CatalogSyncType.WHEN_ADD.getValue());
                }
            } else {
                // 没有审核流程直接同步同步先同步呈送的再同步接收的
                handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds, loginUser, CatalogSyncType.DURING_REVIEW.getValue());
                handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds, loginUser, CatalogSyncType.DURING_REVIEW.getValue());
            }
        } catch (TemplateException | IOException e) {
            logger.error(e.getMessage(), e);
        }

    }
    /**
     * 审核通过后同步
     *
     * @param contentId 内容ID
     * @param catalogId 当前栏目Id
     * @param loginUser 当前登录对象
     */
    @Override
    public void synchronousApproved(Long contentId, Long catalogId, LoginUser loginUser) {
        ArrayList<Long> contIds = new ArrayList<>();
        contIds.add(contentId);
        try {
            // 并且录入后 同步先同步呈送的再同步接收的 新增排除链接
            handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds, loginUser, CatalogSyncType.DURING_REVIEW.getValue());
            handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds, loginUser, CatalogSyncType.DURING_REVIEW.getValue());
        } catch (TemplateException | IOException e) {
            logger.error(e.getMessage(), e);
        }
    }
    public void handleSynchronous(Long catalogId, String synchronousType, List<Long> contIds, LoginUser loginUser, String isAdd) throws TemplateException, IOException {
        //查询有没有当前站点的同步属性记录
        List<CmsSynchronous> targetSynchronous = targetIds(catalogId, synchronousType, isAdd);
        if (!targetSynchronous.isEmpty()) {
            CopyContentDTO copyContentDTO = new CopyContentDTO();
            ArrayList<CopyContentCatalogDTO> copyContentCatalogDTOS = new ArrayList<>();
            for (CmsSynchronous synchronous : targetSynchronous) {
                ArrayList<Long> catalogIds = new ArrayList<>();
                CopyContentCatalogDTO copyContentCatalogDTO = new CopyContentCatalogDTO();
                Long catalogID = 0L;
                if (synchronousType.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())) {
                    catalogIds.add(synchronous.getTargetCatalogId());
                    catalogID = synchronous.getTargetCatalogId();
                } else {
                    catalogIds.add(synchronous.getSourceCatalogId());
                    catalogID = synchronous.getSourceCatalogId();
                }
                copyContentCatalogDTO.setCatalogIds(catalogIds);
                copyContentCatalogDTO.setCopyType(Integer.valueOf(synchronous.getSynchronousType()));
                if (isAdd.equals(CatalogSyncType.DURING_REVIEW.getValue())) {
                    //审核时发布要判断当前信息是不是第二次审核（只有第一次审核的时候才同步）
                    List<CmsContent> list = this.lambdaQuery()
                            .eq(CmsContent::getCopyId, contIds.get(0))
                            .eq(CmsContent::getCatalogId, catalogID)
                            .list();
                    if (list.isEmpty()) {
                        //说明之前没有呈送过
                        copyContentCatalogDTOS.add(copyContentCatalogDTO);
                    }
                }
                else {
                    copyContentCatalogDTOS.add(copyContentCatalogDTO);
                }
            }
            copyContentDTO.setOperator(loginUser);
            copyContentDTO.setCatalogIdList(copyContentCatalogDTOS);
            copyContentDTO.setContentIds(contIds);
            if(!isAdd.equals(CatalogSyncType.WHEN_ADD.getValue())){
                copyContentDTO.setSynchronous(true);
            }
            ArrayList<Long> pulling = this.pulling(copyContentDTO);
            if (!pulling.isEmpty()) {
                this.publishService.publishContent(pulling, loginUser);
            }
        }

    }


    public List<CmsSynchronous> targetIds(Long catalogId, String type, String isAdd) {
        return cmsSynchronousService.lambdaQuery()
                .eq(CmsSynchronous::getEnabledFlag, Status.ENABLE.getValue())
                .eq(CmsSynchronous::getSynchronousMode, type)
                .in(isAdd.equals(CatalogSyncType.WHEN_ADD.getValue()), CmsSynchronous::getSynchronousType, String.valueOf(ContentCopyType.Quote), String.valueOf(ContentCopyType.Independency))
                .eq(type.equals(SynchronousModeType.FORWARD_OR_SEND.getValue()), CmsSynchronous::getSourceCatalogId, catalogId)
                .eq(type.equals(SynchronousModeType.OBTAIN.getValue()), CmsSynchronous::getTargetCatalogId, catalogId)
                .list();
    }

    @Override
    public AsyncTask addContent(IContent<?> content) {
        ContentServiceImpl aopProxy = SpringUtils.getAopProxy(this);
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                aopProxy.addContent0(content);
            }
        };
        task.setType("SaveContent-" + content.getContentEntity().getContentId());
        asyncTaskManager.execute(task);
        return task;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addContent0(IContent<?> content) {
        applicationContext.publishEvent(new BeforeContentSaveEvent(this, content, true));
        content.add();
        applicationContext.publishEvent(new AfterContentSaveEvent(this, content, true));
        AsyncTaskManager.setTaskPercent(100);
    }

    @Override
    public AsyncTask saveContent(IContent<?> content) {
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                saveContent0(content);
            }
        };
        task.setType("SaveContent-" + content.getContentEntity().getContentId());
        asyncTaskManager.execute(task);
        return task;
    }


    @Transactional(rollbackFor = Exception.class)
    public void saveContent0(IContent<?> content) {
        applicationContext.publishEvent(new BeforeContentSaveEvent(this, content, false));
        content.save();
        applicationContext.publishEvent(new AfterContentSaveEvent(this, content, false));
        AsyncTaskManager.setTaskPercent(100);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArrayList<Long> pulling(CopyContentDTO dto) {
        ArrayList<Long> longs = new ArrayList<>();
        List<Long> ids = dto.getContentIds();
        for (Long contentId : ids) {
            //获取需要拉取的所有内容id并查到内容
            CmsContent cmsContent = this.getById(contentId);
            if (cmsContent.getCopyId() > 0 && cmsContent.getCopyType() > 2) {
                // 如果当前内容是引用或链接设置引用内容溯源
                cmsContent = this.getById(cmsContent.getCopyId());
            }
            Assert.notNull(cmsContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
            //获取所有目标栏目的id 并过滤出()
            Long catalogIdNew = cmsContent.getCatalogId();
            List<CopyContentCatalogDTO> catalogIdList = dto.getCatalogIdList();
            for (CopyContentCatalogDTO copyContentCatalogDTO : catalogIdList) {
                Long[] catalogIds = copyContentCatalogDTO.getCatalogIds().stream().filter(id -> id != catalogIdNew)
                        .toArray(Long[]::new);
                for (Long catalogId : catalogIds) {
                    CmsCatalog catalog = this.catalogService.getById(catalogId);
                    if (catalog == null) {
                        continue; // 目标栏目错误直接跳过
                    }
                    //TODO 链接栏目不能拉取（后期改动）
//                    if (!catalog.getCatalogType().equals(CatalogType_Common.ID)) {
//                        continue; // 非普通栏目不能拉取
//                    }
                    IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
                    IContent<?> content = ct.loadContent(cmsContent);
                    content.setOperator(dto.getOperator());
                    if(!dto.isSynchronous){
                        if (!cmsContent.getStatus().equals(ContentStatus.PUBLISHED) && ContentCopyType.IsLinkd(copyContentCatalogDTO.getCopyType())) {
                            continue;
                        }
                    }
                    CmsContent newcontent = content.pullTo(catalog, copyContentCatalogDTO.getCopyType());
                    //查询已经拉取的内容是否是已发布如果是就走发布流程
                    if (newcontent.getStatus().equals(ContentStatus.PUBLISHED) || (ContentStatus.DRAFT.equals(newcontent.getStatus())&& ContentTimedTasks.OPEN.equals(newcontent.getTimedTasks()))) {
                        longs.add(newcontent.getContentId());
                    }
                    if (newcontent.getApproveStatus() != null && newcontent.getApproveStatus() == ContentApproveStatus.WAITAPPROVED.getValue()) {
                        ContentDTO contentDTO = new ContentDTO();
                        contentDTO.setContentId(newcontent.getContentId());
                        contentDTO.setCreateBy(dto.getOperator());
                        ArrayList<ContentDTO> contentDTOS = new ArrayList<>();
                        contentDTOS.add(contentDTO);
                        this.addContentApprove(contentDTOS);


                    }

                }

            }


        }
        return longs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(CopyContentDTO dto) {
        List<Long> contentIds = dto.getContentIds();
        for (Long contentId : contentIds) {
            CmsContent cmsContent = this.getById(contentId);
            Assert.notNull(cmsContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
            Long[] catalogIds = dto.getCatalogIds().stream().filter(id -> id != cmsContent.getCatalogId())
                    .toArray(Long[]::new);
            for (Long catalogId : catalogIds) {
                CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
                if (catalog == null) {
                    continue; // 目标栏目错误直接跳过
                }
                if (!catalog.getCatalogType().equals(CatalogType_Common.ID)) {
                    continue; // 非普通栏目不能拉取
                }
                IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
                IContent<?> content = ct.loadContent(cmsContent);
                content.setOperator(dto.getOperator());
                content.copyTo(catalog, dto.getCopyType());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void move(MoveContentDTO dto) {
        List<Long> contentIds = dto.getContentIds();
        for (Long contentId : contentIds) {
            CmsContent cmsContent = this.getById(contentId);
            Assert.notNull(cmsContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));

            if (cmsContent.getCatalogId().equals(dto.getCatalogId())) {
                continue;
            }
            CmsCatalog catalog = this.catalogService.getCatalog(dto.getCatalogId());
            Assert.notNull(catalog,
                    () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", dto.getCatalogId()));

            if (!catalog.getCatalogType().equals(CatalogType_Common.ID)) {
                continue;
            }
            IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
            IContent<?> content = ct.loadContent(cmsContent);
            content.setOperator(dto.getOperator());
            content.moveTo(catalog);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setTop(SetTopContentDTO dto) {
        List<CmsContent> contents = this.listByIds(dto.getContentIds());
        for (CmsContent c : contents) {
            IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
            IContent<?> content = ct.loadContent(c);
            content.setOperator(dto.getOperator());
            content.setTop(dto.getTopEndTime());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTop(List<Long> contentIds, LoginUser operator) {
        List<CmsContent> contents = this.listByIds(contentIds);
        for (CmsContent c : contents) {
            IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
            IContent<?> content = ct.loadContent(c);
            content.setOperator(operator);
            content.cancelTop();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(List<Long> contentIds, LoginUser operator) {
        List<CmsContent> contents = this.listByIds(contentIds);
        for (CmsContent c : contents) {
            IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
            IContent<?> content = ct.loadContent(c);
            content.setOperator(operator);
            content.offline();
            this.applicationContext.publishEvent(new AfterContentOfflineEvent(this, content));

        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(SortContentDTO dto) {
        CmsContent c = this.getById(dto.getContentId());
        IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
        IContent<?> content = ct.loadContent(c);
        content.setOperator(dto.getOperator());
        content.sort(dto.getTargetContentId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toPublish(List<Long> contentIds, LoginUser operator) {
        List<CmsContent> contents = this.listByIds(contentIds);
        for (CmsContent c : contents) {
            IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
            IContent<?> content = ct.loadContent(c);
            content.setOperator(operator);
            content.toPublish();
            this.applicationContext.publishEvent(new AfterContentToPublishEvent(this, content));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<CmsContentApprove> addContentApprove(List<ContentDTO> dtos) {
        List<CmsContentApprove> contentApproves = new ArrayList<>();
        dtos.forEach(dto -> {
            CmsContent content = this.getById(dto.getContentId());
            Long approveId = catalogService.getById(content.getCatalogId()).getApproveId();
            CmsContentApprove contentApprove = contentApproveService.addContentApprove(content.getContentId(), approveId, dto.getCreateBy().getUsername());
            content.setApproveStatus(ContentApproveStatus.WAITAPPROVED.getValue());
            content.setUpdateBy(dto.getCreateBy().getUsername());
            content.setUpdateTime(LocalDateTime.now());
            updateById(content);
            //新增审批历史记录表记录
            CmsContentApproveHistory beginNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), dto.getContentId(), contentApprove.getId(), dto.getCreateBy().getUserId().toString(), dto.getCreateBy().getUserId(), 0, ApproveNodeOpe.APPLICATION.getValue(), "申请流程");
            beginNode.createBy(dto.getCreateBy().getUsername());
            beginNode.updateBy(dto.getCreateBy().getUsername());
            //查询下一节点可以审核的用户Id集
            Set<Long> canApproveUserIds = contentApproveHistoryService.getCanApproveUserIds(approveId, 1, content.getCatalogId());
            CmsContentApproveHistory secondNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), dto.getContentId(), contentApprove.getId(), canApproveUserIds.toString(), null, 1, ApproveNodeOpe.WAITPROCESS.getValue(), null);
            secondNode.createBy(dto.getCreateBy().getUsername());
            List<CmsContentApproveHistory> histories = new ArrayList<>();
            histories.add(beginNode);
            histories.add(secondNode);
            contentApproveHistoryService.saveBatch(histories);

            contentApprove.setLastHistoryId(secondNode.getId());
            contentApproveService.updateById(contentApprove);


            contentApproves.add(contentApprove);
        });
        return contentApproves;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmsContentApprove reApprove(ContentApproveDTO dto) {
        CmsContentApprove byId = contentApproveService.getById(dto.getContentApproveId());
        byId.setProcessStatus(ApproveProcessStatus.PROCESSING.getValue());
        byId.updateBy(dto.getOperator().getUsername());
        //修改history
        CmsContentApproveHistory approveHistory = contentApproveHistoryService.getById(byId.getLastHistoryId());
        approveHistory.setApproveOperate(ApproveNodeOpe.REAPPLY.getValue());
        approveHistory.setUserId(dto.getOperator().getUserId());
        approveHistory.setRemark(dto.getRemark());
        approveHistory.updateBy(dto.getOperator().getUsername());
        contentApproveHistoryService.updateById(approveHistory);
        CmsContent content = this.getById(byId.getContentId());
        //构建下一节点操作信息
        Set<Long> canApproveUserIds = contentApproveHistoryService.getCanApproveUserIds(byId.getApproveId(), 1, content.getCatalogId());
        CmsContentApproveHistory nextNode = new CmsContentApproveHistory(IdUtils.getSnowflakeId(), content.getContentId(), byId.getId(), canApproveUserIds.toString(), null, 1, ApproveNodeOpe.WAITPROCESS.getValue(), dto.getRemark());
        nextNode.createBy(dto.getOperator().getUsername());
        contentApproveHistoryService.save(nextNode);
        byId.setLastHistoryId(nextNode.getId());
        contentApproveService.updateById(byId);
        return byId;
    }

    @Override
    public Long getCatalogOrSiteApprove(Long catalogId) {
        CmsCatalog catalog = catalogService.getById(catalogId);
        Long catalogApproveId = catalogApproveService.getCatalogApproveId(catalog.getCatalogId());
        if (Objects.isNull(catalogApproveId)) {
            Long siteApproveId = siteApproveService.getSiteApproveId(catalog.getSiteId());
            if (Objects.nonNull(siteApproveId)) {
                return siteApproveId;
            } else {
                return null;
            }
        }
        return catalogApproveId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archive(List<Long> contentIds, LoginUser operator) {

    }

    @Override
    public boolean checkSameTitle(Long siteId, Long catalogId, Long contentId, String title) {
        CmsSite site = this.siteService.getSite(siteId);

        String repeatTitleCheckType = RepeatTitleCheckProperty.getValue(site.getConfigProps());

        if (StringUtils.isNotEmpty(repeatTitleCheckType)) {
            if (RepeatTitleCheckProperty.CheckType_Site.equals(repeatTitleCheckType)) {
                LambdaQueryWrapper<CmsContent> q = new LambdaQueryWrapper<CmsContent>()
                        .eq(CmsContent::getSiteId, siteId).eq(CmsContent::getTitle, title)
                        .ne(contentId != null && contentId > 0, CmsContent::getContentId, contentId);
                return this.count(q) > 0;
            } else if (RepeatTitleCheckProperty.CheckType_Catalog.equals(repeatTitleCheckType)) {
                LambdaQueryWrapper<CmsContent> q = new LambdaQueryWrapper<CmsContent>()
                        .eq(CmsContent::getCatalogId, catalogId).eq(CmsContent::getTitle, title)
                        .ne(contentId != null && contentId > 0, CmsContent::getContentId, contentId);
                return this.count(q) > 0;
            }
        }
        return false;
    }

    @Override
    public void deleteStaticFiles(CmsContent content) throws IOException {
        if (content.isLinkContent()) {
            return;
        }
        CmsCatalog catalog = this.catalogService.getCatalog(content.getCatalogId());
        String path = content.getStaticPath();
        if (StringUtils.isEmpty(path)) {
            path = catalog.getPath() + content.getContentId() + StringUtils.DOT;
        }

        CmsSite site = this.siteService.getSite(content.getSiteId());
        List<CmsPublishPipe> publishPipes = this.publishPipeService.getPublishPipes(site.getSiteId());
        for (CmsPublishPipe publishPipe : publishPipes) {
            String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
            String filePath = siteRoot + path + site.getStaticSuffix(publishPipe.getCode());
            File file = new File(filePath);
            if (file.exists()) {
                FileUtils.delete(file);
            }
            logger.debug("删除内容静态文件：" + filePath);
        }
    }

    @RequiredArgsConstructor
    public static class CmsContentReadListener implements ReadListener<CmsContent> {

        private final IContentService contentService;

        private final ICatalogService catalogService;

        private Validator validator;
        private CmsContent basicData;

        private int successCount;


        private String operator;


        private int failCount;

        private StringWriter logWriter;

        @Override
        public void invoke(CmsContent data, AnalysisContext context) {
            try {
                //同步基础属性===========begin===========
                data.setSiteId(basicData.getSiteId());
                data.setCatalogId(basicData.getCatalogId());
                data.setCatalogAncestors(basicData.getCatalogAncestors());
                data.setTopCatalog(basicData.getTopCatalog());
                data.setDeptId(basicData.getDeptId());
                data.setDeptCode(basicData.getDeptCode());
                data.setContentType(basicData.getContentType());
                data.setPublishPipe(basicData.getPublishPipe());
                data.setPublishPipeProps(basicData.getPublishPipeProps());
                //同步基础属性===========end===========
                data.setContentId(IdUtils.getSnowflakeId());
                data.setStatus(ContentStatus.DRAFT);
                data.setSortFlag(SortUtils.getDefaultSortValue());
                data.setIsLock(YesOrNo.NO);
                data.createBy(operator);
                data.setCreateTime(LocalDateTime.now());
                //获取基本新增前置数据
                IContentType ct = ContentCoreUtils.getContentType(basicData.getContentType());
                IContent<?> content = ct.importReadRequest(data);
                content.setOperator(StpAdminUtil.getLoginUser());
                AsyncTask task = this.contentService.addContent(content);
                //记录成功
                successCount++;
            } catch (Exception e) {
                //异常包裹记录失败内容
                failCount++;
                logWriter.append("文章导入失败：" + e.getMessage() + "<br/>");
            }
        }

        @Override
        public void doAfterAllAnalysed(AnalysisContext context) {
            //最后完成时的回调
            logWriter.append("导入完成，成功数：" + successCount + "，失败数：" + failCount);
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public void setValidator(Validator validator) {
            this.validator = validator;
        }

        public void setBasicData(CmsContent basicData) {
            this.basicData = basicData;
        }

//		public void setUpdateSupport(boolean isUpdateSupport) {
//			this.isUpdateSupport = isUpdateSupport;
//		}

        public void setLogWriter(StringWriter logWriter) {
            this.logWriter = logWriter;
        }
    }

    ;
}
