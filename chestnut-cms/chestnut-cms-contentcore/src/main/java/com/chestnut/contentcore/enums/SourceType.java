package com.chestnut.contentcore.enums;

public enum SourceType {

    ALL("all"),
    CLASS("class"),
    IMAGE("image"),
    FILE("file"),
    VIDEO("video"),
    AUDIO("audio");

    private String value;

    private SourceType (String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }

}
