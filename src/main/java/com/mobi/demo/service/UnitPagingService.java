package com.mobi.demo.service;

import com.mobi.demo.dto.PageResult;
import com.mobi.demo.dto.UnitUiNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UnitPagingService {
    private final UnitTreeIndexService index;

    public UnitPagingService(UnitTreeIndexService index) {
        this.index = index;
    }

    public PageResult<UnitUiNode> roots(int limit, String cursor) {
        return slice(index.getRootCodes(), limit, cursor);
    }

    public PageResult<UnitUiNode> children(String code, int limit, String cursor) {
        return slice(index.getChildCodesOf(code), limit, cursor);
    }

    private PageResult<UnitUiNode> slice(List<String> sortedCodes, int limit, String cursor) {
        if (sortedCodes == null || sortedCodes.isEmpty()) {
            return new PageResult<>(List.of(), null, false);
        }

        int safeLimit = Math.max(1, Math.min(limit, 500)); // cap để không bơm payload quá lớn

        int start = 0;
        if (cursor != null && !cursor.isBlank()) {
            int idx = Collections.binarySearch(sortedCodes, cursor);
            start = (idx >= 0) ? (idx + 1) : (-(idx + 1));
        }

        int end = Math.min(sortedCodes.size(), start + safeLimit);

        List<UnitUiNode> items = new ArrayList<>(end - start);
        for (int i = start; i < end; i++) {
            items.add(index.getUiNode(sortedCodes.get(i)));
        }

        boolean hasMore = end < sortedCodes.size();
        String nextCursor = hasMore ? sortedCodes.get(end - 1) : null;

        return new PageResult<>(items, nextCursor, hasMore);
    }
}
