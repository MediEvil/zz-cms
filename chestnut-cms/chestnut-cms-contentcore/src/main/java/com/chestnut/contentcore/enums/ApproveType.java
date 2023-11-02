package com.chestnut.contentcore.enums;

public enum ApproveType {

    RELEASE(0),
    WAIT(1);

    private int value;

    private ApproveType (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
