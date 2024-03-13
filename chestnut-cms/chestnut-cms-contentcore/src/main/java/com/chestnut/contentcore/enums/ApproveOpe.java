package com.chestnut.contentcore.enums;

public enum ApproveOpe {

    PASS(0),
    REJECT(1);
    private int value;

    private ApproveOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }


}
