package com.chestnut.contentcore.enums;

public enum ResourceClassOpe {

    CLASS(0),
    RESOURCE(1);
    private int value;

    private ResourceClassOpe (int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
