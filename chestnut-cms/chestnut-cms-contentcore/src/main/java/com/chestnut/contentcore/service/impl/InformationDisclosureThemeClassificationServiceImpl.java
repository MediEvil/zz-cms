package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.domain.CmsInformationDisclosureThemeClassification;
import com.chestnut.contentcore.domain.dto.InformationDisclosureThemeClassificationDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosureThemeClassificationMapper;
import com.chestnut.contentcore.service.InformationDisclosureThemeClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author admin
 * @description 针对表【cms_information_disclosure_theme_classification(信息公开主题公开表)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosureThemeClassificationServiceImpl extends ServiceImpl<CmsInformationDisclosureThemeClassificationMapper, CmsInformationDisclosureThemeClassification>
        implements InformationDisclosureThemeClassificationService {

    @Override
    public void addTheme(InformationDisclosureThemeClassificationDTO dto) {

        CmsInformationDisclosureThemeClassification classification = new CmsInformationDisclosureThemeClassification();
        BeanUtils.copyProperties(dto, classification);
        classification.setId(IdUtils.getSnowflakeId());
        classification.setCreateBy(dto.getOperator().getUsername());
        classification.setCreateTime(LocalDateTime.now());

        this.save(classification);

    }

    @Override
    public void editTheme(InformationDisclosureThemeClassificationDTO dto) {

        CmsInformationDisclosureThemeClassification classification = new CmsInformationDisclosureThemeClassification();
        BeanUtils.copyProperties(dto, classification);
        classification.updateBy(dto.getOperator().getUsername());

        this.updateById(classification);

    }

    @Override
    public List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureThemeClassification> groups) {
        if (Objects.isNull(groups)) {
            return List.of();
        }

        List<TreeNode<String>> list = groups.stream().map(c -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(c.getId()), String.valueOf(c.getParentId()), c.getThemeName(), c.getParentId() == 0);
            return treeNode;
        }).toList();

        return TreeNode.build(list);
    }
}
