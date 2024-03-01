package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.SortUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.InternalDataType_Resource;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsResourceClassification;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassDTO;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;
import com.chestnut.contentcore.enums.ResourceClassOpe;
import com.chestnut.contentcore.enums.ResourceClassType;
import com.chestnut.contentcore.enums.ResourceType;
import com.chestnut.contentcore.mapper.CmsResourceClassificationMapper;
import com.chestnut.contentcore.service.IFileService;
import com.chestnut.contentcore.service.IResourceClassificationService;
import com.chestnut.contentcore.service.IResourceService;
import com.chestnut.contentcore.util.ContentCoreUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ResourceClassificationServiceImpl extends ServiceImpl<CmsResourceClassificationMapper, CmsResourceClassification> implements IResourceClassificationService {

    private final IResourceService resourceService;
    private final CmsResourceClassificationMapper resourceClassificationMapper;
    private final IFileService fileService;


    @Override
    public List<TreeNode<String>> buildResourceClassTreeData(List<CmsResourceClassification> classifications) {


        if (Objects.isNull(classifications)) {
            return List.of();
        }
        CmsResourceClassification cmsResourceClassification = new CmsResourceClassification();
        cmsResourceClassification.setId(0L);
        cmsResourceClassification.setParentId(2L);
        cmsResourceClassification.setClassName("文档管理");
        cmsResourceClassification.setResourceType("other");
        cmsResourceClassification.setClassPath("/文档管理");
        classifications.add(cmsResourceClassification);
        List<TreeNode<String>> list = classifications.stream().map(classification -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(classification.getId()),
                    String.valueOf(classification.getParentId()), classification.getClassName(), classification.getParentId() == 2, classification.getResourceType());
            Map<String, Object> props = Map.of("classPath", classification.getClassPath());
            treeNode.setProps(props);
            return treeNode;
        }).toList();

        return TreeNode.build(list);
    }

    @Override
    @Transactional
    public void addSiteResourceClass(Long siteId, String username) {
        List<String> classNames = Arrays.asList(ResourceClassType.IMAGE_TYPE, ResourceClassType.FILE_TYPE, ResourceClassType.VIDEO_TYPE, ResourceClassType.AUDIO_TYPE);
        for (String className : classNames) {
            CmsResourceClassification resourceClass = resettingOneResourceClass(siteId, username, className, ResourceClassType.FIRST_LEVEL_COLUMN);
            resetting(resourceClass);
        }
    }

    public CmsResourceClassification resettingOneResourceClass(Long siteID, String username, String className, String resourceRegularType) {
        CmsResourceClassification resourceClass = new CmsResourceClassification();
        resourceClass.setParentId(0L);
        resourceClass.setSiteId(siteID);
        resourceClass.setClassName(className);
        resourceClass.setResourceType(ResourceType.IsType(className));
        resourceClass.setClassPath("/" + className);
        resourceClass.setCreateBy(username);
        resourceClass.setSort(SortUtils.getDefaultSortValue());
        resourceClass.setCreateTime(LocalDateTime.now());
        resourceClass.setUpdateBy(username);
        resourceClass.setUpdateTime(LocalDateTime.now());
        resourceClass.setResourceRegularType(resourceRegularType);
        boolean save = save(resourceClass);
        return resourceClass;
    }


    public void resetting(CmsResourceClassification resource) {
        String classPath = resource.getClassPath();
        List<CmsResourceClassification> categories = new ArrayList<>();

        CmsResourceClassification personalCategory = createResourceCategory(resource, ResourceClassType.PERSONAL_TYPE, classPath + "/" + ResourceClassType.PERSONAL_TYPE, ResourceClassType.PERSONAL_CATEGORY);
        categories.add(personalCategory);

        CmsResourceClassification otherCategories = createResourceCategory(resource, ResourceClassType.OTHER_TYPE, classPath + "/" + ResourceClassType.OTHER_TYPE, ResourceClassType.OTHER_CATEGORIES);
        categories.add(otherCategories);

        // 批量插入数据库
        saveBatch(categories);
    }

    private CmsResourceClassification createResourceCategory(CmsResourceClassification parentCategory, String className, String classPath, String resourceRegularType) {
        CmsResourceClassification category = new CmsResourceClassification();
        category.setParentId(parentCategory.getId());
        category.setResourceType(parentCategory.getResourceType());
        category.setSiteId(parentCategory.getSiteId());
        category.setClassName(className);
        category.setClassPath(classPath);
        category.setCreateBy(parentCategory.getCreateBy());
        category.setCreateTime(LocalDateTime.now());
        category.setSort(SortUtils.getDefaultSortValue());
        category.setUpdateBy(parentCategory.getCreateBy());
        category.setUpdateTime(LocalDateTime.now());
        category.setResourceRegularType(resourceRegularType);
        return category;
    }

    @Override
    public ResourceClassDTO getResourceClassInfo(Long classId, Long siteId) {

        ResourceClassDTO dto = new ResourceClassDTO();
        //获取当前栏目信息
        CmsResourceClassification resourceClassification = this.getById(classId);
        if (classId == 0 || (ResourceClassType.FIRST_LEVEL_COLUMN.equals(resourceClassification.getResourceRegularType()))) {

            //查询分类数据
            LambdaQueryWrapper<CmsResourceClassification> cq = new LambdaQueryWrapper<>();
            cq.eq(CmsResourceClassification::getSiteId, siteId)
                    .eq(CmsResourceClassification::getParentId, classId)
                    .orderByDesc(CmsResourceClassification::getCreateTime);
            List<CmsResourceClassification> classList = this.list(cq);
            classList.forEach(cmsResourceClassification -> {
                cmsResourceClassification.setIsClass("分类");
            });
            dto.setClassifications(classList);
            return dto;
        }
        else {

            //如果不是一级栏目就返回支援信息
            List<CmsResource> list = resourceService.lambdaQuery()
                    .eq(CmsResource::getResourceClassificationId, resourceClassification.getId())
                    .list();
            if (!list.isEmpty()) {
                List<CmsResource> cmsResources = handleResourceList(list);
                dto.setResources(cmsResources);
            }

            return dto;


        }

    }

    @Override
    public ResourceClassDTO getResourceClassInfoByClassPath(String classPath, Long siteId) {

        if (classPath.equals("/")) {
            ResourceClassDTO resourceClassInfo = getResourceClassInfo(0L, siteId);
            resourceClassInfo.setClassId(0L);
            return resourceClassInfo;
        }

        LambdaQueryWrapper<CmsResourceClassification> ccq = new LambdaQueryWrapper<>();
        ccq.eq(CmsResourceClassification::getClassPath, classPath);
        ccq.eq(CmsResourceClassification::getSiteId, siteId);
        CmsResourceClassification parentClass = getOne(ccq);
        //查询分类数据
        ResourceClassDTO resourceClassInfo = getResourceClassInfo(parentClass.getId(), siteId);
        resourceClassInfo.setClassId(parentClass.getId());
        return resourceClassInfo;
    }

    @Override
    public ResourceClassDTO searchClassRecords(Long parentId, Long siteId, String sourceType, String sourceName, Date beginTime, Date endTime) {
        ResourceClassDTO dto = new ResourceClassDTO();
        LambdaQueryWrapper<CmsResourceClassification> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsResourceClassification::getParentId, parentId)
                .eq(CmsResourceClassification::getSiteId, siteId)
                .eq(CmsResourceClassification::getResourceRegularType, ResourceClassType.DEFAULT_CATEGORY)
                .like(StringUtils.isNotEmpty(sourceName), CmsResourceClassification::getClassName, sourceName)
                .ge(beginTime != null, CmsResourceClassification::getCreateTime, beginTime)
                .le(endTime != null, CmsResourceClassification::getCreateTime, endTime)
                .orderByDesc(CmsResourceClassification::getCreateTime);
        List<CmsResourceClassification> classList = this.list(cq);
        classList.forEach(cmsResourceClassification -> {
            cmsResourceClassification.setIsClass("分类");
        });
        dto.setClassifications(classList);

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addResourceOrResourceClass(ResourceClassHandleDTO dto) {

        //新增分类
        CmsResourceClassification classification = new CmsResourceClassification();
        BeanUtils.copyProperties(dto, classification);
        classification.setId(IdUtils.getSnowflakeId());
        classification.setSort(SortUtils.getDefaultSortValue());
        classification.setSiteId(dto.getSite().getSiteId());
        //获取父级分类的classPath
        //判断是否为祖级parentId
        if (dto.getParentId() == 0) {
            return false;
        }
        else {
            //分类只能有两层父级栏目不是一级栏目就不能新增
            CmsResourceClassification parentClass = getById(dto.getParentId());
            if (!ResourceClassType.FIRST_LEVEL_COLUMN.equals(parentClass.getResourceRegularType())) {
                return false;
            }
            String classPath = parentClass.getClassPath();
            classification.setResourceType(parentClass.getResourceType());
            classification.setClassPath(classPath + "/" + classification.getClassName());
        }

        classification.setCreateBy(dto.getOperator().getUsername());
        classification.setCreateTime(LocalDateTime.now());
        return save(classification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editResourceOrResourceClass(ResourceClassHandleDTO dto) {
        CmsResourceClassification classification = getById(dto.getId());
        classification.setClassName(dto.getClassName());
        classification.setSort(dto.getSort());
        classification.setIllustrate(dto.getIllustrate());
        classification.setUpdateBy(dto.getOperator().getUsername());
        classification.setUpdateTime(LocalDateTime.now());
        return this.updateById(classification);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean moveResourceOrClass(ResourceClassHandleDTO dto) {
        //判断操作对象
        if (dto.getOpe() == ResourceClassOpe.CLASS.getValue()) {
            //修改分类表数据
            CmsResourceClassification classification = getById(dto.getId());
            String oldClassPath = classification.getClassPath();
            //判断是否移动至根目录下
            if (dto.getParentId() != 0) {
                CmsResourceClassification parentClassification = getById(dto.getParentId());
                classification.setParentId(parentClassification.getId());
//                classification.setClassPath(parentClassification.getClassPath() + "/" + classification.getPath());
            }
            else {
                classification.setParentId(0L);
//                classification.setClassPath("/" + classification.getPath());
            }
            classification.setUpdateTime(LocalDateTime.now());
            classification.setUpdateBy(dto.getOperator().getUsername());
            updateById(classification);
            //处理子级分类和资源数据
            handleChildrenRecords(oldClassPath, oldClassPath, classification.getClassPath(), dto.getId(), dto.getOperator().getUsername());
        }
        //单纯修改资源表classPath属性
        CmsResourceClassification classification = getById(dto.getId());
        CmsResource resource = resourceService.getById(dto.getResourceId());
        resource.setClassPath(classification.getClassPath());
        resource.setUpdateBy(dto.getOperator().getUsername());
        resource.setUpdateTime(LocalDateTime.now());
        return resourceService.updateById(resource);

    }


    public void handleChildrenRecords(String oldClassPath, String oldPath, String newPath, Long classId, String userName) {

        //修改分类表里该分类下所有下级分类的classPath字段
        LambdaQueryWrapper<CmsResourceClassification> crcq = new LambdaQueryWrapper<>();
        crcq.like(CmsResourceClassification::getClassPath, oldClassPath);
        crcq.ne(CmsResourceClassification::getId, classId);
        List<CmsResourceClassification> childrenClassList = list(crcq);
        childrenClassList.forEach(cmsResourceClassification -> {
            cmsResourceClassification.setClassPath(cmsResourceClassification.getClassPath().replaceAll(oldPath, newPath));
            cmsResourceClassification.setUpdateTime(LocalDateTime.now());
            cmsResourceClassification.setUpdateBy(userName);
        });
        updateBatchById(childrenClassList);

        //修改该分类下的资源classPath属性
        LambdaQueryWrapper<CmsResource> cq = new LambdaQueryWrapper<>();
        cq.like(CmsResource::getClassPath, oldPath);
        List<CmsResource> list = resourceService.list(cq);
        list.forEach(cmsResource -> {
            cmsResource.setClassPath(cmsResource.getClassPath().replaceAll(oldPath, newPath));
            cmsResource.setUpdateTime(LocalDateTime.now());
            cmsResource.setUpdateBy(userName);
        });
        resourceService.updateBatchById(list);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResourceOrClass(CmsSite site, List<ResourceClassHandleDTO> dtoList) {
        String path = site.getPath();
        //获取list中分类的ID集
        List<Long> classIdList = dtoList.stream().map(ResourceClassHandleDTO::getId).filter(Objects::nonNull).toList();
        if (!classIdList.isEmpty()) {
            classIdList.forEach(id -> {
                CmsResourceClassification classification = getById(id);
                LambdaQueryWrapper<CmsResource> cq = new LambdaQueryWrapper<>();
                cq.eq(CmsResource::getClassPath, classification.getClassPath());
                String[] resourcePathArr = resourceService.list(cq).stream().map(cmsResource -> {
                    String resourcePath = path + "/" + cmsResource.getPath();
                    return resourcePath;
                }).toArray(String[]::new);
                //删除服务器上资源文件
                try {
                    fileService.deleteFiles(site, resourcePathArr);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                //删除资源表数据
                resourceService.remove(cq);
            });
            //删除分类表数据
            removeBatchByIds(classIdList);
        }
        //获取list中资源的ID集
        List<Long> resourceIdList = dtoList.stream().map(ResourceClassHandleDTO::getResourceId).filter(Objects::nonNull).toList();
        if (!resourceIdList.isEmpty()) {
            List<CmsResource> cmsResources = resourceService.listByIds(resourceIdList);
            String[] resourceFilePathArr = cmsResources.stream().map(cmsResource -> {
                String resourceFilePath = path + "/" + cmsResource.getPath();
                return resourceFilePath;
            }).toArray(String[]::new);
            //删除服务器上资源文件
            try {
                fileService.deleteFiles(site, resourceFilePathArr);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //删除资源表数据
            resourceService.removeBatchByIds(resourceIdList);
        }
    }

    private List<CmsResource> handleResourceList(List<CmsResource> resourceList) {
        resourceList.forEach(r -> {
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
        return resourceList;
    }


}
