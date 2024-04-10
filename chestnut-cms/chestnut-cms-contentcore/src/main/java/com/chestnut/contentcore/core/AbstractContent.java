package com.chestnut.contentcore.core;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.SortUtils;
import com.chestnut.common.utils.SpringUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.enums.CatalogIndexCode;
import com.chestnut.contentcore.enums.CatalogSyncExamineType;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentTimedTasks;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.properties.PublishedContentEditProperty;
import com.chestnut.contentcore.service.ICatalogApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.service.ISystemCommonService;
import com.chestnut.contentcore.util.CatalogUtils;
import com.chestnut.contentcore.util.ContentTaskManager;
import com.chestnut.system.domain.SysTimedTaskRecord;
import com.chestnut.system.enums.TimeTaskRecordStatus;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.service.ISysTimedTaskRecordService;
import org.springframework.beans.BeanUtils;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public abstract class AbstractContent<T> implements IContent<T> {
    private ISysTimedTaskRecordService timedTaskRecordService;
    private ContentTaskManager contentTaskManager;
	private ICatalogApproveService catalogApproveService;
	private CmsContent content;

	private T extendEntity;

	private CmsSite site;

	private CmsCatalog catalog;

	private ISiteService siteService;

	private ICatalogService catalogService;


	private IContentService contentService;

	private IPublishService publishService;

	private Map<String, Object> params;

	private LoginUser operator;

	private ISystemCommonService systemCommonService;

	@Override
	public CmsSite getSite() {
		if (this.site == null) {
			this.site = this.getSiteService().getSite(this.getSiteId());
		}
		return this.site;
	}

	@Override
	public CmsCatalog getCatalog() {
		if (this.catalog == null) {
			this.catalog = this.getCatalogService().getCatalog(this.getCatalogId());
		}
		return this.catalog;
	}

	@Override
	public Long getSiteId() {
		return this.getContentEntity().getSiteId();
	}

	@Override
	public Long getCatalogId() {
		return this.getContentEntity().getCatalogId();
	}

	@Override
	public String getContentType() {
		return this.getContentEntity().getContentType();
	}

	@Override
	public CmsContent getContentEntity() {
		return content;
	}

	@Override
	public void setContentEntity(CmsContent content) {
		this.content = content;
	}

	@Override
	public T getExtendEntity() {
		return this.extendEntity;
	}

	public void setExtendEntity(T extendEntity) {
		this.extendEntity = extendEntity;
	}

	@Override
	public LoginUser getOperator() {
		return this.operator;
	}

	@Override
	public void setOperator(LoginUser operator) {
		this.operator = operator;
	}

	@Override
	public boolean hasExtendEntity() {
		return !this.getContentEntity().isLinkContent()
				&& !ContentCopyType.isMapping(this.getContentEntity().getCopyType());
	}

	@Override
	public Long add() {
		CmsCatalog catalog = this.getCatalogService().getById(this.getCatalogId());
		if (catalog == null) {
			throw CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", this.getCatalog());
		}
		if (this.getContentService().checkSameTitle(catalog.getSiteId(), catalog.getCatalogId(),
				this.getContentEntity().getContentId(), this.getContentEntity().getTitle())) {
			throw ContentCoreErrorCode.TITLE_REPLEAT.exception();
		}
		content.setInformationDisclosureFlag(catalog.getInformationDisclosureFlag());
		if (catalog.getInformationDisclosureFlag().equals("Y") && catalog.getIndexCode().equals(CatalogIndexCode.STANDARD.getValue())){
			content.setPublicIndex(this.getSystemCommonService().buildPublicIndex(catalog.getSiteId(),this.operator));
		}
		content.setSiteId(catalog.getSiteId());
		content.setCatalogAncestors(catalog.getAncestors());
		content.setTopCatalog(CatalogUtils.getTopCatalog(catalog));
		content.setDeptId(this.getOperator().getDeptId());
		content.setContentType(this.getContentType());
		CmsCatalog cmsCatalog = this.getCatalogService().getById(this.getCatalogId());
		if (cmsCatalog.getApproveFlag().equals(YesOrNo.YES)) {
			content.setApproveStatus(ContentApproveStatus.NOTAPPROVE.getValue());
		}
		content.setStatus(ContentStatus.DRAFT);
		content.setSortFlag(SortUtils.getDefaultSortValue());
		content.setIsLock(YesOrNo.NO);
		content.createBy(this.getOperator().getUsername(),this.getContentEntity().getCreateTime());
		// 栏目内容数+1
		catalog.setContentCount(catalog.getContentCount() + 1);
		this.getCatalogService().updateById(catalog);
		return this.getContentEntity().getContentId();
	}

	void checkLock() {
		boolean lockContent = content.isLock() && StringUtils.isNotEmpty(content.getLockUser())
				&& !content.getLockUser().equals(this.getOperator().getUsername());
		Assert.isFalse(lockContent, () -> ContentCoreErrorCode.CONTENT_LOCKED.exception(content.getLockUser()));
	}

	@Override
	public Long save() {
		checkLock();
		if (this.getContentService().checkSameTitle(this.getContentEntity().getSiteId(),
				this.getContentEntity().getCatalogId(), this.getContentEntity().getContentId(),
				this.getContentEntity().getTitle())) {
			throw ContentCoreErrorCode.TITLE_REPLEAT.exception();
		}
		if (ContentStatus.isPublished(content.getStatus())) {
			//TODO  呈送时 站点拓展属性 关于下线不可编辑逻辑
			boolean editPublishedContent = PublishedContentEditProperty.getValue(this.getSite().getConfigProps());
			if (!editPublishedContent) {
				throw ContentCoreErrorCode.CANNOT_EDIT_PUBLISHED_CONTENT.exception();
			}
		}

		if (ContentStatus.isDraft(content.getStatus())) {
			content.setStatus(ContentStatus.EDITING);
		}
		if (content.getIsUpdateQuote()){
			if (ContentStatus.isToPublishOrPublished(content.getStatus()) && content.getCopyType() == 0) {
				content.setStatus(ContentStatus.EDITING);
			}else {
				if (ContentStatus.isToPublishOrPublished(content.getStatus())) {
					this.offline();
				}
			}
		}else{
			if (ContentStatus.isToPublishOrPublished(content.getStatus())) {
				this.offline();
			}
		}

		content.updateBy(this.getOperator().getUsername());
		return this.getContentEntity().getContentId();
	}

	@Override
	public void delete() {
		this.checkLock();
		//将审核状态
		if (Objects.nonNull(this.getContentEntity().getApproveStatus())){
			this.getContentEntity().setApproveStatus(ContentApproveStatus.NOTAPPROVE.getValue());
		}
		this.getContentService().updateById(this.getContentEntity());
		this.getContentService().removeById(this.getContentEntity());
		// 直接删除站内链接内容
		this.getContentService().getContentMapper().deleteMappingIgnoreLogicDel(content.getContentId());
		// 栏目内容数-1
		CmsCatalog catalog = this.getCatalogService().getById(this.getCatalogId());
		catalog.setContentCount(catalog.getContentCount() - 1);
		this.getCatalogService().updateById(catalog);
	}

	@Override
	public boolean publish() {
		checkLock();
		boolean update = false;
		if (content.getPublishDate() == null) {
			content.setPublishDate(LocalDateTime.now());
			update = true;
		} else if (content.getPublishDate().isAfter(LocalDateTime.now())
				&& ContentStatus.isToPublish(content.getStatus())) {
            return false; // 待发布内容并且指定了上线时间的未到上线时间直接跳过
		}
		if (!ContentStatus.isPublished(content.getStatus())) {
			content.setStatus(ContentStatus.PUBLISHED);
			update = true;
		}
		if (update) {
			this.getContentService().updateById(content);
		}
		// 静态化
		this.getPublishService().asyncPublishContent(this);
        //发布成功后需要删除定时发布中的日志
        List<Long> collect = this.getSysTimedTaskRecordService().lambdaQuery()
                .eq(SysTimedTaskRecord::getContentId, content.getContentId())
                .eq(SysTimedTaskRecord::getStatus, TimeTaskRecordStatus.IN_PROGRESS)
                .list()
                .stream()
                .map(SysTimedTaskRecord::getId)
                .collect(Collectors.toList());
        if (!collect.isEmpty()) {
            this.getSysTimedTaskRecordService().deleteByIds(collect);
        }
		return true;
	}

	/**
	 * 拉取文件方法
	 *
	 * @param toCatalog
	 * @param copyType
	 * @return
	 */
	@Override
	public CmsContent pullTo(CmsCatalog toCatalog, Integer copyType) {
		// 检查内容是否被锁定
		checkLock();
		// 检查目标栏目下是否存在相同标题的内容
		if (this.getContentService().checkSameTitle(toCatalog.getSiteId(), toCatalog.getCatalogId(), null,
				this.getContentEntity().getTitle())) {
			throw ContentCoreErrorCode.TITLE_REPLEAT.exception();
		}
		// 创建新的内容实体
		CmsContent newContent = new CmsContent();
		// 复制原内容实体的属性到新的内容实体，排除部分字段
		BeanUtils.copyProperties(this.getContentEntity(), newContent, "contentId", "template", "staticPath", "topFlag",
				"topDate", "isLock", "lockUser");
		// 设置新的内容实体的属性值
		newContent.setContentId(IdUtils.getSnowflakeId());  // 设置新的内容ID
		newContent.setCatalogId(toCatalog.getCatalogId()); // 设置目标栏目ID
		newContent.setCatalogAncestors(toCatalog.getAncestors()); // 设置目标栏目的所有祖先栏目
		newContent.setSiteId(toCatalog.getSiteId()); // 设置目标栏目所属站点ID
		newContent.setTopCatalog(CatalogUtils.getTopCatalog(toCatalog)); // 设置目标栏目的顶级栏目
		newContent.setDeptCode(toCatalog.getDeptCode()); // 设置目标栏目所属部门代码
		newContent.setSortFlag(SortUtils.getDefaultSortValue()); // 设置默认排序值
		newContent.createBy(this.getOperator().getUsername()); // 设置创建者用户名
		newContent.setPublishDate(content.getPublishDate()); // 设置发布日期
		newContent.setOnlineDate(content.getOnlineDate());//设置上线时间
		newContent.setOfflineDate(content.getOfflineDate()); // 设置下线日期
		newContent.setStatus(content.getStatus());//设置内容状态
		newContent.setCopyType(copyType); // 设置复制类型
		//查看目标栏目是否绑定审核流程
		CmsCatalog cmsCatalogById = this.getCatalogService().getById(toCatalog.getCatalogId());
		if (!cmsCatalogById.getApproveFlag().equals("N")) {
			String auditType;
			//获取文章审核状态是根据目标站点的同步属性走
			if(content.getApproveStatus() == null){
				auditType = toCatalog.getUnapprovedItemAuditType();
			}else {
				auditType = content.getApproveStatus() == ContentApproveStatus.PASS.getValue() ?
						toCatalog.getApprovedItemAuditType() : toCatalog.getUnapprovedItemAuditType();
			}

			if (StringUtils.isNotEmpty(auditType)) {
				if (auditType.equals(CatalogSyncExamineType.NOT_APPLYING.getValue())) {
					// 不申请就将文章状态为未发布审核状态设置为未申请
					newContent.setStatus(ContentStatus.DRAFT);
					newContent.setApproveStatus(ContentApproveStatus.NOTAPPROVE.getValue());
				} else if (auditType.equals(CatalogSyncExamineType.APPLICATION_REVIEW.getValue())) {
					// 申请审核将文章状态为未发布审核状态设为审批中不要忘记申请审批！！！
					newContent.setStatus(ContentStatus.DRAFT);
					newContent.setApproveStatus(ContentApproveStatus.WAITAPPROVED.getValue());
				} else if (auditType.equals(CatalogSyncExamineType.DIRECTLY_THROUGH.getValue())) {
					// 申请审核将文章状态为已发布审核状态设为通过 已发布信息需要发布！！！
					newContent.setStatus(ContentStatus.PUBLISHED);
					newContent.setApproveStatus(ContentApproveStatus.PASS.getValue());
				}
			}
		}else {
			//没有审核流程的就直接发布将文章状态为已发布
			if(!(ContentStatus.DRAFT.equals(content.getStatus())&& ContentTimedTasks.OPEN.equals(content.getTimedTasks()))){
				//如果是已发布且拥有定时发布就不更改状态
				newContent.setStatus(ContentStatus.PUBLISHED);
			}
			newContent.setApproveStatus(null);

		}
		if (content.getCopyId() > 0 && content.getCopyType()>2) {
			// 如果当前内容是引用或链接设置引用内容溯源
			newContent.setCopyId(content.getCopyId());
		} else {
			newContent.setCopyId(content.getContentId());
		}
		if(copyType == ContentCopyType.Linkd){
			//查看是否是连接属性如果是链接就把新内容设置为链接
			newContent.setLinkFlag("Y");
			//获取本体对象的发布链接`
			newContent.setRedirectUrl("iurl://content?id="+newContent.getCopyId());
		}
		// 保存新的内容实体到数据库
		this.getContentService().save(newContent);
		// 将新内容的ID保存到参数中
		this.getParams().put("NewContentId", newContent.getContentId());
		// 更新目标栏目的内容数
		toCatalog.setContentCount(toCatalog.getContentCount() + 1);
		this.getCatalogService().updateById(toCatalog);
		return newContent;
	}

	@Override
	public void copyTo(CmsCatalog toCatalog, Integer copyType) {
		checkLock();
		if (this.getContentService().checkSameTitle(toCatalog.getSiteId(), toCatalog.getCatalogId(), null,
				this.getContentEntity().getTitle())) {
			throw ContentCoreErrorCode.TITLE_REPLEAT.exception();
		}
		// TODO 校验权限，需要同时拥有目标栏目的新建权限和源栏目的复制权限
		CmsContent newContent = new CmsContent();
		BeanUtils.copyProperties(this.getContentEntity(), newContent, "contentId", "template", "staticPath", "topFlag",
				"topDate", "isLock", "lockUser");
		newContent.setContentId(IdUtils.getSnowflakeId());
		newContent.setCatalogId(toCatalog.getCatalogId());
		newContent.setCatalogAncestors(toCatalog.getAncestors());
		newContent.setSiteId(toCatalog.getSiteId());
		newContent.setTopCatalog(CatalogUtils.getTopCatalog(toCatalog));
		newContent.setDeptCode(toCatalog.getDeptCode());
		newContent.setSortFlag(SortUtils.getDefaultSortValue());
		newContent.createBy(this.getOperator().getUsername());
		newContent.setCopyType(copyType);
		System.out.println(content.toString());
		if (content.getCopyId() > 0 && ContentCopyType.isMapping(content.getCopyType())) {
			newContent.setCopyId(content.getCopyId()); // 映射内容溯源
		} else {
			newContent.setCopyId(content.getContentId());
		}
		if (ContentCopyType.isIndependency(copyType)) {
			newContent.setStatus(ContentStatus.DRAFT);
			newContent.setPublishDate(null);
			newContent.setOfflineDate(null);
		}
		this.getContentService().save(newContent);
		this.getParams().put("NewContentId", newContent.getContentId());
		// 栏目内容数+1
		toCatalog.setContentCount(toCatalog.getContentCount() + 1);
		this.getCatalogService().updateById(toCatalog);
	}

	@Override
	public void moveTo(CmsCatalog toCatalog) {
		checkLock();
		if (this.getContentService().checkSameTitle(toCatalog.getSiteId(), toCatalog.getCatalogId(), null,
				this.getContentEntity().getTitle())) {
			throw ContentCoreErrorCode.TITLE_REPLEAT.exception();
		}
		// TODO 校验权限，需要同时拥有目标栏目的新建权限和源栏目的转移权限
		CmsCatalog fromCatalog = this.getCatalogService().getCatalog(content.getCatalogId());
		// 重置内容信息
		content.setSiteId(toCatalog.getSiteId());
		content.setCatalogId(toCatalog.getCatalogId());
		content.setCatalogAncestors(toCatalog.getAncestors());
		content.setTopCatalog(CatalogUtils.getTopCatalog(toCatalog));
		content.setDeptCode(toCatalog.getDeptCode());
		content.setSortFlag(SortUtils.getDefaultSortValue());
		content.setTopFlag(0L);
		content.setPublishPipe(null);
		content.setPublishPipeProps(null);
		// 重置发布状态
		content.setStatus(ContentStatus.DRAFT);
		content.updateBy(this.getOperator().getUsername());
		this.getContentService().updateById(content);
		// 目标栏目内容数量+1
		toCatalog.setContentCount(toCatalog.getContentCount() + 1);
		this.getCatalogService().updateById(toCatalog);
		// 源栏目内容数量-1
		fromCatalog.setContentCount(fromCatalog.getContentCount() - 1);
		this.getCatalogService().updateById(fromCatalog);
	}

	@Override
	public void setTop(LocalDateTime topEndTime) {
		content.setTopFlag(Instant.now().toEpochMilli());
		content.setTopDate(topEndTime);
		content.updateBy(this.getOperator().getUsername());
		this.getContentService().updateById(content);
		// 重新发布内容
		if (ContentStatus.isPublished(this.getContentEntity().getStatus())) {
			this.publish();
		}
	}

	@Override
	public void cancelTop() {
		content.setTopFlag(0L);
		content.setTopDate(null);
		content.updateBy(Objects.nonNull(this.getOperator()) ? this.getOperator().getUsername(): "__System");
		this.getContentService().updateById(content);
		// 重新发布内容
		if (ContentStatus.isPublished(this.getContentEntity().getStatus())) {
			this.publish();
		}
	}

	@Override
	public void sort(Long targetContentId) {
		if (targetContentId.equals(this.getContentEntity().getContentId())) {
			return; // 排序目标是自己直接返回
		}
		checkLock();
		CmsContent next = this.getContentService().getById(targetContentId);
		if (next.getTopFlag() > 0 && this.getContentEntity().getTopFlag() == 0) {
			this.content.setTopFlag(next.getTopFlag() + 1); // 非置顶内容排到置顶内容前需要置顶
		} else if (this.getContentEntity().getTopFlag() > 0 && next.getTopFlag() == 0) {
			this.content.setTopFlag(0L); // 置顶内容排到非置顶内容前取消置顶
			this.content.setTopDate(null);
		}
		LambdaQueryWrapper<CmsContent> q = new LambdaQueryWrapper<CmsContent>()
				.eq(CmsContent::getCatalogId, next.getCatalogId()).gt(CmsContent::getSortFlag, next.getSortFlag())
				.orderByAsc(CmsContent::getSortFlag).last("limit 1");
		CmsContent prev = this.getContentService().getOne(q);
		if (prev == null) {
			this.content.setSortFlag(SortUtils.getDefaultSortValue());
		} else {
			this.content.setSortFlag((next.getSortFlag() + prev.getSortFlag()) / 2);
		}
		this.getContentEntity().updateBy(this.getOperator().getUsername());
		this.getContentService().updateById(content);
	}

	@Override
	public void offline() {
		String status = this.getContentEntity().getStatus();
		this.getContentEntity().setStatus(ContentStatus.OFFLINE);
		this.getContentEntity().updateBy(this.getOperator().getUsername());
		this.getContentService().updateById(this.getContentEntity());
		//TODO 添加下线后置操作
        //发布中信息需要删除发布任务
        if (ContentStatus.isToPublish(status)) {
            //取消定时发布
            this.getContentTaskManager().cancelTask(this.getContentEntity().getContentId());

        }
		if (ContentStatus.isPublished(status)) {
			try {
				// 已发布内容删除静态页面
				this.getContentService().deleteStaticFiles(this.getContentEntity());
				// 重新发布内容所在栏目和父级栏目
				String[] catalogIds = this.getContentEntity().getCatalogAncestors()
						.split(CatalogUtils.ANCESTORS_SPLITER);
				for (String catalogId : catalogIds) {
					this.getPublishService().publishCatalog(this.getCatalogService().getCatalog(Long.valueOf(catalogId)),
							false, false, null, this.getOperator());
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	@Override
	public void toPublish() {
		this.getContentEntity().setStatus(ContentStatus.TO_PUBLISHED);
		this.getContentEntity().updateBy(this.getOperator().getUsername());
		this.getContentService().updateById(this.getContentEntity());
	}

	@Override
	public void archive() {
		// TODO 归档
	}

	@Override
	public String getFullText() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.content.getTitle());
		if (StringUtils.isNotEmpty(this.content.getSubTitle())) {
			sb.append(StringUtils.SPACE).append(this.content.getSubTitle());
		}
		if (StringUtils.isNotEmpty(this.content.getShortTitle())) {
			sb.append(StringUtils.SPACE).append(this.content.getShortTitle());
		}
		if (StringUtils.isNotEmpty(this.content.getKeywords())) {
			sb.append(StringUtils.SPACE).append(StringUtils.join(this.content.getKeywords(), StringUtils.SPACE));
		}
		if (StringUtils.isNotEmpty(this.content.getTags())) {
			sb.append(StringUtils.SPACE).append(StringUtils.join(this.content.getTags(), StringUtils.SPACE));
		}
		return sb.toString();
	}

	@Override
	public Map<String, Object> getParams() {
		if (this.params == null) {
			this.params = new HashMap<>();
		}
		return this.params;
	}

	public void setParams(Map<String, Object> params) {
		this.params = params;
	}

	public ISiteService getSiteService() {
		if (this.siteService == null) {
			this.siteService = SpringUtils.getBean(ISiteService.class);
		}
		return this.siteService;
	}

	public ICatalogService getCatalogService() {
		if (this.catalogService == null) {
			this.catalogService = SpringUtils.getBean(ICatalogService.class);
		}
		return this.catalogService;
	}

	public IContentService getContentService() {
		if (this.contentService == null) {
			this.contentService = SpringUtils.getBean(IContentService.class);
		}
		return this.contentService;
	}

	private IPublishService getPublishService() {
		if (this.publishService == null) {
			this.publishService = SpringUtils.getBean(IPublishService.class);
		}
		return this.publishService;
	}

    public ISysTimedTaskRecordService getSysTimedTaskRecordService() {
        if (this.timedTaskRecordService == null) {
            this.timedTaskRecordService = SpringUtils.getBean(ISysTimedTaskRecordService.class);
        }
        return this.timedTaskRecordService;
    }

    public ContentTaskManager getContentTaskManager() {
        if (this.contentTaskManager == null) {
            this.contentTaskManager = SpringUtils.getBean(ContentTaskManager.class);
        }
        return this.contentTaskManager;
    }
	public ICatalogApproveService getCatalogApproveService() {
		if (this.catalogApproveService == null) {
			this.catalogApproveService = SpringUtils.getBean(ICatalogApproveService.class);
		}
		return this.catalogApproveService;
	}
	public ISystemCommonService getSystemCommonService() {
		if (this.systemCommonService == null) {
			this.systemCommonService = SpringUtils.getBean(ISystemCommonService.class);
		}
		return this.systemCommonService;
	}

}
