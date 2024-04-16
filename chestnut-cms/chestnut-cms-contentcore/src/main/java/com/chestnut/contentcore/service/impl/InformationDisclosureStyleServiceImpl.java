package com.chestnut.contentcore.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chestnut.contentcore.domain.CmsInformationDisclosureStyle;
import com.chestnut.contentcore.domain.dto.InformationDisclosureStyleDTO;
import com.chestnut.contentcore.mapper.CmsInformationDisclosureStyleMapper;
import com.chestnut.contentcore.service.InformationDisclosureStyleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * @author admin
 * @description 针对表【cms_information_disclosure_style(信息公开样式)】的数据库操作Service实现
 * @createDate 2024-03-14 13:19:00
 */
@Service
@RequiredArgsConstructor
public class InformationDisclosureStyleServiceImpl extends ServiceImpl<CmsInformationDisclosureStyleMapper, CmsInformationDisclosureStyle>
        implements InformationDisclosureStyleService {

    @Override
    public void editStyle(InformationDisclosureStyleDTO dto) {

        CmsInformationDisclosureStyle style = new CmsInformationDisclosureStyle();
        BeanUtils.copyProperties(dto, style);
        style.updateBy(dto.getOperator().getUsername());

        this.updateById(style);

    }
}
