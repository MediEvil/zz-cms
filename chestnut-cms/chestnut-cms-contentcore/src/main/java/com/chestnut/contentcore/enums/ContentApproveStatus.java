package com.chestnut.contentcore.enums;

public enum ContentApproveStatus {

    WAITAPPROVED(0),
    APPROVED(1),

    NOTAPPROVED(2);

    private int value;

    private ContentApproveStatus (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }


}
