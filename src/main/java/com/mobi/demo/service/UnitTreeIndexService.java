package com.mobi.demo.service;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mobi.demo.dto.UnitDto;
import com.mobi.demo.dto.UnitListWrapper;
import com.mobi.demo.dto.UnitUiNode;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Service
public class UnitTreeIndexService {
    private final ObjectMapper objectMapper;

    // Indexes (immutable sau khi init)
    private volatile Map<String, UnitDto> byCode = Map.of();
    private volatile Map<String, List<String>> childrenByParent = Map.of();
    private volatile List<String> roots = List.of();

    // Cache UI nodes (để /children cực nhanh, khỏi map lại nhiều lần)
    private volatile Map<String, UnitUiNode> uiByCode = Map.of();

    // ETag cho caching phía browser
    private volatile String etag = "\"0\"";

    public UnitTreeIndexService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }


    @PostConstruct
    public void init() {
        // Đổi path theo file của bạn
        String classpathFile = "ngoai-nganh.json";

        List<UnitDto> items = loadUnitsFast(classpathFile);

        // 1) Normalize + byCode
        Map<String, UnitDto> tmpByCode = new HashMap<>(items.size() * 2);
        for (UnitDto u : items) {
            String code = normalize(u.getCode());
            if (code.isEmpty()) continue;

            UnitDto cleaned = new UnitDto();
            cleaned.setCode(code);
            cleaned.setName(u.getName());
            tmpByCode.put(code, cleaned);
        }

        // 2) childrenByParent (parentCode -> list childCode)
        Map<String, List<String>> tmpChildren = new HashMap<>();
        for (String code : tmpByCode.keySet()) {
            String parent = parentCodeOf(code); // null nếu top-level
            tmpChildren.computeIfAbsent(parent, k -> new ArrayList<>()).add(code);
        }

        // 3) roots theo rule: parent null OR parent không tồn tại => root
        List<String> tmpRoots = new ArrayList<>();
        for (String code : tmpByCode.keySet()) {
            String parent = parentCodeOf(code);
            if (parent == null || !tmpByCode.containsKey(parent)) {
                tmpRoots.add(code);
            }
        }

        // 4) sort để UI ổn định (code segment-sort đơn giản; có thể thay comparator “numeric segment” nếu cần)
        Comparator<String> cmp = String::compareTo;
        tmpRoots.sort(cmp);
        for (List<String> ch : tmpChildren.values()) ch.sort(cmp);

        // 5) build uiByCode (leaf = không có con)
        Map<String, UnitUiNode> tmpUi = new HashMap<>(tmpByCode.size() * 2);
        for (var e : tmpByCode.entrySet()) {
            String code = e.getKey();
            UnitDto u = e.getValue();
            boolean leaf = (tmpChildren.get(code) == null || tmpChildren.get(code).isEmpty());
            String title = (u.getName() == null || u.getName().isBlank())
                    ? code
                    : code + " — " + u.getName();
            tmpUi.put(code, new UnitUiNode(code, title, leaf));
        }

        // 6) publish immutable
        this.byCode = Collections.unmodifiableMap(tmpByCode);
        Map<String, List<String>> frozenChildren = new HashMap<>();
        for (var e : tmpChildren.entrySet()) {
            frozenChildren.put(e.getKey(), Collections.unmodifiableList(e.getValue()));
        }
        this.childrenByParent = Collections.unmodifiableMap(frozenChildren);
        this.roots = Collections.unmodifiableList(tmpRoots);
        this.uiByCode = Collections.unmodifiableMap(tmpUi);

        // 7) compute ETag (dựa vào toàn bộ codes + names, đủ ổn cho cache)
        this.etag = computeEtag(tmpByCode);
    }

    /**
     * Load nhanh:
     * - Nếu file là array: dùng Jackson streaming parse trực tiếp từ InputStream
     * - Nếu file là wrapper {list:[...]}: parse wrapper một lần (nhẹ hơn readTree)
     */
    private List<UnitDto> loadUnitsFast(String classpathFile) {
        try (InputStream is = new ClassPathResource(classpathFile).getInputStream()) {

            // Nếu bạn chắc chắn file luôn là array: dùng streaming luôn
            // return readArrayStreaming(is);

            // Nếu bạn hỗ trợ cả 2 dạng array và wrapper "list", làm “sniff” token đầu:
            JsonFactory jf = objectMapper.getFactory();
            try (JsonParser p = jf.createParser(is)) {
                JsonToken t = p.nextToken();
                if (t == JsonToken.START_ARRAY) {
                    return readArrayFromParser(p);
                }
                if (t == JsonToken.START_OBJECT) {
                    UnitListWrapper w = objectMapper.readValue(p, UnitListWrapper.class);
                    return (w.list() == null) ? List.of() : w.list();
                }
                throw new IllegalArgumentException("JSON phải là array hoặc object có field 'list'");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to read units JSON: " + classpathFile, e);
        }
    }

    private List<UnitDto> readArrayFromParser(JsonParser p) throws Exception {
        List<UnitDto> out = new ArrayList<>();
        // parser hiện đang ở START_ARRAY (đã đọc), tiếp tục đọc từng element object
        while (p.nextToken() != JsonToken.END_ARRAY) {
            UnitDto u = objectMapper.readValue(p, UnitDto.class);
            out.add(u);
        }
        return out;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return s.trim().replaceAll("\\s*\\.\\s*", "."); // "H15. 04" => "H15.04"
    }

    private static String parentCodeOf(String code) {
        int idx = code.lastIndexOf('.');
        if (idx < 0) return null;
        String p = code.substring(0, idx);
        return p.isEmpty() ? null : p;
    }

    private static String computeEtag(Map<String, UnitDto> byCode) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // ổn định theo sort key
            List<String> codes = new ArrayList<>(byCode.keySet());
            codes.sort(String::compareTo);
            for (String c : codes) {
                UnitDto u = byCode.get(c);
                md.update(c.getBytes(StandardCharsets.UTF_8));
                md.update((byte) 0);
                if (u.getName() != null) md.update(u.getName().getBytes(StandardCharsets.UTF_8));
                md.update((byte) 0xFF);
            }
            byte[] dig = md.digest();
            StringBuilder sb = new StringBuilder("\"");
            for (int i = 0; i < 12; i++) sb.append(String.format("%02x", dig[i])); // rút gọn
            sb.append("\"");
            return sb.toString();
        } catch (Exception e) {
            return "\"0\"";
        }
    }

    // ====== API-facing getters ======

    public String getEtag() {
        return etag;
    }

    public List<UnitUiNode> getRootsUi() {
        List<UnitUiNode> out = new ArrayList<>(roots.size());
        for (String code : roots) out.add(uiByCode.get(code));
        return out;
    }

    public List<UnitUiNode> getChildrenUi(String code) {
        String c = normalize(code);
        List<String> childCodes = childrenByParent.get(c);
        if (childCodes == null) return List.of();

        List<UnitUiNode> out = new ArrayList<>(childCodes.size());
        for (String cc : childCodes) out.add(uiByCode.get(cc));
        return out;
    }

    public List<String> getRootCodes() {
        return roots;
    }

    public List<String> getChildCodesOf(String code) {
        String c = normalize(code);
        return childrenByParent.getOrDefault(c, List.of());
    }

    public UnitUiNode getUiNode(String code) {
        return uiByCode.get(code);
    }
}
