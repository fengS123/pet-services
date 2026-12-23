package com.pet.community.utils;

public class SystemConstants {
    // 复用 sky 的 /uploads/avatar/** 静态资源映射，博客图片直接放在宠物图片目录中
    public static final String IMAGE_UPLOAD_DIR = System.getProperty("user.dir") + java.io.File.separator
            + "uploads" + java.io.File.separator + "avatar" + java.io.File.separator + "pet" + java.io.File.separator;
    public static final String IMAGE_URL_PREFIX = "/uploads/avatar/pet/";
    public static final String USER_NICK_NAME_PREFIX = "user_";
    public static final int DEFAULT_PAGE_SIZE = 5;
    public static final int MAX_PAGE_SIZE = 10;
}
