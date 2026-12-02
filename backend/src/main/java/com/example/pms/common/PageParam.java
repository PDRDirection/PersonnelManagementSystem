package com.example.pms.common;

/**
 * 分页参数统一收口: 页码下限 1, 每页上限 100
 */
public class PageParam {

    private final int page;
    private final int size;

    private PageParam(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public static PageParam of(int page, int size) {
        return new PageParam(Math.max(page, 1), Math.min(Math.max(size, 1), 100));
    }

    public int offset() {
        return (page - 1) * size;
    }

    public int size() {
        return size;
    }
}
