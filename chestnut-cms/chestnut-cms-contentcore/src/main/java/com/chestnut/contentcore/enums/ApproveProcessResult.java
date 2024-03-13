package com.chestnut.contentcore.enums;

public enum ApproveProcessResult {

    AGREE(0), //同意
    DISAGREE(1); //不同意

    private int value;

    private ApproveProcessResult(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
