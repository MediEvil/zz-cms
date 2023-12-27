package com.chestnut.contentcore.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CopyContentCatalogDTO {
    /**
     * 目标栏目IDs
     */
    @NotEmpty
    public List<Long> catalogIds;
    /**
     * 复制类型<br/>
     *
     *
     */
    @NotNull
    public Integer copyType;
}
