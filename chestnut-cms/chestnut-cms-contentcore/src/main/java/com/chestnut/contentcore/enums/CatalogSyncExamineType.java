package com.chestnut.contentcore.enums;

public enum CatalogSyncExamineType {
    NOT_APPLYING("0"),//不需要
    APPLICATION_REVIEW("1"),//申请审核
    DIRECTLY_THROUGH("2");//直接通过


    private String value;

    private CatalogSyncExamineType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
