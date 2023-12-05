package com.chestnut.contentcore.enums;

public enum MenuChildType {

    MENU("M"),
    CATALOG("C"),
    RESOURCE("R");
    private String value;

    private MenuChildType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }


}
