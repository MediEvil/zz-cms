package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.exception.CommonErrorCode;
import com.chestnut.common.i18n.I18nUtils;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.common.utils.StringUtils;
import com.chestnut.contentcore.core.IResourceType;
import com.chestnut.contentcore.core.impl.InternalDataType_Resource;
import com.chestnut.contentcore.domain.CmsResource;
import com.chestnut.contentcore.domain.CmsResourceClassification;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassDTO;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;
import com.chestnut.contentcore.domain.dto.ResourceUploadDTO;
import com.chestnut.contentcore.enums.ResourceClassOpe;
import com.chestnut.contentcore.enums.SourceType;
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
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ResourceClassificationServiceImpl extends ServiceImpl<CmsResourceClassificationMapper, CmsResourceClassification> implements IResourceClassificationService {

    private final IResourceService resourceService;

    private final IFileService fileService;



    @Override
    public List<TreeNode<String>> buildResourceClassTreeData(List<CmsResourceClassification> classifications) {
       if (Objects.isNull(classifications)){
           return List.of();
       }
        List<TreeNode<String>> list = classifications.stream().map(classification -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(classification.getId()),
                    String.valueOf(classification.getParentId()), classification.getClassName(), classification.getParentId() == 0);
            Map<String, Object> props = Map.of("classPath", classification.getClassPath());
            treeNode.setProps(props);
            return treeNode;
        }).toList();
       return TreeNode.build(list);
    }

    @Override
    public ResourceClassDTO getResourceClassInfo(Long classId,Long siteId) {
        ResourceClassDTO dto = new ResourceClassDTO();

        //查询分类数据
        LambdaQueryWrapper<CmsResourceClassification> cq = new LambdaQueryWrapper<>();
        cq.eq(CmsResourceClassification::getSiteId,siteId)
                .eq(CmsResourceClassification::getParentId,classId)
                .orderByDesc(CmsResourceClassification::getCreateTime);
        List<CmsResourceClassification> classList = this.list(cq);
        classList.forEach(cmsResourceClassification -> {
            cmsResourceClassification.setIsClass("分类");
        });
        dto.setClassifications(classList);
        //查询资源数据
        LambdaQueryWrapper<CmsResource> rq = new LambdaQueryWrapper<>();
        //判断是否为祖级ID
        if (classId == 0){
            rq.eq(CmsResource::getClassPath,"/");
        }else {
            rq.eq(CmsResource::getClassPath,this.getById(classId).getClassPath());
        }

        rq.eq(CmsResource::getSiteId,siteId);
        rq.orderByDesc(CmsResource::getCreateTime);
        List<CmsResource> list = resourceService.list(rq);
        if (!list.isEmpty()){
            List<CmsResource> cmsResources = handleResourceList(list);
            dto.setResources(cmsResources);
        }

        return dto;
    }

    @Override
    public ResourceClassDTO getResourceClassInfoByClassPath(String classPath, Long siteId) {

        if (classPath.equals("/")){
            ResourceClassDTO resourceClassInfo = getResourceClassInfo(0L, siteId);
            resourceClassInfo.setClassId(0L);
            return resourceClassInfo;
        }

        LambdaQueryWrapper<CmsResourceClassification> ccq = new LambdaQueryWrapper<>();
        ccq.eq(CmsResourceClassification::getClassPath,classPath);
        CmsResourceClassification parentClass = getOne(ccq);
        //查询分类数据
        ResourceClassDTO resourceClassInfo = getResourceClassInfo(parentClass.getId(), siteId);
        resourceClassInfo.setClassId(parentClass.getId());
        return resourceClassInfo;
    }

    @Override
    public ResourceClassDTO searchClassRecords(Long parentId, Long siteId, String sourceType, String sourceName, Date beginTime, Date endTime) {
        ResourceClassDTO dto = new ResourceClassDTO();
        //查询子级分类
        if (sourceType.equals(SourceType.ALL.getValue()) || sourceType.equals(SourceType.CLASS.getValue())){
            LambdaQueryWrapper<CmsResourceClassification> cq = new LambdaQueryWrapper<>();
            cq.eq(CmsResourceClassification::getParentId,parentId)
                    .eq(CmsResourceClassification::getSiteId,siteId)
                    .like(StringUtils.isNotEmpty(sourceName),CmsResourceClassification::getClassName,sourceName)
                    .ge(beginTime != null, CmsResourceClassification::getCreateTime, beginTime)
                    .le(endTime != null, CmsResourceClassification::getCreateTime, endTime)
                    .orderByDesc(CmsResourceClassification::getCreateTime);
            List<CmsResourceClassification> classList = this.list(cq);
            classList.forEach(cmsResourceClassification -> {
                cmsResourceClassification.setIsClass("分类");
            });
            dto.setClassifications(classList);
        }
        if (!sourceType.equals(SourceType.CLASS.getValue())){
            //查询子级资源
            LambdaQueryWrapper<CmsResource> crq = new LambdaQueryWrapper<>();
            crq.eq(CmsResource::getSiteId,siteId);
            if (parentId != 0){
                CmsResourceClassification parentClass= this.getById(parentId);
                crq.eq(CmsResource::getClassPath,parentClass.getClassPath());
            }else {
                crq.eq(CmsResource::getClassPath,"/");
            }
            crq.eq(StringUtils.isNotEmpty(sourceType) && !sourceType.equals(SourceType.ALL.getValue()),CmsResource::getResourceType,sourceType);
            crq.like(StringUtils.isNotEmpty(sourceName),CmsResource::getName,sourceName);
            crq.ge(beginTime != null, CmsResource::getCreateTime, beginTime);
            crq.le(endTime != null, CmsResource::getCreateTime, endTime);
            crq.orderByDesc(CmsResource::getCreateTime);
            List<CmsResource> resourceList = resourceService.list(crq);
            if (!resourceList.isEmpty()){
                List<CmsResource> cmsResources = handleResourceList(resourceList);
                dto.setResources(cmsResources);
            }
        }

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addResourceOrResourceClass(ResourceClassHandleDTO dto) {
        //判断ope的类型
        if (dto.getOpe() == ResourceClassOpe.CLASS.getValue()){
            CmsResourceClassification classification = new CmsResourceClassification();
            BeanUtils.copyProperties(dto,classification);
            classification.setId(IdUtils.getSnowflakeId());
            classification.setSiteId(dto.getSite().getSiteId());
            //获取父级分类的classPath
            //判断是否为祖级parentId
            if (dto.getParentId() == 0){
                classification.setClassPath("/" + classification.getClassName());
            }else {
                CmsResourceClassification parentClass = getById(dto.getParentId());
                String classPath = parentClass.getClassPath();
                classification.setClassPath(classPath + "/" + classification.getClassName());
            }
            classification.setCreateBy(dto.getOperator().getUsername());
            classification.setCreateTime(LocalDateTime.now());
            return save(classification);
        }
        //新增资源
        try {
            StringBuilder sb = new StringBuilder();
            if (dto.getId() == 0){
                sb.append("/");
            }else {
                CmsResourceClassification parentClass = getById(dto.getId());
                sb.append(parentClass.getClassPath());
            }
            ResourceUploadDTO uploadDTO = ResourceUploadDTO.builder()
                    .site(dto.getSite())
                    .file(dto.getFile())
                    .name(dto.getName())
                    .remark(dto.getRemark())
                    .classPath(sb.toString())
                    .build();
            uploadDTO.setOperator(dto.getOperator());
            CmsResource resource = this.resourceService.addResource(uploadDTO);
            if (Objects.nonNull(resource.getResourceId())){
                return true;
            }
            return false;
        } catch (IOException e1) {
            throw CommonErrorCode.SYSTEM_ERROR.exception(e1.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean editResourceOrResourceClass(ResourceClassHandleDTO dto) {
        //判断操作对象
        if (dto.getOpe() == ResourceClassOpe.CLASS.getValue()){
            CmsResourceClassification classification = getById(dto.getId());
            String oldClassPath = classification.getClassPath();
            String oldPath = StringUtils.substringAfterLast(oldClassPath, "/");
            classification.setClassName(dto.getClassName());
            classification.setSort(dto.getSort());
//            classification.setClassPath(oldClassPath.replaceAll(oldPath,dto.getPath()));
            classification.setUpdateBy(dto.getOperator().getUsername());
            classification.setUpdateTime(LocalDateTime.now());
            //处理子级分类和资源数据
//            handleChildrenRecords(oldClassPath,oldPath,dto.getPath(), dto.getId(),dto.getOperator().getUsername());
            return updateById(classification);
        }
        //修改资源
        CmsResource resource = resourceService.getById(dto.getResourceId());
        resource.setFileName(dto.getName());
        resource.setName(dto.getName());
        resource.setRemark(dto.getRemark());
        resource.setUpdateBy(dto.getOperator().getUsername());
        resource.setUpdateTime(LocalDateTime.now());

        return resourceService.updateById(resource);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean moveResourceOrClass(ResourceClassHandleDTO dto) {
        //判断操作对象
        if (dto.getOpe() == ResourceClassOpe.CLASS.getValue()){
            //修改分类表数据
            CmsResourceClassification classification = getById(dto.getId());
            String oldClassPath = classification.getClassPath();
            //判断是否移动至根目录下
            if (dto.getParentId() != 0){
                CmsResourceClassification parentClassification = getById(dto.getParentId());
                classification.setParentId(parentClassification.getId());
//                classification.setClassPath(parentClassification.getClassPath() + "/" + classification.getPath());
            }else {
                classification.setParentId(0L);
//                classification.setClassPath("/" + classification.getPath());
            }
            classification.setUpdateTime(LocalDateTime.now());
            classification.setUpdateBy(dto.getOperator().getUsername());
            updateById(classification);
            //处理子级分类和资源数据
            handleChildrenRecords(oldClassPath,oldClassPath,classification.getClassPath(),dto.getId(),dto.getOperator().getUsername());
        }
        //单纯修改资源表classPath属性
        CmsResourceClassification classification = getById(dto.getId());
        CmsResource resource = resourceService.getById(dto.getResourceId());
        resource.setClassPath(classification.getClassPath());
        resource.setUpdateBy(dto.getOperator().getUsername());
        resource.setUpdateTime(LocalDateTime.now());
        return resourceService.updateById(resource);

    }


    public void handleChildrenRecords(String oldClassPath,String oldPath, String newPath,Long classId,String userName){

        //修改分类表里该分类下所有下级分类的classPath字段
        LambdaQueryWrapper<CmsResourceClassification> crcq = new LambdaQueryWrapper<>();
        crcq.like(CmsResourceClassification::getClassPath,oldClassPath);
        crcq.ne(CmsResourceClassification::getId,classId);
        List<CmsResourceClassification> childrenClassList = list(crcq);
        childrenClassList.forEach(cmsResourceClassification -> {
            cmsResourceClassification.setClassPath(cmsResourceClassification.getClassPath().replaceAll(oldPath,newPath));
            cmsResourceClassification.setUpdateTime(LocalDateTime.now());
            cmsResourceClassification.setUpdateBy(userName);
        });
        updateBatchById(childrenClassList);

        //修改该分类下的资源classPath属性
        LambdaQueryWrapper<CmsResource> cq = new LambdaQueryWrapper<>();
        cq.like(CmsResource::getClassPath,oldPath);
        List<CmsResource> list = resourceService.list(cq);
        list.forEach(cmsResource -> {
            cmsResource.setClassPath(cmsResource.getClassPath().replaceAll(oldPath,newPath));
            cmsResource.setUpdateTime(LocalDateTime.now());
            cmsResource.setUpdateBy(userName);
        });
        resourceService.updateBatchById(list);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResourceOrClass(CmsSite site, List<ResourceClassHandleDTO> dtoList){
        String path = site.getPath();
        //获取list中分类的ID集
        List<Long> classIdList = dtoList.stream().map(ResourceClassHandleDTO::getId).filter(Objects::nonNull).toList();
        // TODO 遍历ID集，删除该分类下的资源，以及服务器上的文件，最后删除分类
        if (!classIdList.isEmpty()){
            classIdList.forEach(id -> {
                CmsResourceClassification classification = getById(id);
                LambdaQueryWrapper<CmsResource> cq = new LambdaQueryWrapper<>();
                cq.eq(CmsResource::getClassPath,classification.getClassPath());
                String[] resourcePathArr = resourceService.list(cq).stream().map(cmsResource -> {
                    String resourcePath = path + "/" + cmsResource.getPath();
                    return resourcePath;
                }).toArray(String[]::new);
                //删除服务器上资源文件
                try {
                    fileService.deleteFiles(site,resourcePathArr);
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
        if (!resourceIdList.isEmpty()){
            List<CmsResource> cmsResources = resourceService.listByIds(resourceIdList);
            String[] resourceFilePathArr = cmsResources.stream().map(cmsResource -> {
                String resourceFilePath = path + "/" + cmsResource.getPath();
                return resourceFilePath;
            }).toArray(String[]::new);
            //删除服务器上资源文件
            try {
                fileService.deleteFiles(site,resourceFilePathArr);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //删除资源表数据
            resourceService.removeBatchByIds(resourceIdList);
        }
    }

    private List<CmsResource> handleResourceList(List<CmsResource> resourceList){
        resourceList.forEach(r -> {
            IResourceType rt = ContentCoreUtils.getResourceType(r.getResourceType());
            r.setResourceTypeName(I18nUtils.get(rt.getName()));
            if (r.getPath().startsWith("http://") || r.getPath().startsWith("https://")) {
                r.setSrc(r.getPath());
            } else {
                String resourceLink = this.resourceService.getResourceLink(r, true);
                r.setSrc(resourceLink);
            }
            r.setInternalUrl(InternalDataType_Resource.getInternalUrl(r));
            r.setFileSizeName(FileUtils.byteCountToDisplaySize(r.getFileSize()));
        });
        return resourceList;
    }









}
