package com.chestnut.contentcore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chestnut.contentcore.domain.CmsInformationDisclosureBasicSetting;
import com.chestnut.contentcore.domain.dto.InformationDisclosureBasicSettingDTO;


/**
 * @author admin
 * @description 针对表【cms_information_disclosure_basic_setting(信息公开基础设置表)】的数据库操作Service
 * @createDate 2024-03-14 13:19:00
 */
public interface InformationDisclosureBasicSettingService extends IService<CmsInformationDisclosureBasicSetting> {

    void editBasicSetting(InformationDisclosureBasicSettingDTO dto);

}
