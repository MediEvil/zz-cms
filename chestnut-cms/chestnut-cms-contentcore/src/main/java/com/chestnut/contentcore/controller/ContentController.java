package com.chestnut.contentcore.controller;

import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.contentcore.domain.*;
import com.chestnut.contentcore.enums.*;
import com.chestnut.contentcore.fixed.dict.ContentStatus;
import com.chestnut.contentcore.service.*;
import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.domain.R;
import com.chestnut.common.extend.annotation.XssIgnore;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IContent;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.impl.InternalDataType_Content;
import com.chestnut.contentcore.domain.dto.*;
import com.chestnut.contentcore.domain.vo.ContentVO;
import com.chestnut.contentcore.domain.vo.ListContentVO;
import com.chestnut.contentcore.fixed.dict.ContentAttribute;
import com.chestnut.contentcore.listener.event.AfterContentEditorInitEvent;
import com.chestnut.contentcore.mapper.CmsCopyAuthMapper;
import com.chestnut.contentcore.perms.CatalogPermissionType.CatalogPrivItem;
import com.chestnut.contentcore.perms.ContentCorePriv;
import com.chestnut.contentcore.user.preference.IncludeChildContentPreference;
import com.chestnut.contentcore.user.preference.ShowContentSubTitlePreference;
import com.chestnut.contentcore.util.CmsPrivUtils;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.system.permission.PermissionUtils;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.validator.LongId;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 内容管理控制器
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Priv(
	type = AdminUserType.TYPE,
	value = { ContentCorePriv.CatalogView, CmsPrivUtils.PRIV_SITE_VIEW_PLACEHOLDER},
	mode = SaMode.AND
)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/content")
public class ContentController extends BaseRestController {
	private final ICatalogApproveService catalogApproveService;
	@Resource
	private IApproveService approveService;

	private final ICmsCopyAuthService cmsCopyAuthService;
	private final IContentApproveService contentApproveService;

	private final ISiteService siteService;

	private final ICatalogService catalogService;

	private final IContentService contentService;

	private final IPublishService publishService;

	private final ApplicationContext applicationContext;

	/**
	 * 内容列表
	 */
	@GetMapping("/list")
	public R<?> listData(@RequestParam(name = "catalogId", required = false) Long catalogId,
			@RequestParam(name = "title", required = false, defaultValue = "") String title,
		 	@RequestParam(name = "contentType", required = false, defaultValue = "") String contentType,
			@RequestParam(name = "status", required = false) String status) {
		LoginUser loginUser = StpAdminUtil.getLoginUser();
		if (!IdUtils.validate(catalogId)
				|| !loginUser.hasPermission(CatalogPrivItem.View.getPermissionKey(catalogId))) {
			return this.bindDataTable(List.of());
		}
		PageRequest pr = getPageRequest();
		CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
		boolean includeChild = IncludeChildContentPreference.getValue(StpAdminUtil.getLoginUser());
		LambdaQueryChainWrapper<CmsContent> q = this.contentService.lambdaQuery()
				.eq(CmsContent::getSiteId, site.getSiteId())
				.eq(StringUtils.isNotEmpty(contentType), CmsContent::getContentType, contentType)
				.like(StringUtils.isNotEmpty(title), CmsContent::getTitle, title)
				.eq(StringUtils.isNotEmpty(status), CmsContent::getStatus, status);
		if (includeChild) {
			CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
			q.like(CmsContent::getCatalogAncestors, catalog.getAncestors());
		} else {
			q.eq(CmsContent::getCatalogId, catalogId);
		}
		if (pr.getSort().isSorted()) {
			pr.getSort().forEach(order -> {
				SFunction<CmsContent, ?> sfunc = CmsContent.getSFunction(order.getProperty());
				if (Objects.nonNull(sfunc)) {
					q.orderBy(true, order.getDirection() == Direction.ASC, sfunc);
				}
			});
		} else {
			q.orderByDesc(CmsContent::getTopFlag).orderByDesc(CmsContent::getSortFlag);
		}
		Page<CmsContent> page = q.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true));
		List<ListContentVO> list = new ArrayList<>();
		page.getRecords().forEach(content -> {
			ListContentVO vo = new ListContentVO();
			BeanUtils.copyProperties(content, vo);
			vo.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(content.getLogo()));
			vo.setFileSrc(InternalUrlUtils.getActualPreviewUrl(content.getFile()));
			vo.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
			vo.setInternalUrl(InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, content.getContentId()));
			list.add(vo);
		});
		return this.bindDataTable(list, (int) page.getTotal());
	}

	/**
	 * 内容编辑数据初始化
	 */
	@GetMapping("/init/{catalogId}/{contentType}/{contentId}")
	public R<ContentVO> initContentEditor(@PathVariable("catalogId") @LongId Long catalogId,
			@PathVariable("contentType") String contentType, @PathVariable("contentId") Long contentId) {
		IContentType ct = ContentCoreUtils.getContentType(contentType);
		// 获取初始化数据
		ContentVO vo = ct.initEditor(catalogId, contentId);
		vo.setShowSubTitle(ShowContentSubTitlePreference.getValue(StpAdminUtil.getLoginUser()));
		//当前信息为引用或链接内容时不可编辑
		if(vo.getCopyType()!=null && ContentCopyType.IsQuote(vo.getCopyType()) ||  ContentCopyType.IsLinkd(vo.getCopyType())){
			return R.fail("当前信息不可编辑");
		}
		// 事件扩展
		this.applicationContext.publishEvent(new AfterContentEditorInitEvent(this, vo));
		return R.ok(vo);
	}

	@Log(title = "新增内容", businessType = BusinessType.INSERT)
	@XssIgnore
	@PostMapping
	public R<?> addContent(@RequestParam("contentType") String contentType, HttpServletRequest request)
			throws IOException {
		IContentType ct = ContentCoreUtils.getContentType(contentType);
		IContent<?> content = ct.readRequest(request);
		Long catalogId = content.getContentEntity().getCatalogId();
		content.setOperator(StpAdminUtil.getLoginUser());
		PermissionUtils.checkPermission(CatalogPrivItem.AddContent.getPermissionKey(content.getCatalogId()),
				content.getOperator());
		LoginUser loginUser = StpAdminUtil.getLoginUser();
		AsyncTask task = this.contentService.addContent(content);
		CompletableFuture<AsyncTask> callback = new CompletableFuture<>();
		task.setCallback(callback);
		callback.thenAccept((t) -> {
			contentService.synchronousAddition(content,catalogId,loginUser);
		});
		return R.ok(Map.of("taskId", task.getTaskId()));
		}


	@Log(title = "编辑内容", businessType = BusinessType.UPDATE)
	@XssIgnore
	@PutMapping
	public R<?> saveContent(@RequestParam("contentType") String contentType, HttpServletRequest request)
			throws IOException {
		IContentType ct = ContentCoreUtils.getContentType(contentType);
		IContent<?> content = ct.readRequest(request);
		content.setOperator(StpAdminUtil.getLoginUser());
		//权限校验
		PermissionUtils.checkPermission(CatalogPrivItem.EditContent.getPermissionKey(content.getCatalogId()),
				content.getOperator());
		AsyncTask task = this.contentService.saveContent(content);
				//查寻当前内容是否被引用
		QueryWrapper<CmsContent> cmsContentQueryWrapper = new QueryWrapper<>();
		cmsContentQueryWrapper.in("copy_type",ContentCopyType.Quote,ContentCopyType.Linkd)
				.eq("deleted",Status.ENABLE.getValue())
				.eq("copy_id",content.getContentEntity().getContentId());
		List<CmsContent> cmsContents = contentService.getContentMapper().selectList(cmsContentQueryWrapper);
		if(!cmsContents.isEmpty()){
			//同步信息
			for (CmsContent cmsContent : cmsContents) {
				if(cmsContent.getCopyType() == ContentCopyType.Quote){
					//是被引用的
					IContentType NewCT = ContentCoreUtils.getContentType(contentType);
					IContent<?> iContent = NewCT.readContent(content,cmsContent,request);
					AsyncTask asyncTask = this.contentService.saveContent(iContent);
				}else {
					//是被连接的只需要同步标题
					cmsContent.setTitle(content.getContentEntity().getTitle());
					this.contentService.updateById(cmsContent);
				}
			}
		}
		return R.ok(Map.of("taskId", task.getTaskId()));
	}

	@Log(title = "删除内容", businessType = BusinessType.DELETE)
	@DeleteMapping
	public R<?> deleteContent(@RequestBody @Validated ContentDeleteDTO dto) {
		dto.setOperator(StpAdminUtil.getLoginUser());
		this.contentService.deleteContents(dto);
		return R.ok();
	}

	/**
	 * 发布内容
	 */
	@Log(title = "发布内容", businessType = BusinessType.OTHER)
	@PostMapping("/publish")
	public R<String> publish(@RequestBody @Validated PublishContentDTO publishContentDTO) throws TemplateException, IOException {
		if (Objects.nonNull(publishContentDTO.getApproveId())){
			publishContentDTO.getContentIds().forEach(contentId -> {
				CmsContent byId = contentService.getById(contentId);
				if (!byId.getStatus().equals("20")){
					throw new RuntimeException("内容只可在待发布状态下,进行发布");
				}
			});
		}
		this.publishService.publishContent(publishContentDTO.getContentIds(), StpAdminUtil.getLoginUser());
		return R.ok();
	}

	/**
	 * 锁定内容
	 */
	@Log(title = "锁定内容", businessType = BusinessType.UPDATE)
	@PostMapping("/lock/{contentId}")
	public R<String> lock(@PathVariable("contentId") @LongId Long contentId) {
		this.contentService.lock(contentId, StpAdminUtil.getLoginUser().getUsername());
		return R.ok(StpAdminUtil.getLoginUser().getUsername());
	}

	/**
	 * 解锁内容
	 */
	@Log(title = "解锁内容", businessType = BusinessType.UPDATE)
	@PostMapping("/unlock/{contentId}")
	public R<String> unLock(@PathVariable("contentId") @LongId Long contentId) {
		this.contentService.unLock(contentId, StpAdminUtil.getLoginUser().getUsername());
		return R.ok();
	}
	/**
	 * 拉取内容
	 */
	@Log(title = "拉取内容", businessType = BusinessType.UPDATE)
	@PostMapping("/pullContent")
	public R<?> pullContent(@RequestBody @Validated CopyContentDTO dto) throws TemplateException, IOException {
		if (dto.getContentIds() == null) {
			//拉取或呈送栏目下全部内容（栏目操作）
			Long sourceCatalogId = dto.getSourceCatalogId();
			dto.setContentIds(retrieveAllContentIds(sourceCatalogId));
		}
		//查看有没有呈送或拉取权限（单个或多个内容操作）
		CmsCatalog catalog = catalogService.getById(dto.getCatalogIds().get(0));
		CmsContent content = contentService.getById(dto.getContentIds().get(0));
		List<CmsCopyAuth> cmsCopyAuths = cmsCopyAuthService.lambdaQuery()
				.eq(CmsCopyAuth::getShareAndAcceptType, ShareAndAcceptType.SHARE.getValue())
				.eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue())
				//当前内容拉取 查看当前栏目有没有共享目标站点
				.eq(CmsCopyAuth::getTargetSiteId,catalog.getSiteId())
				.eq(CmsCopyAuth::getSourceCatalogId,content.getCatalogId())
				.list();
		if(cmsCopyAuths.isEmpty()){
			return R.fail("该栏目没有对本站点开放共享权限");
		}
		dto.setOperator(StpAdminUtil.getLoginUser());
		ArrayList<Long> pulling = this.contentService.pulling(dto);
		if(!pulling.isEmpty()){
			this.publishService.publishContent(pulling, StpAdminUtil.getLoginUser());
		}

		return R.ok();
	}

	/**
	 * 根据栏目Id获取栏目下的所有内容id
	 * @param sourceCatalogId
	 * @return
	 */
	private List<Long> retrieveAllContentIds(Long sourceCatalogId) {
		CmsCatalog byId = catalogService.getById(sourceCatalogId);
		List<CmsContent> contentList = contentService.lambdaQuery()
				.eq(CmsContent::getCatalogId, sourceCatalogId)
				.eq(CmsContent::getDeleted, Status.ENABLE.getValue())
				.eq(CmsContent::getSiteId, byId.getSiteId())
				.list();
		return contentList.stream().map(CmsContent::getContentId).collect(Collectors.toList());
	}

	/**
	 * 呈送内容
	 */
	@Log(title = "呈送内容", businessType = BusinessType.UPDATE)
	@PostMapping("/SubmitContent")
	public R<?> SubmitContent(@RequestBody @Validated CopyContentDTO dto) throws TemplateException, IOException {
		if (dto.getContentIds() == null) {
			//拉取或呈送栏目下全部内容（栏目操作）
			Long sourceCatalogId = dto.getSourceCatalogId();
			dto.setContentIds(retrieveAllContentIds(sourceCatalogId));
		}
		//查看有没有呈送或拉取权限（单个或多个内容操作）
		CmsCatalog catalog = catalogService.getById(dto.getCatalogIds().get(0));
		CmsContent content = contentService.getById(dto.getContentIds().get(0));
		List<CmsCopyAuth> cmsCopyAuths = cmsCopyAuthService.lambdaQuery()
				.eq(CmsCopyAuth::getShareAndAcceptType, ShareAndAcceptType.ACCEPT.getValue())
				.eq(CmsCopyAuth::getEnabledFlag, Status.ENABLE.getValue())
				//当前内容呈送 查看当前站点有没有接收目标栏目
				.eq(CmsCopyAuth::getTargetSiteId,content.getSiteId())
				.eq(CmsCopyAuth::getSourceCatalogId,catalog.getCatalogId())
				.list();
		if(cmsCopyAuths.isEmpty()){
			return R.fail("该站点没有对本栏目开放接受权限");
		}
		dto.setOperator(StpAdminUtil.getLoginUser());
		ArrayList<Long> pulling = this.contentService.pulling(dto);
		if(!pulling.isEmpty()){
			this.publishService.publishContent(pulling, StpAdminUtil.getLoginUser());
		}
		return R.ok();
	}
	/**
	 * 复制内容
	 */
	@Log(title = "复制内容", businessType = BusinessType.UPDATE)
	@PostMapping("/copy")
	public R<?> copy(@RequestBody @Validated CopyContentDTO dto) {
		dto.setOperator(StpAdminUtil.getLoginUser());
		this.contentService.copy(dto);
		return R.ok();
	}
	/**
	 * 转移内容
	 */
	@Log(title = "转移内容", businessType = BusinessType.UPDATE)
	@PostMapping("/move")
	public R<?> move(@RequestBody @Validated MoveContentDTO dto) {
		dto.setOperator(StpAdminUtil.getLoginUser());
		this.contentService.move(dto);
		return R.ok();
	}

	/**
	 * 置顶
	 */
	@Log(title = "置顶", businessType = BusinessType.UPDATE)
	@PostMapping("/set_top")
	public R<?> setTop(@RequestBody @Validated SetTopContentDTO dto) {
		dto.setOperator(StpAdminUtil.getLoginUser());
		this.contentService.setTop(dto);
		return R.ok();
	}

	/**
	 * 取消置顶
	 */
	@Log(title = "取消置顶", businessType = BusinessType.UPDATE)
	@PostMapping("/cancel_top")
	public R<?> cancelTop(@RequestBody @NotEmpty List<Long> contentIds) {
		this.contentService.cancelTop(contentIds, StpAdminUtil.getLoginUser());
		return R.ok();
	}

	/**
	 * 排序
	 */
	@Log(title = "内容排序", businessType = BusinessType.UPDATE)
	@PostMapping("/sort")
	public R<?> sort(@RequestBody @Validated SortContentDTO dto) {
		dto.setOperator(StpAdminUtil.getLoginUser());
		this.contentService.sort(dto);
		return R.ok();
	}

	/**
	 * 下线
	 */
	@Log(title = "下线内容", businessType = BusinessType.UPDATE)
	@PostMapping("/offline")
	public R<?> offline(@RequestBody @NotEmpty List<Long> contentIds) {
		contentIds.forEach(contentId -> {
			CmsContent byId = contentService.getById(contentId);
			if (byId.getStatus().equals(ContentStatus.DRAFT) || byId.getStatus().equals(ContentStatus.OFFLINE)){
				throw new RuntimeException("初稿或已下线的内容不可重复下线");
			}
		});
		this.contentService.offline(contentIds, StpAdminUtil.getLoginUser());
		return R.ok();
	}

	/**
	 * 待发布
	 */
	@Log(title = "待发布内容", businessType = BusinessType.UPDATE)
	@PostMapping("/to_publish")
	public R<?> toPublish(@RequestBody @NotEmpty List<Long> contentIds) {
		this.contentService.toPublish(contentIds, StpAdminUtil.getLoginUser());
		return R.ok();
	}

	/**
	 * 归档
	 */
	@Log(title = "归档内容", businessType = BusinessType.UPDATE)
	@PostMapping("/archive")
	public R<?> archive(@RequestBody @NotEmpty List<Long> contentIds) {
		this.contentService.archive(contentIds, StpAdminUtil.getLoginUser());
		return R.ok();
	}

	@Log(title = "添加内容属性", businessType = BusinessType.UPDATE)
	@PostMapping("/attr")
	public R<?> addContentsAttribute(@RequestBody @Validated ChangeContentAttrDTO dto) {
		this.contentService.listByIds(dto.getContentIds()).forEach(content -> {
			int attributes = ContentAttribute.append(content.getAttributes(), ContentAttribute.bit(dto.getAttr()));
			this.contentService.lambdaUpdate().set(CmsContent::getAttributes, attributes).eq(CmsContent::getContentId, content.getContentId()).update();
		});
		return R.ok();
	}

	@Log(title = "移除内容属性", businessType = BusinessType.UPDATE)
	@DeleteMapping("/attr")
	public R<?> removeContentsAttribute(@RequestBody @Validated ChangeContentAttrDTO dto) {
		this.contentService.listByIds(dto.getContentIds()).forEach(content -> {
			int attributes = ContentAttribute.remove(content.getAttributes(), ContentAttribute.bit(dto.getAttr()));
			this.contentService.lambdaUpdate().set(CmsContent::getAttributes, attributes).eq(CmsContent::getContentId, content.getContentId()).update();
		});
		return R.ok();
	}

	/**
	 * 检查重复
	 * @param
	 * @return
	 */
	@GetMapping("/checkRepeat")
	public R<?> checkTitleRepeat(@RequestParam("title") String title){

		CmsSite currentSite = siteService.getCurrentSite(ServletUtils.getRequest());
		LambdaQueryWrapper<CmsContent> cq = new LambdaQueryWrapper<>();
		cq.eq(CmsContent::getTitle,title)
				.eq(CmsContent::getSiteId,currentSite.getSiteId());
		long count = contentService.count(cq);
		if (count > 0){
			return R.fail("当前标题已经存在！");
		}
		return R.ok("当前标题没有重复！");
	}

	@Log(title = "发起审批")
	@PostMapping("/approve")
	public R<?> approveContent(@RequestBody List<ContentDTO> dtos){

		dtos.forEach(dto -> {

			dto.setCreateBy(StpAdminUtil.getLoginUser());
			CmsContent byId = contentService.getById(dto.getContentId());
			//验证内容状态
			if (byId.getStatus().equals(ContentStatus.TO_PUBLISHED) ||byId.getStatus().equals(ContentStatus.PUBLISHED)) {
				throw new RuntimeException("处在待发布或已发布状态的内容，无法提交审批");
			}
			//验证流程状态
			Long catalogOrSiteApprove = contentService.getCatalogOrSiteApprove(byId.getCatalogId());
			if (Objects.nonNull(catalogOrSiteApprove)){
				CmsApprove approve = approveService.getById(catalogOrSiteApprove);
				if (approve.getStatus() == ApproveStatus.FREEZE.getValue()){
					throw new RuntimeException("当前绑定流程已冻结，无法提交审批");
				}
			}
			//验证是否存在正在进行的流程
			LambdaQueryWrapper<CmsContentApprove> cq = new LambdaQueryWrapper<>();
			cq.eq(CmsContentApprove::getContentId,dto.getContentId());
			cq.eq(CmsContentApprove::getStatus,ContentApproveStatus.WAITAPPROVED.getValue());
			long count = contentApproveService.count(cq);
			if (count > 0){
				throw new RuntimeException("当前内容正在审批中，无法重复提交");
			}

		});

		contentService.addContentApprove(dtos);

		return R.ok();
	}
}
