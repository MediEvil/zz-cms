package com.chestnut.contentcore.enums;

public enum ApproveUserType {

    USER(0),
    ROLE(1);

    private int value;

    private ApproveUserType (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
