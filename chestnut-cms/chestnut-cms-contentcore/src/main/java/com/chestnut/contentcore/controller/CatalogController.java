package com.chestnut.contentcore.controller;

import cn.dev33.satoken.annotation.SaMode;
import com.chestnut.common.async.AsyncTask;
import com.chestnut.common.async.AsyncTaskManager;
import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.domain.LoginUser;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.ContentCoreConsts;
import com.chestnut.contentcore.core.ICatalogType;
import com.chestnut.contentcore.core.IContentType;
import com.chestnut.contentcore.core.IProperty.UseType;
import com.chestnut.contentcore.core.IPublishPipeProp.PublishPipePropUseType;
import com.chestnut.contentcore.core.impl.CatalogType_Link;
import com.chestnut.contentcore.domain.CmsCatalog;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.CatalogAddDTO;
import com.chestnut.contentcore.domain.dto.CatalogApplyConfigPropsDTO;
import com.chestnut.contentcore.domain.dto.CatalogApplyPublishPipeDTO;
import com.chestnut.contentcore.domain.dto.CatalogUpdateDTO;
import com.chestnut.contentcore.domain.dto.ChangeCatalogVisibleDTO;
import com.chestnut.contentcore.domain.dto.PublishCatalogDTO;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;
import com.chestnut.contentcore.domain.dto.SortCatalogDTO;
import com.chestnut.contentcore.domain.vo.ApproveDetailVO;
import com.chestnut.contentcore.domain.vo.CatalogVO;
import com.chestnut.contentcore.enums.ContentCopyType;
import com.chestnut.contentcore.enums.Status;
import com.chestnut.contentcore.enums.SynchronousModeType;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.perms.CatalogPermissionType.CatalogPrivItem;
import com.chestnut.contentcore.perms.ContentCorePriv;
import com.chestnut.contentcore.service.IApproveService;
import com.chestnut.contentcore.service.ICatalogService;
import com.chestnut.contentcore.service.ICmsSynchronousService;
import com.chestnut.contentcore.service.IPublishPipeService;
import com.chestnut.contentcore.service.IPublishService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.ConfigPropertyUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.fixed.dict.YesOrNo;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.validator.LongId;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 栏目管理
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Priv(type = AdminUserType.TYPE, value = ContentCorePriv.CatalogView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/catalog")
public class CatalogController extends BaseRestController {

    private final ICmsSynchronousService cmsSynchronousService;
    private final ISiteService siteService;

    private final ICatalogService catalogService;

    private final IPublishPipeService publishPipeService;

    private final IPublishService publishService;

    private final List<ICatalogType> catalogTypes;

    private final List<IContentType> contentTypes;

    private final AsyncTaskManager asyncTaskManager;

    private final IApproveService approveService;

    /**
     * 查询栏目数据列表
     *
     * @return
     */
    @GetMapping
    public R<?> list() {
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<CmsCatalog> list = catalogService.lambdaQuery().list().stream().filter(c ->
                loginUser.hasPermission(CatalogPrivItem.View.getPermissionKey(c.getCatalogId()))).toList();
        return this.bindDataTable(list);
    }

    /**
     * 查询栏目详情数据
     *
     * @param catalogId 栏目ID
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:View:${#catalogId}")
    @GetMapping("/{catalogId}")
    public R<?> catalogInfo(@PathVariable @LongId Long catalogId) {
        CmsCatalog catalog = catalogService.getById(catalogId);
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", catalogId));

        CatalogVO dto = CatalogVO.newInstance(catalog);
        if (catalog.getApproveFlag().equals(YesOrNo.YES)) {
            ApproveDetailVO catalogOrSiteApproveDetail = approveService.getCatalogOrSiteApproveDetail(catalog.getCatalogId());
            dto.setApproveDetail(catalogOrSiteApproveDetail);
        }

        CmsSite site = siteService.getById(dto.getSiteId());
        if (StringUtils.isNotEmpty(dto.getLogo())) {
            dto.setLogoSrc(InternalUrlUtils.getActualPreviewUrl(dto.getLogo()));
        }
        // 发布通道数据
        List<PublishPipeProp> publishPipeProps = this.publishPipeService.getPublishPipeProps(site.getSiteId(),
                PublishPipePropUseType.Catalog, catalog.getPublishPipeProps());
        dto.setPublishPipeDatas(publishPipeProps);
        //呈送实体
        dto.setSubmitEntity(cmsSynchronousService.selectCmsSynchronousByCatalogId(catalogId, String.valueOf(ContentCopyType.Independency), SynchronousModeType.FORWARD_OR_SEND.getValue()));
        //呈送引用
        dto.setSubmitReferences(cmsSynchronousService.selectCmsSynchronousByCatalogId(catalogId, String.valueOf(ContentCopyType.Quote), SynchronousModeType.FORWARD_OR_SEND.getValue()));
        //呈送链接
        dto.setSubmissionLink(cmsSynchronousService.selectCmsSynchronousByCatalogId(catalogId, String.valueOf(ContentCopyType.Linkd), SynchronousModeType.FORWARD_OR_SEND.getValue()));
        //获取引用
        dto.setGetReferences(cmsSynchronousService.selectCmsSynchronousByCatalogId(catalogId, String.valueOf(ContentCopyType.Quote), SynchronousModeType.OBTAIN.getValue()));
        //获取链接
        dto.setGetLink(cmsSynchronousService.selectCmsSynchronousByCatalogId(catalogId, String.valueOf(ContentCopyType.Linkd), SynchronousModeType.OBTAIN.getValue()));
        return R.ok(dto);
    }

    /**
     * 新增栏目数据
     *
     * @param dto
     * @return
     */
    @Log(title = "新增栏目", businessType = BusinessType.INSERT)
    @PostMapping
    public R<?> addCatalog(@RequestBody @Validated CatalogAddDTO dto) {
        CmsSite currentSite = this.siteService.getCurrentSite(ServletUtils.getRequest());
        dto.setSiteId(currentSite.getSiteId());
        dto.setOperator(StpAdminUtil.getLoginUser());
        return R.ok(this.catalogService.addCatalog(dto));
    }

    /**
     * 修改栏目数据
     *
     * @param dto
     * @return
     * @throws IOException
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Edit:${#dto.catalogId}")
    @Log(title = "编辑栏目", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<?> editCatalog(@RequestBody @Validated CatalogUpdateDTO dto) throws IOException {
        dto.setOperator(StpAdminUtil.getLoginUser());
        //存储同步属性
        String message = cmsSynchronousService.addSynchronizationAttribute(dto);
        if(!message.equals(Status.ENABLE.getValue())){
            return R.fail(message);
        }
        this.catalogService.editCatalog(dto);
        return R.ok();
    }

    /**
     * 删除栏目数据
     *
     * @param catalogId 栏目ID
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Delete:${#catalogId}")
    @Log(title = "删除", businessType = BusinessType.DELETE)
    @DeleteMapping("/{catalogId}")
    public R<String> deleteCatalog(@PathVariable("catalogId") @LongId Long catalogId) {
        LoginUser operator = StpAdminUtil.getLoginUser();
        AsyncTask task = new AsyncTask() {

            @Override
            public void run0() {
                catalogService.deleteCatalog(catalogId, operator);
            }
        };
        task.setTaskId("DeleteCatalog_" + catalogId);
        this.asyncTaskManager.execute(task);
        return R.ok(task.getTaskId());
    }

    /**
     * 显示/隐藏栏目
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:ShowHide:${#dto.catalogId}")
    @Log(title = "显隐栏目", businessType = BusinessType.UPDATE)
    @PutMapping("/visible")
    public R<String> changeVisible(@RequestBody @Validated ChangeCatalogVisibleDTO dto) {
        catalogService.changeVisible(dto.getCatalogId(), dto.getVisible());
        return R.ok();
    }
    /**
     * 栏目树结构数据
     *
     * @return
     */
    @GetMapping("/treeData")
    public R<?> treeData() {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<CmsCatalog> catalogs = this.catalogService.lambdaQuery().eq(CmsCatalog::getSiteId, site.getSiteId())
                .orderByAsc(CmsCatalog::getSortFlag).list().stream().filter(c -> loginUser
                        .hasPermission(CatalogPrivItem.View.getPermissionKey(c.getCatalogId())))
                .toList();
        List<TreeNode<String>> treeData = catalogService.buildCatalogTreeData(catalogs);
        return R.ok(Map.of("rows", treeData, "siteName", site.getName()));
    }

    /**
     * 转移栏目树结构数据
     *
     * @return
     */
    @GetMapping("/transferTreeData")
    public R<?> transferTreeData(@RequestParam(value = "catalogId") Long catalogId) {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<CmsCatalog> catalogs = this.catalogService.lambdaQuery().eq(CmsCatalog::getSiteId, site.getSiteId())
                .orderByAsc(CmsCatalog::getSortFlag).list().stream().filter(c -> loginUser
                        .hasPermission(CatalogPrivItem.View.getPermissionKey(c.getCatalogId())))
                .toList();
        List<TreeNode<String>> treeData = catalogService.transferTreeData(catalogs, catalogId);
        return R.ok(Map.of("rows", treeData, "siteName", site.getName()));
    }

    /**
     * 同步属性的时候构建栏目树数据
     *
     * @return
     * @siteId 想要查询站点id
     * @shareAndAcceptType 查询类型（共享，接收）
     */

    @GetMapping("/getTreeDataBySiteId")
    public R<?> getTreeDataBySiteId(@RequestParam(value = "siteId", required = false) Long siteId,
                                    @RequestParam(value = "catalogId", required = false) Long catalogId
            , @RequestParam(value = "shareAndAcceptType", required = false) String shareAndAcceptType) {
        //获取当前选择站点
        CmsSite site = this.siteService.getSite(siteId);
        String sourceSiteId = ServletUtils.getHeader(ServletUtils.getRequest(), ContentCoreConsts.Header_CurrentSite);
        LoginUser loginUser = StpAdminUtil.getLoginUser();
        List<CmsCatalog> catalogs = this.catalogService.lambdaQuery().eq(CmsCatalog::getSiteId, site.getSiteId())
                .orderByAsc(CmsCatalog::getSortFlag).list().stream().filter(c -> loginUser
                        .hasPermission(CatalogPrivItem.View.getPermissionKey(c.getCatalogId())))
                .toList();
        List<TreeNode<String>> treeData = catalogService.SynPermissionsCatalogTreeData(catalogs, Long.valueOf(sourceSiteId), shareAndAcceptType,catalogId);
        return R.ok(Map.of("rows", treeData, "siteName", site.getName()));
    }

    /**
     * 内容类型数据
     *
     * @return
     */
    @GetMapping("/getContentTypes")
    public R<?> getContentTypes() {
        List<Map<String, String>> list = this.contentTypes.stream().sorted((c1, c2) -> c1.getOrder() - c2.getOrder())
                .map(ct -> Map.of("id", ct.getId(), "name", I18nUtils.get(ct.getName()))).toList();
        return R.ok(list);
    }

    /**
     * 栏目类型数据
     *
     * @return
     */
    @GetMapping("/getCatalogTypes")
    public R<?> getCatalogTypes() {
        List<Map<String, String>> list = this.catalogTypes.stream()
                .map(ct -> Map.of("id", ct.getId(), "name", I18nUtils.get(ct.getName()))).toList();
        return R.ok(list);
    }

    /**
     * 发布栏目
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Publish:${#dto.catalogId}")
    @Log(title = "发布栏目", businessType = BusinessType.OTHER)
    @PostMapping("/publish")
    public R<String> publish(@RequestBody @Validated PublishCatalogDTO dto) {
        CmsCatalog catalog = this.catalogService.getCatalog(dto.getCatalogId());
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", dto.getCatalogId()));

        if (!dto.getPublishChild() && !dto.getPublishDetail() && (!catalog.isStaticize() || !catalog.isVisible()
                || catalog.getCatalogType().equals(CatalogType_Link.ID))) {
            throw ContentCoreErrorCode.CATALOG_CANNOT_PUBLISH.exception();
        }
        AsyncTask task = this.publishService.publishCatalog(catalog, dto.getPublishChild(), dto.getPublishDetail(),
                dto.getPublishStatus(), StpAdminUtil.getLoginUser());
        return R.ok(task.getTaskId());
    }

    /**
     * 获取栏目扩展配置
     *
     * @param catalogId 栏目ID
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:View:${#catalogId}")
    @GetMapping("/extends")
    public R<?> getCatalogExtends(@RequestParam("catalogId") @LongId Long catalogId) {
        CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", catalogId));

        Map<String, Object> configProps = ConfigPropertyUtils.parseConfigProps(catalog.getConfigProps(),
                UseType.Catalog);
        configProps.put("siteId", catalog.getSiteId());
        configProps.put("PreviewPrefix", SiteUtils.getResourcePrefix(this.siteService.getSite(catalog.getSiteId()), true));
        return R.ok(configProps);
    }

    /**
     * 保存栏目扩展配置
     *
     * @param catalogId 栏目ID
     * @param configs   扩展配置数据
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Edit:${#catalogId}")
    @Log(title = "栏目扩展", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @PutMapping("/extends/{catalogId}")
    public R<?> saveCatalogExtends(@PathVariable("catalogId") @LongId Long catalogId,
                                   @RequestBody @NotNull Map<String, String> configs) {
        CmsCatalog catalog = this.catalogService.getCatalog(catalogId);
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", catalogId));

        this.catalogService.saveCatalogExtends(catalogId, configs, StpAdminUtil.getLoginUser().getUsername());
        return R.ok();
    }

    /**
     * 扩展配置应用到子栏目
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Edit:${#dto.catalogId}")
    @Log(title = "扩展配置2子栏目", businessType = BusinessType.UPDATE)
    @PutMapping("/apply_children/config_props")
    public R<?> applyConfigPropsToChildren(@RequestBody @Validated CatalogApplyConfigPropsDTO dto) {
        CmsCatalog catalog = this.catalogService.getCatalog(dto.getCatalogId());
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", dto.getCatalogId()));

        dto.setOperator(StpAdminUtil.getLoginUser());
        this.catalogService.applyConfigPropsToChildren(dto);
        return R.ok();
    }

    /**
     * 发布通道配置应用到子栏目
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = "Catalog:Edit:${#dto.catalogId}")
    @Log(title = "发布通道配置2子栏目", businessType = BusinessType.UPDATE)
    @PutMapping("/apply_children/publish_pipe")
    public R<?> applyPublishPipePropsToChildren(@RequestBody @Validated CatalogApplyPublishPipeDTO dto) {
        CmsCatalog catalog = this.catalogService.getCatalog(dto.getCatalogId());
        Assert.notNull(catalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("catalogId", dto.getCatalogId()));

        dto.setOperator(StpAdminUtil.getLoginUser());
        this.catalogService.applyPublishPipePropsToChildren(dto);
        return R.ok();
    }

    /**
     * 移动栏目
     *
     * @param fromCatalogId 移动的栏目ID
     * @param toCatalogId   目标栏目ID
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = {"Catalog:Move:${#fromCatalogId}", "Catalog:Move:${#toCatalogId}"}, mode = SaMode.AND)
    @Log(title = "移动栏目", businessType = BusinessType.UPDATE)
    @PostMapping("/move/{from}/{to}")
    public R<?> moveCatalog(@PathVariable("from") @LongId Long fromCatalogId,
                            @PathVariable("to") @NotNull @Min(0) Long toCatalogId) {
        CmsCatalog fromCatalog = this.catalogService.getCatalog(fromCatalogId);
        Assert.notNull(fromCatalog,
                () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("fromCatalogId", fromCatalogId));

        CmsCatalog toCatalog = null;
        if (IdUtils.validate(toCatalogId)) {
            toCatalog = this.catalogService.getCatalog(toCatalogId);
            Assert.notNull(toCatalog, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("toCatalogId", toCatalogId));

            // 目标栏目不能是源栏目的子栏目或自身，且目标栏目不是当前栏目的父级栏目
            boolean isSelfOfChild = toCatalog.getAncestors().startsWith(fromCatalog.getAncestors())
                    || toCatalog.getCatalogId().equals(fromCatalog.getParentId());
            Assert.isFalse(isSelfOfChild, ContentCoreErrorCode.CATALOG_MOVE_TO_SELF_OR_CHILD::exception);
        } else {
            Assert.isFalse(fromCatalog.getParentId() == 0, ContentCoreErrorCode.CATALOG_MOVE_TO_SELF_OR_CHILD::exception);
        }
        AsyncTask task = this.catalogService.moveCatalog(fromCatalog, toCatalog);
        return R.ok(task.getTaskId());
    }

    @Priv(type = AdminUserType.TYPE, value = "Catalog:Sort:${#dto.catalogId}")
    @Log(title = "栏目排序", businessType = BusinessType.UPDATE)
    @PutMapping("/sort")
    public R<?> sortCatalog(@RequestBody @Validated SortCatalogDTO dto) {
        if (dto.getSort() == 0) {
            return R.fail("排序数值不能为0");
        }
        this.catalogService.sortCatalog(dto.getCatalogId(), dto.getSort());
        return R.ok();
    }
}
