package com.chestnut.contentcore.enums;

public enum ApproveOpe {

    PASS(1),
    REJECT(2);
    private int value;

    private ApproveOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }


}
