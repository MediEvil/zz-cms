package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;

import java.util.List;

/**
 * @author admin
 * @description 针对表【cms_approve_node_detail(审核节点关联站点或者栏目详情表)】的数据库操作Service
 * @createDate 2024-01-17 13:34:27
 */
public interface IApproveNodeDetailService extends IService<CmsApproveNodeDetail> {

    List<CmsApproveNodeDetail> getCmsApproveDetail(Long approveId, Integer nodeLevel, Long catalogId);


}
