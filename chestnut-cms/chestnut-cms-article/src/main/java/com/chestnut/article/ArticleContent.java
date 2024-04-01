package com.chestnut.article;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chestnut.article.domain.CmsArticleDetail;
import com.chestnut.article.properties.AutoArticleLogo;
import com.chestnut.article.service.IArticleService;
import com.chestnut.article.service.impl.ArticleServiceImpl;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.HtmlUtils;
import com.chestnut.common.utils.SpringUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.AbstractContent;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.CmsContentApproveHistory;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.domain.dto.ContentDeleteDTO;
import com.chestnut.contentcore.enums.ApproveProcessStatus;
import com.chestnut.contentcore.enums.ContentApproveStatus;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.ContentDeleteApproveFlag;
import com.chestnut.contentcore.enums.ContentDeleteOpe;
import com.chestnut.contentcore.enums.ContentDisplayTimeType;
import com.chestnut.contentcore.enums.SaveOpe;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.IContentApproveHistoryService;
import com.chestnut.contentcore.service.IContentApproveService;
import com.chestnut.contentcore.service.IContentService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.system.fixed.dict.YesOrNo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;

@Slf4j
public class ArticleContent extends AbstractContent<CmsArticleDetail> {

	private IArticleService articleService;

	private IPublishService publishService;

	private IContentService contentService;

	private IApproveService approveService;

	private IContentApproveService contentApproveService;

	private IContentApproveHistoryService contentApproveHistoryService;



	@Override
	public Long add() {
		super.add();
		if (!this.hasExtendEntity()) {
			this.getContentService().save(this.getContentEntity());
			this.afterAddOrEdit(this.getContentEntity(),this.getOperator());
			return this.getContentEntity().getContentId();
		}
		CmsArticleDetail articleDetail = this.getExtendEntity();
		articleDetail.setContentId(this.getContentEntity().getContentId());
		articleDetail.setSiteId(this.getContentEntity().getSiteId());
		// 处理内部链接
		String contentHtml = this.getArticleService().saveInternalUrl(articleDetail.getContentHtml());
		// 处理文章正文远程图片
		if (YesOrNo.isYes(articleDetail.getDownloadRemoteImage())) {
			AsyncTaskManager.setTaskPercent(90);
			contentHtml = this.getArticleService().downloadRemoteImages(contentHtml, this.getSite(),
					this.getOperator().getUsername());
		}
		articleDetail.setContentHtml(contentHtml);
		// 正文首图作为logo
		if (StringUtils.isEmpty(this.getContentEntity().getLogo())
				&& AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
			this.getContentEntity().setLogo(this.getFirstImage(articleDetail.getContentHtml()));
		}
		this.getContentService().save(this.getContentEntity());
		this.getArticleService().save(articleDetail);
		//TODO 保存之后立即发布，延时发布或者发起审批
		this.afterAddOrEdit(this.getContentEntity(),this.getOperator());
		//TODO  新增后查看有没有同步属性需要同步
		this.getContentService().synchronousAddition(this.getContentEntity().getContentId(), this.getContentEntity().getCatalogId(), this.getOperator());
		return this.getContentEntity().getContentId();
	}

	public void afterAddOrEdit(CmsContent content, LoginUser user) {
		CmsCatalog catalog = this.getCatalogService().getById(content.getCatalogId());
		//TODO 对完审核流程记得删掉下面一行代码
//		content.setSaveOpe(0);
        if (Objects.nonNull(content.getApproveStatus())) {
            if (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && !content.getSaveOpe().equals(SaveOpe.PASSAPPROVE.getValue())) {
                content.setSaveOpe(SaveOpe.ADDAPPROVE.getValue());
            }
        }
		if (!content.getIsUpdateQuote()){
			if (Objects.nonNull(content.getCopyType()) && content.getCopyType().equals(ContentCopyType.Quote)){
				CmsContent father = this.contentService.getById(content.getCopyId());
				CmsCatalog fatherCatalog = this.getCatalogService().getById(father.getCatalogId());
				if (fatherCatalog.getApproveFlag().equals(YesOrNo.NO) && father.getStatus().equals(ContentStatus.PUBLISHED)){
					if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.OFFLINE)) ){
						content.setSaveOpe(SaveOpe.PASSAPPROVE.getValue());
					}
				} else if (fatherCatalog.getApproveFlag().equals(YesOrNo.YES) && (father.getApproveStatus().equals(ContentApproveStatus.WAITAPPROVED.getValue()) && father.getStatus().equals(ContentStatus.OFFLINE))) {
					if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.OFFLINE))){
						content.setSaveOpe(SaveOpe.PASSOFFINE.getValue());
					}
				} else if (fatherCatalog.getApproveFlag().equals(YesOrNo.YES) && (father.getApproveStatus().equals(ContentApproveStatus.NOTAPPROVE.getValue()) && father.getStatus().equals(ContentStatus.EDITING))) {
					if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.OFFLINE))){
						content.setSaveOpe(SaveOpe.PASSAPPROVE.getValue());
					}
				}
			}
			else if (Objects.nonNull(content.getCopyType()) && content.getCopyType().equals(ContentCopyType.Linkd)){
				CmsContent father = this.contentService.getById(content.getCopyId());
				if (ContentStatus.isPublished(father.getStatus())){
					if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.OFFLINE))){
						content.setSaveOpe(SaveOpe.PASSAPPROVE.getValue());
					}
				}
			}
		}else {
			if (content.getCopyType().equals(ContentCopyType.Quote)){
				CmsContent father = this.contentService.getById(content.getCopyId());
				CmsCatalog fatherCatalog = this.getCatalogService().getById(father.getCatalogId());
				if (fatherCatalog.getApproveFlag().equals(YesOrNo.YES) && (father.getApproveStatus().equals(ContentApproveStatus.WAITAPPROVED.getValue()) && father.getStatus().equals(ContentStatus.EDITING))){
					if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.NOTAPPROVE.getValue()) && content.getStatus().equals(ContentStatus.EDITING))){
						//修改父级
						this.delContentApproveRecord(father,this.getOperator());
						//修改子级
						content.setSaveOpe(SaveOpe.SAVE.getValue());
					}
					else if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.OFFLINE))) {
						//修改父级
						this.delContentApproveRecord(father,this.getOperator());
						//修改子级
						content.setSaveOpe(SaveOpe.ADDAPPROVE.getValue());
						this.contentService.updateById(content);
					}
					else if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.WAITAPPROVED.getValue()) && content.getStatus().equals(ContentStatus.EDITING))) {
						//修改子级
						content.setSaveOpe(SaveOpe.ADDAPPROVE.getValue());
						this.contentService.updateById(content);
					}
				}
			}
			else if (catalog.getApproveFlag().equals(YesOrNo.YES) && (content.getApproveStatus().equals(ContentApproveStatus.PASS.getValue()) && content.getStatus().equals(ContentStatus.EDITING))) {
				content.setSaveOpe(SaveOpe.SAVE.getValue());
			}
		}
		//判断文章所属栏目审批状态
		if (catalog.getApproveFlag().equals(YesOrNo.YES) && Objects.nonNull(catalog.getApproveId())) {
			if (content.getSaveOpe().equals(SaveOpe.ADDAPPROVE.getValue())){
				//保存并申请审核
				ContentDTO dto = ContentDTO.newInstance(content);
				dto.setCreateBy(user);
				List<ContentDTO> dtos = new ArrayList<>();
				dtos.add(dto);
				this.getContentService().addContentApprove(dtos);
			} else if (content.getSaveOpe().equals(SaveOpe.PASSAPPROVE.getValue())) {
				//保存并审核通过
				//如果当前有正在审批的流程，则删除当前流程，直接修改信息状态
				this.delContentApproveRecord(content,this.getOperator());
				//发布文章
				List<Long> contentIdList = new ArrayList<>();
                contentIdList.add(content.getContentId());
				try {
                    this.getPublishService().publishContent(contentIdList, user);
				} catch (Exception e) {
					log.error("信息发布失败", e);
				}
			}
		}else{

				List<Long> contentIds = new ArrayList<>();
				contentIds.add(content.getContentId());
				try{
					this.getPublishService().publishContent(contentIds,user);
				}catch (Exception e){
					log.error("信息发布失败:"+e);
					e.printStackTrace();
				}

		}
	}

	public void delContentApproveRecord(CmsContent content,LoginUser user){
		LambdaQueryWrapper<CmsContentApprove> cs = new LambdaQueryWrapper<>();
		cs.eq(CmsContentApprove::getContentId, content.getContentId());
		cs.orderByDesc(CmsContentApprove::getCreateTime).last("limit 1");
		CmsContentApprove contentApprove = this.getContentApproveService().getOne(cs);
		if (Objects.nonNull(contentApprove) && contentApprove.getProcessStatus().equals(ApproveProcessStatus.PROCESSING.getValue())) {
			//删除流程跟踪节点信息
			LambdaQueryWrapper<CmsContentApproveHistory> ccs = new LambdaQueryWrapper<>();
			ccs.eq(CmsContentApproveHistory::getContentApproveId, contentApprove.getId());
			this.getContentApproveHistoryService().remove(ccs);
			//删除该正在审批的流程信息
			this.getContentApproveService().removeById(contentApprove);
		}
		//修改content表中信息
		content.setApproveStatus(ContentApproveStatus.PASS.getValue());
		content.setApproveBy(user.getUsername());
		content.setApproveTime(LocalDateTime.now());
		content.updateBy(user.getUsername());
		//判断内容显示时间类型，更新内容显示时间
		if (content.getDisplayTimeType().equals(ContentDisplayTimeType.APPROVETIME.getValue())) {
			content.setDisplayTime(LocalDateTime.now());
		}
		this.contentService.updateById(content);
	}

	@Override
	public Long save() {
		super.save();
		// 非映射内容或标题内容修改文章详情
		if (!this.hasExtendEntity()) {
			this.getContentService().updateById(this.getContentEntity());
			return this.getContentEntity().getContentId();
		}
		CmsArticleDetail articleDetail = this.getExtendEntity();
		// 处理内部链接
		String contentHtml = this.getArticleService().saveInternalUrl(articleDetail.getContentHtml());
		// 处理文章正文远程图片
		if (YesOrNo.isYes(articleDetail.getDownloadRemoteImage())) {
			AsyncTaskManager.setTaskPercent(90);
			contentHtml = this.getArticleService().downloadRemoteImages(contentHtml, this.getSite(),
					this.getOperator().getUsername());
		}
		articleDetail.setContentHtml(contentHtml);
		// 正文首图作为logo
		if (StringUtils.isEmpty(this.getContentEntity().getLogo())
				&& AutoArticleLogo.getValue(this.getSite().getConfigProps())) {
			this.getContentEntity().setLogo(this.getFirstImage(articleDetail.getContentHtml()));
		}
		this.getContentService().updateById(this.getContentEntity());
		this.getArticleService().updateById(articleDetail);
		//TODO 修改之后立即发布，延时发布或者发起审批
		this.afterAddOrEdit(this.getContentEntity(),this.getOperator());
		//TODO 修改后置操作
		//判断是否是主体或者本体
		boolean IsEntity = ContentCopyType.isEntity(Integer.valueOf(this.getContentEntity().getCopyType()))||ContentCopyType.isIndependency(Integer.valueOf(this.getContentEntity().getCopyType()));
		if(IsEntity){
			//查寻当前内容有没有被引用和链接
			List<CmsContent> cmsContents = this.getContentService().lambdaQuery()
					.in(CmsContent::getCopyType, ContentCopyType.Quote, ContentCopyType.Linkd)
					.eq(CmsContent::getCopyId, this.getContentEntity().getContentId())
					.list();
			if (!cmsContents.isEmpty()) {
				List<Long> idList = new ArrayList<>();
				//同步信息
				for (CmsContent cmsContent : cmsContents) {
					if (cmsContent.getCopyType().equals(ContentCopyType.Quote)){
						//是被引用的就同步所有信息
						IContent<?> iContent = readContent(articleDetail,this.getContentEntity(), cmsContent);
						iContent.setOperator(this.getOperator());
						this.contentService.saveContent(iContent);

					}else {
						//删除链接呈送信息
						if (this.getCatalogService().getById(this.getContentEntity().getCatalogId()).getApproveFlag().equals(YesOrNo.YES) && this.getCatalogService().getById(cmsContent.getCatalogId()).getApproveFlag().equals(YesOrNo.YES)){
							idList.add(cmsContent.getContentId());
						}else {
							IContent<?> iContent = readContent(articleDetail,this.getContentEntity(), cmsContent);
							iContent.setOperator(this.getOperator());
							this.contentService.saveContent(iContent);
						}
					}
				}
				if (!idList.isEmpty()){
					ContentDeleteDTO dto = new ContentDeleteDTO();
					dto.setContentIds(idList);
					dto.setOpe(ContentDeleteOpe.PHYSICAL.getValue());
					dto.setApproveInfoFlag(ContentDeleteApproveFlag.DELETE.getValue());
					dto.setOperator(this.getOperator());
					this.contentService.deleteContents(dto);
				}
			}
		}

		return this.getContentEntity().getContentId();
	}
	/**
	 * 修改内容时初始化被引用的数据
	 *
	 * @return
	 */
	public  IContent<?> readContent( CmsArticleDetail articleDetail , CmsContent contentEntity, CmsContent cmsContent){
		CmsContent content = new CmsContent();
		BeanUtils.copyProperties(contentEntity,content);
		//设置同步的属性
		content.setContentId(cmsContent.getContentId());
		content.setSiteId(cmsContent.getSiteId());
		content.setCatalogId(cmsContent.getCatalogId());
		content.setCatalogAncestors(cmsContent.getCatalogAncestors());
		content.setTopCatalog(cmsContent.getTopCatalog());
		content.setStatus(cmsContent.getStatus());
		if (cmsContent.getApproveStatus() != null) {
			content.setApproveStatus(cmsContent.getApproveStatus());
		}
		content.setIsUpdateQuote(contentEntity.getIsUpdateQuote());
		content.setSaveOpe(SaveOpe.SAVE.getValue());
		content.setSortFlag(cmsContent.getSortFlag());
		content.setCopyId(cmsContent.getCopyId());
		content.setCopyType(cmsContent.getCopyType());
		ArticleContent newContent =  new ArticleContent();
		//异步任务需要新对象要不修改不成功
		CmsArticleDetail cmsArticleDetail = new CmsArticleDetail();
		BeanUtils.copyProperties(articleDetail,cmsArticleDetail);
		cmsArticleDetail.setContentId(cmsContent.getContentId());
		newContent.setContentEntity(content);
		newContent.setExtendEntity(cmsArticleDetail);
		return newContent;
	}
	/**
	 * 获取文章正文第一张图片地址
	 */
	private String getFirstImage(String contentHtml) {
		if (StringUtils.isEmpty(contentHtml)) {
			return contentHtml;
		}
		Matcher matcher = ArticleServiceImpl.ImgHtmlTagPattern.matcher(contentHtml);
		if (matcher.find()) {
			String imgSrc = matcher.group(1);
			if (StringUtils.isNotEmpty(imgSrc)) {
				return imgSrc;
			}
		}
		return null;
	}

	@Override
	public void delete() {
		super.delete();
		if (this.hasExtendEntity()) {
			this.getArticleService().removeById(this.getContentEntity().getContentId());
		}
	}
	@Override
	public CmsContent pullTo(CmsCatalog toCatalog, Integer copyType) {
		CmsContent content = super.pullTo(toCatalog, copyType);
		if(!(content.getCopyType() == ContentCopyType.Linkd)){
			//如果不是链接引用就新增内容详情
			if (this.hasExtendEntity()) {
				Long newContentId = (Long) this.getParams().get("NewContentId");
				CmsArticleDetail newArticleDetail = new CmsArticleDetail();
				BeanUtils.copyProperties(this.getExtendEntity(), newArticleDetail, "contentId");
				newArticleDetail.setContentId(newContentId);
				this.getArticleService().save(newArticleDetail);
			}
		}

		return content;
	}
	@Override
	public void copyTo(CmsCatalog toCatalog, Integer copyType) {
		super.copyTo(toCatalog, copyType);
		if (this.hasExtendEntity()) {
			Long newContentId = (Long) this.getParams().get("NewContentId");
			CmsArticleDetail newArticleDetail = new CmsArticleDetail();
			BeanUtils.copyProperties(this.getExtendEntity(), newArticleDetail, "contentId");
			newArticleDetail.setContentId(newContentId);
			this.getArticleService().save(newArticleDetail);
		}
	}

	@Override
	public String getFullText() {
		return super.getFullText() + StringUtils.SPACE + HtmlUtils.clean(this.getExtendEntity().getContentHtml());
	}

	public IArticleService getArticleService() {
		if (this.articleService == null) {
			this.articleService = SpringUtils.getBean(IArticleService.class);
		}
		return this.articleService;
	}

	public IPublishService getPublishService() {
		if (this.publishService == null) {
			this.publishService = SpringUtils.getBean(IPublishService.class);
		}
		return this.publishService;
	}

	public IContentService getContentService() {
		if (this.contentService == null) {
			this.contentService = SpringUtils.getBean(IContentService.class);
		}
		return this.contentService;
	}

	public IApproveService getApproveService() {
		if (this.approveService == null) {
			this.approveService = SpringUtils.getBean(IApproveService.class);
		}
		return this.approveService;
	}

	public IContentApproveService getContentApproveService() {
		if (this.contentApproveService == null) {
			this.contentApproveService = SpringUtils.getBean(IContentApproveService.class);
		}
		return this.contentApproveService;
	}

	public IContentApproveHistoryService getContentApproveHistoryService() {
		if (this.contentApproveHistoryService == null) {
			this.contentApproveHistoryService = SpringUtils.getBean(IContentApproveHistoryService.class);
		}
		return this.contentApproveHistoryService;
	}
}
