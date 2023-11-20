package com.chestnut.contentcore.enums;

public enum CatalogIndexCode {

    STANDARD(0),
    OTHER(1);

    private int value;

    private CatalogIndexCode (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
