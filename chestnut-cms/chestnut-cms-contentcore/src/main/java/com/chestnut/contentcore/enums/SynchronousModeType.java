package com.chestnut.contentcore.enums;

public enum SynchronousModeType {
    FORWARD_OR_SEND("0"),//呈送
    OBTAIN("1");//拉取


    private String value;

    private SynchronousModeType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
