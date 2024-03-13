package com.chestnut.contentcore.enums;

public enum ApproveNodeOpe {

    APPLICATION(0), //申请
    RETURN(1), //退回
    PASS(2), //通过
    TERMINATE(3), //终止
    REAPPLY(4), //重新申请
    WAITPROCESS(5); //待处理

    private int value;

    private ApproveNodeOpe(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
