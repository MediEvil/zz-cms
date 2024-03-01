package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.utils.Assert;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.common.utils.file.FileExUtils;
import com.chestnut.contentcore.ContentCoreConsts;
import com.chestnut.contentcore.config.CMSConfig;
import com.chestnut.contentcore.core.IPublishPipeProp;
import com.chestnut.contentcore.core.IPublishPipeProp.PublishPipePropUseType;
import com.chestnut.contentcore.core.impl.PublishPipeProp_IndexTemplate;
import com.chestnut.contentcore.domain.CmsPublishPipe;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.PublishPipeProp;
import com.chestnut.contentcore.fixed.config.TemplateSuffix;
import com.chestnut.contentcore.mapper.CmsPublishPipeMapper;
import com.chestnut.contentcore.service.IPublishPipeService;
import com.chestnut.contentcore.service.ISiteService;
import com.chestnut.contentcore.util.SiteUtils;
import com.chestnut.system.fixed.dict.EnableOrDisable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
@Slf4j
@Service
@RequiredArgsConstructor
public class PublishPipeServiceImpl extends ServiceImpl<CmsPublishPipeMapper, CmsPublishPipe>
		implements IPublishPipeService {
	private final ISiteService siteService;

	private final List<IPublishPipeProp> publishPipeProps;

	/**
	 * 获取站点下指定使用场景的发布通道数据列表
	 * 
	 * @param siteId
	 * @param useType
	 * @param props
	 * @return
	 */
	@Override
	public List<PublishPipeProp> getPublishPipeProps(Long siteId, PublishPipePropUseType useType,
			Map<String, Map<String, Object>> props) {
		List<IPublishPipeProp> list = this.publishPipeProps.stream().filter(p -> p.getUseTypes().contains(useType))
				.toList();
		return this.getPublishPipes(siteId).stream().map(pp -> {
			PublishPipeProp prop = PublishPipeProp.newInstance(pp.getCode(), pp.getName(),
					Objects.isNull(props) ? null : props.get(pp.getCode()));
			list.forEach(p -> {
				if (!prop.getProps().containsKey(p.getKey())) {
					prop.getProps().put(p.getKey(), p.getDefaultValue());
				}
			});
			return prop;
		}).toList();
	}

	@Override
	public String getPublishPipePropValue(String propKey, String publishPipeCode,
			Map<String, Map<String, Object>> props) {
		String value;
		if (props != null) {
			value = MapUtils.getString(props.get(publishPipeCode), propKey);
			if (StringUtils.isNotEmpty(value)) {
				return value;
			}
		}
		Optional<IPublishPipeProp> opt = this.publishPipeProps.stream().filter(p -> p.getKey().equals(propKey)).findFirst();
		if (opt.isPresent()) {
			return opt.get().getDefaultValue();
		} else {
			log.warn("Unknown publish pipe prop: {}", propKey);
		}
		return null;
	}

	@Override
	public List<CmsPublishPipe> getAllPublishPipes(Long siteId) {
		LambdaQueryWrapper<CmsPublishPipe> q = new LambdaQueryWrapper<CmsPublishPipe>()
				.eq(CmsPublishPipe::getSiteId, siteId).orderByAsc(CmsPublishPipe::getSort);
		return this.list(q);
	}

	@Override
	public List<CmsPublishPipe> getPublishPipes(Long siteId) {
		LambdaQueryWrapper<CmsPublishPipe> q = new LambdaQueryWrapper<CmsPublishPipe>()
				.eq(CmsPublishPipe::getSiteId, siteId).eq(CmsPublishPipe::getState, EnableOrDisable.ENABLE)
				.orderByAsc(CmsPublishPipe::getSort);
		return this.list(q);
	}

	/**
	 * 站点首页模板初始默认内容
	 */
	private static final String DEFAULT_INDEX_TEMPLATE_CONTENT = """
			<html>
				<head>
					<meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">
					<title>${Site.name}</title>
				</head>
				<body>
					<h1>${Site.name}</h1>
					<h3>${Site.createTime!}</h3>
				</body>
			</html>
			 		""";

	@Override
	public void addPublishPipe(CmsPublishPipe publishPipe) throws IOException {
		boolean checkCodeUnique = checkCodeUnique(publishPipe.getCode(), publishPipe.getSiteId(),
				publishPipe.getPublishpipeId());
		Assert.isTrue(checkCodeUnique, () -> CommonErrorCode.DATA_CONFLICT.exception("code: " + publishPipe.getCode()));

		publishPipe.setPublishpipeId(IdUtils.getSnowflakeId());
		publishPipe.setCreateTime(LocalDateTime.now());
		//生成源文件路径
		CmsSite site = this.siteService.getSite(publishPipe.getSiteId());
		String siteRootSource = CMSConfig.getResourceRoot() + site.getPath() + "/";
		String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
		String destPathSource = CMSConfig.getDestPath() + site.getPath() + "/";
		String destPath = SiteUtils.getDestPath(site, publishPipe.getCode());
		publishPipe.setSiteRootSource(siteRootSource);
		publishPipe.setSourceDir(siteRoot);
		publishPipe.setDestPathSource(destPathSource);
		publishPipe.setDestDir(destPath);

		this.save(publishPipe);

		createRsync(site,publishPipe);


		// 创建发布通道目录
		FileExUtils.mkdirs(siteRoot + "js"); // js文件目录
		FileExUtils.mkdirs(siteRoot + "css"); // css文件目录
		FileExUtils.mkdirs(siteRoot + "images"); // 图片资源目录
		FileExUtils.mkdirs(siteRoot + "include"); // 区块文件目录
		FileExUtils.mkdirs(siteRoot + "html"); // 静态文件目录
		FileExUtils.mkdirs(siteRoot + ContentCoreConsts.TemplateDirectory); // 模板文件目录
		// 默认首页模板
		site.getPublishPipeProps(publishPipe.getCode())
				.put(PublishPipeProp_IndexTemplate.KEY, "index" + TemplateSuffix.getValue());
		siteService.updateById(site);
		siteService.clearCache(site.getSiteId());

		String indexTemplateFilePath = siteRoot + ContentCoreConsts.TemplateDirectory
				+ site.getIndexTemplate(publishPipe.getCode());
		File indexTemplateFile = new File(indexTemplateFilePath);
		if (!indexTemplateFile.exists()) {
			FileUtils.writeStringToFile(indexTemplateFile, DEFAULT_INDEX_TEMPLATE_CONTENT, StandardCharsets.UTF_8);
		}
	}

	@Override
	public void savePublishPipe(CmsPublishPipe publishPipe) throws IOException {
		boolean checkCodeUnique = checkCodeUnique(publishPipe.getCode(), publishPipe.getSiteId(),
				publishPipe.getPublishpipeId());
		Assert.isTrue(checkCodeUnique, () -> CommonErrorCode.DATA_CONFLICT.exception("code: " + publishPipe.getCode()));

		CmsPublishPipe dbPublishPipe = this.getById(publishPipe.getPublishpipeId());
//		String oldCode = dbPublishPipe.getCode();
		BeanUtils.copyProperties(publishPipe, dbPublishPipe);
		dbPublishPipe.setName(publishPipe.getName());
		dbPublishPipe.setState(publishPipe.getState());
		dbPublishPipe.setSort(publishPipe.getSort());
		dbPublishPipe.setRemark(publishPipe.getRemark());
		dbPublishPipe.updateBy(publishPipe.getUpdateBy());
		this.updateById(dbPublishPipe);

//		if (!oldCode.equals(dbPublishPipe.getCode())) {
//			// 编码变更需要修改目录
//			CmsSite site = this.siteService.getSite(publishPipe.getSiteId());
//			String source = SiteUtils.getSiteRoot(site, oldCode);
//			String dest = SiteUtils.getSiteRoot(site, dbPublishPipe.getCode());
//			File sourceFile = new File(source);
//			if (sourceFile.exists()) {
//				FileUtils.moveDirectory(sourceFile, new File(dest));
//			}
//		}
	}

	private boolean checkCodeUnique(String code, Long siteId, Long publishpipeId) {
		LambdaQueryWrapper<CmsPublishPipe> q = new LambdaQueryWrapper<CmsPublishPipe>()
				.eq(CmsPublishPipe::getCode, code).eq(CmsPublishPipe::getSiteId, siteId)
				.ne(publishpipeId != null && publishpipeId > 0, CmsPublishPipe::getPublishpipeId, publishpipeId);
		return this.count(q) == 0;
	}

	@Override
	public void deletePublishPipe(List<Long> publishPipeIds) {
		List<CmsPublishPipe> pipes = this.listByIds(publishPipeIds);
		for (CmsPublishPipe pipe : pipes) {
			// 删除数据库记录
			if (this.removeById(pipe)) {
				CmsSite site = siteService.getSite(pipe.getSiteId());
				this.onPublishPipeDelete(pipe, site);
			}
		}
	}

	@Override
	public void deletePublishPipeBySite(CmsSite site) {
		List<CmsPublishPipe> publishPipes = this
				.list(new LambdaQueryWrapper<CmsPublishPipe>().eq(CmsPublishPipe::getSiteId, site.getSiteId()));
		for (CmsPublishPipe pipe : publishPipes) {
			this.removeById(pipe);
			this.onPublishPipeDelete(pipe, site);
		}
	}

	private void onPublishPipeDelete(CmsPublishPipe pipe, CmsSite site) {
		// 删除发布通道目录，实际备份目录
		String siteRoot = SiteUtils.getSiteRoot(site, pipe.getCode());
		String bakDir = CMSConfig.getResourceRoot() + site.getPath() + "_" + pipe.getCode() + "_bak_"
				+ LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		File siteRootFile = new File(siteRoot);
		if (siteRootFile.exists()) {
			try {
				FileUtils.moveDirectory(siteRootFile, new File(bakDir));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public void createRsync(CmsSite site,CmsPublishPipe cmsPublishPipe) {
		String siteIP = site.getSiteIp();
		String sourceDir = cmsPublishPipe.getSourceDir();
		String destDir = cmsPublishPipe.getDestDir();
		// 生成脚本内容
		String scriptContent = generateLinuxScript(cmsPublishPipe.getSiteRootSource(), sourceDir, siteIP, cmsPublishPipe.getDestPathSource(), destDir);
		// 目录路径
//		String directoryPath = "D:\\111\\";
		String directoryPath = "/usr/local/rsync/";
		// 检查目录是否存在，如果不存在则创建它
		Path directory = Paths.get(directoryPath);
		try {
			if (!Files.exists(directory)) {
				Files.createDirectories(directory);
			}
			// 保存 Linux 脚本的文件路径
			String scriptFilePath = directoryPath + "rsync_" + site.getPath() + cmsPublishPipe.getCode() + ".sh";

			// 赋予脚本文件可执行权限
			setExecutePermission(scriptFilePath);

			// 创建 Linux 脚本文件
			try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(scriptFilePath))) {
				writer.write(scriptContent);
			}
//                // 执行 Linux 脚本
//                executeScript(scriptFilePath);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private String generateLinuxScript(String siteRootSource, String sourceDir, String siteIP, String destPathSource, String destDir) {
		StringBuilder script = new StringBuilder();
		script.append("#!/bin/bash\n");
		script.append("# 设置 PATH 环境变量，包含 rsync 的路径\n");
		script.append("RSYNC_PATH=$(which rsync)\n");
		script.append("# 源文件夹路径\n");
//		script.append("SOURCE_DIR=").append(sourceDir).append("\n");
		script.append("SOURCE_DIR=").append(siteRootSource).append("\n");
		script.append("SOURCE_DIR_PC=").append(sourceDir).append("\n");
		script.append("# 目标服务器列表\n");
		script.append("SITE_IP=").append(siteIP).append("\n");
		// 使用站点IP（SITE_IP）作为目标服务器
		script.append("DEST_SERVER=").append("$SITE_IP").append("\n");
		script.append("# 目标文件夹路径\n");
//		script.append("DEST_DIR=").append(destDir).append("\n");
		script.append("DEST_DIR=").append(destPathSource).append("\n");
		script.append("DEST_DIR_PC=").append(destDir).append("\n");
		script.append("#使用 rsync 将源文件夹复制到目标服务器上\n");
		script.append("$RSYNC_PATH -av --delete $SOURCE_DIR/ root@$DEST_SERVER:$DEST_DIR\n");
		script.append("$RSYNC_PATH -av --delete $SOURCE_DIR_PC/ root@$DEST_SERVER:$DEST_DIR_PC\n");

		return script.toString();
	}
	private void executeScript(String scriptFilePath) {
		try {
			ProcessBuilder processBuilder = new ProcessBuilder("/bin/bash", scriptFilePath);
			processBuilder.inheritIO();
			Process process = processBuilder.start();
			int exitCode = process.waitFor();
			log.error("Script executed with exit code: " + exitCode);
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
	}

	// .sh文件赋予权限755
	private void setExecutePermission(String scriptFilePath) {
		try {
			ProcessBuilder processBuilder = new ProcessBuilder("sudo", "chmod", "755", scriptFilePath);
			Process process = processBuilder.start();

			int exitCode = process.waitFor();

			if (exitCode != 0) {
				System.err.println("Failed to set execute permission on the script. Exit code: " + exitCode);
			}
		} catch (IOException | InterruptedException e) {
			e.printStackTrace();
		}
	}
}
