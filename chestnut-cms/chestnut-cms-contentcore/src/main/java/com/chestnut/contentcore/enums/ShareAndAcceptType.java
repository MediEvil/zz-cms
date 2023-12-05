package com.chestnut.contentcore.enums;

public enum ShareAndAcceptType {
    SHARE("0"),//共享
    ACCEPT("1");//接收


    private String value;

    private ShareAndAcceptType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
