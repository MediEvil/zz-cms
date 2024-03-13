package com.chestnut.contentcore.enums;

public enum SortType {
    /**
     * 创建时间排序
     */
    TIME_SORTING("0"),

    /**
     * 标题排序排序
     */
    TITLE_SORTING("1");

    private String value;

    private SortType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
