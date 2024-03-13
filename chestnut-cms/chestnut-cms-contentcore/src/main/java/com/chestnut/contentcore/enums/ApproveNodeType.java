package com.chestnut.contentcore.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ApproveNodeType {

    BEGIN(0, "开始节点"),
    APPROVE(1, "审核节点"),
    END(2, "结束节点");

    private final int value;

    private final String label;
}
