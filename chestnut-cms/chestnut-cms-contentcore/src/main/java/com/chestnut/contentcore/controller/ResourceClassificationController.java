package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.InternalDataType_Resource;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsResourceClassification;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassDTO;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;
import com.chestnut.contentcore.enums.ResourceClassType;
import com.chestnut.contentcore.perms.ResourceClassificationPriv;
import com.chestnut.contentcore.service.IResourceClassificationService;
import com.chestnut.contentcore.service.IResourceService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
@RequiredArgsConstructor
@RestController
@RequestMapping("/cms/resourceClass")
public class ResourceClassificationController extends BaseRestController {

    private final ISiteService siteService;

    private final IResourceClassificationService resourceClassificationService;

    private final IResourceService resourceService;

    /**
     * 富文本编辑器搜索子级分类
     *
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
    @GetMapping("/editorSearchRecords")
    public R<?> editorSearchRecords(@RequestParam("resourceType") String resourceType) {
        //查询当前站点信息
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        List<CmsResourceClassification> list = this.resourceClassificationService.lambdaQuery()
                .eq(CmsResourceClassification::getResourceRegularType, ResourceClassType.FIRST_LEVEL_COLUMN)
                .eq(CmsResourceClassification::getResourceType, resourceType)
                .eq(CmsResourceClassification::getSiteId, site.getSiteId())
                .list();
        if (list.isEmpty()) {
            return R.fail("没有当前分类");
        }

        List<CmsResourceClassification> resourceList = resourceClassificationService.lambdaQuery()
                .eq(CmsResourceClassification::getParentId, list.get(0).getId())
                .eq(CmsResourceClassification::getSiteId, site.getSiteId())
                .orderByAsc(CmsResourceClassification::getCreateTime).list();
        return R.ok(resourceList);
    }

    /**
     * 查询当前分类信息
     *
     * @param resourceType
     * @return
     */
    @GetMapping("/getRecords")
    public R<?> getRecords(@RequestParam("resourceType") String resourceType) {
        //查询当前站点信息
        CmsSite currentSite = this.siteService.getCurrentSite(ServletUtils.getRequest());
        List<CmsResourceClassification> list = this.resourceClassificationService.lambdaQuery()
                .eq(CmsResourceClassification::getResourceRegularType, ResourceClassType.PERSONAL_CATEGORY)
                .eq(CmsResourceClassification::getResourceType, resourceType)
                .eq(CmsResourceClassification::getSiteId, currentSite.getSiteId()).list();
        if (!list.isEmpty()) {
            return R.ok(list.get(0));
        }
        return R.fail("没有当前分类");

    }

    /**
     * 资源分类树结构数据
     *
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
    @GetMapping("/getTreeData")
    public R<?> getTreeData() {
        //获取当前选择站点
        CmsSite currentSite = this.siteService.getCurrentSite(ServletUtils.getRequest());
        //查询站点下所有资源分类信息
        List<CmsResourceClassification> resourceClassifications = this.resourceClassificationService.lambdaQuery()
                .eq(CmsResourceClassification::getSiteId, currentSite.getSiteId())
                .orderByAsc(CmsResourceClassification::getCreateTime)
                .list();
        List<TreeNode<String>> treeData = resourceClassificationService.buildResourceClassTreeData(resourceClassifications);
        return R.ok(Map.of("rows", treeData, "siteName", currentSite.getName()));
    }

    @Priv(type = AdminUserType.TYPE)
    @GetMapping("/getResource")
    public R<?> getResources(@RequestParam(value = "classPath", required = false) String classPath,
                             @RequestParam(value = "name", required = false) String name,
                             @RequestParam(value = "resourceType", required = false) String resourceType,
                             @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                             @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pr = this.getPageRequest();
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        LambdaQueryWrapper<CmsResource> rq = new LambdaQueryWrapper<>();
        rq.like(StringUtils.isNotEmpty(classPath), CmsResource::getClassPath, classPath)
                .like(StringUtils.isNotEmpty(name), CmsResource::getName, name)
                .eq(StringUtils.isNotEmpty(resourceType), CmsResource::getResourceType, resourceType)
                .eq(CmsResource::getSiteId, site.getSiteId());
        Page<CmsResource> page = resourceService.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true), rq);
        if (page.getRecords().size() > 0) {
            page.getRecords().forEach(r -> {
                IResourceType rt = ContentCoreUtils.getResourceType(r.getResourceType());
                r.setResourceTypeName(I18nUtils.get(rt.getName()));
                if (r.getPath().startsWith("http://") || r.getPath().startsWith("https://")) {
                    r.setSrc(r.getPath());
                }
                else {
                    String resourceLink = this.resourceService.getResourceLink(r, true);
                    r.setSrc(resourceLink);
                }
                r.setInternalUrl(InternalDataType_Resource.getInternalUrl(r));
                r.setFileSizeName(FileUtils.byteCountToDisplaySize(r.getFileSize()));
            });
        }

        return bindDataTable(page);
    }

    /**
     * 获取子级分类
     *
     * @param classId
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
    @GetMapping("/getResourceID")
    public R<?> getResourceID(@RequestParam("classId") Long classId) {
        //查询当前站点信息
        CmsSite currentSite = this.siteService.getCurrentSite(ServletUtils.getRequest());
        ResourceClassDTO resourceClassInfo = resourceClassificationService.getResourceClassInfo(classId, currentSite.getSiteId());
        return R.ok(resourceClassInfo);

    }

    /**
     * 通过classPath获取子级分类和文件列表
     *
     * @param classPath
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
    @GetMapping("/getRecordsByClassPath")
    public R<?> getRecordsByClassPath(@RequestParam("classPath") String classPath) {

        //查询当前站点信息
        CmsSite currentSite = this.siteService.getCurrentSite(ServletUtils.getRequest());
        ResourceClassDTO resourceClassInfo = resourceClassificationService.getResourceClassInfoByClassPath(classPath, currentSite.getSiteId());

        return R.ok(resourceClassInfo);

    }

    /**
     * 搜索子级分类
     *
     * @param parentId
     * @param
     * @param sourceName
     * @param beginTime
     * @param endTime
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationView)
    @GetMapping("/searchRecords")
    public R<?> searchRecords(@RequestParam("parentId") Long parentId,
                              @RequestParam(value = "sourceName", required = false) String sourceName,
                              @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                              @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {

        PageRequest pr = this.getPageRequest();
        //查询当前站点信息
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        LambdaQueryWrapper<CmsResourceClassification> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsResourceClassification::getParentId, parentId)
                .eq(CmsResourceClassification::getSiteId, site.getSiteId())
                .eq(CmsResourceClassification::getResourceRegularType, ResourceClassType.DEFAULT_CATEGORY)
                .like(StringUtils.isNotEmpty(sourceName), CmsResourceClassification::getClassName, sourceName)
                .orderByDesc(CmsResourceClassification::getCreateTime);
        Page<CmsResourceClassification> page = resourceClassificationService.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true), cq);
        return bindDataTable(page);
    }


    /**
     * 新增资源或分类
     *
     * @param dto
     * @return
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationAdd)
    @Log(title = "新增分类", businessType = BusinessType.INSERT)
    @PostMapping("/addResourceOrClass")
    public R<?> addResourceOrClass(ResourceClassHandleDTO dto) {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        dto.setOperator(StpAdminUtil.getLoginUser());
        dto.setSite(site);
        Boolean b = resourceClassificationService.addResourceOrResourceClass(dto);
        if (!b) {
            return R.fail("新增失败");
        }
        return R.ok();
    }

    /**
     * 修改资源或分类
     *
     * @param dto
     * @return
     * @throws IOException
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationEdit)
    @Log(title = "修改资源或分类", businessType = BusinessType.UPDATE)
    @PutMapping("/editResourceOrClass")
    public R<?> editResourceOrClass(@RequestBody ResourceClassHandleDTO dto) throws IOException {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        dto.setOperator(StpAdminUtil.getLoginUser());
        dto.setSite(site);
        Boolean b = resourceClassificationService.editResourceOrResourceClass(dto);
        if (!b) {
            return R.fail("修改失败");
        }
        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationMove)
    @Log(title = "移动分类或资源", businessType = BusinessType.UPDATE)
    @PutMapping("/move")
    public R<?> move(@RequestBody ResourceClassHandleDTO dto) {
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        dto.setOperator(StpAdminUtil.getLoginUser());
        dto.setSite(site);
        Boolean b = resourceClassificationService.moveResourceOrClass(dto);
        if (!b) {
            return R.fail("移动失败");
        }
        return R.ok();
    }

    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationDelete)
    @Log(title = "删除分类或资源", businessType = BusinessType.DELETE)
    @PostMapping("/delete")
    public R<?> deleteResourceOrclass(@RequestBody @NotEmpty List<ResourceClassHandleDTO> dtoList) {

        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        resourceClassificationService.deleteResourceOrClass(site, dtoList);
        return R.ok();
    }


}
