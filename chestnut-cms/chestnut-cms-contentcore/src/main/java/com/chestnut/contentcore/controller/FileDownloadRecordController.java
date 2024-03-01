package com.chestnut.contentcore.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chestnut.common.domain.R;
import com.chestnut.common.security.web.BaseRestController;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.FileDownloadRecord;
import com.chestnut.contentcore.service.IResourceService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.service.impl.FileDownloadRecordServiceImpl;
import com.chestnut.contentcore.util.SiteUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;

/**
 * 文件下载记录
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/fileDownload/record")
public class FileDownloadRecordController extends BaseRestController {
    private final FileDownloadRecordServiceImpl fileDownloadRecordService;
    private final IResourceService resourceService;
    private final ISiteService siteService;

    /**
     * 获取当前文件的下载记录
     */
    @GetMapping("/getResource")
    public R<?> getResources(@RequestParam(value = "ip", required = false) String ip,
                             @RequestParam("resourceId") Long resourceId,
                             @RequestParam(value = "beginTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date beginTime,
                             @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime) {
        PageRequest pr = this.getPageRequest();
        LambdaQueryWrapper<FileDownloadRecord> rq = new LambdaQueryWrapper<>();
        rq.like(StringUtils.isNotEmpty(ip), FileDownloadRecord::getIp, ip)
                .eq(FileDownloadRecord::getResourceId, resourceId)
                .ge(beginTime != null, FileDownloadRecord::getCreateTime, beginTime)
                .le(endTime != null, FileDownloadRecord::getCreateTime, endTime);
        Page<FileDownloadRecord> page = fileDownloadRecordService.page(new Page<>(pr.getPageNumber(), pr.getPageSize(), true), rq);
        return bindDataTable(page);
    }

    /**
     * 添加文件下载记录
     */
    @GetMapping("/add")
    public void add(@RequestParam("resourceId") Long resourceId, HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        CmsResource resourceById = this.resourceService.getById(resourceId);

        if (resourceById != null) {
            FileDownloadRecord fileDownloadRecord = new FileDownloadRecord();
            fileDownloadRecord.setResourceId(resourceId);
            // 插入ip
            fileDownloadRecord.setIp(ServletUtils.getIpAddr(ServletUtils.getRequest()));
            //插入文件名
            fileDownloadRecord.setFileName(resourceById.getName());
            fileDownloadRecordService.addFileDownloadRecord(fileDownloadRecord);
            //修改文件下载量
            resourceById.setDownload(resourceById.getDownload() + 1L);
            resourceService.updateById(resourceById);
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

}
