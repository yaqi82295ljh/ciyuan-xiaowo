package org.example.ljh.ciyuan.utils;

public final class PageUtils {

    public static final int DEFAULT_SIZE = 20;

    public static final int MAX_SIZE = 200;

    private PageUtils() {
    }

    public static int page(Integer page) {
        return (page == null || page < 1) ? 1 : page;
    }

    public static int size(Integer size) {
        if (size == null || size < 1) return DEFAULT_SIZE;
        return Math.min(size, MAX_SIZE);
    }
}
