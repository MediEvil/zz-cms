package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.contentcore.domain.CmsResourceClassification;
import com.chestnut.contentcore.domain.CmsSite;
import com.chestnut.contentcore.domain.dto.ResourceClassDTO;
import com.chestnut.contentcore.domain.dto.ResourceClassHandleDTO;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public interface IResourceClassificationService extends IService<CmsResourceClassification> {
    /**
     * 构建资源分类树数据
     *
     * @param classifications
     * @return
     */
    List<TreeNode<String>> buildResourceClassTreeData(List<CmsResourceClassification> classifications);

    /**
     * 新增站点时构建基础资源
     *
     * @param
     * @return
     */
    void addSiteResourceClass(Long siteId, String username);

    /**
     * 获取子级分类和文件数据列表
     *
     * @param classId
     * @param siteId
     * @return
     */
    ResourceClassDTO getResourceClassInfo(Long classId,Long siteId);

    ResourceClassDTO getResourceClassInfoByClassPath(String classPath,Long siteId);

    ResourceClassDTO searchClassRecords(Long parentId,Long siteId,String sourceType, String sourceName, Date beginTime,Date endTime);

    /**
     * 新增资源或分类
     *
     * @param dto
     * @return
     */
    Boolean addResourceOrResourceClass(ResourceClassHandleDTO dto);

    /**
     * 修改资源或分类
     *
     * @param dto
     * @return
     */
    Boolean editResourceOrResourceClass(ResourceClassHandleDTO dto) throws IOException;


    /**
     * 移动资源或分类
     *
     * @param dto
     * @return
     */
    Boolean moveResourceOrClass(ResourceClassHandleDTO dto);

    void deleteResourceOrClass(CmsSite site,List<ResourceClassHandleDTO> dtoList);


}
