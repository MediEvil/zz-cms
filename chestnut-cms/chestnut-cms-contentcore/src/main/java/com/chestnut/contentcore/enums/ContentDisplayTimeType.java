package com.chestnut.contentcore.enums;

public enum ContentDisplayTimeType {


    CREATETIME(0), //创建时间
    APPROVETIME(1), //审核时间
    PUBLISHTIME(2), //发布时间
    CUSTOMTIME(3); //自定义时间

    private int value;

    private ContentDisplayTimeType (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
