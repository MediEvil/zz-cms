package com.chestnut.contentcore.domain.dto;

import com.chestnut.common.security.domain.BaseDTO;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ContentDeleteDTO extends BaseDTO {

    /**
     * 信息ID集合
     */
    @NotEmpty
    private List<Long> contentIds;

    /**
     * 删除操作（0：放入回收站，1：直接删除）
     */
    @NotNull
    private Integer ope;

    /**
     * 是否删除审核信息（0：删除1：不删除）
     */
    private Integer approveInfoFlag;

}
