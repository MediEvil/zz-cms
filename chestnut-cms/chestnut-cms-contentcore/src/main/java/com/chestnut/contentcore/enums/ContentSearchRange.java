package com.chestnut.contentcore.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ContentSearchRange {
    TITLE("title", "标题"),
    AUTHOR("author", "作者"),
    SOURCE("source", "来源"),
    EDITOR("editor", "录入人"),
    APPROVE_BY("approve_by", "审核人")
    ;

    private final String value;
    private final String desc;
}
