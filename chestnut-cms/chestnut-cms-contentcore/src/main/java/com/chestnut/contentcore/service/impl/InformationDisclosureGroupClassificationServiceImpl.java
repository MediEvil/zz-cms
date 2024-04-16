package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.core.impl.InternalDataType_Catalog;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.dto.InformationDisclosureGroupClassificationDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosureGroupClassificationMapper;
import com.chestnut.contentcore.service.InformationDisclosureGroupClassificationService;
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
 * @description 针对表【cms_information_disclosure_group_classification(信息公开组配分类表)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosureGroupClassificationServiceImpl extends ServiceImpl<CmsInformationDisclosureGroupClassificationMapper, CmsInformationDisclosureGroupClassification>
        implements InformationDisclosureGroupClassificationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addGroupClassify(InformationDisclosureGroupClassificationDTO dto) {
        CmsInformationDisclosureGroupClassification classification = new CmsInformationDisclosureGroupClassification();
        BeanUtils.copyProperties(dto, classification);
        classification.setId(IdUtils.getSnowflakeId());
        classification.setCreateBy(dto.getOperator().getUsername());
        classification.setCreateTime(LocalDateTime.now());

        this.save(classification);

    }

    @Override
    public List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureGroupClassification> groups) {
        if (Objects.isNull(groups)) {
            return List.of();
        }

        List<TreeNode<String>> list = groups.stream().map(c -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(c.getId()), String.valueOf(c.getParentId()), c.getClassifyName(), c.getParentId() == 0);
            return treeNode;
        }).toList();

        return TreeNode.build(list);
    }

    @Override
    public void editGroupClassify(InformationDisclosureGroupClassificationDTO dto) {
        CmsInformationDisclosureGroupClassification classification = new CmsInformationDisclosureGroupClassification();
        BeanUtils.copyProperties(dto, classification);
        classification.updateBy(dto.getOperator().getUsername());

        this.updateById(classification);

    }
}
