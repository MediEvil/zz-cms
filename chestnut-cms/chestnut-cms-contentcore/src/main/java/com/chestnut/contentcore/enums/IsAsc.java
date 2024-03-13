package com.chestnut.contentcore.enums;

public enum IsAsc {
    /**
     * 升序
     */
    ASC("0"),
    /**
     * 升序
     */
    DESC("1");
    private String value;

    private IsAsc(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
