package com.chestnut.article;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;

import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.domain.CmsApprove;
import com.chestnut.contentcore.domain.CmsContent;
import com.chestnut.contentcore.domain.CmsContentApprove;
import com.chestnut.contentcore.domain.dto.ContentDTO;
import com.chestnut.contentcore.domain.dto.WaitForApproveDTO;
import com.chestnut.contentcore.enums.ApproveOpe;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.SaveOpe;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.service.*;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.system.security.StpAdminUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import com.chestnut.article.domain.CmsArticleDetail;
import com.chestnut.article.properties.AutoArticleLogo;
import com.chestnut.article.service.IArticleService;
import com.chestnut.article.service.impl.ArticleServiceImpl;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.utils.HtmlUtils;
import com.chestnut.common.utils.SpringUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.AbstractContent;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.system.fixed.dict.YesOrNo;

@Slf4j
public class ArticleContent extends AbstractContent<CmsArticleDetail> {

	private IArticleService articleService;

	private IPublishService publishService;

	private IContentService contentService;

	private IApproveService approveService;

	private IContentApproveService contentApproveService;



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
		Long approveId = this.getContentService().getCatalogOrSiteApprove(content.getCatalogId());
		//TODO 对完审核流程记得删掉下面一行代码
		content.setSaveOpe(0);
		if (Objects.nonNull(approveId)){
			if (content.getSaveOpe().equals(SaveOpe.ADDAPPROVE.getValue())){
				//保存并申请审核
				ContentDTO dto = ContentDTO.newInstance(content);
				dto.setCreateBy(user);
				List<ContentDTO> dtos = new ArrayList<>();
				dtos.add(dto);
				this.getContentService().addContentApprove(dtos);
			} else if (content.getSaveOpe().equals(SaveOpe.PASSAPPROVE.getValue())) {
				//保存并审核通过
				//提交审批，返回当前审批流程Id
				ContentDTO dto = ContentDTO.newInstance(content);
				dto.setCreateBy(user);
				List<ContentDTO> dtos = new ArrayList<>();
				dtos.add(dto);
				CmsContentApprove contentApprove = this.getContentService().addContentApprove(dtos).get(0);
				//自动完成审批
				CmsApprove cmsApprove = this.getApproveService().getById(contentApprove.getApproveId());
				WaitForApproveDTO waitForApproveDTO = WaitForApproveDTO.builder().contentApproveId(contentApprove.getId()).ope(ApproveOpe.PASS.getValue()).remark("用户保存时选择保存并审批通过").build();
				waitForApproveDTO.setOperator(user);
				for (int i = 1; i < cmsApprove.getApproveLevel() + 1 ; i++) {
					waitForApproveDTO.setApproveLevel(i);
					try {
						this.getContentApproveService().doApprove(waitForApproveDTO);
					}catch (Exception e){
						log.error("信息发布失败",e);
					}
				}
			}
		}else{
			if (Objects.isNull(content.getOnlineDate())){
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
				//同步信息
				for (CmsContent cmsContent : cmsContents) {
					if (cmsContent.getCopyType() == ContentCopyType.Quote) {
						//是被引用的就同步所有信息
						IContent<?> iContent = readContent(articleDetail,this.getContentEntity(), cmsContent);
						iContent.setOperator(this.getOperator());
						this.contentService.saveContent(iContent);
					} else {
						//是被连接的只需要同步标题
						cmsContent.setTitle(this.getContentEntity().getTitle());
						this.contentService.updateById(cmsContent);
						//重新发布链接
							ArrayList<Long> contentIds = new ArrayList<>();
							contentIds.add(cmsContent.getContentId());
							try{
								this.getPublishService().publishContent(contentIds,this.getOperator());
							}catch (Exception e){
								log.error("信息发布失败:"+e.getMessage());
							}
					}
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
}
