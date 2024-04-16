package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsInformationDisclosureStyle;
import com.chestnut.contentcore.domain.dto.InformationDisclosureStyleDTO;

/**
 * @author admin
 * @description 针对表【cms_information_disclosure_style(信息公开样式)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosureStyleService extends IService<CmsInformationDisclosureStyle> {

    void editStyle(InformationDisclosureStyleDTO dto);

}
