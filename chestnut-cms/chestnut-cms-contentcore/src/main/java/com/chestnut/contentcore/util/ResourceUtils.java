package com.chestnut.contentcore.util;

import com.chestnut.common.storage.local.LocalFileStorageType;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.ResourceType_File;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.properties.FileStorageArgsProperty;
import org.springframework.util.unit.DataSize;

import java.util.List;

public class ResourceUtils {

    /**
     * 通过文件后缀名获取对应资源类型，由于文件资源包含所有文件类型，再获取到超过1个资源类型时将文件资源类型移除再获取。
     *
     * @param suffix
     * @return
     */
    public static IResourceType getResourceTypeBySuffix(String suffix) {
        List<IResourceType> list = ContentCoreUtils.getResourceTypes().stream().filter(rt -> rt.check(suffix)).toList();
        if (list.size() > 1) {
            return list.stream().filter(rt -> !rt.getId().equals(ResourceType_File.ID)).findFirst().get();
        }
        return list.get(0);
    }

    /**
     * 获取文件后缀名
     *
     * @param fileName
     * @return
     */
    public static String getFileExtension(String fileName) {
        if (fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf('.') + 1);
        }
        else {
            return "无后缀名";
        }
    }

    /**
     * 获取文件上传最大限制
     *
     * @param fileExtension
     * @return
     */
    public static Long getMaxSize(String fileExtension) {
        long maxSize = 0L;
        switch (fileExtension) {
            case "flv":
            case "mp4":
            case "mp3":
                maxSize = DataSize.ofMegabytes(200).toBytes();
                break;
            case "gif":
            case "jpg":
            case "png":
            case "jpeg":
                maxSize = DataSize.ofMegabytes(10).toBytes();
                break;
            case "docx":
            case "doc":
            case "xlsx":
            case "xls":
            case "pptx":
            case "ppt":
            case "pdf":
            case "txt":
            case "zip":
            case "rar":
            case "apk":
            case "htm":
            case "html":
            case "xml":
                maxSize = DataSize.ofMegabytes(100).toBytes();
        }
        return maxSize;
    }
    public static String getResourcePrefix(String storageType, CmsSite site, boolean isPreview) {
        if (LocalFileStorageType.TYPE.equals(storageType)) {
            return SiteUtils.getResourcePrefix(site, isPreview);
        }
        FileStorageArgsProperty.FileStorageArgs fileStorageArgs = FileStorageArgsProperty.getValue(site.getConfigProps());
        if (fileStorageArgs != null && StringUtils.isNotEmpty(fileStorageArgs.getDomain())) {
            String domain = fileStorageArgs.getDomain();
            if (!domain.endsWith("/")) {
                domain += "/";
            }
            return domain;
        }
        // 无法获取到对象存储访问地址时默认使用站点资源域名
        return site.getResourceUrl();
    }
}
