package com.chestnut.contentcore.enums;

public enum ContentDeleteApproveFlag {

    DELETE(0),
    NOTDELETE(1);

    private int value;

    private ContentDeleteApproveFlag(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
