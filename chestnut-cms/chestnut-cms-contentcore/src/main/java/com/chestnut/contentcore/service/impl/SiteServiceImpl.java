package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.redis.RedisCache;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.NumberUtils;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.SortUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.common.utils.file.FileExUtils;
import com.chestnut.contentcore.ContentCoreConsts;
import com.chestnut.contentcore.config.CMSConfig;
import com.chestnut.contentcore.core.IProperty;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.CmsSiteApprove;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;
import com.chestnut.contentcore.domain.dto.SiteDTO;
import com.chestnut.contentcore.domain.dto.SiteDefaultTemplateDTO;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.listener.event.AfterSiteDeleteEvent;
import com.chestnut.contentcore.listener.event.AfterSiteSaveEvent;
import com.chestnut.contentcore.listener.event.BeforeSiteDeleteEvent;
import com.chestnut.contentcore.mapper.CmsSiteMapper;
import com.chestnut.contentcore.perms.SitePermissionType;
import com.chestnut.contentcore.perms.SitePermissionType.SitePrivItem;
import com.chestnut.contentcore.service.ISiteApproveService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.CmsPrivUtils;
import com.chestnut.contentcore.util.ConfigPropertyUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.domain.SysDictType;
import com.chestnut.system.domain.SysMenu;
import com.chestnut.system.domain.SysRole;
import com.chestnut.system.enums.PermissionOwnerType;
import com.chestnut.system.permission.MenuPermissionType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysDictTypeService;
import com.chestnut.system.service.ISysMenuService;
import com.chestnut.system.service.ISysPermissionService;
import com.chestnut.system.service.ISysRoleService;
import com.google.common.collect.Lists;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SiteServiceImpl extends ServiceImpl<CmsSiteMapper, CmsSite> implements ISiteService {

	/**
	 * 缓存key前缀
	 */
	private static final String CACHE_PREFIX = CMSConfig.CachePrefix + "site:";

	private final ApplicationContext applicationContext;
    @Lazy
    @Resource
    private ResourceClassificationServiceImpl resourceClassificationService;

	private final ISysPermissionService permissionService;

	private final RedisCache redisCache;

	private final ISiteApproveService siteApproveService;

	private final ISysRoleService roleService;

	private final ISysMenuService menuService;

	private final ISysDictTypeService dictTypeService;

	@Override
	public CmsSite getSite(Long siteId) {
		CmsSite site = this.redisCache.getCacheObject(CACHE_PREFIX + siteId);
		if (Objects.isNull(site)) {
			site = this.getById(siteId);
			Assert.notNull(site, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("siteId", siteId));
			this.redisCache.setCacheObject(CACHE_PREFIX + siteId, site);
		}
		return site;
	}

	@Override
	public CmsSite getCurrentSite(HttpServletRequest request) {
		CmsSite site = null;
		String siteId = ServletUtils.getHeader(request, ContentCoreConsts.Header_CurrentSite);
		if (NumberUtils.isDigits(siteId)) {
			try {
				site = this.getSite(Long.valueOf(siteId));
			} catch (Exception e) {
			}
		}
		LoginUser loginUser = StpAdminUtil.getLoginUser();
		// 无当前站点或当前站点无权限则取数据库查找一条有权限的站点数据作为当前站点
		if (Objects.isNull(site) || !loginUser.hasPermission(SitePrivItem.View.getPermissionKey(site.getSiteId()))) {
			Optional<CmsSite> opt = this.lambdaQuery().list().stream().filter(s ->
					loginUser.hasPermission(SitePrivItem.View.getPermissionKey(s.getSiteId()))).findFirst();
			if (opt.isPresent()) {
				site = opt.get();
			}
		}
		Assert.notNull(site, ContentCoreErrorCode.NO_SITE::exception);
		return site;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CmsSite addSite(SiteDTO dto) {
		boolean checkSiteUnique = this.checkSiteUnique(dto.getName(), dto.getPath(), 0L);
		Assert.isTrue(checkSiteUnique, () -> CommonErrorCode.DATA_CONFLICT.exception("name", "path"));

		String siteRoot = SiteUtils.getSiteResourceRoot(dto.getPath());
		Assert.isFalse(new File(siteRoot).exists(), ContentCoreErrorCode.EXISTS_SITE_PATH::exception);
		// 创建站点目录
		FileExUtils.mkdirs(siteRoot);

		CmsSite site = new CmsSite();
		site.setSiteId(IdUtils.getSnowflakeId());
		BeanUtils.copyProperties(dto, site, "siteId");
		if (StringUtils.isNotEmpty(site.getResourceUrl()) && !site.getResourceUrl().endsWith("/")) {
			site.setResourceUrl(site.getResourceUrl() + "/");
		}
		site.setSortFlag(SortUtils.getDefaultSortValue());
        LoginUser operator = dto.getOperator();
		site.createBy(dto.getOperator().getUsername());
		this.save(site);
        //新增基础文件夹
        resourceClassificationService.addSiteResourceClass(site.getSiteId(), operator.getUsername());
		this.clearCache(site.getSiteId());
		// 授权给添加人
		this.permissionService.grantPermission(PermissionOwnerType.User.name(),
				dto.getOperator().getUserId().toString(), SitePermissionType.ID,
				CmsPrivUtils.getAllSitePermissions(site.getSiteId()));
		this.permissionService.resetLoginUserPermissions(dto.getOperator());

		//字典type表中增加作者和来源数据
		List<SysDictType> dictTypes = new ArrayList<>();
		SysDictType sysDictTypeAuthor = new SysDictType();
		sysDictTypeAuthor.setDictName(site.getName() + "作者");
		sysDictTypeAuthor.setDictType("CMSContentAuthor" + site.getSiteId());
		dictTypes.add(sysDictTypeAuthor);
		SysDictType sysDictTypeSource = new SysDictType();
		sysDictTypeSource.setDictName(site.getName() + "来源");
		sysDictTypeSource.setDictType("CMSContentSource" + site.getSiteId());
		dictTypes.add(sysDictTypeSource);
		dictTypes.forEach(dictTypeService::insertDictType);


		//新增关联流程信息
		if (Objects.nonNull(dto.getApproveId())) {
			CmsSiteApprove cmsSiteApprove = new CmsSiteApprove();
			cmsSiteApprove.setApproveId(dto.getApproveId());
			cmsSiteApprove.setSiteId(site.getSiteId());
			cmsSiteApprove.setCreateBy(dto.getOperator().getUsername());
			cmsSiteApprove.setCreateTime(LocalDateTime.now());
			siteApproveService.save(cmsSiteApprove);
		}

		//新增该站点网站管理员角色（全部菜单权限，该站点站点权限）
		SysRole sysRole = new SysRole();
		sysRole.setRoleKey(site.getPath() + "siteManager");
		sysRole.setRoleName(site.getName() + "网站管理员");
		sysRole.setRoleSort(0);
		sysRole.setStatus("0");
		sysRole.setSiteId(site.getSiteId());
		roleService.insertRole(sysRole);
		//给角色分配所有菜单权限
		List<SysMenu> menus = this.menuService.lambdaQuery().orderByAsc(SysMenu::getOrderNum).list();
		Set<String> perms = new HashSet<>(Lists.transform(menus, SysMenu::getPerms));
		this.permissionService.savePermissions(PermissionOwnerType.Role.name(),sysRole.getRoleId().toString(),perms, MenuPermissionType.ID,dto.getOperator().getUserType());
		//给角色分配当前站点权限
		this.permissionService.grantPermission(PermissionOwnerType.Role.name(),sysRole.getRoleId().toString(),SitePermissionType.ID,CmsPrivUtils.getAllSitePermissions(sysRole.getSiteId()));

		return site;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CmsSite saveSite(SiteDTO dto) {
		boolean checkSiteUnique = this.checkSiteUnique(dto.getName(), dto.getPath(), dto.getSiteId());
		Assert.isTrue(checkSiteUnique, () -> CommonErrorCode.DATA_CONFLICT.exception("name", "path"));

		//验证该站点是否是否修改流程，若修改，是否有正在进行的流程
		LambdaQueryWrapper<CmsSiteApprove> csq = new LambdaQueryWrapper<>();
		csq.eq(CmsSiteApprove::getSiteId,dto.getSiteId());
		CmsSiteApprove one = siteApproveService.getOne(csq);
		if (Objects.nonNull(one) && !Objects.equals(one.getApproveId(), dto.getApproveId())){
			boolean b = siteApproveService.checkCannotEdit(dto.getSiteId());
			Assert.isTrue(b,() -> {
				throw new RuntimeException("当前站点存在正在审批的流程，无法修改");
			});
		}

		CmsSite site = this.getById(dto.getSiteId());
		BeanUtils.copyProperties(dto, site, "path");
		if (StringUtils.isNotEmpty(site.getResourceUrl()) && !site.getResourceUrl().endsWith("/")) {
			site.setResourceUrl(site.getResourceUrl() + "/");
		}
		// 发布通道数据处理
		Map<String, Map<String, Object>> publishPipeProps = dto.getPublishPipeDatas().stream()
				.collect(Collectors.toMap(PublishPipeProp::getPipeCode, PublishPipeProp::getProps));
		site.setPublishPipeProps(publishPipeProps);
		site.updateBy(dto.getOperator().getUsername());
		this.updateById(site);
		this.clearCache(site.getSiteId());

		this.applicationContext.publishEvent(new AfterSiteSaveEvent(this, site, dto));

		//修改站点流程信息
		LambdaQueryWrapper<CmsSiteApprove> cq = new LambdaQueryWrapper<>();
		cq.eq(CmsSiteApprove::getSiteId,site.getSiteId());
		CmsSiteApprove oldRecord = siteApproveService.getOne(cq);
		if (Objects.isNull(dto.getApproveId())){
			if (Objects.nonNull(oldRecord)){
				siteApproveService.remove(cq);
			}
		}else {
			if (Objects.isNull(oldRecord)){
				CmsSiteApprove cmsSiteApprove = new CmsSiteApprove();
				cmsSiteApprove.setApproveId(dto.getApproveId());
				cmsSiteApprove.setSiteId(site.getSiteId());
				cmsSiteApprove.setCreateBy(dto.getOperator().getUsername());
				cmsSiteApprove.setCreateTime(LocalDateTime.now());
				siteApproveService.save(cmsSiteApprove);
			}else {
				if (!oldRecord.getApproveId().equals(dto.getApproveId())){
					oldRecord.setApproveId(dto.getApproveId());
					oldRecord.setUpdateBy(dto.getOperator().getUsername());
					oldRecord.setUpdateTime(LocalDateTime.now());
					siteApproveService.updateById(oldRecord);
				}
			}
		}
		return site;
	}

	/**
	 * 删除站点数据，不删除文件系统站点相关目录。一般站点目录不建议修改，必须删除时建议去文件系统直接删除。
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteSite(Long siteId,LoginUser user) throws IOException {
		CmsSite site = this.getById(siteId);
		Assert.notNull(site, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("siteId", siteId));

		applicationContext.publishEvent(new BeforeSiteDeleteEvent(this, site));

		AsyncTaskManager.setTaskMessage("正在删除站点数据");
//		this.removeById(site.getSiteId());
		site.setIsDelete(1);
		site.setUpdateBy(user.getUsername());
		site.setUpdateTime(LocalDateTime.now());
		updateById(site);

		//删除站点相关角色
		LambdaQueryWrapper<SysRole> sq = new LambdaQueryWrapper<>();
		sq.eq(SysRole::getSiteId,site.getSiteId());
		this.roleService.remove(sq);

		this.clearCache(site.getSiteId());

		applicationContext.publishEvent(new AfterSiteDeleteEvent(this, site));
	}

	/**
	 * 校验站点名称/目录是否唯一
	 *
	 * @param siteName 站点名称
	 * @param sitePath 站点目录
	 * @param siteId   站点ID
	 * @return 结果
	 */
	@Override
	public boolean checkSiteUnique(String siteName, String sitePath, Long siteId) {
		return this.lambdaQuery()
				.and(wrapper -> wrapper.eq(CmsSite::getName, siteName).or().eq(CmsSite::getPath, sitePath))
				.ne(IdUtils.validate(siteId), CmsSite::getSiteId, siteId).count() == 0;
	}

	@Override
	public void saveSiteDefaultTemplate(SiteDefaultTemplateDTO dto) {
		CmsSite site = this.getSite(dto.getSiteId());
		List<PublishPipeProp> publishPipeProps = dto.getPublishPipeProps();
		for (PublishPipeProp ppp : publishPipeProps) {
			Map<String, Object> sitePublishPipeProps = site.getPublishPipeProps(ppp.getPipeCode());
			sitePublishPipeProps.putAll(ppp.getProps());
		}
		site.updateBy(dto.getOperator().getUsername());
		this.updateById(site);

		this.clearCache(site.getSiteId());
	}

	@Override
	public void saveSiteExtend(CmsSite site, Map<String, String> configs, String operator) {
		ConfigPropertyUtils.filterConfigProps(configs, site.getConfigProps(), IProperty.UseType.Site);
		site.setConfigProps(configs);
		site.updateBy(operator);
		this.updateById(site);
		this.clearCache(site.getSiteId());
	}

	@Override
	public void clearCache(long siteId) {
		this.redisCache.deleteObject(CACHE_PREFIX + siteId);
	}

}

