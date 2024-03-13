package com.chestnut.contentcore.enums;

public enum ApproveProcessStatus {

    PROCESSING(0), //正在处理
    RETURNED(1), //已退回
    RETURNAPPLICATION(2), //申请退回
    FINISH(3); //处理完毕

    private int value;

    private ApproveProcessStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
