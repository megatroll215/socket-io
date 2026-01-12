package com.mobi.demo.dto;

import java.util.List;

public record PageResult<T>(
        List<T> items,
        String nextCursor,
        boolean hasMore
) {}
