package com.mobi.demo.controller;

import com.mobi.demo.service.UnitPagingService;
import com.mobi.demo.service.UnitTreeIndexService;
import org.springframework.http.HttpHeaders;
import com.mobi.demo.dto.PageResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.mobi.demo.dto.UnitUiNode;


import java.util.List;

@RestController
@RequestMapping("/api/units")
public class UnitController {

    private final UnitPagingService paging;
    private final UnitTreeIndexService index;


    public UnitController(UnitPagingService paging, UnitTreeIndexService index) {
        this.paging = paging;
        this.index = index;
    }

    @GetMapping("/roots")
    public ResponseEntity<PageResult<UnitUiNode>> roots(
            @RequestParam(defaultValue = "200") int limit,
            @RequestParam(required = false) String cursor,
            @RequestHeader(value = "If-None-Match", required = false) String ifNoneMatch
    ) {
        String etag = index.getEtag();
        if (etag.equals(ifNoneMatch)) {
            return ResponseEntity.status(304).eTag(etag).build();
        }

        return ResponseEntity.ok()
                .eTag(etag)
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                .body(paging.roots(limit, cursor));
    }

    @GetMapping("/children")
    public ResponseEntity<PageResult<UnitUiNode>> children(
            @RequestParam String code,
            @RequestParam(defaultValue = "200") int limit,
            @RequestParam(required = false) String cursor,
            @RequestHeader(value = "If-None-Match", required = false) String ifNoneMatch
    ) {
        String etag = index.getEtag();
        if (etag.equals(ifNoneMatch)) {
            return ResponseEntity.status(304).eTag(etag).build();
        }

        return ResponseEntity.ok()
                .eTag(etag)
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                .body(paging.children(code, limit, cursor));
    }
}
