package com.chestnut.contentcore.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.core.impl.InternalDataType_Catalog;
import com.chestnut.contentcore.domain.CmsInformationDisclosureNode;
import com.chestnut.contentcore.domain.dto.InformationDisclosureNodeDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosureNodeMapper;
import com.chestnut.contentcore.service.ISystemCommonService;
import com.chestnut.contentcore.service.InformationDisclosureNodeService;
import com.chestnut.contentcore.util.InternalUrlUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author admin
 * @description 针对表【cms_infomation_disclosure_node(信息公开节点表)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosureNodeServiceImpl extends ServiceImpl<CmsInformationDisclosureNodeMapper, CmsInformationDisclosureNode>
        implements InformationDisclosureNodeService {

    private final ISystemCommonService systemCommonService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addNode(InformationDisclosureNodeDTO dto) {

        CmsInformationDisclosureNode node = new CmsInformationDisclosureNode();
        BeanUtils.copyProperties(dto, node);
        node.setId(IdUtils.getSnowflakeId());
        node.setCreateBy(dto.getOperator().getUsername());
        node.setCreateTime(LocalDateTime.now());

        //新增节点时，通用表中创建索引码所需数据
        systemCommonService.saveDisclosureSiteValue(node.getId(),dto.getOperator());

        this.save(node);

    }

    @Override
    public List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureNode> nodes) {
        if (Objects.isNull(nodes)) {
            return List.of();
        }

        List<TreeNode<String>> list = nodes.stream().map(c -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(c.getId()), String.valueOf(c.getParentId()), c.getNodeName(), c.getParentId() == 0);
            return treeNode;
        }).toList();

        return TreeNode.build(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editNode(InformationDisclosureNodeDTO dto) {

        CmsInformationDisclosureNode node = new CmsInformationDisclosureNode();
        BeanUtils.copyProperties(dto, node);
        node.updateBy(dto.getOperator().getUsername());

        this.updateById(node);
    }
}
