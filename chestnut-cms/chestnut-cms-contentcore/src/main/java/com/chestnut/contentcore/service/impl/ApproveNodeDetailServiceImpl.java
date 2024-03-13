package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsApproveNodeDetail;
import com.chestnut.contentcore.mapper.CmsApproveNodeDetailMapper;
import com.chestnut.contentcore.service.IApproveNodeDetailService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author admin
 * @description 针对表【cms_approve_node_detail(审核节点关联站点或者栏目详情表)】的数据库操作Service实现
 * @createDate 2024-01-17 13:34:27
 */
@Service
public class ApproveNodeDetailServiceImpl extends ServiceImpl<CmsApproveNodeDetailMapper, CmsApproveNodeDetail>
        implements IApproveNodeDetailService {

    @Override
    public List<CmsApproveNodeDetail> getCmsApproveDetail(Long approveId, Integer nodeLevel, Long catalogId) {
        return this.baseMapper.getCmsApproveNodeDeatil(approveId, nodeLevel, catalogId);
    }
}
