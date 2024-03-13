package com.chestnut.contentcore.controller;

import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.log.annotation.Log;
import com.chestnut.common.log.enums.BusinessType;
import com.chestnut.common.security.anno.Priv;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.InternalDataType_Resource;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;
import com.chestnut.contentcore.domain.dto.ResourceRecycleBinDTO;
import com.chestnut.contentcore.domain.dto.ResourceUploadDTO;
import com.chestnut.contentcore.mapper.CmsResourceMapper;
import com.chestnut.contentcore.perms.ContentCorePriv;
import com.chestnut.contentcore.perms.ResourceClassificationPriv;
import com.chestnut.contentcore.service.IResourceService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.CmsPrivUtils;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.InternalUrlUtils;
import com.chestnut.contentcore.util.ResourceUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.security.AdminUserType;
import com.chestnut.system.security.StpAdminUtil;
import com.chestnut.system.service.ISysConfigService;
import com.chestnut.system.validator.LongId;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 素材库管理控制器
 *
 * @author 兮玥
 * @email 190785909@qq.com
 */
@Priv(
        type = AdminUserType.TYPE,
        value = {ContentCorePriv.ResourceView, CmsPrivUtils.PRIV_SITE_VIEW_PLACEHOLDER},
        mode = SaMode.AND
)
@RestController
@RequestMapping("/cms/resource")
@RequiredArgsConstructor
public class ResourceController extends BaseRestController {
    private final ISysConfigService configService;
    private final ISiteService siteService;
    private final IResourceService resourceService;
    private final CmsResourceMapper resourceMapper;

    /**
     * 文件下载
     */
    @GetMapping("/downloadFile")
    public void downloadFile(@RequestParam("path") String path, HttpServletResponse response) throws IOException {
        File file = new File(path);
        if (file.exists()) {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
            try (FileInputStream fileInputStream = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int length;
                while ((length = fileInputStream.read(buffer)) > 0) {
                    out.write(buffer, 0, length);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else {
            response.getWriter().println("File not found");
        }

    }
    /**
     * 文件下载
     */
    @GetMapping("/downloadResource")
    public void downloadResource(@RequestParam("resourceId") Long resourceId, HttpServletResponse response) throws IOException {
        CmsResource resourceById = this.resourceService.getById(resourceId);
        if (resourceById != null) {
            //返回需要下载的文件
            CmsSite site = siteService.getSite(resourceById.getSiteId());
            String path = SiteUtils.getSiteResourceRoot(site) + "/" + resourceById.getPath();
            File file = new File(path);
            if (file.exists()) {
                response.setContentType("application/octet-stream");
                response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
                try (FileInputStream fileInputStream = new FileInputStream(file); OutputStream out = response.getOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int length;
                    while ((length = fileInputStream.read(buffer)) > 0) {
                        out.write(buffer, 0, length);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            else {
                response.getWriter().println("File not found");
            }
        }
    }
    @GetMapping("/deletedList")
    public R<?> getRecycleContentList(@RequestParam(value = "name", required = false) String name,
                                      @RequestParam(value = "fileName", required = false) String fileName,
                                      @RequestParam(value = "deleted", required = false, defaultValue = "0") Integer deleted,
                                      @RequestParam(value = "resourceType", required = false) String resourceType,
                                      @RequestParam(value = "resourceClassificationId") Long resourceClassificationId) {
        PageRequest pr = getPageRequest();
        Page<CmsResource> page = this.resourceMapper.selectPageWithLogicDel(new Page<>(pr.getPageNumber(), pr.getPageSize(), true), resourceClassificationId);
        if (page.getRecords().size() > 0) {
            page.getRecords().forEach(r -> {
                r.setFileSizeName(FileUtils.byteCountToDisplaySize(r.getFileSize()));
            });
        }
        return this.bindDataTable(page);
    }

    @GetMapping("/types")
    public R<?> getResourceTypes() {
        List<Map<String, String>> list = ContentCoreUtils.getResourceTypes().stream()
                .map(rt -> Map.of(
                        "id", rt.getId(),
                        "name", I18nUtils.get(rt.getName()),
                        "accepts", StringUtils.join(rt.getUsableSuffix(), ","))
                ).toList();
        return R.ok(list);
    }

    @GetMapping
    public R<?> listData(@RequestParam(value = "name", required = false) String name,
                         @RequestParam(value = "fileName", required = false) String fileName,
                         @RequestParam(value = "deleted", required = false, defaultValue = "0") Integer deleted,
                         @RequestParam(value = "resourceType", required = false) String resourceType,
                         @RequestParam(value = "resourceClassificationId") Long resourceClassificationId,
                         @RequestParam(value = "owner", required = false, defaultValue = "false") boolean owner,
                         @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                         @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pr = this.getPageRequest();
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        String CMSBackendContext = configService.selectConfigByKey("CMSBackendContext") + "/fileDownload/record/add?resourceId=";
        //获取后端下载文件地址

        LambdaQueryWrapper<CmsResource> q = new LambdaQueryWrapper<CmsResource>()
                .eq(CmsResource::getSiteId, site.getSiteId())
                .like(StringUtils.isNotEmpty(name), CmsResource::getName, name)
                .like(StringUtils.isNotEmpty(fileName), CmsResource::getFileName, fileName)
                .eq(StringUtils.isNotEmpty(resourceType), CmsResource::getResourceType, resourceType)
                .eq(CmsResource::getDeleted, deleted)
                .eq(resourceClassificationId != null, CmsResource::getResourceClassificationId, resourceClassificationId)
                .eq(owner, CmsResource::getCreateBy, StpAdminUtil.getLoginUser().getUsername())
                .ge(beginTime != null, CmsResource::getCreateTime, beginTime)
                .le(endTime != null, CmsResource::getCreateTime, endTime).orderByDesc(CmsResource::getResourceId);
        Page<CmsResource> page = resourceService.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true), q);
        if (page.getRecords().size() > 0) {
            page.getRecords().forEach(r -> {
                IResourceType rt = ContentCoreUtils.getResourceType(r.getResourceType());
                r.setResourceTypeName(I18nUtils.get(rt.getName()));
                r.setDownloadSrc(CMSBackendContext + r.getResourceId());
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

    @GetMapping("/{resourceId}")
    public R<CmsResource> getInfo(@PathVariable("resourceId") @LongId Long resourceId) {
        CmsResource resource = this.resourceService.getById(resourceId);
        if (resource == null) {
            return R.fail("资源ID错误：" + resourceId);
        }
        return R.ok(resource);
    }

    /**
     * 修改资源或分类
     *
     * @param
     * @return
     * @throws IOException
     */
    @Priv(type = AdminUserType.TYPE, value = ResourceClassificationPriv.ResourceClassificationEdit)
    @Log(title = "修改资源", businessType = BusinessType.UPDATE)
    @PutMapping("/editResourceOrClass")
    public R<?> editResourceOrClass(@RequestParam(value = "file", required = false) MultipartFile resourceFile,
                                    @RequestParam(value = "remark", required = false) String remark,
                                    @RequestParam("resourceClassificationId") Long resourceId) throws IOException {
        ResourceClassHandleDTO dto = new ResourceClassHandleDTO();
        if (StringUtils.isNotEmpty(remark)) {
            dto.setRemark(remark);
        }
        dto.setFile(resourceFile);
        dto.setResourceId(resourceId);
        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        dto.setOperator(StpAdminUtil.getLoginUser());
        dto.setSite(site);

        Boolean b = this.resourceService.editResource(dto);
        if (!b) {
            return R.fail("上传文件类型不一致,请检查");
        }
        return R.ok();
    }

    @GetMapping("/download")
    public R<?> download(@RequestParam("resourceId") Long resourceId) {
        CmsResource resource = this.resourceService.getById(resourceId);
        UpdateWrapper<CmsResource> cmsResourceUpdateWrapper = new UpdateWrapper<>();
        cmsResourceUpdateWrapper.eq("id", resource.getResourceId()).setSql("'download' = 'download' + 1");
        if (this.resourceService.update(cmsResourceUpdateWrapper)) {
            return R.ok();
        }
        return R.fail();
    }

    @Log(title = "新增素材", businessType = BusinessType.INSERT)
    @PostMapping
    public R<List<CmsResource>> addResource(@RequestParam("file") MultipartFile[] resourceFiles,
                                            @RequestParam(value = "resourceClassificationId") Long resourceClassificationId,
                                            @RequestParam(value = "name", required = false) String name) {
        if (resourceFiles.length == 0) {
            return R.fail();
        }
        for (MultipartFile resourceFile : resourceFiles) {
            long maxSize = 0L;
            String fileName = resourceFile.getOriginalFilename();
            String fileExtension = ResourceUtils.getFileExtension(fileName);
            maxSize = ResourceUtils.getMaxSize(fileExtension);
            if (resourceFile.getSize() > maxSize) {
                // 文件大小超出限制，进行相应处理
                return R.fail("文件大小超出限制");
            }

        }
        ArrayList<CmsResource> cmsResources = new ArrayList<>();
        String CMSBackendContext = configService.selectConfigByKey("CMSBackendContext") + "/fileDownload/record/add?resourceId=";
        //获取后端下载文件地址
        for (MultipartFile resourceFile : resourceFiles) {

            Assert.isFalse(resourceFile.isEmpty(), () -> CommonErrorCode.NOT_EMPTY.exception("file"));
            try {
                CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
                ResourceUploadDTO dto = ResourceUploadDTO.builder().site(site).file(resourceFile).resourceClassificationId(resourceClassificationId)
                        .build();
                dto.setOperator(StpAdminUtil.getLoginUser());
                if (StringUtils.isNotEmpty(name)) {
                    dto.setName(name);
                }
                //TODO 避免多文件过大记得多线程处理或者异步进行
                CmsResource r = this.resourceService.addResource(dto);
                r.setDownloadSrc(CMSBackendContext + r.getResourceId());
                if (r.getPath().startsWith("http://") || r.getPath().startsWith("https://")) {
                    r.setSrc(r.getPath());
                }
                else {
                    String resourceLink = this.resourceService.getResourceLink(r, true);
                    r.setSrc(resourceLink);
                }
                cmsResources.add(r);
            } catch (IOException e1) {
                throw CommonErrorCode.SYSTEM_ERROR.exception(e1.getMessage());
            }
        }

        return R.ok(cmsResources);
    }

    @Log(title = "还原清空回收站", businessType = BusinessType.UPDATE)
    @PostMapping("/restoreEmptyRecycleBin")
    public R<String> restoreEmptyRecycleBin(@RequestBody ResourceRecycleBinDTO dto) {
        //获取资源类型
        Long resourceClassificationId = dto.getResourceClassificationId();
        List<CmsResource> list = this.resourceMapper.selectDeletedList(resourceClassificationId);
        if (dto.getType() == 1) {
            //还原操作
            List<Long> resourceIds = list.stream().map(m -> m.getResourceId()).toList();
            this.resourceMapper.updateByIdsWithLogicDel(resourceIds);
        }
        else {
            //清空操作
            List<Long> resourceIds = list.stream().map(m -> m.getResourceId()).toList();
            this.resourceService.deleteResource(resourceIds);
        }
        return R.ok();
    }

    @Log(title = "批量还原回收站", businessType = BusinessType.UPDATE)
    @PostMapping("/restoreRecycleBin")
    public R<String> restoreRecycleBin(@RequestBody List<Long> resourceIds) {
        this.resourceMapper.updateByIdsWithLogicDel(resourceIds);
        return R.ok();
    }

    @Log(title = "删除素材", businessType = BusinessType.DELETE)
    @DeleteMapping
    public R<String> delResources(@RequestParam("resourceIds") @NotEmpty List<Long> resourceIds, @RequestParam(value = "deleted", required = false, defaultValue = "0") Integer deleted) {
        Assert.notEmpty(resourceIds, () -> CommonErrorCode.INVALID_REQUEST_ARG.exception("resourceIds"));
        if (deleted == 0) {
            this.resourceService.getBaseMapper().deleteBatchIds(resourceIds);
        }
        else {
            this.resourceService.deleteResource(resourceIds);

        }
        return R.ok();
    }

    @Log(title = "上传素材", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public R<CmsResource> uploadFile(@RequestParam("file") MultipartFile multipartFile,
                                     @RequestParam("classPath") String classPath) throws Exception {
        Assert.notNull(multipartFile, () -> CommonErrorCode.NOT_EMPTY.exception("file"));

        CmsSite site = this.siteService.getCurrentSite(ServletUtils.getRequest());
        ResourceUploadDTO dto = ResourceUploadDTO.builder().site(site).file(multipartFile).classPath(classPath).build();
        dto.setOperator(StpAdminUtil.getLoginUser());
        CmsResource resource = this.resourceService.addResource(dto);
        resource.setSrc(InternalUrlUtils.getActualPreviewUrl(resource.getInternalUrl()));
        return R.ok(resource);
    }

    @GetMapping("/downlad/{resourceId}")
    public void downloadResourceFile(@PathVariable @LongId Long resourceId, HttpServletResponse response) {
        CmsResource resource = this.resourceService.getById(resourceId);
        Assert.notNull(resource, () -> CommonErrorCode.DATA_NOT_FOUND_BY_ID.exception("resourceId", resourceId));
        this.resourceService.downloadResource(resource, response);
    }


}
