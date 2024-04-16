package com.chestnut.contentcore.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsInformationDisclosureBasicSetting;
import com.chestnut.contentcore.domain.dto.InformationDisclosureBasicSettingDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosureBasicSettingMapper;
import com.chestnut.contentcore.service.InformationDisclosureBasicSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * @author admin
 * @description 针对表【cms_information_disclosure_basic_setting(信息公开基础设置表)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosureBasicSettingServiceImpl extends ServiceImpl<CmsInformationDisclosureBasicSettingMapper, CmsInformationDisclosureBasicSetting>
        implements InformationDisclosureBasicSettingService {

    @Override
    public void editBasicSetting(InformationDisclosureBasicSettingDTO dto) {

        CmsInformationDisclosureBasicSetting basicSetting = new CmsInformationDisclosureBasicSetting();
        BeanUtils.copyProperties(dto, basicSetting);
        basicSetting.updateBy(dto.getOperator().getUsername());

        this.updateById(basicSetting);

    }
}
