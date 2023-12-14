package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.*;
import com.chestnut.contentcore.enums.*;
import com.chestnut.contentcore.service.*;
import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.SpringUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.IInternalDataType;
import com.chestnut.contentcore.core.impl.CatalogType_Common;
import com.chestnut.contentcore.core.impl.InternalDataType_Content;
import com.chestnut.contentcore.domain.dto.*;
import com.chestnut.contentcore.domain.dto.CopyContentDTO;
import com.chestnut.contentcore.domain.dto.MoveContentDTO;
import com.chestnut.contentcore.domain.dto.SetTopContentDTO;
import com.chestnut.contentcore.domain.dto.SortContentDTO;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.listener.event.*;
import com.chestnut.system.fixed.config.BackendContext;
import com.chestnut.contentcore.mapper.CmsContentMapper;
import com.chestnut.contentcore.perms.CatalogPermissionType.CatalogPrivItem;
import com.chestnut.contentcore.properties.RepeatTitleCheckProperty;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.permission.PermissionUtils;
import jakarta.annotation.Resource;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ContentServiceImpl extends ServiceImpl<CmsContentMapper, CmsContent> implements IContentService {

	private static final Logger logger = LoggerFactory.getLogger(ContentServiceImpl.class);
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
		for (Long contentId : dto.getContentIds()) {
			CmsContent xContent = this.getById(contentId);
			Assert.notNull(xContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
			PermissionUtils.checkPermission(CatalogPrivItem.DeleteContent.getPermissionKey(xContent.getCatalogId()), dto.getOperator());

			boolean canDelete = ContentStatus.isDraft(xContent.getStatus()) || ContentStatus.isOffline(xContent.getStatus());
			Assert.isTrue(canDelete, ContentCoreErrorCode.DEL_CONTENT_ERR::exception);

			IContentType contentType = ContentCoreUtils.getContentType(xContent.getContentType());
			IContent<?> content = contentType.loadContent(xContent);
			//根据传入的ope参数，去判断进行逻辑删除，还是物理删除
			if (dto.getOpe().equals(ContentDeleteOpe.LOGICAL.getValue())){
				content.setOperator(dto.getOperator());
				content.delete();
			}else {
				contentType.deleteBackups(contentId);
				this.contentMapper.deleteByIdIgnoreLogicDel(contentId);
			}
			applicationContext.publishEvent(new AfterContentDeleteEvent(this, content));
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void recoverContents(List<Long> backupIds, LoginUser operator) {
		List<CmsContent> backupContents = this.contentMapper.selectByIdsWithLogicDel(backupIds);
		for (CmsContent backupContent : backupContents) {
			IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
			contentType.recover(backupContent.getContentId());

			this.contentMapper.recoverById(backupContent.getContentId());
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteRecycleContents(List<Long> backupIds) {
		List<CmsContent> backupContents = this.contentMapper.selectByIdsWithLogicDel(backupIds);
		for (CmsContent backupContent : backupContents) {
			IContentType contentType = ContentCoreUtils.getContentType(backupContent.getContentType());
			contentType.deleteBackups(backupContent.getContentId());
		}
		this.contentMapper.deleteByIdsIgnoreLogicDel(backupIds);
		this.removeByIds(backupIds);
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
	public void synchronousAddition(IContent<?> content, Long catalogId, LoginUser loginUser) {
		ArrayList<Long> contIds = new ArrayList<>();
		contIds.add(content.getContentEntity().getContentId());
		// 查找当前栏目是否绑定审核流程
		CmsCatalogApprove one = catalogApproveService.lambdaQuery().eq(CmsCatalogApprove::getCatalogId, catalogId).one();
		CmsCatalog catalogById = this.catalogService.getById(catalogId);
		if (one != null) {
			// 有审核流程
			if (catalogById.getSyncType().equals(CatalogSyncType.WHEN_ADD.getValue())) {
				// 并且录入后 同步先同步呈送的再同步接收的
				handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(),  contIds,loginUser);
				handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds,loginUser);
			}
		} else {
			// 没有审核流程直接同步同步先同步呈送的再同步接收的
			handleSynchronous(catalogId, SynchronousModeType.FORWARD_OR_SEND.getValue(), contIds,loginUser);
			handleSynchronous(catalogId, SynchronousModeType.OBTAIN.getValue(), contIds,loginUser);
		}
	}
	private void handleSynchronous(Long catalogId, String synchronousType, List<Long> contIds,LoginUser loginUser) {
		//查询有没有当前站点的同步属性记录
		List<CmsSynchronous> targetSynchronous = targetIds(catalogId, synchronousType);
		if(!targetSynchronous.isEmpty()){
			for (CmsSynchronous synchronous : targetSynchronous) {
				ArrayList<Long> catalogIds = new ArrayList<>();
				if (synchronousType.equals(SynchronousModeType.FORWARD_OR_SEND.getValue())) {
					catalogIds.add(synchronous.getTargetCatalogId());
				} else {
					catalogIds.add(synchronous.getSourceCatalogId());
				}
				CopyContentDTO copyContentDTO = new CopyContentDTO();
				copyContentDTO.setOperator(loginUser);
				copyContentDTO.setCatalogIds(catalogIds);
				copyContentDTO.setCopyType(Integer.valueOf(synchronous.getSynchronousType()));
				copyContentDTO.setContentIds(contIds);
				ArrayList<Long> pulling = this.pulling(copyContentDTO);
			}
		}

	}
	public List<CmsSynchronous> targetIds(Long catalogId,String type){
		return cmsSynchronousService.lambdaQuery()
				.eq(CmsSynchronous::getEnabledFlag, Status.ENABLE.getValue())
				.eq(CmsSynchronous::getSynchronousMode, type)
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
			Assert.notNull(cmsContent, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("contentId", contentId));
			//获取所有目标栏目的id 并过滤出()
			Long[] catalogIds = dto.getCatalogIds().stream().filter(id -> id != cmsContent.getCatalogId())
					.toArray(Long[]::new);
			for (Long catalogId : catalogIds) {
				CmsCatalog catalog = this.catalogService.getById(catalogId);
				if (catalog == null) {
					continue; // 目标栏目错误直接跳过
				}
				if (!catalog.getCatalogType().equals(CatalogType_Common.ID)) {
					continue; // 非普通栏目不能拉取
				}
				IContentType ct = ContentCoreUtils.getContentType(cmsContent.getContentType());
				IContent<?> content = ct.loadContent(cmsContent);
				content.setOperator(dto.getOperator());
				//查询目标站点是否需要审核
				CmsContent newcontent = content.pullTo(catalog, dto.getCopyType());
				//查询已经拉取的内容是否是已发布如果是就走发布流程
				if(newcontent.getStatus().equals("30")){
					longs.add(newcontent.getContentId());
				}
				if(newcontent.getStatus().equals("70")){
					//查询所属栏目是否绑定流程
					Long approveId = getCatalogOrSiteApprove(newcontent.getCatalogId());
					//绑定审核流程
					contentApproveService.addContentApprove(newcontent.getContentId(), approveId, newcontent.getCreateBy());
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
	public void  offline(List<Long> contentIds, LoginUser operator) {
		List<CmsContent> contents = this.listByIds(contentIds);
		for (CmsContent c : contents) {
			IContentType ct = ContentCoreUtils.getContentType(c.getContentType());
			IContent<?> content = ct.loadContent(c);
			content.setOperator(operator);
			// TODO 下线待审批的内容时，需要驳回正在进行的流程
			if (c.getApproveStatus().equals(ContentApproveStatus.WAITAPPROVED.getValue())) {
				//修改内容审批表数据
				LambdaQueryWrapper<CmsContentApprove> cq = new LambdaQueryWrapper<>();
				cq.eq(CmsContentApprove::getContentId,c.getContentId())
						.eq(CmsContentApprove::getStatus, ContentApproveStatus.WAITAPPROVED.getValue());
				CmsContentApprove contentApprove = contentApproveService.getOne(cq);
				contentApprove.setStatus(ContentApproveStatus.REJECT.getValue());
				contentApprove.setRemark("待审批内容已下线");
				contentApprove.setUpdateBy(operator.getUsername());
				contentApprove.setUpdateTime(LocalDateTime.now());
				contentApprove.setApproveStep(contentApprove.getApproveStep() + 1);
				contentApproveService.updateById(contentApprove);
				//新增流程审批驳回记录
				CmsContentApproveHistory history = new CmsContentApproveHistory();
				history.setContentId(contentApprove.getContentId());
				history.setContentApproveId(contentApprove.getId());
				history.setUserId(operator.getUserId());
				history.setRemark("待审批内容已下线");
				history.setApproveLevel(contentApprove.getApproveStep());
				history.setApproveOperate(ApproveOpe.REJECT.getValue());
				history.setCreateBy(operator.getUsername());
				history.setCreateTime(LocalDateTime.now());
				contentApproveHistoryService.save(history);

			}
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
			Long approveId = getCatalogOrSiteApprove(content.getCatalogId());
			//查询所属栏目是否绑定流程
			CmsContentApprove contentApprove = contentApproveService.addContentApprove(content.getContentId(), approveId, dto.getCreateBy().getUsername());
			content.setApproveStatus(ContentApproveStatus.WAITAPPROVED.getValue());
			content.setUpdateBy(dto.getCreateBy().getUsername());
			content.setUpdateTime(LocalDateTime.now());
			updateById(content);
			contentApproves.add(contentApprove);
		});
		return contentApproves;
	}

	@Override
	public Long getCatalogOrSiteApprove(Long catalogId) {
		CmsCatalog catalog = catalogService.getById(catalogId);
		Long catalogApproveId = catalogApproveService.getCatalogApproveId(catalog.getCatalogId(), catalog.getParentId());
		if (Objects.isNull(catalogApproveId)){
			Long siteApproveId = siteApproveService.getSiteApproveId(catalog.getSiteId());
			if (Objects.nonNull(siteApproveId)){
				return siteApproveId;
			}else {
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
}
