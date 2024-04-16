package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.common.domain.TreeNode;
import com.chestnut.contentcore.domain.CmsInformationDisclosureGroupClassification;
import com.chestnut.contentcore.domain.CmsInformationDisclosureThemeClassification;
import com.chestnut.contentcore.domain.dto.InformationDisclosureThemeClassificationDTO;

import java.util.List;


/**
 * @author admin
 * @description 针对表【cms_information_disclosure_theme_classification(信息公开主题公开表)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosureThemeClassificationService extends IService<CmsInformationDisclosureThemeClassification> {


    void addTheme(InformationDisclosureThemeClassificationDTO dto);

    void editTheme(InformationDisclosureThemeClassificationDTO dto);

    List<TreeNode<String>> buildNodeTreeData(List<CmsInformationDisclosureThemeClassification> groups);

}
