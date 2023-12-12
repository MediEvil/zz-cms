package com.chestnut.contentcore.enums;

public enum ContentDeleteOpe {

    LOGICAL(0),
    PHYSICAL(1);

    private int value;

    private ContentDeleteOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
