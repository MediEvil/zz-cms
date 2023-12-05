package com.chestnut.contentcore.enums;

public enum CatalogSyncType {
    WHEN_ADD("0"),//录入时同步
    DURING_REVIEW("1");//审核时发布


    private String value;

    private CatalogSyncType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
