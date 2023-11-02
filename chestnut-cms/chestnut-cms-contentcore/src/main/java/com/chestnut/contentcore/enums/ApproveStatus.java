package com.chestnut.contentcore.enums;

public enum ApproveStatus {

    ENABLE(0),
    FREEZE(1);
    private int value;

    private ApproveStatus (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
