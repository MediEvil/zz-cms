package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.common.utils.IdUtils;
import com.chestnut.contentcore.domain.CmsInformationDisclosurePublishAgency;
import com.chestnut.contentcore.domain.dto.InformationDisclosurePublishAgencyDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosurePublishAgencyMapper;
import com.chestnut.contentcore.service.InformationDisclosurePublishAgencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author admin
 * @description 针对表【cms_information_disclosure_publish_agency(信息公开发布机构表)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosurePublishAgencyServiceImpl extends ServiceImpl<CmsInformationDisclosurePublishAgencyMapper, CmsInformationDisclosurePublishAgency>
        implements InformationDisclosurePublishAgencyService {

    @Override
    public void addPublishAgency(InformationDisclosurePublishAgencyDTO dto) {

        CmsInformationDisclosurePublishAgency publishAgency = new CmsInformationDisclosurePublishAgency();
        BeanUtils.copyProperties(dto, publishAgency);
        publishAgency.setId(IdUtils.getSnowflakeId());
        publishAgency.setCreateBy(dto.getOperator().getUsername());
        publishAgency.setCreateTime(LocalDateTime.now());

        this.save(publishAgency);

    }

    @Override
    public void editPublishAgency(InformationDisclosurePublishAgencyDTO dto) {

        CmsInformationDisclosurePublishAgency publishAgency = new CmsInformationDisclosurePublishAgency();
        BeanUtils.copyProperties(dto, publishAgency);
        publishAgency.updateBy(dto.getOperator().getUsername());

        this.updateById(publishAgency);

    }

    @Override
    public List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosurePublishAgency> groups) {
        if (Objects.isNull(groups)) {
            return List.of();
        }

        List<TreeNode<String>> list = groups.stream().map(c -> {
            TreeNode<String> treeNode = new TreeNode<>(String.valueOf(c.getId()), String.valueOf(c.getParentId()), c.getAgencyName(), c.getParentId() == 0);
            return treeNode;
        }).toList();

        return TreeNode.build(list);
    }
}
