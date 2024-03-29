package com.chestnut.contentcore.enums;

public enum SaveOpe {

    SAVE(0), //保存

    ADDAPPROVE(1), //保存并申请审批

    PASSAPPROVE(2), //保存并审批通过

    PASSOFFINE(3); //通过并撤稿(子体用)

    private int value;

    private SaveOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
