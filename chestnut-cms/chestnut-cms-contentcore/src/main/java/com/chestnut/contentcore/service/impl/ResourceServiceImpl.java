package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.storage.IFileStorageType;
import com.chestnut.common.storage.StorageExistArgs;
import com.chestnut.common.storage.StorageReadArgs;
import com.chestnut.common.storage.StorageReadArgs.StorageReadArgsBuilder;
import com.chestnut.common.storage.StorageWriteArgs;
import com.chestnut.common.storage.StorageWriteArgs.StorageWriteArgsBuilder;
import com.chestnut.common.storage.exception.StorageErrorCode;
import com.chestnut.common.storage.local.LocalFileStorageType;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.HttpUtils;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.ServletUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.common.utils.file.FileExUtils;
import com.chestnut.contentcore.core.IResourceStat;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.InternalDataType_Resource;
import com.chestnut.contentcore.core.impl.ResourceType_Image;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;
import com.chestnut.contentcore.domain.dto.ResourceUploadDTO;
import com.chestnut.contentcore.exception.ContentCoreErrorCode;
import com.chestnut.contentcore.mapper.CmsResourceMapper;
import com.chestnut.contentcore.properties.FileStorageArgsProperty;
import com.chestnut.contentcore.properties.FileStorageArgsProperty.FileStorageArgs;
import com.chestnut.contentcore.properties.FileStorageTypeProperty;
import com.chestnut.contentcore.service.IResourceService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.ContentCoreUtils;
import com.chestnut.contentcore.util.ResourceUtils;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.fixed.dict.EnableOrDisable;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ResourceServiceImpl extends ServiceImpl<CmsResourceMapper, CmsResource> implements IResourceService {

	private final Map<String, IFileStorageType> fileStorageTypes;
    private final CmsResourceMapper resourceMapper;

	private final ISiteService siteService;

	@Override
	public CmsResource downloadImageFromUrl(String url, long siteId, String operator) throws Exception {
		if (!ServletUtils.isHttpUrl(url)) {
			throw CommonErrorCode.INVALID_REQUEST_ARG.exception("url");
		}

		String suffix = FileExUtils.getImageSuffix(url);
		IResourceType resourceType = ContentCoreUtils.getResourceType(ResourceType_Image.ID);
		if (!resourceType.check(suffix)) {
			throw ContentCoreErrorCode.UNSUPPORTED_RESOURCE_TYPE.exception(suffix);  // 不支持的图片格式
		}
		CmsSite site = siteService.getSite(siteId);

		long resourceId = IdUtils.getSnowflakeId();
		String fileName = resourceId + StringUtils.DOT + suffix;
		String dir = resourceType.getUploadPath()
				+ LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StringUtils.SLASH;
		// 下载图片
		byte[] imageBytes = HttpUtils.syncDownload(url);
		Assert.notNull(imageBytes, () -> CommonErrorCode.REQUEST_FAILED.exception(url));

		CmsResource resource = new CmsResource();
		resource.setResourceId(resourceId);
		resource.setSiteId(site.getSiteId());
		resource.setResourceType(resourceType.getId());
		resource.setFileName(fileName);
		resource.setName(fileName);
		resource.setSourceUrl(url);
		resource.setPath(dir + fileName);
		resource.setStatus(EnableOrDisable.ENABLE);
		resource.setSuffix(suffix);
		resource.createBy(operator);
		// 处理资源
		this.processResource(resource, resourceType, site, imageBytes);
		return resource;
	}

    public static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex != -1 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1);
        }
        else {
            return "";
        }
    }

    @Override
    public Boolean editResource(ResourceClassHandleDTO dto) throws IOException {
        //查询当前资源信息
        CmsResource resource = this.getById(dto.getResourceId());
        String fileName = resource.getFileName();
		String name = "";
		if (dto.getFile() != null) {
			name = dto.getFile().getOriginalFilename();
		}
		if (StringUtils.isNotEmpty(name) && !getFileExtension(fileName).equals(getFileExtension(name))) {
            //如果当前文件名（类型）和之前的不一样就退出本次修改
            return false;
        }
        if (StringUtils.isNotEmpty(dto.getRemark())) {
            //如果有备注不为空就只修改备注
            resource.setRemark(dto.getRemark());

        }
        else {
            //否者就把当前文件替换掉之前的文件（文件名不变）
            String suffix = FileExUtils.getExtension(Objects.requireNonNull(dto.getFile().getOriginalFilename()));
            IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
            Assert.notNull(resourceType, () -> ContentCoreErrorCode.UNSUPPORTED_RESOURCE_TYPE.exception(suffix));
            resource.setUpdateBy(dto.getOperator().getUsername());
            resource.setUpdateTime(LocalDateTime.now());
            CmsResource cmsResource = editResource(resource, resourceType, dto.getSite(), dto.getFile().getBytes());
            return this.updateById(cmsResource);
        }


        return this.updateById(resource);
    }

	@Override
	public CmsResource addResource(ResourceUploadDTO dto)
			throws IOException {
		String suffix = FileExUtils.getExtension(Objects.requireNonNull(dto.getFile().getOriginalFilename()));
		IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
		Assert.notNull(resourceType, () -> ContentCoreErrorCode.UNSUPPORTED_RESOURCE_TYPE.exception(suffix));
		CmsResource resource = new CmsResource();
		resource.setResourceId(IdUtils.getSnowflakeId());
		resource.setSiteId(dto.getSite().getSiteId());
		resource.setResourceType(resourceType.getId());
        if (StringUtils.isNotEmpty(dto.getName())) {
            resource.setName(dto.getName());
        }
        else {
            resource.setName(dto.getFile().getOriginalFilename());
        }

		resource.setSuffix(suffix);

		String siteResourceRoot = SiteUtils.getSiteResourceRoot(dto.getSite());
		String fileName = resource.getResourceId() + StringUtils.DOT + suffix;
		String dir = resourceType.getUploadPath()
				+ LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StringUtils.SLASH;
		FileExUtils.mkdirs(siteResourceRoot + dir);
        resource.setFileName(fileName);
		resource.setPath(dir + fileName);
		resource.setStatus(EnableOrDisable.ENABLE);
		resource.createBy(dto.getOperator().getUsername());
        resource.setResourceClassificationId(dto.getResourceClassificationId());
		resource.setClassPath(dto.getClassPath());
		// 处理资源
		this.processResource(resource, resourceType, dto.getSite(), dto.getFile().getBytes());
		return resource;
	}

	@Override
	public CmsResource addBase64Image(CmsSite site, String operator, String base64Data) throws IOException {
		if (!base64Data.startsWith("data:image/")) {
			return null;
		}
		String suffix = base64Data.substring(11, base64Data.indexOf(";"));

		IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
		Assert.notNull(resourceType, () -> ContentCoreErrorCode.UNSUPPORTED_RESOURCE_TYPE.exception(suffix));

		CmsResource resource = new CmsResource();
		resource.setResourceId(IdUtils.getSnowflakeId());
		resource.setSiteId(site.getSiteId());
		resource.setResourceType(resourceType.getId());
		resource.setFileName("base64_" + resource.getResourceId());
		resource.setName(resource.getFileName());
		resource.setSuffix(suffix);

		String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
		String fileName = resource.getResourceId() + StringUtils.DOT + suffix;
		String dir = resourceType.getUploadPath()
				+ LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StringUtils.SLASH;
		FileExUtils.mkdirs(siteResourceRoot + dir);

		resource.setPath(dir + fileName);
		resource.setStatus(EnableOrDisable.ENABLE);
		resource.createBy(operator);

		String base64Str = StringUtils.substringAfter(base64Data, ",");
		byte[] imageBytes = Base64.getDecoder().decode(base64Str);
		this.processResource(resource, resourceType, site, imageBytes);
		return resource;
	}

	@Override
	public CmsResource addImageFromFile(CmsSite site, String operator, File imageFile) throws IOException {
		if (Objects.isNull(imageFile) || !imageFile.exists()) {
			return null;
		}
		String suffix = FileExUtils.getExtension(imageFile.getName());
		IResourceType resourceType = ResourceUtils.getResourceTypeBySuffix(suffix);
		Assert.notNull(resourceType, () -> ContentCoreErrorCode.UNSUPPORTED_RESOURCE_TYPE.exception(suffix));

		CmsResource resource = new CmsResource();
		resource.setResourceId(IdUtils.getSnowflakeId());
		resource.setSiteId(site.getSiteId());
		resource.setResourceType(resourceType.getId());
		resource.setFileName(resource.getResourceId().toString() + "." + suffix);
		resource.setName(resource.getFileName());
		resource.setSuffix(suffix);

		String siteResourceRoot = SiteUtils.getSiteResourceRoot(site);
		String fileName = resource.getResourceId() + StringUtils.DOT + suffix;
		String dir = resourceType.getUploadPath()
				+ LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + StringUtils.SLASH;
		FileExUtils.mkdirs(siteResourceRoot + dir);

		resource.setPath(dir + fileName);
		resource.setStatus(EnableOrDisable.ENABLE);
		resource.createBy(operator);

		byte[] bytes = FileUtils.readFileToByteArray(imageFile);
		this.processResource(resource, resourceType, site, bytes);
		return resource;
	}

	private void processResource(CmsResource resource, IResourceType resourceType, CmsSite site, byte[] bytes) throws IOException {
		// 处理资源，图片属性读取、水印等
		bytes = resourceType.process(resource, bytes);
		// 写入磁盘/OSS
		String fileStorageType = FileStorageTypeProperty.getValue(site.getConfigProps());
		IFileStorageType fst = this.getFileStorageType(fileStorageType);
		FileStorageArgs fileStorageArgs = FileStorageArgsProperty.getValue(site.getConfigProps());
		// 写入参数设置
		StorageWriteArgsBuilder builder = StorageWriteArgs.builder();
		builder.bucket(fileStorageArgs.getBucket());
		if (LocalFileStorageType.TYPE.equals(fst.getType())) {
			builder.bucket(SiteUtils.getSiteResourceRoot(site));
		} else {
			builder.accessKey(fileStorageArgs.getAccessKey());
			builder.accessSecret(fileStorageArgs.getAccessSecret());
			builder.endpoint(fileStorageArgs.getEndpoint());
		}
		builder.path(resource.getPath());
		builder.inputStream(new ByteArrayInputStream(bytes));
		fst.write(builder.build());
		resource.setStorageType(fst.getType());
		// 内部链接
		resource.setInternalUrl(InternalDataType_Resource.getInternalUrl(resource));
		// 资源记录入库
		this.save(resource);
	}

    private CmsResource editResource(CmsResource resource, IResourceType resourceType, CmsSite site, byte[] bytes) throws IOException {
        // 处理资源，例如图片属性读取、水印等
        bytes = resourceType.process(resource, bytes);

        // 写入磁盘/OSS
        String fileStorageType = FileStorageTypeProperty.getValue(site.getConfigProps()); // 获取文件存储类型
        IFileStorageType fst = this.getFileStorageType(fileStorageType); // 根据存储类型获取对应的文件存储对象
        FileStorageArgs fileStorageArgs = FileStorageArgsProperty.getValue(site.getConfigProps()); // 获取文件存储参数

        // 写入参数设置
        StorageWriteArgsBuilder builder = StorageWriteArgs.builder();
        builder.bucket(fileStorageArgs.getBucket()); // 设置存储桶名称

        if (LocalFileStorageType.TYPE.equals(fst.getType())) {
            builder.path(SiteUtils.getSiteResourceRoot(site) + "/" + resource.getPath()); // 如果是本地文件存储类型，则设置存储路径为站点资源根目录
        }
        else {
            builder.accessKey(fileStorageArgs.getAccessKey()); // 设置访问密钥
            builder.accessSecret(fileStorageArgs.getAccessSecret()); // 设置访问密钥密钥
            builder.endpoint(fileStorageArgs.getEndpoint()); // 设置终端节点
            builder.path(resource.getPath()); // 设置文件路径
        }

        builder.inputStream(new ByteArrayInputStream(bytes)); // 设置输入流

        // 检查同名文件是否已存在，如果存在则先删除原文件
        String siteRoot = SiteUtils.getSiteResourceRoot(site);
        File file = new File(siteRoot + resource.getPath());
        StorageExistArgs existArgs = StorageExistArgs.builder()
                .bucket(fileStorageArgs.getBucket())
                .path(siteRoot + resource.getPath())
                .build();
        if (fst.exists(existArgs)) {
            FileUtils.delete(file);
        }

        fst.write(builder.build()); // 调用文件存储对象的写入方法将文件保存到磁盘/OSS中

        resource.setStorageType(fst.getType()); // 设置资源的存储类型

        // 内部链接
        resource.setInternalUrl(InternalDataType_Resource.getInternalUrl(resource)); // 设置资源的内部链接
        // 资源记录入库
        return resource;

    }

	@Override
	public void deleteResource(List<Long> resourceIds) {
        List<CmsResource> resources = this.resourceMapper.selectByIdsWithLogicDel(resourceIds);
		if (resources.size() > 0) {
			CmsSite site = siteService.getSite(resources.get(0).getSiteId());
			String siteRoot = SiteUtils.getSiteResourceRoot(site);
			resources.forEach(r -> {
				// 删除资源文件
				try {
					File file = new File(siteRoot + r.getPath());
					FileUtils.delete(file);
					final String fileNamePrefix = StringUtils.substringBeforeLast(file.getName(), ".");
					// 删除图片缩略图
					File[] others = file.getParentFile().listFiles(
							(dir, name) -> name.startsWith(fileNamePrefix)
					);
					if (Objects.nonNull(others)) {
						for (File f : others) {
							FileUtils.delete(f);
						}
					}
				} catch (IOException e) {
					e.printStackTrace();
				}

                // 删除数据库记录 物理删除
                this.resourceMapper.deleteByIdsIgnoreLogicDel(r.getResourceId());
			});
		}
	}


    @Override
	public String getResourceLink(CmsResource resource, boolean isPreview) {
		CmsSite site = this.siteService.getSite(resource.getSiteId());
		String prefix = ResourceUtils.getResourcePrefix(resource.getStorageType(), site, isPreview);
		return prefix + resource.getPath();
	}

	@Override
	public void downloadResource(CmsResource resource, HttpServletResponse response) {
		CmsSite site = this.siteService.getSite(resource.getSiteId());
		IFileStorageType storagetType = this.getFileStorageType(resource.getStorageType());
		StorageReadArgsBuilder builder = StorageReadArgs.builder();
		FileStorageArgs fileStorageArgs = FileStorageArgsProperty.getValue(site.getConfigProps());
		if (fileStorageArgs != null) {
			builder.endpoint(fileStorageArgs.getEndpoint())
					.accessKey(fileStorageArgs.getAccessKey())
					.accessSecret(fileStorageArgs.getAccessSecret())
					.bucket(fileStorageArgs.getBucket())
					.path(resource.getPath());
		}
		InputStream is = storagetType.read(builder.build());
		try {
			IOUtils.copy(is, response.getOutputStream());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private IFileStorageType getFileStorageType(String type) {
		IFileStorageType fileStorageType = fileStorageTypes.get(IFileStorageType.BEAN_NAME_PREIFX + type);
		Assert.notNull(fileStorageType, () -> StorageErrorCode.UNSUPPORTED_STORAGE_TYPE.exception(type));
		return fileStorageType;
	}

	private final List<IResourceStat> resourceStats;

	/**
	 * TODO 统计资源引用
	 */
	public void statResourceUsage() {
		Map<Long, Integer> resourceIds = new HashMap<>();
		this.resourceStats.forEach(rs -> {
			Map<Long, Integer> quotedResource = rs.findQuotedResource();
		});
		// 站点Logo，栏目Logo，内容Logo

		// 页面部件区块Logo

		// 页面部件广告图

		// 文章内容

		// 图集内容

		// 音频内容

		// 视频内容
	}
}
