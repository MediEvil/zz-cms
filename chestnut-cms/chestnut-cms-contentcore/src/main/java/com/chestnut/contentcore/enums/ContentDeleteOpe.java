package com.chestnut.contentcore.enums;

public enum ContentDeleteOpe {

    //逻辑删除
    LOGICAL(0),
    //物理删除
    PHYSICAL(1);

    private int value;

    private ContentDeleteOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
