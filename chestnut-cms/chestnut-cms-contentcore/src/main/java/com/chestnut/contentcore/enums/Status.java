package com.chestnut.contentcore.enums;

public enum Status {
    ENABLE("0"),//正常
    DISABLE("1");//禁用


    private String value;

    private Status (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
