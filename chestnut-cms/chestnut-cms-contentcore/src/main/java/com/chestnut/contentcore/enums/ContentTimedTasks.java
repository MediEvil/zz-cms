package com.chestnut.contentcore.enums;


/**
 * 内容定时任务属性
 */
public class ContentTimedTasks {
    /**
     * 定时任务默认属性（关）
     */
    public static final String CLOSE = "0";

    /**
     * 开启
     */
    public static final String OPEN = "1";
    /**
     * 是否关闭定时任务
     *
     * @param v
     * @return
     */
    public static boolean isClose(String v) {
        return v.equals(CLOSE) ;
    }
    /**
     * 是否开启定时任务
     *
     * @param v
     * @return
     */
    public static boolean isOpen(String v) {
        return v.equals(OPEN) ;
    }
}
