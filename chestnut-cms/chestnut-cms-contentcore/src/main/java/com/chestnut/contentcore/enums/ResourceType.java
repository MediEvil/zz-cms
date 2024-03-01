package com.chestnut.contentcore.enums;

public class ResourceType {
    /**
     * 图片类别
     */
    public static final String IMAGE_TYPE = "image";
    /**
     * 文件类别
     */
    public static final String FILE_TYPE = "file";
    /**
     * 视频类型
     */
    public static final String VIDEO_TYPE = "video";
    /**
     * 音频类别
     */
    public static final String AUDIO_TYPE = "audio";

    /**
     * @param v
     * @return
     */
    public static String IsType(String v) {
        if (ResourceClassType.IMAGE_TYPE.equals(v)) {
            return IMAGE_TYPE;
        }
        if (ResourceClassType.FILE_TYPE.equals(v)) {
            return FILE_TYPE;
        }
        if (ResourceClassType.VIDEO_TYPE.equals(v)) {
            return VIDEO_TYPE;
        }
        if (ResourceClassType.AUDIO_TYPE.equals(v)) {
            return AUDIO_TYPE;
        }
        return "";
    }
}
