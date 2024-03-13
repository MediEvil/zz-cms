package com.chestnut.article.domain.dto;

import com.chestnut.system.domain.dto.ContentResDTO;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseResult {
    private String taskId;
    private ContentResDTO content;
}
