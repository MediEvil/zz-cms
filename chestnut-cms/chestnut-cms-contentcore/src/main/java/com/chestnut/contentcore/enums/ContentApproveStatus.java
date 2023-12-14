package com.chestnut.contentcore.enums;

public enum ContentApproveStatus {


    WAITAPPROVED(0), //审批中
    APPROVED(1), //通过
    REJECT(2), //未通过
    NOTAPPROVE(3); //未申请

    private int value;

    private ContentApproveStatus (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }


}
